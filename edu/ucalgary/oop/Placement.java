package edu.ucalgary.oop;

/**
 * A planned decision to put a schedule entry in a particular hour. Plans are
 * produced by {@link CareTask#planPlacement(Schedule)} without changing the
 * schedule, and applied with {@link Schedule#addPlacements(java.util.List)}.
 *
 * @author Jung Park, assisted with Claude Opus 5.5
 * @version 1.0
 * @since 1.0
 */
public class Placement {
    private final int hour;
    private final ScheduleEntry entry;

    /**
     * @param hour  the hour (0-23) the entry goes in
     * @param entry the entry to place; must not be null
     * @throws IllegalArgumentException if the hour is invalid or the entry is null
     */
    public Placement(int hour, ScheduleEntry entry) {
        Hours.validate(hour);
        if (entry == null) {
            throw new IllegalArgumentException("A placement needs a schedule entry.");
        }
        this.hour = hour;
        this.entry = entry;
    }

    /** @return the hour (0-23) the entry goes in */
    public int getHour() {
        return hour;
    }

    /** @return the entry to place */
    public ScheduleEntry getEntry() {
        return entry;
    }
}
