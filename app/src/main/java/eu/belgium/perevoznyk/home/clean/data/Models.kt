package eu.belgium.perevoznyk.home.clean.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable
import java.time.DayOfWeek
import java.time.format.TextStyle
import java.util.Locale
import java.time.LocalDate
import java.time.LocalTime
import java.time.temporal.ChronoUnit

@Serializable
enum class RepeatType {
    NEVER,
    ONE_WEEK,
    TWO_WEEKS,
    ONE_MONTH,
    ONE_YEAR,
    CUSTOM,
    MANUAL
}

@Serializable
enum class CustomUnit {
    DAYS,
    WEEKS,
    MONTHS,
    YEARS
}

@Serializable
enum class PlanningRule {
    FIXED_SCHEDULE,
    SHIFT_FROM_COMPLETION
}

@Serializable
enum class ReminderMode {
    DUE_DATE_ONLY,
    UNTIL_DONE_MAX_TIMES
}

@Serializable
enum class TaskSortOption {
    DATE,
    ROOM,
    GROUP,
    ALPHABETICAL
}

@Serializable
enum class ScheduleGroupMode {
    NONE,
    BY_ROOM,
    BY_GROUP
}

@Serializable
data class SubtaskItem(
    val id: String,
    val title: String,
    val isDone: Boolean = false
)

@Serializable
data class RepeatConfig(
    val type: RepeatType = RepeatType.NEVER,
    val customInterval: Int = 1,
    val customUnit: CustomUnit = CustomUnit.WEEKS,
    val weekDays: Set<DayOfWeek> = emptySet(),
    val monthDates: Set<Int> = emptySet(),
    val yearMonths: Set<Int> = emptySet()
)

@Serializable
data class ReminderConfig(
    val enabled: Boolean = true,
    val useGlobalDailyTime: Boolean = true,
    val hour: Int = 9,
    val minute: Int = 0,
    val mode: ReminderMode = ReminderMode.DUE_DATE_ONLY,
    val maxReminders: Int = 3,
    val remindersSentCount: Int = 0,
    val lastReminderEpochDay: Long? = null
)

@Serializable
@Entity(tableName = "rooms")
data class RoomEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val predefinedIconKey: String = "home",
    val galleryPhotoUri: String? = null
)

@Serializable
@Entity(tableName = "task_groups")
data class TaskGroupEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String
)

@Serializable
@Entity(
    tableName = "tasks",
    foreignKeys = [
        ForeignKey(
            entity = RoomEntity::class,
            parentColumns = ["id"],
            childColumns = ["roomId"],
            onDelete = ForeignKey.SET_NULL
        ),
        ForeignKey(
            entity = TaskGroupEntity::class,
            parentColumns = ["id"],
            childColumns = ["groupId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [Index("roomId"), Index("groupId")]
)
data class TaskEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val note: String = "",
    val dueDateEpochDay: Long,
    val reminder: ReminderConfig = ReminderConfig(),
    val roomId: Long? = null, // null = House in general
    val groupId: Long? = null, // optional task group
    val subtasks: List<SubtaskItem> = emptyList(),
    val repeatConfig: RepeatConfig = RepeatConfig(),
    val isMandatory: Boolean = true,
    val planningRule: PlanningRule = PlanningRule.FIXED_SCHEDULE,
    val isArchived: Boolean = false,
    val executionCount: Int = 0,
    val lastExecutionEpochDay: Long? = null
)

@Serializable
data class VacationSettings(
    val enabled: Boolean = false,
    val startEpochDay: Long? = null,
    val endEpochDay: Long? = null,
    val globalReminderHour: Int = 9,
    val globalReminderMinute: Int = 0
)

@Serializable
data class BackupPayload(
    val rooms: List<RoomEntity>,
    val groups: List<TaskGroupEntity>,
    val tasks: List<TaskEntity>,
    val vacationSettings: VacationSettings,
    val roomPhotos: Map<Long, String> = emptyMap(),
    val formatVersion: Int = 2
)

val DEFAULT_ROOM_NAMES = listOf(
    "Living room",
    "Kids room",
    "Study room",
    "Master bedroom",
    "Garage",
    "Laundry",
    "Kitchen",
    "WC",
    "Bathroom",
    "Stairs",
    "Garden",
    "Entrance hall",
    "Storage room",
    "Dining room",
    "Wardrobe room"
)

val PREDEFINED_ROOM_ICONS = listOf(
    "home" to "House",
    "living" to "Sofa",
    "kids" to "Toys",
    "study" to "Desk / Book",
    "bed" to "Bed",
    "garage" to "Garage / Car",
    "laundry" to "Washer",
    "kitchen" to "Kitchen",
    "wc" to "WC",
    "bath" to "Bathtub",
    "stairs" to "Stairs",
    "garden" to "Garden / Park",
    "hall" to "Door / Hall",
    "storage" to "Boxes",
    "dining" to "Dining",
    "wardrobe" to "Checkroom"
)

fun formatEpochDay(epochDay: Long): String = LocalDate.ofEpochDay(epochDay).toString()
fun formatTime(hour: Int, minute: Int): String = LocalTime.of(hour, minute).toString()

fun formatOverdueLabel(dueDateEpochDay: Long, referenceDate: LocalDate = LocalDate.now()): String? {
    val dueDate = LocalDate.ofEpochDay(dueDateEpochDay)
    if (!dueDate.isBefore(referenceDate)) return null
    val daysOverdue = ChronoUnit.DAYS.between(dueDate, referenceDate).coerceAtLeast(1)
    return when {
        daysOverdue >= 14 -> "${daysOverdue / 7}w Overdue"
        daysOverdue >= 7 -> "1w Overdue"
        else -> "${daysOverdue}d Overdue"
    }
}


fun RepeatType.label(): String = when (this) {
    RepeatType.NEVER -> "Never"
    RepeatType.ONE_WEEK -> "1 week"
    RepeatType.TWO_WEEKS -> "2 weeks"
    RepeatType.ONE_MONTH -> "1 month"
    RepeatType.ONE_YEAR -> "1 year"
    RepeatType.CUSTOM -> "Custom"
    RepeatType.MANUAL -> "Manual"
}

fun RepeatConfig.describe(): String {
    if (type != RepeatType.CUSTOM) return type.label()
    val unitName = customUnit.name.lowercase().removeSuffix("s")
    val base = if (customInterval == 1) "Every $unitName" else "Every $customInterval ${unitName}s"
    return when (customUnit) {
        CustomUnit.WEEKS -> if (weekDays.isEmpty()) base else
            "$base on " + weekDays.sortedBy { it.value }.joinToString(", ") { it.getDisplayName(TextStyle.SHORT, Locale.getDefault()) }
        CustomUnit.MONTHS -> if (monthDates.isEmpty()) base else
            "$base on day " + monthDates.sorted().joinToString(", ")
        CustomUnit.YEARS -> if (yearMonths.isEmpty()) base else
            "$base in " + yearMonths.sorted().joinToString(", ") {
                java.time.Month.of(it).getDisplayName(TextStyle.SHORT, Locale.getDefault())
            }
        CustomUnit.DAYS -> base
    }
}

fun ReminderConfig.describe(globalHour: Int, globalMinute: Int): String {
    if (!enabled) return "No reminder"
    val time = if (useGlobalDailyTime) formatTime(globalHour, globalMinute) else formatTime(hour, minute)
    val modeText = if (mode == ReminderMode.DUE_DATE_ONLY) "on due date" else "until done (max $maxReminders)"
    return "Reminder $time, $modeText"
}


enum class DueKind { OVERDUE, TODAY, FUTURE }

data class DueInfo(val text: String, val kind: DueKind)

private fun plural(n: Long, unit: String): String = if (n == 1L) "1 $unit" else "$n ${unit}s"

/** Approximate, single-unit description: "Due in 3 days", "Due in 2 weeks", "Overdue by 4 months". */
fun dueInfo(dueEpochDay: Long, today: LocalDate = LocalDate.now()): DueInfo {
    val days = dueEpochDay - today.toEpochDay()
    if (days == 0L) return DueInfo("Due today", DueKind.TODAY)
    val a = kotlin.math.abs(days)
    val span = when {
        a < 14 -> plural(a, "day")
        a < 60 -> plural(Math.round(a / 7.0), "week")
        a < 730 -> plural(maxOf(2L, Math.round(a / 30.44)), "month")
        else -> plural(Math.round(a / 365.25), "year")
    }
    return if (days > 0) DueInfo("Due in $span", DueKind.FUTURE) else DueInfo("Overdue by $span", DueKind.OVERDUE)
}
