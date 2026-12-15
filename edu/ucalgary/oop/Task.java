package edu.ucalgary.oop;

import java.util.Locale;

/**
 * A kind of medical task that the vet can prescribe, as recorded in the
 * TASKS database table, e.g. "Eyedrops", taking 25 minutes, which must start
 * within 1 hour of the prescribed start hour.
 *
 * @author Jung Park, assisted with Claude Opus 5.5
 * @version 1.0
 * @since 1.0
 */
public class Task {

    /** Tasks whose description contains this word are feedings (e.g. "Kit feeding"). */
    public static final String FEEDING_KEYWORD = "feed";

    private final int taskId;
    private final String description;
    private final int durationMinutes;
    private final int maxWindowHours;

    /**
     * Creates a task.
     *
     * @param taskId          the database ID; must be positive
     * @param description     what is done; must not be blank
     * @param durationMinutes how long the task takes; must be positive
     * @param maxWindowHours  how many consecutive hours, starting at the
     *                        prescribed start hour, the task may be done in (1-24)
     * @throws IllegalArgumentException if any argument is invalid
     */
    public Task(int taskId, String description, int durationMinutes, int maxWindowHours) {
        if (taskId <= 0) {
            throw new IllegalArgumentException("A task ID must be positive, but was " + taskId + ".");
        }
        if (description == null || description.isBlank()) {
            throw new IllegalArgumentException("Task " + taskId + " has no description.");
        }
        if (durationMinutes <= 0) {
            throw new IllegalArgumentException("Task \"" + description + "\" must take at least one minute.");
        }
        if (maxWindowHours < 1 || maxWindowHours > Hours.HOURS_PER_DAY) {
            throw new IllegalArgumentException("Task \"" + description
                    + "\" must have a window of 1 to 24 hours, but has " + maxWindowHours + ".");
        }
        this.taskId = taskId;
        this.description = description.trim();
        this.durationMinutes = durationMinutes;
        this.maxWindowHours = maxWindowHours;
    }

    /** @return the database ID of the task */
    public int getTaskId() {
        return taskId;
    }

    /** @return the description of the task, e.g. "Eyedrops" */
    public String getDescription() {
        return description;
    }

    /** @return how many minutes the task takes */
    public int getDurationMinutes() {
        return durationMinutes;
    }

    /** @return the number of consecutive hours in which the task may be started */
    public int getMaxWindowHours() {
        return maxWindowHours;
    }

    /**
     * Medical feedings (e.g. bottle-feeding orphaned kits) replace an
     * animal's regular feeding.
     *
     * @return true if this task is a feeding
     */
    public boolean isFeedingTask() {
        return description.toLowerCase(Locale.ROOT).contains(FEEDING_KEYWORD);
    }
}
