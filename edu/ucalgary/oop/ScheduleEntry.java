package edu.ucalgary.oop;

/**
 * One line of the schedule: a piece of work done within a particular hour.
 * A care task normally produces one entry, but a feeding that is split
 * across several hours produces one entry per session.
 *
 * @author Jung Park, assisted with Claude Opus 5.5
 * @version 1.0
 * @since 1.0
 */
public class ScheduleEntry {
    private final CareTask source;
    private final String description;
    private final String animalNames;
    private final int quantity;
    private final int minutes;

    /**
     * @param source      the care task this entry performs; must not be null
     * @param description what is done, e.g. "Feed coyotes"; must not be blank
     * @param animalNames the animals involved; must not be null (may be empty)
     * @param quantity    the number of animals handled, or 0 when not applicable
     * @param minutes     the time the entry takes; must be positive
     * @throws IllegalArgumentException if any argument is invalid
     */
    public ScheduleEntry(CareTask source, String description, String animalNames, int quantity, int minutes) {
        if (source == null) {
            throw new IllegalArgumentException("A schedule entry must come from a care task.");
        }
        if (description == null || description.isBlank() || animalNames == null) {
            throw new IllegalArgumentException("A schedule entry needs a description and animal names.");
        }
        if (quantity < 0 || minutes <= 0) {
            throw new IllegalArgumentException("A schedule entry needs a non-negative quantity "
                    + "and a positive duration.");
        }
        this.source = source;
        this.description = description;
        this.animalNames = animalNames;
        this.quantity = quantity;
        this.minutes = minutes;
    }

    /** @return the care task this entry performs */
    public CareTask getSource() {
        return source;
    }

    /** @return what is done, e.g. "Feed coyotes" */
    public String getDescription() {
        return description;
    }

    /** @return the animals involved, comma separated */
    public String getAnimalNames() {
        return animalNames;
    }

    /** @return the number of animals handled, or 0 when not applicable */
    public int getQuantity() {
        return quantity;
    }

    /** @return the minutes the entry takes */
    public int getMinutes() {
        return minutes;
    }

    /**
     * @return a label such as "Feed coyotes (Loner, Biter)", or just the
     *         description when no animal names are recorded
     */
    public String getLabel() {
        return animalNames.isBlank() ? description : description + " (" + animalNames + ")";
    }

    /**
     * @return the quantity as text, or "-" when not applicable
     */
    public String getQuantityLabel() {
        return quantity == 0 ? "-" : String.valueOf(quantity);
    }
}
