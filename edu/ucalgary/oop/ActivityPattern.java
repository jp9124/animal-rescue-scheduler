package edu.ucalgary.oop;

/**
 * Describes when an animal is active. The activity pattern determines the
 * three hour window in which the animal is fed: nocturnal animals from
 * midnight, diurnal animals from 8 AM and crepuscular animals from 7 PM.
 *
 * @author Jung Park, assisted with Claude Opus 5.5
 * @version 1.0
 * @since 1.0
 */
public enum ActivityPattern {
    /** Active at night; fed at 12 AM, 1 AM or 2 AM. */
    NOCTURNAL(0),
    /** Active during the day; fed at 8 AM, 9 AM or 10 AM. */
    DIURNAL(8),
    /** Active at dawn and dusk; fed at 7 PM, 8 PM or 9 PM. */
    CREPUSCULAR(19);

    /** Number of consecutive hours in which a feeding may be scheduled. */
    public static final int FEEDING_WINDOW_HOURS = 3;

    private final int feedingStartHour;

    ActivityPattern(int feedingStartHour) {
        this.feedingStartHour = feedingStartHour;
    }

    /**
     * @return the first hour (0-23) of the feeding window
     */
    public int getFeedingStartHour() {
        return feedingStartHour;
    }
}
