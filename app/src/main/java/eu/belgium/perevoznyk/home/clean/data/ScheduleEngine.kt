package eu.belgium.perevoznyk.home.clean.data

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.temporal.ChronoUnit
import java.time.temporal.TemporalAdjusters

object ScheduleEngine {

    private const val MAX_ADVANCE_STEPS = 5000

    fun isInVacation(date: LocalDate, vacation: VacationSettings): Boolean {
        if (!vacation.enabled) return false
        val start = vacation.startEpochDay?.let(LocalDate::ofEpochDay) ?: return false
        val end = vacation.endEpochDay?.let(LocalDate::ofEpochDay) ?: return false
        return !date.isBefore(start) && !date.isAfter(end)
    }

    /**
     * A task is held back by vacation mode when it is due during the vacation, or when it is
     * already overdue from before the vacation while the vacation is running.
     */
    private fun isHeldByVacation(due: LocalDate, today: LocalDate, vacation: VacationSettings): Boolean {
        if (!vacation.enabled) return false
        val start = vacation.startEpochDay?.let(LocalDate::ofEpochDay) ?: return false
        val end = vacation.endEpochDay?.let(LocalDate::ofEpochDay) ?: return false
        if (due.isAfter(end)) return false
        if (!due.isBefore(start)) return true
        return !today.isBefore(start) && !today.isAfter(end)
    }

    fun computeNextDueDate(
        currentDueDate: LocalDate,
        completionDate: LocalDate,
        repeat: RepeatConfig,
        planningRule: PlanningRule
    ): LocalDate? = when (planningRule) {
        // Keep the original plan: next occurrence after the completion date.
        PlanningRule.FIXED_SCHEDULE -> advanceUntilAfter(currentDueDate, repeat, completionDate)
        // Shift the plan by the delay: count the period from the completion date.
        PlanningRule.SHIFT_FROM_COMPLETION -> advanceFromDate(completionDate, repeat)
    }

    /** Advances along the schedule until the date is strictly after [limit]. */
    fun advanceUntilAfter(fromDate: LocalDate, repeat: RepeatConfig, limit: LocalDate): LocalDate? {
        var next = advanceFromDate(fromDate, repeat) ?: return null
        var steps = 0
        while (!next.isAfter(limit) && steps < MAX_ADVANCE_STEPS) {
            next = advanceFromDate(next, repeat) ?: return null
            steps++
        }
        return next
    }

    fun advanceFromDate(fromDate: LocalDate, repeat: RepeatConfig): LocalDate? {
        return when (repeat.type) {
            RepeatType.NEVER, RepeatType.MANUAL -> null
            RepeatType.ONE_WEEK -> fromDate.plusWeeks(1)
            RepeatType.TWO_WEEKS -> fromDate.plusWeeks(2)
            RepeatType.ONE_MONTH -> fromDate.plusMonths(1)
            RepeatType.ONE_YEAR -> fromDate.plusYears(1)
            RepeatType.CUSTOM -> {
                val step = repeat.customInterval.coerceAtLeast(1).toLong()
                when (repeat.customUnit) {
                    CustomUnit.DAYS -> fromDate.plusDays(step)
                    CustomUnit.WEEKS -> nextWeekly(fromDate, step, repeat.weekDays)
                    CustomUnit.MONTHS -> nextMonthly(fromDate, step, repeat.monthDates)
                    CustomUnit.YEARS -> nextYearly(fromDate, step, repeat.yearMonths)
                }
            }
        }
    }

    private fun nextWeekly(fromDate: LocalDate, step: Long, weekDays: Set<DayOfWeek>): LocalDate {
        if (weekDays.isEmpty()) return fromDate.plusWeeks(step)
        val weekStart = fromDate.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
        val sorted = weekDays.sortedBy { it.value }
        val sameWeek = sorted
            .map { weekStart.plusDays((it.value - 1).toLong()) }
            .firstOrNull { it.isAfter(fromDate) }
        if (sameWeek != null) return sameWeek
        return weekStart.plusWeeks(step).plusDays((sorted.first().value - 1).toLong())
    }

    private fun monthCandidates(firstOfMonth: LocalDate, monthDates: Set<Int>): List<LocalDate> {
        val length = firstOfMonth.lengthOfMonth()
        return monthDates
            .filter { it in 1..31 }
            .map { firstOfMonth.withDayOfMonth(minOf(it, length)) }
            .distinct()
            .sorted()
    }

    private fun nextMonthly(fromDate: LocalDate, step: Long, monthDates: Set<Int>): LocalDate {
        if (monthDates.isEmpty()) return fromDate.plusMonths(step)
        val firstOfMonth = fromDate.withDayOfMonth(1)
        monthCandidates(firstOfMonth, monthDates).firstOrNull { it.isAfter(fromDate) }?.let { return it }
        return monthCandidates(firstOfMonth.plusMonths(step), monthDates).first()
    }

    private fun nextYearly(fromDate: LocalDate, step: Long, yearMonths: Set<Int>): LocalDate {
        val months = yearMonths.filter { it in 1..12 }.sorted()
        if (months.isEmpty()) return fromDate.plusYears(step)
        var offset = 0L
        while (offset <= step * 2) {
            val year = fromDate.year + offset.toInt()
            for (m in months) {
                val day = minOf(fromDate.dayOfMonth, YearMonth.of(year, m).lengthOfMonth())
                val candidate = LocalDate.of(year, m, day)
                if (candidate.isAfter(fromDate)) return candidate
            }
            offset += step
        }
        return fromDate.plusYears(step)
    }

    fun applyAutomatedRules(
        tasks: List<TaskEntity>,
        today: LocalDate,
        vacation: VacationSettings
    ): List<TaskEntity> {
        return tasks.map { task ->
            if (task.isArchived) return@map task
            var current = task
            val due = LocalDate.ofEpochDay(current.dueDateEpochDay)

            // Delayed for more than 6 months: manual schedule + archive.
            if (due.plusMonths(6).isBefore(today)) {
                return@map current.copy(
                    isArchived = true,
                    repeatConfig = current.repeatConfig.copy(type = RepeatType.MANUAL)
                )
            }

            if (isHeldByVacation(due, today, vacation)) {
                val endDate = LocalDate.ofEpochDay(vacation.endEpochDay!!)
                current = if (current.isMandatory) {
                    current.copy(
                        dueDateEpochDay = endDate.plusDays(1).toEpochDay(),
                        reminder = current.reminder.copy(remindersSentCount = 0, lastReminderEpochDay = null)
                    )
                } else {
                    val next = advanceUntilAfter(due, current.repeatConfig, endDate)
                    if (next != null) {
                        current.copy(
                            dueDateEpochDay = next.toEpochDay(),
                            reminder = current.reminder.copy(remindersSentCount = 0, lastReminderEpochDay = null)
                        )
                    } else {
                        current.copy(isArchived = true)
                    }
                }
            } else if (!current.isMandatory && ChronoUnit.DAYS.between(due, today) >= 3) {
                // Optional task not done within 3 days: skipped, rescheduled to the next due date.
                val next = advanceUntilAfter(due, current.repeatConfig, today.minusDays(1))
                current = if (next != null) {
                    current.copy(
                        dueDateEpochDay = next.toEpochDay(),
                        reminder = current.reminder.copy(remindersSentCount = 0, lastReminderEpochDay = null)
                    )
                } else {
                    // A one-time optional task that was missed goes to the archive (can be reactivated).
                    current.copy(isArchived = true)
                }
            }

            current
        }
    }

    fun markTaskDone(task: TaskEntity, doneDate: LocalDate): TaskEntity {
        val currentDue = LocalDate.ofEpochDay(task.dueDateEpochDay)
        val nextDue = computeNextDueDate(
            currentDueDate = currentDue,
            completionDate = doneDate,
            repeat = task.repeatConfig,
            planningRule = task.planningRule
        )
        val resetSubtasks = task.subtasks.map { it.copy(isDone = false) }
        val resetReminder = task.reminder.copy(remindersSentCount = 0, lastReminderEpochDay = null)
        return if (nextDue != null) {
            task.copy(
                dueDateEpochDay = nextDue.toEpochDay(),
                subtasks = resetSubtasks,
                executionCount = task.executionCount + 1,
                lastExecutionEpochDay = doneDate.toEpochDay(),
                reminder = resetReminder
            )
        } else {
            task.copy(
                subtasks = resetSubtasks,
                executionCount = task.executionCount + 1,
                lastExecutionEpochDay = doneDate.toEpochDay(),
                reminder = resetReminder,
                isArchived = true
            )
        }
    }

    fun markTaskSkipped(task: TaskEntity, referenceDate: LocalDate): TaskEntity {
        val currentDue = LocalDate.ofEpochDay(task.dueDateEpochDay)
        val limit = if (currentDue.isAfter(referenceDate)) currentDue else referenceDate
        val nextDue = advanceUntilAfter(currentDue, task.repeatConfig, limit)
        val resetReminder = task.reminder.copy(remindersSentCount = 0, lastReminderEpochDay = null)
        return if (nextDue != null) {
            task.copy(
                dueDateEpochDay = nextDue.toEpochDay(),
                subtasks = task.subtasks.map { it.copy(isDone = false) },
                reminder = resetReminder
            )
        } else {
            task.copy(isArchived = true, reminder = resetReminder)
        }
    }

    fun duplicateTask(task: TaskEntity): TaskEntity {
        return task.copy(
            id = 0,
            name = "${task.name} (Copy)",
            executionCount = 0,
            lastExecutionEpochDay = null,
            isArchived = false,
            subtasks = task.subtasks.map { it.copy(id = java.util.UUID.randomUUID().toString(), isDone = false) },
            reminder = task.reminder.copy(remindersSentCount = 0, lastReminderEpochDay = null)
        )
    }
}
