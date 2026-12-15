package edu.ucalgary.oop;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

/**
 * Turns a {@link Schedule} into a neatly aligned plain-text table, in the
 * same layout as the volunteer scheduler's manual schedules:
 * Time | Task | Qty | Time spent | Time available. Hours that need the
 * backup volunteer are marked with an asterisk and listed at the end.
 *
 * @author Jung Park, assisted with Claude Opus 5.5
 * @version 1.0
 * @since 1.0
 */
public class ScheduleFormatter {

    /** Heading printed at the top of every schedule. */
    public static final String TITLE = "Example Wildlife Rescue - Daily Volunteer Schedule";
    /** Marks hours in which the backup volunteer is required. */
    public static final String BACKUP_MARKER = "*";
    /** Shown for hours with nothing scheduled. */
    public static final String NO_TASKS_TEXT = "(no tasks scheduled)";

    private static final String NEWLINE = System.lineSeparator();
    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("EEEE, MMMM d, yyyy", Locale.CANADA);
    private static final int TIME_WIDTH = 7;
    private static final int MIN_TASK_WIDTH = 30;

    /**
     * Formats the schedule for the given day.
     *
     * @param schedule the schedule; must not be null
     * @param date     the day the schedule is for; must not be null
     * @return the schedule as text
     * @throws IllegalArgumentException if an argument is null
     */
    public String format(Schedule schedule, LocalDate date) {
        if (schedule == null || date == null) {
            throw new IllegalArgumentException("A schedule and a date are required.");
        }
        int taskWidth = calculateTaskColumnWidth(schedule);
        StringBuilder text = new StringBuilder();
        text.append(TITLE).append(NEWLINE)
                .append("Schedule for ").append(date.format(DATE_FORMAT)).append(NEWLINE).append(NEWLINE)
                .append(formatRow("Time", "Task", "Qty", "Time spent", "Time available", taskWidth))
                .append(formatSeparator(taskWidth));
        for (HourSlot slot : schedule.getSlots()) {
            text.append(formatSlot(slot, taskWidth));
        }
        return text.append(formatSeparator(taskWidth)).append(formatBackupSummary(schedule)).toString();
    }

    /**
     * Calculates the width of the Task column so every label fits.
     *
     * @param schedule the schedule; must not be null
     * @return at least {@value #MIN_TASK_WIDTH} characters
     */
    public int calculateTaskColumnWidth(Schedule schedule) {
        int width = Math.max(MIN_TASK_WIDTH, NO_TASKS_TEXT.length());
        for (ScheduleEntry entry : schedule.getAllEntries()) {
            width = Math.max(width, entry.getLabel().length());
        }
        return width;
    }

    /**
     * Formats every row for one hour. The time is shown on the first row only
     * and "Time available" counts down as each entry uses up the hour.
     *
     * @param slot      the hour to format; must not be null
     * @param taskWidth the width of the Task column
     * @return one or more lines of text
     */
    public String formatSlot(HourSlot slot, int taskWidth) {
        String time = formatTimeLabel(slot);
        List<ScheduleEntry> entries = slot.getEntries();
        if (entries.isEmpty()) {
            return formatRow(time, NO_TASKS_TEXT, "", "", String.valueOf(slot.getCapacityMinutes()), taskWidth);
        }
        StringBuilder rows = new StringBuilder();
        int available = slot.getCapacityMinutes();
        for (ScheduleEntry entry : entries) {
            available -= entry.getMinutes();
            rows.append(formatRow(time, entry.getLabel(), entry.getQuantityLabel(),
                    String.valueOf(entry.getMinutes()), String.valueOf(available), taskWidth));
            time = "";
        }
        return rows.toString();
    }

    /**
     * @param slot the hour; must not be null
     * @return the hour label, e.g. "7 PM", followed by the backup marker when needed
     */
    public String formatTimeLabel(HourSlot slot) {
        String label = Hours.format(slot.getHour());
        return slot.isBackupRequired() ? label + " " + BACKUP_MARKER : label;
    }

    /**
     * Lists the hours that need the backup volunteer, or says none are needed.
     *
     * @param schedule the schedule; must not be null
     * @return one line of text
     */
    public String formatBackupSummary(Schedule schedule) {
        List<Integer> hours = schedule.getHoursRequiringBackup();
        if (hours.isEmpty()) {
            return "No backup volunteer is required." + NEWLINE;
        }
        return BACKUP_MARKER + " Backup volunteer required at: " + joinHours(hours) + NEWLINE;
    }

    /**
     * Joins hour labels with commas, e.g. "11 AM, 10 PM".
     */
    private static String joinHours(List<Integer> hours) {
        StringBuilder joined = new StringBuilder();
        for (int hour : hours) {
            joined.append(joined.length() == 0 ? "" : ", ").append(Hours.format(hour));
        }
        return joined.toString();
    }

    /**
     * Formats one table row with aligned columns.
     */
    private static String formatRow(String time, String task, String qty, String spent, String available,
                                    int taskWidth) {
        return String.format("%-" + TIME_WIDTH + "s | %-" + taskWidth + "s | %3s | %10s | %14s",
                time, task, qty, spent, available).stripTrailing() + NEWLINE;
    }

    /**
     * Formats the horizontal line between the header, body and footer.
     */
    private static String formatSeparator(int taskWidth) {
        return "-".repeat(TIME_WIDTH + 1) + "+" + "-".repeat(taskWidth + 2) + "+-----+------------+"
                + "-".repeat(15) + NEWLINE;
    }
}
