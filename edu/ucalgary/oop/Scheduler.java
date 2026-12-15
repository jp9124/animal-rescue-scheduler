package edu.ucalgary.oop;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.OptionalInt;
import java.util.Set;

/**
 * Builds a day's schedule from a set of care tasks, following the volunteer
 * scheduler's manual process:
 * <ol>
 * <li>Tasks are scheduled from least to most flexible
 *     ({@link CareTask#SCHEDULING_ORDER}), so fixed-time treatments go first
 *     and cage cleaning, which can happen at any time, goes last.</li>
 * <li>Each task goes in the earliest allowed hour with room. Feedings are
 *     grouped when possible and split across hours only when necessary.</li>
 * <li>The backup volunteer is only called in when a task cannot fit in any of
 *     its allowed hours. The hour chosen is the allowed hour with the most free
 *     time, and the rest of that hour can then be filled assuming two people.</li>
 * <li>If a task still cannot fit, a {@link ScheduleImpossibleException}
 *     explains which treatments to ask the vet to move.</li>
 * </ol>
 *
 * @author Jung Park, assisted with Claude Opus 5.5
 * @version 1.0
 * @since 1.0
 */
public class Scheduler {
    private final List<CareTask> tasks;

    /**
     * @param tasks the care tasks to schedule; must not be null or contain null
     * @throws IllegalArgumentException if the list is null or contains null
     */
    public Scheduler(List<CareTask> tasks) {
        if (tasks == null || tasks.contains(null)) {
            throw new IllegalArgumentException("The scheduler needs a list of care tasks without gaps.");
        }
        this.tasks = List.copyOf(tasks);
    }

    /** @return an unmodifiable list of the tasks, in the order given */
    public List<CareTask> getTasks() {
        return tasks;
    }

    /** @return a new list of the tasks, sorted into the order they will be scheduled */
    public List<CareTask> getTasksInSchedulingOrder() {
        List<CareTask> ordered = new ArrayList<>(tasks);
        ordered.sort(CareTask.SCHEDULING_ORDER);
        return ordered;
    }

    /**
     * Creates a new schedule containing every task.
     *
     * @return the completed schedule
     * @throws ScheduleImpossibleException if some task cannot fit even with the backup volunteer
     */
    public Schedule createSchedule() throws ScheduleImpossibleException {
        Schedule schedule = new Schedule();
        List<CareTask> ordered = getTasksInSchedulingOrder();
        for (int index = 0; index < ordered.size(); index++) {
            CareTask task = ordered.get(index);
            if (!placeTaskCallingBackupIfNeeded(task, schedule)) {
                throw createImpossibleException(task, schedule, ordered.subList(index + 1, ordered.size()));
            }
        }
        return schedule;
    }

    /**
     * Adds a task to the schedule, calling in the backup volunteer for hours
     * in the task's window only when the task cannot otherwise fit.
     *
     * @param task     the task to place; must not be null
     * @param schedule the schedule to add it to; must not be null
     * @return true if the task was added; false if it cannot fit even with the
     *         backup volunteer in every allowed hour (those hours keep their backup)
     * @throws IllegalArgumentException if an argument is null
     */
    public static boolean placeTaskCallingBackupIfNeeded(CareTask task, Schedule schedule) {
        if (task == null || schedule == null) {
            throw new IllegalArgumentException("A task and a schedule are required.");
        }
        List<Placement> plan = task.planPlacement(schedule);
        while (plan.isEmpty()) {
            OptionalInt backupHour = chooseHourForBackup(task, schedule);
            if (backupHour.isEmpty()) {
                return false;
            }
            schedule.getSlot(backupHour.getAsInt()).requireBackup();
            plan = task.planPlacement(schedule);
        }
        schedule.addPlacements(plan);
        return true;
    }

    /**
     * Chooses which hour of a task's window the backup volunteer should be
     * called for: the hour without backup that has the most free time
     * (the earliest such hour on a tie). Does not change the schedule.
     *
     * @param task     the task that does not fit; must not be null
     * @param schedule the schedule built so far; must not be null
     * @return the chosen hour, or empty if every allowed hour already has backup
     * @throws IllegalArgumentException if an argument is null
     */
    public static OptionalInt chooseHourForBackup(CareTask task, Schedule schedule) {
        if (task == null || schedule == null) {
            throw new IllegalArgumentException("A task and a schedule are required.");
        }
        OptionalInt best = OptionalInt.empty();
        int bestAvailable = Integer.MIN_VALUE;
        for (int hour : task.getAllowedHours()) {
            HourSlot slot = schedule.getSlot(hour);
            if (!slot.isBackupRequired() && slot.getAvailableMinutes() > bestAvailable) {
                best = OptionalInt.of(hour);
                bestAvailable = slot.getAvailableMinutes();
            }
        }
        return best;
    }

    /**
     * Lists the vet treatments that could be moved to make room for a task
     * that does not fit: the task itself (if it is a treatment), every
     * treatment already scheduled in the task's allowed hours, and every
     * not-yet-scheduled treatment that can only be done within those hours.
     * Does not change the schedule.
     *
     * @param task        the task that does not fit; must not be null
     * @param schedule    the schedule built so far; must not be null
     * @param unscheduled the tasks not scheduled yet; must not be null
     * @return the treatments, without duplicates, in the order found
     * @throws IllegalArgumentException if an argument is null
     */
    public static List<Treatment> findMovableTreatments(CareTask task, Schedule schedule,
                                                        List<CareTask> unscheduled) {
        if (task == null || schedule == null || unscheduled == null) {
            throw new IllegalArgumentException("A task, a schedule and the unscheduled tasks are required.");
        }
        Set<Treatment> found = new LinkedHashSet<>();
        task.getTreatment().ifPresent(found::add);
        for (int hour : task.getAllowedHours()) {
            for (ScheduleEntry entry : schedule.getSlot(hour).getEntries()) {
                entry.getSource().getTreatment().ifPresent(found::add);
            }
        }
        for (CareTask other : unscheduled) {
            if (task.getAllowedHours().containsAll(other.getAllowedHours())) {
                other.getTreatment().ifPresent(found::add);
            }
        }
        return new ArrayList<>(found);
    }

    /**
     * Builds the exception reported when a task cannot fit, including a
     * user-facing explanation. Does not change the schedule.
     *
     * @param task        the task that does not fit; must not be null
     * @param schedule    the schedule built so far; must not be null
     * @param unscheduled the tasks not scheduled yet; must not be null
     * @return the exception to throw
     * @throws IllegalArgumentException if an argument is null
     */
    public static ScheduleImpossibleException createImpossibleException(CareTask task, Schedule schedule,
                                                                        List<CareTask> unscheduled) {
        List<Treatment> movable = findMovableTreatments(task, schedule, unscheduled);
        return new ScheduleImpossibleException(describeImpossibleTask(task, movable),
                task.getAllowedHours(), movable);
    }

    /**
     * Writes the explanation shown to the volunteer scheduler when a task
     * cannot be fitted into the schedule.
     *
     * @param task    the task that does not fit; must not be null
     * @param movable the treatments that could be moved; must not be null
     * @return a message explaining what is wrong and how to fix it
     * @throws IllegalArgumentException if an argument is null
     */
    public static String describeImpossibleTask(CareTask task, List<Treatment> movable) {
        if (task == null || movable == null) {
            throw new IllegalArgumentException("A task and a list of treatments are required.");
        }
        StringBuilder message = new StringBuilder("It was impossible to complete the schedule because there "
                + "are too many tasks at " + Hours.formatList(task.getAllowedHours()) + ". There is not enough "
                + "time to fit \"" + task.getLabel() + "\" (" + task.getTotalMinutes()
                + " minutes), even with the backup volunteer.");
        if (movable.isEmpty()) {
            return message.append(System.lineSeparator()).append(System.lineSeparator())
                    .append("No vet treatments are scheduled in those hours. Please review the care ")
                    .append("needs of the animals with the staff vet.").toString();
        }
        message.append(System.lineSeparator()).append(System.lineSeparator())
                .append("Please ask the staff vet whether the start hour of one or more of these ")
                .append("treatments can be moved:");
        for (Treatment treatment : movable) {
            message.append(System.lineSeparator()).append("  - ").append(treatment.getLabel())
                    .append(", currently starting at ").append(Hours.format(treatment.getStartHour()));
        }
        return message.append(System.lineSeparator()).append(System.lineSeparator())
                .append("Then use \"Edit Treatment Start Hours\" to enter the new start hours.").toString();
    }
}
