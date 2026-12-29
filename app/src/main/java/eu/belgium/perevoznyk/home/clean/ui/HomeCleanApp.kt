package eu.belgium.perevoznyk.home.clean.ui

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.heightIn
import eu.belgium.perevoznyk.home.clean.data.HomeCleanDao
import eu.belgium.perevoznyk.home.clean.data.RoomPhotos
import eu.belgium.perevoznyk.home.clean.data.describe
import eu.belgium.perevoznyk.home.clean.data.label
import eu.belgium.perevoznyk.home.clean.reminders.runReminderCheckNow
import kotlinx.coroutines.CoroutineScope
import java.time.Month
import java.time.format.TextStyle
import java.util.Locale
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material.icons.filled.BeachAccess
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Today
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.MeetingRoom
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.Unarchive
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.sp
import androidx.compose.material3.OutlinedIconButton
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material.icons.filled.EventAvailable
import java.time.format.DateTimeFormatter
import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.layout.offset
import androidx.compose.ui.unit.IntOffset
import kotlin.math.roundToInt
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.foundation.background
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.height
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.ui.graphics.Color
import eu.belgium.perevoznyk.home.clean.data.DueKind
import eu.belgium.perevoznyk.home.clean.data.dueInfo
import eu.belgium.perevoznyk.home.clean.data.BackupPayload
import eu.belgium.perevoznyk.home.clean.data.CustomUnit
import eu.belgium.perevoznyk.home.clean.data.DEFAULT_ROOM_NAMES
import eu.belgium.perevoznyk.home.clean.data.ExportImportAndPdf
import eu.belgium.perevoznyk.home.clean.data.HomeCleanDatabase
import eu.belgium.perevoznyk.home.clean.data.PREDEFINED_ROOM_ICONS
import eu.belgium.perevoznyk.home.clean.data.PlanningRule
import eu.belgium.perevoznyk.home.clean.data.ReminderConfig
import eu.belgium.perevoznyk.home.clean.data.ReminderMode
import eu.belgium.perevoznyk.home.clean.data.RepeatConfig
import eu.belgium.perevoznyk.home.clean.data.RepeatType
import eu.belgium.perevoznyk.home.clean.data.RoomEntity
import eu.belgium.perevoznyk.home.clean.data.ScheduleEngine
import eu.belgium.perevoznyk.home.clean.data.ScheduleGroupMode
import eu.belgium.perevoznyk.home.clean.data.SubtaskItem
import eu.belgium.perevoznyk.home.clean.data.TaskEntity
import eu.belgium.perevoznyk.home.clean.data.TaskGroupEntity
import eu.belgium.perevoznyk.home.clean.data.TaskSortOption
import eu.belgium.perevoznyk.home.clean.data.VacationSettings
import eu.belgium.perevoznyk.home.clean.data.formatEpochDay
import eu.belgium.perevoznyk.home.clean.data.formatTime
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.DayOfWeek
import java.time.LocalDate
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun HomeCleanScreen() {
    val context = LocalContext.current
    val dao = remember { HomeCleanDatabase.getInstance(context).dao() }
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    val prefs = remember { context.getSharedPreferences("home_clean_prefs", Context.MODE_PRIVATE) }
    var vacation by remember {
        mutableStateOf(
            VacationSettings(
                enabled = prefs.getBoolean("vac_enabled", false),
                startEpochDay = if (prefs.contains("vac_start")) prefs.getLong("vac_start", 0L) else null,
                endEpochDay = if (prefs.contains("vac_end")) prefs.getLong("vac_end", 0L) else null,
                globalReminderHour = prefs.getInt("global_hour", 9),
                globalReminderMinute = prefs.getInt("global_minute", 0)
            )
        )
    }

    fun persistVacation(updated: VacationSettings) {
        vacation = updated
        prefs.edit().apply {
            putBoolean("vac_enabled", updated.enabled)
            updated.startEpochDay?.let { putLong("vac_start", it) } ?: remove("vac_start")
            updated.endEpochDay?.let { putLong("vac_end", it) } ?: remove("vac_end")
            putInt("global_hour", updated.globalReminderHour)
            putInt("global_minute", updated.globalReminderMinute)
            apply()
        }
        runReminderCheckNow(context)
    }

    val rooms by dao.observeRooms().collectAsState(initial = emptyList())
    val groups by dao.observeGroups().collectAsState(initial = emptyList())
    val activeTasks by dao.observeActiveTasks().collectAsState(initial = emptyList())
    val archivedTasks by dao.observeArchivedTasks().collectAsState(initial = emptyList())

    LaunchedEffect(activeTasks, vacation) {
        val today = LocalDate.now()
        val updatedList = ScheduleEngine.applyAutomatedRules(activeTasks, today, vacation)
        withContext(Dispatchers.IO) {
            updatedList.forEachIndexed { idx, updated ->
                if (idx < activeTasks.size && updated != activeTasks[idx]) {
                    dao.updateTask(updated)
                }
            }
        }
    }

    var selectedTab by remember { mutableIntStateOf(0) }
    var selectedDate by remember { mutableStateOf(LocalDate.now()) }
    var scheduleGroupMode by remember { mutableStateOf(ScheduleGroupMode.NONE) }
    var sortOption by remember { mutableStateOf(TaskSortOption.DATE) }

    var showTaskDialog by remember { mutableStateOf(false) }
    var editingTask by remember { mutableStateOf<TaskEntity?>(null) }
    var showRoomDialog by remember { mutableStateOf(false) }
    var showGroupDialog by remember { mutableStateOf(false) }
    var editingGroup by remember { mutableStateOf<TaskGroupEntity?>(null) }
    var groupToDelete by remember { mutableStateOf<TaskGroupEntity?>(null) }
    var showVacationDialog by remember { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }
    var menuOpen by remember { mutableStateOf(false) }
    var showGlobalTimeDialog by remember { mutableStateOf(false) }
    var pendingImport by remember { mutableStateOf<BackupPayload?>(null) }
    var movingTask by remember { mutableStateOf<TaskEntity?>(null) }
    var editingRoom by remember { mutableStateOf<RoomEntity?>(null) }
    var roomToDelete by remember { mutableStateOf<RoomEntity?>(null) }
    var taskToDelete by remember { mutableStateOf<TaskEntity?>(null) }

    val exportJsonLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri: Uri? ->
        uri?.let {
            scope.launch(Dispatchers.IO) {
                val allTasks = dao.getAllTasksOnce()
                val res = ExportImportAndPdf.exportToJsonUri(context, it, rooms, groups, allTasks, vacation)
                snackbarHostState.showSnackbar(
                    if (res.isSuccess) "Exported JSON backup" else "JSON export failed: ${res.exceptionOrNull()?.message}"
                )
            }
        }
    }

    val importJsonLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        uri?.let {
            scope.launch(Dispatchers.IO) {
                val res = ExportImportAndPdf.importFromJsonUri(context, it)
                res.onSuccess { data ->
                    withContext(Dispatchers.Main) { pendingImport = data }
                }.onFailure { err ->
                    snackbarHostState.showSnackbar("Import failed: ${err.message}")
                }
            }
        }
    }

    fun applyImport(data: BackupPayload, replace: Boolean) {
        scope.launch(Dispatchers.IO) {
            runCatching {
                val restoredRooms = ExportImportAndPdf.restoreRoomPhotos(context, data)
                if (replace) {
                    dao.replaceAllData(restoredRooms, data.groups, data.tasks)
                    withContext(Dispatchers.Main) { persistVacation(data.vacationSettings) }
                } else {
                    dao.mergeData(restoredRooms, data.groups, data.tasks)
                }
                RoomPhotos.deleteUnused(context, dao.getAllRoomsOnce())
            }.onSuccess {
                snackbarHostState.showSnackbar(if (replace) "Backup restored" else "Backup merged")
            }.onFailure { err ->
                snackbarHostState.showSnackbar("Import failed: ${err.message}")
            }
        }
    }

    val exportCsvLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("text/csv")
    ) { uri: Uri? ->
        uri?.let {
            scope.launch(Dispatchers.IO) {
                val allTasks = dao.getAllTasksOnce()
                val res = ExportImportAndPdf.exportTasksCsvToUri(
                    context, it, allTasks, rooms, groups,
                    vacation.globalReminderHour, vacation.globalReminderMinute
                )
                snackbarHostState.showSnackbar(
                    if (res.isSuccess) "Saved CSV" else "CSV export failed: ${res.exceptionOrNull()?.message}"
                )
            }
        }
    }

    val exportPdfLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/pdf")
    ) { uri: Uri? ->
        uri?.let {
            scope.launch(Dispatchers.IO) {
                val allTasks = dao.getAllTasksOnce()
                val res = ExportImportAndPdf.exportTasksPdfToUri(
                    context, it, allTasks, rooms, groups,
                    vacation.globalReminderHour, vacation.globalReminderMinute
                )
                snackbarHostState.showSnackbar(
                    if (res.isSuccess) "Saved PDF report" else "PDF export failed: ${res.exceptionOrNull()?.message}"
                )
            }
        }
    }

    val versionName = remember {
        runCatching { context.packageManager.getPackageInfo(context.packageName, 0).versionName }
            .getOrNull().orEmpty()
    }
    val roomMap = remember(rooms) { rooms.associateBy { it.id } }
    val groupMap = remember(groups) { groups.associateBy { it.id } }
    val activeTaskCountByRoom = remember(activeTasks) {
        activeTasks.groupingBy { it.roomId }.eachCount()
    }

    // Tabs: 0 Schedule, 1 Tasks, 6 More (menu); 2 Rooms, 5 Groups, 3 History, 4 Archive open from More.
    val inMoreSection = selectedTab in 2..6 && selectedTab != 6
    BackHandler(enabled = inMoreSection) { selectedTab = 6 }
    BackHandler(enabled = selectedTab == 6) { selectedTab = 0 }
    val screenTitle = when (selectedTab) {
        2 -> "Rooms"
        3 -> "History"
        4 -> "Archive"
        5 -> "Groups"
        6 -> "More"
        else -> "HomeClean"
    }

    val barColor = MaterialTheme.colorScheme.surfaceContainer
    val locale = LocalConfiguration.current.locales[0]

    Scaffold(
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = barColor,
                    scrolledContainerColor = barColor
                ),
                navigationIcon = {
                    if (inMoreSection) {
                        IconButton(onClick = { selectedTab = 6 }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                    }
                },
                title = {
                    Column {
                        Text(
                            text = screenTitle,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            softWrap = false
                        )
                        if (versionName.isNotEmpty() && !inMoreSection) {
                            Text(
                                text = "v$versionName",
                                fontSize = 12.sp,
                                maxLines = 1,
                                softWrap = false,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                },
                actions = {
                    IconButton(onClick = { showVacationDialog = true }) {
                        Icon(Icons.Default.BeachAccess, contentDescription = "Vacation & Global Time")
                    }
                    Box {
                        IconButton(onClick = { menuOpen = true }) {
                            Icon(Icons.Default.MoreVert, contentDescription = "More")
                        }
                        DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                            DropdownMenuItem(
                                text = { Text("Export JSON") },
                                leadingIcon = { Icon(Icons.Default.UploadFile, contentDescription = null) },
                                onClick = {
                                    menuOpen = false
                                    exportJsonLauncher.launch("home_clean_backup.json")
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Import JSON") },
                                leadingIcon = { Icon(Icons.Default.Download, contentDescription = null) },
                                onClick = {
                                    menuOpen = false
                                    importJsonLauncher.launch(arrayOf("application/json", "*/*"))
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Export CSV") },
                                leadingIcon = { Icon(Icons.Default.TableChart, contentDescription = null) },
                                onClick = {
                                    menuOpen = false
                                    exportCsvLauncher.launch("home_clean_tasks.csv")
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Save PDF report") },
                                leadingIcon = { Icon(Icons.Default.PictureAsPdf, contentDescription = null) },
                                onClick = {
                                    menuOpen = false
                                    exportPdfLauncher.launch("home_clean_tasks.pdf")
                                }
                            )
                        }
                    }
                }
            )
        },
        floatingActionButton = {
            if (selectedTab == 0 || selectedTab == 1 || selectedTab == 2 || selectedTab == 5) FloatingActionButton(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                onClick = {
                    if (selectedTab == 2) {
                        showRoomDialog = true
                    } else if (selectedTab == 5) {
                        editingGroup = null
                        showGroupDialog = true
                    } else {
                        editingTask = null
                        showTaskDialog = true
                    }
                }
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add")
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            NavigationBar(containerColor = barColor) {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = { Icon(Icons.Default.CalendarMonth, contentDescription = null) },
                    label = { NavLabel("Schedule") }
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    icon = { Icon(Icons.Default.List, contentDescription = null) },
                    label = { NavLabel("Tasks") }
                )
                NavigationBarItem(
                    selected = selectedTab >= 2,
                    onClick = { selectedTab = 6 },
                    icon = { Icon(Icons.Default.Apps, contentDescription = null) },
                    label = { NavLabel("More") }
                )
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp)
        ) {
            if (vacation.enabled) {
                Card(
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.BeachAccess,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = "Vacation mode: ${vacation.startEpochDay?.let(::formatEpochDay) ?: "-"} to ${vacation.endEpochDay?.let(::formatEpochDay) ?: "-"}",
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            when (selectedTab) {
                0 -> {
                    val today = LocalDate.now()
                    val dayOffset = selectedDate.toEpochDay() - today.toEpochDay()
                    val relativeLabel = when {
                        dayOffset == 0L -> "Today"
                        dayOffset == 1L -> "Tomorrow"
                        dayOffset == -1L -> "Yesterday"
                        dayOffset > 1 -> "In $dayOffset days"
                        else -> "${-dayOffset} days ago"
                    }
                    Surface(
                        shape = RoundedCornerShape(28.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        modifier = Modifier.fillMaxWidth().padding(top = 12.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(onClick = { selectedDate = selectedDate.minusDays(1) }) {
                                Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Previous day")
                            }
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable { showDatePicker = true }
                                    .padding(vertical = 6.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    relativeLabel,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    selectedDate.format(DateTimeFormatter.ofPattern("EEE, d MMM yyyy", locale)),
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1
                                )
                            }
                            IconButton(onClick = { selectedDate = selectedDate.plusDays(1) }) {
                                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Next day")
                            }
                            IconButton(
                                onClick = { selectedDate = today },
                                enabled = selectedDate != today
                            ) {
                                Icon(Icons.Default.Today, contentDescription = "Jump to today")
                            }
                        }
                    }

                    val viewModes = listOf(
                        Triple(ScheduleGroupMode.NONE, Icons.Default.Home, "Home"),
                        Triple(ScheduleGroupMode.BY_ROOM, Icons.Default.MeetingRoom, "Rooms"),
                        Triple(ScheduleGroupMode.BY_GROUP, Icons.Default.Folder, "Groups")
                    )
                    SingleChoiceSegmentedButtonRow(
                        modifier = Modifier.fillMaxWidth().padding(top = 12.dp, bottom = 12.dp)
                    ) {
                        viewModes.forEachIndexed { index, (mode, icon, text) ->
                            SegmentedButton(
                                selected = scheduleGroupMode == mode,
                                onClick = { scheduleGroupMode = mode },
                                shape = SegmentedButtonDefaults.itemShape(index = index, count = viewModes.size),
                                icon = {
                                    Icon(icon, contentDescription = null, modifier = Modifier.size(SegmentedButtonDefaults.IconSize))
                                },
                                label = { Text(text, fontSize = 15.sp, maxLines = 1, softWrap = false) }
                            )
                        }
                    }

                    val dayTasks = activeTasks.filter {
                        val due = LocalDate.ofEpochDay(it.dueDateEpochDay)
                        due == selectedDate || (selectedDate == today && due.isBefore(today))
                    }

                    LazyColumn(
                        contentPadding = PaddingValues(bottom = 96.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (dayTasks.isEmpty()) {
                            item(key = "empty_day") {
                                Column(
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 56.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Icon(
                                        Icons.Default.EventAvailable,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.outline,
                                        modifier = Modifier.size(56.dp)
                                    )
                                    Spacer(Modifier.height(12.dp))
                                    Text(
                                        "Nothing planned for this day",
                                        fontSize = 17.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                        when (scheduleGroupMode) {
                            ScheduleGroupMode.NONE -> {
                                items(dayTasks, key = { it.id }) { task ->
                                    TaskCardFor(task = task, roomMap = roomMap, groupMap = groupMap, globalHour = vacation.globalReminderHour, globalMinute = vacation.globalReminderMinute, dao = dao, scope = scope, onEdit = { editingTask = task; showTaskDialog = true }, onMove = { movingTask = task })
                                }
                            }
                            ScheduleGroupMode.BY_ROOM -> {
                                val grouped = dayTasks.groupBy { it.roomId?.let { id -> roomMap[id]?.name } ?: "House" }
                                grouped.forEach { (roomLabel, items) ->
                                    item(key = "room_$roomLabel") {
                                        SectionHeader(roomLabel, items.size)
                                    }
                                    items(items, key = { it.id }) { task ->
                                        TaskCardFor(task = task, roomMap = roomMap, groupMap = groupMap, globalHour = vacation.globalReminderHour, globalMinute = vacation.globalReminderMinute, dao = dao, scope = scope, onEdit = { editingTask = task; showTaskDialog = true }, onMove = { movingTask = task })
                                    }
                                }
                            }
                            ScheduleGroupMode.BY_GROUP -> {
                                val grouped = dayTasks.groupBy { it.groupId?.let { id -> groupMap[id]?.name } ?: "Ungrouped" }
                                grouped.forEach { (groupLabel, items) ->
                                    item(key = "grp_$groupLabel") {
                                        SectionHeader(groupLabel, items.size)
                                    }
                                    items(items, key = { it.id }) { task ->
                                        TaskCardFor(task = task, roomMap = roomMap, groupMap = groupMap, globalHour = vacation.globalReminderHour, globalMinute = vacation.globalReminderMinute, dao = dao, scope = scope, onEdit = { editingTask = task; showTaskDialog = true }, onMove = { movingTask = task })
                                    }
                                }
                            }
                        }
                    }
                }

                1 -> {
                    var sortMenuOpen by remember { mutableStateOf(false) }
                    fun sortLabel(option: TaskSortOption) = when (option) {
                        TaskSortOption.DATE -> "Date"
                        TaskSortOption.ROOM -> "Room"
                        TaskSortOption.GROUP -> "Group"
                        TaskSortOption.ALPHABETICAL -> "Alphabetical"
                    }
                    Box(modifier = Modifier.padding(top = 4.dp, bottom = 12.dp)) {
                        OutlinedButton(onClick = { sortMenuOpen = true }) {
                            Icon(Icons.AutoMirrored.Filled.Sort, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Sort: ${sortLabel(sortOption)}")
                        }
                        DropdownMenu(expanded = sortMenuOpen, onDismissRequest = { sortMenuOpen = false }) {
                            TaskSortOption.entries.forEach { option ->
                                DropdownMenuItem(
                                    text = { Text(sortLabel(option)) },
                                    leadingIcon = {
                                        if (sortOption == option) Icon(Icons.Default.Check, contentDescription = null)
                                    },
                                    onClick = {
                                        sortOption = option
                                        sortMenuOpen = false
                                    }
                                )
                            }
                        }
                    }

                    val sortedTasks = remember(activeTasks, sortOption, roomMap, groupMap) {
                        when (sortOption) {
                            TaskSortOption.DATE -> activeTasks.sortedBy { it.dueDateEpochDay }
                            TaskSortOption.ROOM -> activeTasks.sortedBy { it.roomId?.let { id -> roomMap[id]?.name } ?: "House" }
                            TaskSortOption.GROUP -> activeTasks.sortedBy { it.groupId?.let { id -> groupMap[id]?.name } ?: "ZZZ" }
                            TaskSortOption.ALPHABETICAL -> activeTasks.sortedBy { it.name.lowercase() }
                        }
                    }

                    LazyColumn(
                        contentPadding = PaddingValues(bottom = 96.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(sortedTasks, key = { it.id }) { task ->
                            TaskCardFor(task = task, roomMap = roomMap, groupMap = groupMap, globalHour = vacation.globalReminderHour, globalMinute = vacation.globalReminderMinute, dao = dao, scope = scope, onEdit = { editingTask = task; showTaskDialog = true }, onMove = { movingTask = task })
                        }
                    }
                }

                2 -> {
                    LazyColumn(
                        contentPadding = PaddingValues(bottom = 96.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        item(key = "house_general") {
                            val houseActiveCount = activeTaskCountByRoom[null] ?: 0
                            Card(modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    RoomIcon(null, 44.dp)
                                    Spacer(Modifier.width(12.dp))
                                    Column {
                                        Text("House", fontWeight = FontWeight.Bold)
                                        Text(
                                            text = "Whole-house maintenance ($houseActiveCount active)",
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                    }
                                }
                            }
                        }
                        items(rooms, key = { it.id }) { room ->
                            val count = activeTaskCountByRoom[room.id] ?: 0
                            Card(
                                modifier = Modifier.fillMaxWidth().clickable {
                                    editingRoom = room
                                    showRoomDialog = true
                                }
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    RoomIcon(room, 44.dp)
                                    Spacer(Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(room.name, fontWeight = FontWeight.Bold)
                                        Text(
                                            text = "$count active tasks - tap to edit",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    IconButton(onClick = { roomToDelete = room }) {
                                        Icon(Icons.Default.Delete, contentDescription = "Remove room")
                                    }
                                }
                            }
                        }
                    }
                }

                6 -> {
                    @Composable
                    fun MoreEntry(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String, subtitle: String, onClick: () -> Unit) {
                        Card(modifier = Modifier.fillMaxWidth().clickable(onClick = onClick)) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                Spacer(Modifier.width(16.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(title, fontWeight = FontWeight.Bold)
                                    Text(
                                        subtitle,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null)
                            }
                        }
                    }
                    Column(
                        modifier = Modifier.padding(top = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        MoreEntry(Icons.Default.MeetingRoom, "Rooms", "${rooms.size} rooms - icons and pictures") { selectedTab = 2 }
                        MoreEntry(Icons.Default.Folder, "Groups", "${groups.size} groups of tasks") { selectedTab = 5 }
                        MoreEntry(Icons.Default.History, "History", "Execution counts and last dates") { selectedTab = 3 }
                        MoreEntry(Icons.Default.Archive, "Archive", "${archivedTasks.size} archived tasks") { selectedTab = 4 }
                        MoreEntry(
                            Icons.Default.Schedule,
                            "Daily reminder time",
                            "Shared time for task reminders: ${formatTime(vacation.globalReminderHour, vacation.globalReminderMinute)}"
                        ) { showGlobalTimeDialog = true }
                    }
                }

                5 -> {
                    LazyColumn(
                        contentPadding = PaddingValues(bottom = 96.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (groups.isEmpty()) {
                            item(key = "no_groups") {
                                Text(
                                    "No groups yet. Tap + to create one, then assign tasks to it when editing or moving a task.",
                                    modifier = Modifier.padding(16.dp),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        items(groups, key = { "group_${it.id}" }) { group ->
                            val count = activeTasks.count { it.groupId == group.id }
                            Card(
                                modifier = Modifier.fillMaxWidth().clickable {
                                    editingGroup = group
                                    showGroupDialog = true
                                }
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        Icons.Default.Folder,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                    Spacer(Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(group.name, fontWeight = FontWeight.Bold)
                                        Text(
                                            text = "$count active tasks - tap to rename",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    IconButton(onClick = { groupToDelete = group }) {
                                        Icon(Icons.Default.Delete, contentDescription = "Delete group")
                                    }
                                }
                            }
                        }
                    }
                }

                3 -> {
                    val allHistoryTasks = activeTasks + archivedTasks
                    LazyColumn(
                        contentPadding = PaddingValues(bottom = 96.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(allHistoryTasks, key = { "hist_${it.id}" }) { task ->
                            Card(modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text(task.name, fontWeight = FontWeight.Bold)
                                    Text("Executions: ${task.executionCount}")
                                    Text("Last execution: ${task.lastExecutionEpochDay?.let(::formatEpochDay) ?: "Never"}")
                                }
                            }
                        }
                    }
                }

                4 -> {
                    LazyColumn(
                        contentPadding = PaddingValues(bottom = 96.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(archivedTasks, key = { "arch_${it.id}" }) { task ->
                            Card(modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(task.name, fontWeight = FontWeight.Bold)
                                        Text("Repeat: ${task.repeatConfig.describe()}  -  last due ${formatEpochDay(task.dueDateEpochDay)}", style = MaterialTheme.typography.bodySmall)
                                    }
                                    IconButton(onClick = { taskToDelete = task }) {
                                        Icon(Icons.Default.Delete, contentDescription = "Delete task")
                                    }
                                    Button(onClick = {
                                        val reactivated = task.copy(
                                            isArchived = false,
                                            dueDateEpochDay = LocalDate.now().toEpochDay(),
                                            reminder = task.reminder.copy(remindersSentCount = 0, lastReminderEpochDay = null)
                                        )
                                        scope.launch(Dispatchers.IO) { dao.updateTask(reactivated) }
                                        // Let the user pick a new repeat schedule right away.
                                        editingTask = reactivated
                                        showTaskDialog = true
                                    }) {
                                        Icon(Icons.Default.Unarchive, contentDescription = null)
                                        Spacer(Modifier.width(4.dp))
                                        Text("Reactivate")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showDatePicker) {
        HcDatePickerDialog(
            initial = selectedDate,
            onDismiss = { showDatePicker = false },
            onPick = {
                selectedDate = it
                showDatePicker = false
            }
        )
    }

    pendingImport?.let { data ->
        AlertDialog(
            onDismissRequest = { pendingImport = null },
            title = { Text("Import backup") },
            text = {
                Text(
                    "The file contains ${data.rooms.size} rooms, ${data.groups.size} groups and " +
                        "${data.tasks.size} tasks.\n\nReplace deletes all current data first. " +
                        "Merge adds the imported items to what you already have."
                )
            },
            confirmButton = {
                Button(onClick = {
                    applyImport(data, replace = true)
                    pendingImport = null
                }) { Text("Replace") }
            },
            dismissButton = {
                Row {
                    TextButton(onClick = {
                        applyImport(data, replace = false)
                        pendingImport = null
                    }) { Text("Merge") }
                    TextButton(onClick = { pendingImport = null }) { Text("Cancel") }
                }
            }
        )
    }

    roomToDelete?.let { room ->
        AlertDialog(
            onDismissRequest = { roomToDelete = null },
            title = { Text("Remove ${room.name}?") },
            text = { Text("Its tasks are kept and move to the house in general.") },
            confirmButton = {
                Button(onClick = {
                    scope.launch(Dispatchers.IO) {
                        dao.deleteRoom(room)
                        RoomPhotos.deleteUnused(context, dao.getAllRoomsOnce())
                    }
                    roomToDelete = null
                }) { Text("Remove") }
            },
            dismissButton = { TextButton(onClick = { roomToDelete = null }) { Text("Cancel") } }
        )
    }

    taskToDelete?.let { task ->
        AlertDialog(
            onDismissRequest = { taskToDelete = null },
            title = { Text("Delete \"${task.name}\"?") },
            text = { Text("The task and its history will be removed permanently.") },
            confirmButton = {
                Button(onClick = {
                    scope.launch(Dispatchers.IO) { dao.deleteTask(task) }
                    taskToDelete = null
                }) { Text("Delete") }
            },
            dismissButton = { TextButton(onClick = { taskToDelete = null }) { Text("Cancel") } }
        )
    }

    if (showRoomDialog) {
        RoomEditorDialog(
            initial = editingRoom,
            onDismiss = {
                showRoomDialog = false
                editingRoom = null
            },
            onSave = { room ->
                scope.launch(Dispatchers.IO) {
                    if (room.id == 0L) dao.insertRoom(room) else dao.updateRoom(room)
                    RoomPhotos.deleteUnused(context, dao.getAllRoomsOnce())
                }
                showRoomDialog = false
                editingRoom = null
            }
        )
    }

    if (showGroupDialog) {
        GroupEditorDialog(
            initial = editingGroup,
            onDismiss = {
                showGroupDialog = false
                editingGroup = null
            },
            onSave = { name ->
                val existing = editingGroup
                scope.launch(Dispatchers.IO) {
                    if (existing == null) dao.insertGroup(TaskGroupEntity(name = name))
                    else dao.updateGroup(existing.copy(name = name))
                }
                showGroupDialog = false
                editingGroup = null
            }
        )
    }

    groupToDelete?.let { group ->
        AlertDialog(
            onDismissRequest = { groupToDelete = null },
            title = { Text("Delete group \"${group.name}\"?") },
            text = { Text("Its tasks are kept and simply have no group.") },
            confirmButton = {
                Button(onClick = {
                    scope.launch(Dispatchers.IO) { dao.deleteGroup(group) }
                    groupToDelete = null
                }) { Text("Delete") }
            },
            dismissButton = { TextButton(onClick = { groupToDelete = null }) { Text("Cancel") } }
        )
    }

    movingTask?.let { task ->
        MoveTaskDialog(
            task = task,
            rooms = rooms,
            groups = groups,
            onDismiss = { movingTask = null },
            onSave = { roomId, groupId ->
                scope.launch(Dispatchers.IO) { dao.updateTask(task.copy(roomId = roomId, groupId = groupId)) }
                movingTask = null
            }
        )
    }

    if (showGlobalTimeDialog) {
        HcTimePickerDialog(
            hour = vacation.globalReminderHour,
            minute = vacation.globalReminderMinute,
            onDismiss = { showGlobalTimeDialog = false },
            onPick = { h, m ->
                persistVacation(vacation.copy(globalReminderHour = h, globalReminderMinute = m))
                showGlobalTimeDialog = false
            }
        )
    }

    if (showVacationDialog) {
        VacationAndGlobalTimeDialog(
            current = vacation,
            onDismiss = { showVacationDialog = false },
            onSave = { updated ->
                persistVacation(updated)
                showVacationDialog = false
            }
        )
    }

    if (showTaskDialog) {
        TaskEditorDialog(
            initial = editingTask,
            defaultDueDate = selectedDate,
            globalHour = vacation.globalReminderHour,
            globalMinute = vacation.globalReminderMinute,
            rooms = rooms,
            groups = groups,
            onDismiss = { showTaskDialog = false },
            onSave = { task ->
                scope.launch(Dispatchers.IO) {
                    if (task.id == 0L) dao.insertTask(task) else dao.updateTask(task)
                }
                showTaskDialog = false
            },
            onDelete = { task ->
                taskToDelete = task
                showTaskDialog = false
            }
        )
    }
}

@Composable
private fun TaskCardFor(
    task: TaskEntity,
    roomMap: Map<Long, RoomEntity>,
    groupMap: Map<Long, TaskGroupEntity>,
    globalHour: Int,
    globalMinute: Int,
    dao: HomeCleanDao,
    scope: CoroutineScope,
    onEdit: () -> Unit,
    onMove: () -> Unit
) {
    val room = task.roomId?.let { roomMap[it] }
    TaskRowCard(
        task = task,
        room = room,
        roomName = room?.name ?: "House",
        groupName = task.groupId?.let { groupMap[it]?.name },
        reminderText = if (task.reminder.enabled) {
            if (task.reminder.useGlobalDailyTime) formatTime(globalHour, globalMinute)
            else formatTime(task.reminder.hour, task.reminder.minute)
        } else null,
        onDone = {
            scope.launch(Dispatchers.IO) { dao.updateTask(ScheduleEngine.markTaskDone(task, LocalDate.now())) }
        },
        onSkip = {
            scope.launch(Dispatchers.IO) { dao.updateTask(ScheduleEngine.markTaskSkipped(task, LocalDate.now())) }
        },
        onDuplicate = {
            scope.launch(Dispatchers.IO) { dao.insertTask(ScheduleEngine.duplicateTask(task)) }
        },
        onMove = onMove,
        onEdit = onEdit,
        onToggleSubtask = { subtaskId, checked ->
            scope.launch(Dispatchers.IO) {
                dao.updateTask(
                    task.copy(
                        subtasks = task.subtasks.map {
                            if (it.id == subtaskId) it.copy(isDone = checked) else it
                        }
                    )
                )
            }
        }
    )
}

private val SWIPE_ACTION_WIDTH = 76.dp

@Composable
private fun TaskRowCard(
    task: TaskEntity,
    room: RoomEntity?,
    roomName: String,
    groupName: String?,
    reminderText: String?,
    onDone: () -> Unit,
    onSkip: () -> Unit,
    onDuplicate: () -> Unit,
    onMove: () -> Unit,
    onEdit: () -> Unit,
    onToggleSubtask: (String, Boolean) -> Unit
) {
    val dark = isSystemInDarkTheme()
    val colors = MaterialTheme.colorScheme
    val due = dueInfo(task.dueDateEpochDay)
    val dueColor = when (due.kind) {
        DueKind.OVERDUE -> colors.error
        DueKind.TODAY -> if (dark) Color(0xFF81C784) else Color(0xFF2E7D32)
        DueKind.FUTURE -> if (dark) Color(0xFF64B5F6) else Color(0xFF1565C0)
    }

    val shape = RoundedCornerShape(16.dp)
    val accent = roomAccent(room?.id, colors.primary, dark)
    val baseColor = if (dark) colors.surfaceContainerLow else colors.surfaceContainerLowest
    val cardColor = androidx.compose.ui.graphics.lerp(baseColor, accent, if (dark) 0.10f else 0.07f)
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val totalPx = with(density) { (SWIPE_ACTION_WIDTH * 4).toPx() }
    val offsetX = remember { Animatable(0f) }

    fun close() {
        scope.launch { offsetX.animateTo(0f) }
    }

    fun settle() {
        scope.launch {
            offsetX.animateTo(if (offsetX.value < -totalPx * 0.4f) -totalPx else 0f)
        }
    }

    Box(modifier = Modifier.fillMaxWidth().clip(shape)) {
        // Actions revealed by swiping the card to the left.
        Row(
            modifier = Modifier.matchParentSize(),
            horizontalArrangement = Arrangement.End
        ) {
            SwipeAction(Icons.Default.Check, "Done", Color(0xFF2E7D32)) {
                close()
                onDone()
            }
            SwipeAction(Icons.Default.SkipNext, "Skip", Color(0xFFEF6C00)) {
                close()
                onSkip()
            }
            SwipeAction(Icons.Default.ContentCopy, "Copy", Color(0xFF1565C0)) {
                close()
                onDuplicate()
            }
            SwipeAction(Icons.Default.SwapHoriz, "Move", Color(0xFF6A1B9A)) {
                close()
                onMove()
            }
        }

        Card(
            shape = shape,
            colors = CardDefaults.cardColors(containerColor = cardColor),
            border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.7f)),
            modifier = Modifier
                .fillMaxWidth()
                .offset { IntOffset(offsetX.value.roundToInt(), 0) }
                .pointerInput(totalPx) {
                    detectHorizontalDragGestures(
                        onDragEnd = { settle() },
                        onDragCancel = { settle() },
                        onHorizontalDrag = { change, dragAmount ->
                            change.consume()
                            scope.launch {
                                offsetX.snapTo((offsetX.value + dragAmount).coerceIn(-totalPx, 0f))
                            }
                        }
                    )
                }
                .clickable {
                    if (offsetX.value < -1f) close() else onEdit()
                }
        ) {
            Row(modifier = Modifier.height(IntrinsicSize.Min)) {
                Box(modifier = Modifier.width(5.dp).fillMaxHeight().background(accent))
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 14.dp, vertical = 12.dp)
                ) {
                    Text(
                        text = task.name,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(6.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(shape = RoundedCornerShape(50), color = dueColor.copy(alpha = 0.13f)) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    Icons.Default.Schedule,
                                    contentDescription = null,
                                    tint = dueColor,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(5.dp))
                                Text(
                                    text = due.text,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = dueColor
                                )
                            }
                        }
                        if (reminderText != null) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Default.Notifications,
                                    contentDescription = null,
                                    tint = colors.onSurfaceVariant,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(3.dp))
                                Text(reminderText, fontSize = 14.sp, color = colors.onSurfaceVariant)
                            }
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RoomIcon(room, 22.dp)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = roomName +
                                (groupName?.let { "  \u00B7  $it" } ?: "") +
                                if (task.isMandatory) "" else "  \u00B7  Optional",
                            fontSize = 14.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            color = colors.onSurfaceVariant
                        )
                    }
                    if (task.note.isNotBlank()) {
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = task.note,
                            fontSize = 14.sp,
                            color = colors.onSurfaceVariant,
                            maxLines = 2,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    task.subtasks.forEach { sub ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(
                                checked = sub.isDone,
                                onCheckedChange = { checked -> onToggleSubtask(sub.id, checked) }
                            )
                            Text(sub.title, fontSize = 15.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SwipeAction(
    icon: ImageVector,
    label: String,
    color: Color,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .width(SWIPE_ACTION_WIDTH)
            .fillMaxHeight()
            .background(color)
            .clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(icon, contentDescription = label, tint = Color.White, modifier = Modifier.size(32.dp))
        Spacer(Modifier.height(4.dp))
        Text(label, color = Color.White, fontSize = 13.sp, maxLines = 1, softWrap = false)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun RoomEditorDialog(
    initial: RoomEntity?,
    onDismiss: () -> Unit,
    onSave: (RoomEntity) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var selectedPreset by remember {
        mutableStateOf<String?>(
            if (initial == null) DEFAULT_ROOM_NAMES.first()
            else initial.name.takeIf { it in DEFAULT_ROOM_NAMES }
        )
    }
    var customName by remember {
        mutableStateOf(initial?.name?.takeIf { it !in DEFAULT_ROOM_NAMES } ?: "")
    }
    var selectedIconKey by remember {
        mutableStateOf(initial?.predefinedIconKey ?: suggestIconKey(DEFAULT_ROOM_NAMES.first()))
    }
    var photoPath by remember { mutableStateOf(initial?.galleryPhotoUri) }

    val galleryLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        uri?.let {
            scope.launch(Dispatchers.IO) {
                RoomPhotos.savePicked(context, it)?.let { path -> photoPath = path }
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "New room" else "Edit room") },
        text = {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RoomIcon(
                            RoomEntity(name = "", predefinedIconKey = selectedIconKey, galleryPhotoUri = photoPath),
                            56.dp
                        )
                        Spacer(Modifier.width(12.dp))
                        Text(
                            text = customName.trim().ifBlank { selectedPreset ?: "Room" },
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                }
                item {
                    Text("Typical rooms:", fontWeight = FontWeight.SemiBold)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        DEFAULT_ROOM_NAMES.forEach { preset ->
                            FilterChip(
                                selected = selectedPreset == preset && customName.isBlank(),
                                onClick = {
                                    selectedPreset = preset
                                    customName = ""
                                    if (photoPath == null) selectedIconKey = suggestIconKey(preset)
                                },
                                label = { Text(preset) }
                            )
                        }
                    }
                    OutlinedTextField(
                        value = customName,
                        onValueChange = { customName = it },
                        label = { Text("Or custom room name") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                item {
                    HorizontalDivider()
                    Text("Icon:", fontWeight = FontWeight.SemiBold)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        PREDEFINED_ROOM_ICONS.forEach { (key, label) ->
                            FilterChip(
                                selected = selectedIconKey == key && photoPath == null,
                                onClick = {
                                    selectedIconKey = key
                                    photoPath = null
                                },
                                leadingIcon = {
                                    Icon(roomIconVector(key), contentDescription = null, modifier = Modifier.size(18.dp))
                                },
                                label = { Text(label) }
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = {
                            galleryLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        }) {
                            Text(if (photoPath != null) "Change picture" else "Pick from gallery")
                        }
                        if (photoPath != null) {
                            TextButton(onClick = { photoPath = null }) { Text("Remove picture") }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                val finalName = customName.trim().ifBlank { selectedPreset ?: "Room" }
                onSave(
                    RoomEntity(
                        id = initial?.id ?: 0L,
                        name = finalName,
                        predefinedIconKey = selectedIconKey,
                        galleryPhotoUri = photoPath
                    )
                )
            }) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
private fun GroupEditorDialog(
    initial: TaskGroupEntity?,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit
) {
    var name by remember { mutableStateOf(initial?.name ?: "") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "New group" else "Rename group") },
        text = {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Group name") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            Button(
                enabled = name.isNotBlank(),
                onClick = { onSave(name.trim()) }
            ) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
private fun MoveTaskDialog(
    task: TaskEntity,
    rooms: List<RoomEntity>,
    groups: List<TaskGroupEntity>,
    onDismiss: () -> Unit,
    onSave: (Long?, Long?) -> Unit
) {
    var roomId by remember { mutableStateOf(task.roomId) }
    var groupId by remember { mutableStateOf(task.groupId) }
    var pickRoom by remember { mutableStateOf(false) }
    var pickGroup by remember { mutableStateOf(false) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Move \"${task.name}\"") },
        text = {
            Column {
                SelectorField(
                    label = "Room",
                    value = rooms.firstOrNull { it.id == roomId }?.name ?: "House",
                    room = rooms.firstOrNull { it.id == roomId },
                    onClick = { pickRoom = true }
                )
                Spacer(Modifier.height(8.dp))
                SelectorField(
                    label = "Group",
                    value = groups.firstOrNull { it.id == groupId }?.name ?: "None",
                    icon = Icons.Default.Folder,
                    onClick = { pickGroup = true }
                )
            }
        },
        confirmButton = { Button(onClick = { onSave(roomId, groupId) }) { Text("Move") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
    if (pickRoom) {
        PickListDialog(
            title = "Room",
            options = roomOptions(rooms),
            selectedId = roomId,
            onDismiss = { pickRoom = false },
            onPick = {
                roomId = it
                pickRoom = false
            }
        )
    }
    if (pickGroup) {
        PickListDialog(
            title = "Group",
            options = groupOptions(groups),
            selectedId = groupId,
            emptyHint = if (groups.isEmpty()) "No groups yet. Create them in More > Groups." else null,
            onDismiss = { pickGroup = false },
            onPick = {
                groupId = it
                pickGroup = false
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun RepeatEditorDialog(
    initial: RepeatConfig,
    onDismiss: () -> Unit,
    onSave: (RepeatConfig) -> Unit
) {
    val locale = LocalConfiguration.current.locales[0]
    var config by remember { mutableStateOf(initial) }
    val types = remember { RepeatType.entries.filter { it != RepeatType.MANUAL } }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Repeat schedule") },
        text = {
            LazyColumn(modifier = Modifier.heightIn(max = 460.dp)) {
                items(types, key = { it.name }) { type ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { config = config.copy(type = type) }
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(selected = config.type == type, onClick = null)
                        Spacer(Modifier.width(12.dp))
                        Text(type.label(), fontSize = 17.sp)
                    }
                }
                if (config.type == RepeatType.CUSTOM) {
                    item(key = "custom_editor") {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            HorizontalDivider()
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("Every", fontSize = 16.sp)
                                Spacer(Modifier.width(8.dp))
                                OutlinedIconButton(onClick = {
                                    config = config.copy(customInterval = (config.customInterval - 1).coerceAtLeast(1))
                                }) { Text("-", fontSize = 20.sp) }
                                Text(
                                    text = config.customInterval.toString(),
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(horizontal = 14.dp)
                                )
                                OutlinedIconButton(onClick = {
                                    config = config.copy(customInterval = (config.customInterval + 1).coerceAtMost(99))
                                }) { Text("+", fontSize = 20.sp) }
                            }
                            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                                CustomUnit.entries.forEachIndexed { index, unit ->
                                    SegmentedButton(
                                        selected = config.customUnit == unit,
                                        onClick = { config = config.copy(customUnit = unit) },
                                        shape = SegmentedButtonDefaults.itemShape(index, CustomUnit.entries.size),
                                        icon = {},
                                        label = {
                                            Text(
                                                unit.name.lowercase().replaceFirstChar(Char::uppercase),
                                                fontSize = 13.sp,
                                                maxLines = 1,
                                                softWrap = false
                                            )
                                        }
                                    )
                                }
                            }
                            when (config.customUnit) {
                                CustomUnit.WEEKS -> {
                                    Text("On weekdays (optional)", style = MaterialTheme.typography.bodySmall)
                                    FlowRow(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        DayOfWeek.entries.forEach { dow ->
                                            val active = config.weekDays.contains(dow)
                                            FilterChip(
                                                selected = active,
                                                onClick = {
                                                    config = config.copy(weekDays = if (active) config.weekDays - dow else config.weekDays + dow)
                                                },
                                                label = { Text(dow.getDisplayName(TextStyle.SHORT, locale)) }
                                            )
                                        }
                                    }
                                }
                                CustomUnit.MONTHS -> {
                                    Text("On dates (optional)", style = MaterialTheme.typography.bodySmall)
                                    FlowRow(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        (1..31).forEach { dayNum ->
                                            val active = config.monthDates.contains(dayNum)
                                            FilterChip(
                                                selected = active,
                                                onClick = {
                                                    config = config.copy(monthDates = if (active) config.monthDates - dayNum else config.monthDates + dayNum)
                                                },
                                                label = { Text("$dayNum") }
                                            )
                                        }
                                    }
                                }
                                CustomUnit.YEARS -> {
                                    Text("In months (optional)", style = MaterialTheme.typography.bodySmall)
                                    FlowRow(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        (1..12).forEach { m ->
                                            val active = config.yearMonths.contains(m)
                                            FilterChip(
                                                selected = active,
                                                onClick = {
                                                    config = config.copy(yearMonths = if (active) config.yearMonths - m else config.yearMonths + m)
                                                },
                                                label = { Text(Month.of(m).getDisplayName(TextStyle.SHORT, locale)) }
                                            )
                                        }
                                    }
                                }
                                CustomUnit.DAYS -> Unit
                            }
                            Text(
                                text = config.describe(),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        },
        confirmButton = { Button(onClick = { onSave(config) }) { Text("Save") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

private data class PickOption(val id: Long?, val title: String, val room: RoomEntity? = null, val showRoomIcon: Boolean = false)

private fun roomOptions(rooms: List<RoomEntity>): List<PickOption> =
    listOf(PickOption(null, "House", null, true)) +
        rooms.sortedBy { it.name.lowercase() }.map { PickOption(it.id, it.name, it, true) }

private fun groupOptions(groups: List<TaskGroupEntity>): List<PickOption> =
    listOf(PickOption(null, "None")) +
        groups.sortedBy { it.name.lowercase() }.map { PickOption(it.id, it.name) }

/** A tappable field that shows the current choice and opens a selection list. */
@Composable
private fun SelectorField(
    label: String,
    value: String,
    room: RoomEntity? = null,
    icon: androidx.compose.ui.graphics.vector.ImageVector? = null,
    onClick: () -> Unit
) {
    OutlinedButton(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(24.dp))
            Spacer(Modifier.width(10.dp))
        } else {
            RoomIcon(room, 28.dp)
            Spacer(Modifier.width(10.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(label, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, fontSize = 17.sp)
        }
        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null)
    }
}

@Composable
private fun PickListDialog(
    title: String,
    options: List<PickOption>,
    selectedId: Long?,
    onDismiss: () -> Unit,
    onPick: (Long?) -> Unit,
    emptyHint: String? = null
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column {
                LazyColumn(modifier = Modifier.heightIn(max = 420.dp)) {
                    items(options, key = { it.id ?: -1L }) { option ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onPick(option.id) }
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(selected = option.id == selectedId, onClick = null)
                            Spacer(Modifier.width(12.dp))
                            if (option.showRoomIcon) {
                                RoomIcon(option.room, 32.dp)
                                Spacer(Modifier.width(12.dp))
                            }
                            Text(option.title, fontSize = 17.sp)
                        }
                    }
                }
                if (emptyHint != null) {
                    Text(
                        emptyHint,
                        modifier = Modifier.padding(top = 8.dp),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        },
        confirmButton = {},
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
private fun VacationAndGlobalTimeDialog(
    current: VacationSettings,
    onDismiss: () -> Unit,
    onSave: (VacationSettings) -> Unit
) {
    val today = LocalDate.now()
    var enabled by remember { mutableStateOf(current.enabled) }
    var start by remember { mutableStateOf(current.startEpochDay?.let(LocalDate::ofEpochDay) ?: today) }
    var end by remember {
        mutableStateOf(current.endEpochDay?.let(LocalDate::ofEpochDay) ?: today.plusDays(6))
    }
    var pickStart by remember { mutableStateOf(false) }
    var pickEnd by remember { mutableStateOf(false) }
    val invalid = end.isBefore(start)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Vacation mode") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Switch(checked = enabled, onCheckedChange = { enabled = it })
                    Spacer(Modifier.width(8.dp))
                    Text("Vacation mode")
                }
                Text(
                    "No notifications. Optional tasks are skipped, mandatory ones move to the day after the vacation.",
                    style = MaterialTheme.typography.bodySmall
                )
                OutlinedButton(onClick = { pickStart = true }, modifier = Modifier.fillMaxWidth()) {
                    Text("From: $start")
                }
                OutlinedButton(onClick = { pickEnd = true }, modifier = Modifier.fillMaxWidth()) {
                    Text("To: $end")
                }
                if (invalid) {
                    Text("The end date must not be before the start date.", color = MaterialTheme.colorScheme.error)
                }
            }
        },
        confirmButton = {
            Button(
                enabled = !invalid,
                onClick = {
                    onSave(
                        current.copy(
                            enabled = enabled,
                            startEpochDay = start.toEpochDay(),
                            endEpochDay = end.toEpochDay()
                        )
                    )
                }
            ) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )

    if (pickStart) {
        HcDatePickerDialog(
            initial = start,
            onDismiss = { pickStart = false },
            onPick = {
                start = it
                if (end.isBefore(it)) end = it
                pickStart = false
            }
        )
    }
    if (pickEnd) {
        HcDatePickerDialog(
            initial = end,
            onDismiss = { pickEnd = false },
            onPick = {
                end = it
                pickEnd = false
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TaskEditorDialog(
    initial: TaskEntity?,
    defaultDueDate: LocalDate,
    globalHour: Int,
    globalMinute: Int,
    rooms: List<RoomEntity>,
    groups: List<TaskGroupEntity>,
    onDismiss: () -> Unit,
    onSave: (TaskEntity) -> Unit,
    onDelete: (TaskEntity) -> Unit
) {
    val locale = LocalConfiguration.current.locales[0]
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var note by remember { mutableStateOf(initial?.note ?: "") }
    var dueDate by remember {
        mutableStateOf(initial?.dueDateEpochDay?.let(LocalDate::ofEpochDay) ?: defaultDueDate)
    }
    var selectedRoomId by remember { mutableStateOf(initial?.roomId) }
    var selectedGroupId by remember { mutableStateOf(initial?.groupId) }
    var isMandatory by remember { mutableStateOf(initial?.isMandatory ?: true) }
    var planningRule by remember { mutableStateOf(initial?.planningRule ?: PlanningRule.FIXED_SCHEDULE) }
    var repeatConfig by remember {
        mutableStateOf(
            (initial?.repeatConfig ?: RepeatConfig()).let {
                // A task that was archived for being delayed has the manual schedule: let the user choose again.
                if (it.type == RepeatType.MANUAL) it.copy(type = RepeatType.NEVER) else it
            }
        )
    }
    var reminderConfig by remember {
        mutableStateOf(initial?.reminder ?: ReminderConfig(hour = globalHour, minute = globalMinute))
    }
    var subtasks by remember { mutableStateOf(initial?.subtasks ?: emptyList()) }
    var newSubtaskTitle by remember { mutableStateOf("") }
    var pickDate by remember { mutableStateOf(false) }
    var pickTime by remember { mutableStateOf(false) }
    var pickRoom by remember { mutableStateOf(false) }
    var pickGroup by remember { mutableStateOf(false) }
    var pickRepeat by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "New task" else "Edit task") },
        text = {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Task name") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = note,
                        onValueChange = { note = it },
                        label = { Text("Note") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedButton(onClick = { pickDate = true }) { Text("Due date: $dueDate") }
                }

                item {
                    SelectorField(
                        label = "Assigned to",
                        value = rooms.firstOrNull { it.id == selectedRoomId }?.name ?: "House",
                        room = rooms.firstOrNull { it.id == selectedRoomId },
                        onClick = { pickRoom = true }
                    )
                    Spacer(Modifier.height(8.dp))
                    SelectorField(
                        label = "Task group (optional)",
                        value = groups.firstOrNull { it.id == selectedGroupId }?.name ?: "None",
                        icon = Icons.Default.Folder,
                        onClick = { pickGroup = true }
                    )
                }

                item {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = isMandatory, onCheckedChange = { isMandatory = it })
                        Text("Mandatory task")
                    }
                    if (!isMandatory) {
                        Text(
                            "Optional tasks are skipped and rescheduled if not done within 3 days.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text("If the task is done late:", fontWeight = FontWeight.SemiBold)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(
                            selected = planningRule == PlanningRule.FIXED_SCHEDULE,
                            onClick = { planningRule = PlanningRule.FIXED_SCHEDULE }
                        )
                        Text("Keep the planned schedule")
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(
                            selected = planningRule == PlanningRule.SHIFT_FROM_COMPLETION,
                            onClick = { planningRule = PlanningRule.SHIFT_FROM_COMPLETION }
                        )
                        Text("Shift by the delay")
                    }
                }

                item {
                    HorizontalDivider()
                    Spacer(Modifier.height(8.dp))
                    SelectorField(
                        label = "Repeat schedule",
                        value = repeatConfig.describe(),
                        icon = Icons.Default.Repeat,
                        onClick = { pickRepeat = true }
                    )
                }

                item {
                    HorizontalDivider()
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Switch(
                            checked = reminderConfig.enabled,
                            onCheckedChange = { reminderConfig = reminderConfig.copy(enabled = it) }
                        )
                        Spacer(Modifier.width(8.dp))
                        Text("Reminder", fontWeight = FontWeight.SemiBold)
                    }
                    if (reminderConfig.enabled) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(
                                checked = !reminderConfig.useGlobalDailyTime,
                                onCheckedChange = { individual ->
                                    reminderConfig = reminderConfig.copy(useGlobalDailyTime = !individual)
                                }
                            )
                            Text("Individual time")
                            if (!reminderConfig.useGlobalDailyTime) {
                                Spacer(Modifier.width(8.dp))
                                OutlinedButton(onClick = { pickTime = true }) {
                                    Text(formatTime(reminderConfig.hour, reminderConfig.minute))
                                }
                            }
                        }
                        if (reminderConfig.useGlobalDailyTime) {
                            Text(
                                "Shared daily time: ${formatTime(globalHour, globalMinute)} (one notification for all of today's tasks)",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            RadioButton(
                                selected = reminderConfig.mode == ReminderMode.DUE_DATE_ONLY,
                                onClick = { reminderConfig = reminderConfig.copy(mode = ReminderMode.DUE_DATE_ONLY) }
                            )
                            Text("Only on the due date")
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            RadioButton(
                                selected = reminderConfig.mode == ReminderMode.UNTIL_DONE_MAX_TIMES,
                                onClick = { reminderConfig = reminderConfig.copy(mode = ReminderMode.UNTIL_DONE_MAX_TIMES) }
                            )
                            Text("Daily until done")
                        }
                        if (reminderConfig.mode == ReminderMode.UNTIL_DONE_MAX_TIMES) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("At most ${reminderConfig.maxReminders} times")
                                TextButton(onClick = {
                                    reminderConfig = reminderConfig.copy(
                                        maxReminders = (reminderConfig.maxReminders - 1).coerceAtLeast(1)
                                    )
                                }) { Text("-") }
                                TextButton(onClick = {
                                    reminderConfig = reminderConfig.copy(
                                        maxReminders = (reminderConfig.maxReminders + 1).coerceAtMost(30)
                                    )
                                }) { Text("+") }
                            }
                        }
                    }
                }

                item {
                    HorizontalDivider()
                    Text("Subtasks:", fontWeight = FontWeight.SemiBold)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(
                            value = newSubtaskTitle,
                            onValueChange = { newSubtaskTitle = it },
                            label = { Text("Add subtask") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(onClick = {
                            if (newSubtaskTitle.isNotBlank()) {
                                subtasks = subtasks + SubtaskItem(UUID.randomUUID().toString(), newSubtaskTitle.trim())
                                newSubtaskTitle = ""
                            }
                        }) { Text("Add") }
                    }
                    subtasks.forEach { sub ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(
                                checked = sub.isDone,
                                onCheckedChange = { checked ->
                                    subtasks = subtasks.map { if (it.id == sub.id) it.copy(isDone = checked) else it }
                                }
                            )
                            Text(sub.title, modifier = Modifier.weight(1f))
                            IconButton(onClick = { subtasks = subtasks.filter { it.id != sub.id } }) {
                                Icon(Icons.Default.Close, contentDescription = "Remove subtask")
                            }
                        }
                    }
                }

                if (initial != null && initial.id != 0L) {
                    item {
                        HorizontalDivider()
                        TextButton(onClick = { onDelete(initial) }) {
                            Icon(Icons.Default.Delete, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                            Spacer(Modifier.width(6.dp))
                            Text("Delete task", color = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                if (name.isNotBlank()) {
                    val dueChanged = initial != null && initial.dueDateEpochDay != dueDate.toEpochDay()
                    onSave(
                        TaskEntity(
                            id = initial?.id ?: 0L,
                            name = name.trim(),
                            note = note.trim(),
                            dueDateEpochDay = dueDate.toEpochDay(),
                            reminder = if (dueChanged) {
                                reminderConfig.copy(remindersSentCount = 0, lastReminderEpochDay = null)
                            } else {
                                reminderConfig
                            },
                            roomId = selectedRoomId,
                            groupId = selectedGroupId,
                            subtasks = subtasks,
                            repeatConfig = repeatConfig,
                            isMandatory = isMandatory,
                            planningRule = planningRule,
                            isArchived = initial?.isArchived ?: false,
                            executionCount = initial?.executionCount ?: 0,
                            lastExecutionEpochDay = initial?.lastExecutionEpochDay
                        )
                    )
                }
            }) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )

    if (pickRepeat) {
        RepeatEditorDialog(
            initial = repeatConfig,
            onDismiss = { pickRepeat = false },
            onSave = {
                repeatConfig = it
                pickRepeat = false
            }
        )
    }
    if (pickRoom) {
        PickListDialog(
            title = "Assigned to",
            options = roomOptions(rooms),
            selectedId = selectedRoomId,
            onDismiss = { pickRoom = false },
            onPick = {
                selectedRoomId = it
                pickRoom = false
            }
        )
    }
    if (pickGroup) {
        PickListDialog(
            title = "Task group",
            options = groupOptions(groups),
            selectedId = selectedGroupId,
            emptyHint = if (groups.isEmpty()) "No groups yet. Create them in More > Groups." else null,
            onDismiss = { pickGroup = false },
            onPick = {
                selectedGroupId = it
                pickGroup = false
            }
        )
    }
    if (pickDate) {
        HcDatePickerDialog(
            initial = dueDate,
            onDismiss = { pickDate = false },
            onPick = {
                dueDate = it
                pickDate = false
            }
        )
    }
    if (pickTime) {
        HcTimePickerDialog(
            hour = reminderConfig.hour,
            minute = reminderConfig.minute,
            onDismiss = { pickTime = false },
            onPick = { h, m ->
                reminderConfig = reminderConfig.copy(hour = h, minute = m)
                pickTime = false
            }
        )
    }
}

@Composable
private fun NavLabel(text: String) {
    Text(
        text = text,
        fontSize = 14.sp,
        maxLines = 1,
        softWrap = false,
        overflow = TextOverflow.Clip
    )
}
