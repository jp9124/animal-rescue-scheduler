package edu.ucalgary.oop;

/**
 * Cleaning one animal's cage. Cages are cleaned once a day at any hour, so
 * the window covers the whole day and the time depends only on the species.
 *
 * @author Jung Park, assisted with Claude Opus 5.5
 * @version 1.0
 * @since 1.0
 */
public class CleaningTask extends CareTask {

    /** Description used for every cage cleaning. */
    public static final String DESCRIPTION = "Clean cage";

    private final Animal animal;

    /**
     * @param animal the animal whose cage is cleaned; must not be null
     * @throws IllegalArgumentException if the animal is null
     */
    public CleaningTask(Animal animal) {
        super(TaskCategory.CLEANING, 0, Hours.HOURS_PER_DAY);
        if (animal == null) {
            throw new IllegalArgumentException("A cleaning task needs an animal.");
        }
        this.animal = animal;
    }

    /** @return the animal whose cage is cleaned */
    public Animal getAnimal() {
        return animal;
    }

    /** {@inheritDoc} */
    @Override
    public String getDescription() {
        return DESCRIPTION;
    }

    /** {@inheritDoc} */
    @Override
    public String getAnimalNames() {
        return animal.getNickname();
    }

    /** {@inheritDoc} */
    @Override
    public int getTotalMinutes() {
        return animal.getSpecies().getCageCleaningMinutes();
    }

    /** Cage cleaning has no quantity; always 0. */
    @Override
    public int getQuantity() {
        return 0;
    }
}
