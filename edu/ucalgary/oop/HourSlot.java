package edu.ucalgary.oop;

import java.util.ArrayList;
import java.util.List;

/**
 * One hour of the schedule. Normally one volunteer works the hour, giving 60
 * minutes of capacity; if the backup volunteer is called in, the rest of the
 * hour is filled assuming two people (120 minutes).
 *
 * @author Jung Park, assisted with Claude Opus 5.5
 * @version 1.0
 * @since 1.0
 */
public class HourSlot {

    /** Minutes of work one volunteer can do in an hour. */
    public static final int MINUTES_PER_VOLUNTEER = 60;

    private final int hour;
    private final List<ScheduleEntry> entries = new ArrayList<>();
    private boolean backupRequired;

    /**
     * Creates an empty hour with one volunteer.
     *
     * @param hour the hour of the day (0-23)
     * @throws IllegalArgumentException if the hour is invalid
     */
    public HourSlot(int hour) {
        Hours.validate(hour);
        this.hour = hour;
    }

    /** @return the hour of the day (0-23) */
    public int getHour() {
        return hour;
    }

    /** @return true if the backup volunteer must be called in for this hour */
    public boolean isBackupRequired() {
        return backupRequired;
    }

    /**
     * Records that the backup volunteer is needed, doubling the capacity.
     */
    public void requireBackup() {
        backupRequired = true;
    }

    /** @return 60 minutes, or 120 when the backup volunteer is working */
    public int getCapacityMinutes() {
        return backupRequired ? 2 * MINUTES_PER_VOLUNTEER : MINUTES_PER_VOLUNTEER;
    }

    /** @return the total minutes of work already scheduled in this hour */
    public int getUsedMinutes() {
        int used = 0;
        for (ScheduleEntry entry : entries) {
            used += entry.getMinutes();
        }
        return used;
    }

    /** @return the minutes still free in this hour */
    public int getAvailableMinutes() {
        return getCapacityMinutes() - getUsedMinutes();
    }

    /**
     * @param minutes the length of some work; must not be negative
     * @return true if the work fits in the time still available
     * @throws IllegalArgumentException if minutes is negative
     */
    public boolean canFit(int minutes) {
        if (minutes < 0) {
            throw new IllegalArgumentException("A duration cannot be negative.");
        }
        return minutes <= getAvailableMinutes();
    }

    /**
     * Adds an entry to this hour.
     *
     * @param entry the entry to add; must not be null and must fit
     * @throws IllegalArgumentException if the entry is null or does not fit
     */
    public void addEntry(ScheduleEntry entry) {
        if (entry == null) {
            throw new IllegalArgumentException("Cannot add a missing entry to the schedule.");
        }
        if (!canFit(entry.getMinutes())) {
            throw new IllegalArgumentException("\"" + entry.getLabel() + "\" (" + entry.getMinutes()
                    + " minutes) does not fit at " + Hours.format(hour) + ", which has only "
                    + getAvailableMinutes() + " minutes available.");
        }
        entries.add(entry);
    }

    /** @return an unmodifiable copy of the entries in the order they were added */
    public List<ScheduleEntry> getEntries() {
        return List.copyOf(entries);
    }

    /** @return true if nothing is scheduled in this hour */
    public boolean isEmpty() {
        return entries.isEmpty();
    }
}
