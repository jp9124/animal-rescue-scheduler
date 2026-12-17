package edu.ucalgary.oop;

import java.util.ArrayList;
import java.util.List;

/**
 * A full day's volunteer schedule, made of 24 one-hour slots (12 AM to
 * 11 PM). The schedule owns its slots (composition).
 *
 * @author Jung Park, assisted with Claude Opus 5.5
 * @version 1.0
 * @since 1.0
 */
public class Schedule {
    private final List<HourSlot> slots;

    /**
     * Creates an empty schedule with one volunteer in every hour.
     */
    public Schedule() {
        List<HourSlot> created = new ArrayList<>();
        for (int hour = 0; hour < Hours.HOURS_PER_DAY; hour++) {
            created.add(new HourSlot(hour));
        }
        this.slots = List.copyOf(created);
    }

    /**
     * @param hour the hour of the day (0-23)
     * @return the slot for that hour
     * @throws IllegalArgumentException if the hour is invalid
     */
    public HourSlot getSlot(int hour) {
        Hours.validate(hour);
        return slots.get(hour);
    }

    /** @return all 24 slots in hour order (the list cannot be modified) */
    public List<HourSlot> getSlots() {
        return slots;
    }

    /**
     * Adds every planned entry to its hour.
     *
     * @param placements the planned placements; must not be null
     * @throws IllegalArgumentException if the list is null, contains null, or an entry does not fit
     */
    public void addPlacements(List<Placement> placements) {
        if (placements == null) {
            throw new IllegalArgumentException("There are no placements to add.");
        }
        for (Placement placement : placements) {
            if (placement == null) {
                throw new IllegalArgumentException("Cannot add a missing placement to the schedule.");
            }
            getSlot(placement.getHour()).addEntry(placement.getEntry());
        }
    }

    /** @return the hours (0-23) for which the backup volunteer must be called, in order */
    public List<Integer> getHoursRequiringBackup() {
        List<Integer> hours = new ArrayList<>();
        for (HourSlot slot : slots) {
            if (slot.isBackupRequired()) {
                hours.add(slot.getHour());
            }
        }
        return hours;
    }

    /** @return true if the backup volunteer is needed at any hour */
    public boolean requiresBackup() {
        return !getHoursRequiringBackup().isEmpty();
    }

    /** @return every entry in the schedule, in hour order */
    public List<ScheduleEntry> getAllEntries() {
        List<ScheduleEntry> all = new ArrayList<>();
        for (HourSlot slot : slots) {
            all.addAll(slot.getEntries());
        }
        return all;
    }

    /** @return the total minutes of work scheduled across the day */
    public int getTotalScheduledMinutes() {
        int total = 0;
        for (HourSlot slot : slots) {
            total += slot.getUsedMinutes();
        }
        return total;
    }

    /** @return the total minutes still free across the day, counting the backup volunteer's hours */
    public int getTotalAvailableMinutes() {
        int total = 0;
        for (HourSlot slot : slots) {
            total += slot.getAvailableMinutes();
        }
        return total;
    }

    /** @return how many hours have no free time left */
    public int countFullHours() {
        return (int) slots.stream().filter(slot -> slot.getAvailableMinutes() == 0).count();
    }

    /** @return how many hours have nothing scheduled */
    public int countEmptyHours() {
        return (int) slots.stream().filter(HourSlot::isEmpty).count();
    }
}
