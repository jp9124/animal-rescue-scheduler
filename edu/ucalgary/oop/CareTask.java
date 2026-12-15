package edu.ucalgary.oop;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/**
 * Something a volunteer must do on a given day: a medical treatment, a
 * feeding or a cage cleaning. Every care task has a window of consecutive
 * hours in which it may be done; the window may wrap past midnight.
 * <p>
 * Subclasses describe the work; this class provides the default
 * "place the whole task in the first hour with room" planning strategy,
 * which {@link FeedingTask} overrides so it can split a feeding across hours.
 *
 * @author Jung Park, assisted with Claude Opus 5.5
 * @version 1.0
 * @since 1.0
 */
public abstract class CareTask implements Comparable<CareTask> {

    /**
     * The order in which tasks are scheduled: least flexible (smallest window)
     * first; then medical before feeding before cleaning; then earliest start
     * hour; then longest task first.
     */
    public static final Comparator<CareTask> SCHEDULING_ORDER =
            Comparator.comparingInt(CareTask::getWindowHours)
                    .thenComparing(CareTask::getCategory)
                    .thenComparingInt(CareTask::getStartHour)
                    .thenComparing(Comparator.comparingInt(CareTask::getTotalMinutes).reversed());

    private final TaskCategory category;
    private final int startHour;
    private final int windowHours;

    /**
     * @param category    the kind of task; must not be null
     * @param startHour   the first hour (0-23) the task may be done in
     * @param windowHours the number of consecutive hours (1-24) the task may be done in
     * @throws IllegalArgumentException if any argument is invalid
     */
    protected CareTask(TaskCategory category, int startHour, int windowHours) {
        if (category == null) {
            throw new IllegalArgumentException("A care task must have a category.");
        }
        Hours.validate(startHour);
        if (windowHours < 1 || windowHours > Hours.HOURS_PER_DAY) {
            throw new IllegalArgumentException("A care task window must be 1 to 24 hours, but was "
                    + windowHours + ".");
        }
        this.category = category;
        this.startHour = startHour;
        this.windowHours = windowHours;
    }

    /** @return a short description of the work, e.g. "Eyedrops" or "Feed coyotes" */
    public abstract String getDescription();

    /** @return the nicknames of the animals involved, comma separated */
    public abstract String getAnimalNames();

    /** @return the total minutes needed to do the whole task in one hour */
    public abstract int getTotalMinutes();

    /** @return the number of animals handled, or 0 when a quantity does not apply */
    public abstract int getQuantity();

    /**
     * @return the vet treatment this task performs, or empty for tasks that
     *         are not in the treatment database (feeding and cleaning)
     */
    public Optional<Treatment> getTreatment() {
        return Optional.empty();
    }

    /** @return the kind of task */
    public TaskCategory getCategory() {
        return category;
    }

    /** @return the first hour (0-23) the task may be done in */
    public int getStartHour() {
        return startHour;
    }

    /** @return the number of consecutive hours the task may be done in */
    public int getWindowHours() {
        return windowHours;
    }

    /**
     * @return a label such as "Eyedrops (Loner)"
     */
    public String getLabel() {
        return getDescription() + " (" + getAnimalNames() + ")";
    }

    /**
     * Lists the hours the task may be done in, in order, wrapping past
     * midnight. For example a 3 hour window starting at 11 PM gives [23, 0, 1].
     *
     * @return a new list of hours (0-23)
     */
    public List<Integer> getAllowedHours() {
        List<Integer> hours = new ArrayList<>();
        for (int offset = 0; offset < windowHours; offset++) {
            hours.add(Hours.wrap(startHour + offset));
        }
        return hours;
    }

    /**
     * Works out where this task would be placed in the schedule, without
     * changing the schedule. The default strategy places the whole task in
     * the earliest allowed hour with enough time available.
     *
     * @param schedule the schedule built so far; must not be null
     * @return the planned placements, or an empty list if there is no room
     * @throws IllegalArgumentException if the schedule is null
     */
    public List<Placement> planPlacement(Schedule schedule) {
        if (schedule == null) {
            throw new IllegalArgumentException("A schedule is required to plan a task.");
        }
        for (int hour : getAllowedHours()) {
            if (schedule.getSlot(hour).canFit(getTotalMinutes())) {
                return List.of(new Placement(hour, createEntry()));
            }
        }
        return Collections.emptyList();
    }

    /**
     * @return a schedule entry representing the whole task
     */
    public ScheduleEntry createEntry() {
        return new ScheduleEntry(this, getDescription(), getAnimalNames(), getQuantity(), getTotalMinutes());
    }

    /**
     * Compares tasks by {@link #SCHEDULING_ORDER}.
     *
     * @param other the task to compare with
     * @return negative if this task should be scheduled first
     */
    @Override
    public int compareTo(CareTask other) {
        return SCHEDULING_ORDER.compare(this, other);
    }
}
