package edu.ucalgary.oop;

import java.util.Locale;

/**
 * The species that Example Wildlife Rescue has facilities for, together with
 * the fixed care requirements of each species: when it is fed, how long
 * feeding and preparation take, and how long its cage takes to clean.
 *
 * @author Jung Park, assisted with Claude Opus 5.5
 * @version 1.0
 * @since 1.0
 */
public enum AnimalSpecies {
    COYOTE("coyote", "coyotes", ActivityPattern.CREPUSCULAR, 5, 10, 5),
    FOX("fox", "foxes", ActivityPattern.NOCTURNAL, 5, 5, 5),
    PORCUPINE("porcupine", "porcupines", ActivityPattern.CREPUSCULAR, 5, 0, 10),
    RACCOON("raccoon", "raccoons", ActivityPattern.NOCTURNAL, 5, 0, 5),
    BEAVER("beaver", "beavers", ActivityPattern.DIURNAL, 5, 0, 5);

    private final String databaseValue;
    private final String pluralName;
    private final ActivityPattern activityPattern;
    private final int feedingMinutesPerAnimal;
    private final int feedingPrepMinutes;
    private final int cageCleaningMinutes;

    AnimalSpecies(String databaseValue, String pluralName, ActivityPattern activityPattern,
                  int feedingMinutesPerAnimal, int feedingPrepMinutes, int cageCleaningMinutes) {
        this.databaseValue = databaseValue;
        this.pluralName = pluralName;
        this.activityPattern = activityPattern;
        this.feedingMinutesPerAnimal = feedingMinutesPerAnimal;
        this.feedingPrepMinutes = feedingPrepMinutes;
        this.cageCleaningMinutes = cageCleaningMinutes;
    }

    /**
     * Converts the value stored in the AnimalSpecies database column to a
     * species. Leading/trailing whitespace and letter case are ignored.
     *
     * @param value the database value, e.g. "coyote"
     * @return the matching species
     * @throws IllegalArgumentException if the value is null or not a supported species
     */
    public static AnimalSpecies fromDatabaseValue(String value) {
        if (value == null) {
            throw new IllegalArgumentException("An animal's species is missing.");
        }
        String normalised = value.trim().toLowerCase(Locale.ROOT);
        for (AnimalSpecies species : values()) {
            if (species.databaseValue.equals(normalised)) {
                return species;
            }
        }
        throw new IllegalArgumentException("\"" + value + "\" is not a species cared for at EWR. "
                + "Supported species are coyote, fox, porcupine, raccoon and beaver.");
    }

    /** @return the singular, lower-case name used in the database, e.g. "fox" */
    public String getDisplayName() {
        return databaseValue;
    }

    /** @return the plural, lower-case name, e.g. "foxes" */
    public String getPluralName() {
        return pluralName;
    }

    /** @return when the species is active, which sets its feeding window */
    public ActivityPattern getActivityPattern() {
        return activityPattern;
    }

    /** @return minutes needed to feed one animal */
    public int getFeedingMinutesPerAnimal() {
        return feedingMinutesPerAnimal;
    }

    /** @return preparation minutes needed once for each feeding session */
    public int getFeedingPrepMinutes() {
        return feedingPrepMinutes;
    }

    /** @return minutes needed to clean one cage */
    public int getCageCleaningMinutes() {
        return cageCleaningMinutes;
    }
}
