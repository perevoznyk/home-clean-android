package eu.belgium.perevoznyk.home.clean.data

import android.content.Context
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.OutputStreamWriter
import java.time.LocalDate

object ExportImportAndPdf {
    private val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    fun exportToJsonUri(
        context: Context,
        uri: Uri,
        rooms: List<RoomEntity>,
        groups: List<TaskGroupEntity>,
        tasks: List<TaskEntity>,
        vacation: VacationSettings
    ): Result<Unit> = runCatching {
        val photos = HashMap<Long, String>()
        for (room in rooms) {
            val source = room.galleryPhotoUri ?: continue
            RoomPhotos.encodeBase64(context, source)?.let { photos[room.id] = it }
        }
        val payload = BackupPayload(
            rooms = rooms,
            groups = groups,
            tasks = tasks,
            vacationSettings = vacation,
            roomPhotos = photos
        )
        context.contentResolver.openOutputStream(uri)?.use { out ->
            OutputStreamWriter(out, Charsets.UTF_8).use { writer ->
                writer.write(json.encodeToString(payload))
            }
        } ?: error("Cannot open output stream")
    }

    fun importFromJsonUri(context: Context, uri: Uri): Result<BackupPayload> = runCatching {
        val raw = context.contentResolver.openInputStream(uri)?.use { input ->
            input.bufferedReader(Charsets.UTF_8).use { it.readText() }
        } ?: error("Cannot open input stream")
        json.decodeFromString<BackupPayload>(raw)
    }

    /**
     * Writes the pictures embedded in a backup into private storage and points the rooms at them.
     * Rooms without an embedded picture lose their (device specific) gallery reference.
     */
    fun restoreRoomPhotos(context: Context, payload: BackupPayload): List<RoomEntity> {
        return payload.rooms.map { room ->
            val encoded = payload.roomPhotos[room.id]
            val path = encoded?.let { RoomPhotos.saveFromBase64(context, it, room.id) }
            room.copy(galleryPhotoUri = path)
        }
    }

    // ---------------------------------------------------------------- CSV export

    /** Semicolon separated, UTF-8 with BOM: opens correctly in Excel with European regional settings. */
    fun exportTasksCsvToUri(
        context: Context,
        uri: Uri,
        tasks: List<TaskEntity>,
        rooms: List<RoomEntity>,
        groups: List<TaskGroupEntity>,
        globalHour: Int,
        globalMinute: Int
    ): Result<Unit> = runCatching {
        val roomMap = rooms.associateBy { it.id }
        val groupMap = groups.associateBy { it.id }

        fun cell(raw: String): String {
            // Neutralise spreadsheet formulas.
            val value = if (raw.isNotEmpty() && raw[0] in "=+-@") "'$raw" else raw
            val needsQuotes = value.any { it == ';' || it == '"' || it == '\n' || it == '\r' }
            val escaped = value.replace("\"", "\"\"")
            return if (needsQuotes) "\"$escaped\"" else escaped
        }

        val sb = StringBuilder("\uFEFF")
        sb.append(
            listOf(
                "Name", "Note", "Room", "Group", "Due date", "Repeat", "Mandatory", "Planning rule",
                "Reminder", "Subtasks", "Times done", "Last done", "Archived"
            ).joinToString(";")
        ).append("\r\n")

        val sorted = tasks.sortedWith(compareBy({ it.isArchived }, { it.dueDateEpochDay }, { it.name.lowercase() }))
        for (task in sorted) {
            val row = listOf(
                task.name,
                task.note,
                task.roomId?.let { roomMap[it]?.name } ?: "House",
                task.groupId?.let { groupMap[it]?.name } ?: "",
                formatEpochDay(task.dueDateEpochDay),
                task.repeatConfig.describe(),
                if (task.isMandatory) "Yes" else "No",
                if (task.planningRule == PlanningRule.FIXED_SCHEDULE) "Keep planned schedule" else "Shift by delay",
                task.reminder.describe(globalHour, globalMinute),
                task.subtasks.joinToString(" | ") { (if (it.isDone) "[x] " else "[ ] ") + it.title },
                task.executionCount.toString(),
                task.lastExecutionEpochDay?.let(::formatEpochDay) ?: "",
                if (task.isArchived) "Yes" else "No"
            )
            sb.append(row.joinToString(";") { cell(it) }).append("\r\n")
        }
        context.contentResolver.openOutputStream(uri)?.use { out ->
            out.write(sb.toString().toByteArray(Charsets.UTF_8))
        } ?: error("Cannot write CSV stream")
    }

    // ---------------------------------------------------------------- PDF report

    private const val PAGE_W = 595
    private const val PAGE_H = 842
    private const val MARGIN = 40f
    private const val BOTTOM = PAGE_H - 50f

    private class PdfWriter(private val pdf: PdfDocument) {
        var pageNumber = 0
        lateinit var page: PdfDocument.Page
        var y = MARGIN

        val title = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = 20f; typeface = Typeface.DEFAULT_BOLD; color = Color.rgb(0, 105, 92)
        }
        val section = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = 14f; typeface = Typeface.DEFAULT_BOLD; color = Color.rgb(0, 105, 92)
        }
        val bold = Paint(Paint.ANTI_ALIAS_FLAG).apply { textSize = 11f; typeface = Typeface.DEFAULT_BOLD; color = Color.BLACK }
        val body = Paint(Paint.ANTI_ALIAS_FLAG).apply { textSize = 10f; color = Color.rgb(50, 50, 50) }
        val muted = Paint(Paint.ANTI_ALIAS_FLAG).apply { textSize = 9f; color = Color.GRAY }
        val rule = Paint().apply { color = Color.rgb(200, 200, 200); strokeWidth = 0.7f }

        fun startPage() {
            if (pageNumber > 0) finishPage()
            pageNumber++
            page = pdf.startPage(PdfDocument.PageInfo.Builder(PAGE_W, PAGE_H, pageNumber).create())
            y = MARGIN
        }

        fun finishPage() {
            page.canvas.drawText("Page $pageNumber", PAGE_W / 2f - 18f, PAGE_H - 24f, muted)
            pdf.finishPage(page)
        }

        fun ensure(height: Float) {
            if (y + height > BOTTOM) startPage()
        }

        fun lineHeight(paint: Paint) = paint.textSize * 1.35f

        fun wrap(text: String, paint: Paint, width: Float): List<String> {
            val result = mutableListOf<String>()
            for (paragraph in text.split('\n')) {
                var rest = paragraph.trim()
                if (rest.isEmpty()) { result.add(""); continue }
                while (rest.isNotEmpty()) {
                    val count = paint.breakText(rest, true, width, null)
                    if (count >= rest.length) { result.add(rest); break }
                    var cut = rest.lastIndexOf(' ', count - 1)
                    if (cut <= 0) cut = count
                    result.add(rest.substring(0, cut).trimEnd())
                    rest = rest.substring(cut).trimStart()
                }
            }
            return result
        }

        fun text(text: String, paint: Paint, indent: Float = 0f) {
            for (line in wrap(text, paint, PAGE_W - 2 * MARGIN - indent)) {
                ensure(lineHeight(paint))
                y += lineHeight(paint)
                page.canvas.drawText(line, MARGIN + indent, y, paint)
            }
        }

        fun gap(amount: Float) { y += amount }

        fun divider() {
            ensure(6f)
            page.canvas.drawLine(MARGIN, y, PAGE_W - MARGIN, y, rule)
            y += 6f
        }
    }

    fun exportTasksPdfToUri(
        context: Context,
        uri: Uri,
        tasks: List<TaskEntity>,
        rooms: List<RoomEntity>,
        groups: List<TaskGroupEntity>,
        globalHour: Int,
        globalMinute: Int
    ): Result<Unit> = runCatching {
        val roomMap = rooms.associateBy { it.id }
        val groupMap = groups.associateBy { it.id }
        val pdf = PdfDocument()
        try {
            val w = PdfWriter(pdf)
            w.startPage()
            w.text("Home Clean - task report", w.title)
            val active = tasks.count { !it.isArchived }
            w.text(
                "Created ${LocalDate.now()}  |  ${tasks.size} tasks ($active active, ${tasks.size - active} archived)  |  ${rooms.size} rooms",
                w.muted
            )
            w.gap(10f)

            val byRoom = tasks.groupBy { it.roomId?.takeIf { id -> roomMap.containsKey(id) } }
            val order = buildList<Long?> {
                add(null)
                addAll(rooms.sortedBy { it.name.lowercase() }.map { it.id })
            }
            for (roomId in order) {
                val list = byRoom[roomId]?.sortedWith(compareBy({ it.isArchived }, { it.dueDateEpochDay }, { it.name.lowercase() }))
                    ?: continue
                w.ensure(60f)
                w.gap(6f)
                w.text(if (roomId == null) "House (general)" else roomMap[roomId]!!.name, w.section)
                w.divider()
                for (task in list) {
                    w.ensure(70f)
                    val flags = buildList {
                        if (task.isArchived) add("ARCHIVED")
                        if (!task.isMandatory) add("optional")
                    }
                    w.text(task.name + if (flags.isEmpty()) "" else "  [${flags.joinToString(", ")}]", w.bold)
                    w.text(
                        "Due ${formatEpochDay(task.dueDateEpochDay)}  |  Repeat: ${task.repeatConfig.describe()}  |  " +
                            "Group: ${task.groupId?.let { groupMap[it]?.name } ?: "-"}",
                        w.body, 8f
                    )
                    val rule = if (task.planningRule == PlanningRule.FIXED_SCHEDULE) "keeps planned dates" else "shifts after late completion"
                    w.text(
                        "Done ${task.executionCount}x, last: ${task.lastExecutionEpochDay?.let(::formatEpochDay) ?: "never"}  |  " +
                            "${task.reminder.describe(globalHour, globalMinute)}  |  Plan: $rule",
                        w.body, 8f
                    )
                    if (task.note.isNotBlank()) w.text("Note: ${task.note}", w.body, 8f)
                    for (sub in task.subtasks) {
                        w.text("${if (sub.isDone) "[x]" else "[ ]"} ${sub.title}", w.body, 16f)
                    }
                    w.gap(6f)
                }
            }
            w.finishPage()
            context.contentResolver.openOutputStream(uri)?.use { out -> pdf.writeTo(out) }
                ?: error("Cannot write PDF stream")
        } finally {
            pdf.close()
        }
    }
}
