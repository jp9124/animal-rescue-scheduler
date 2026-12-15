package edu.ucalgary.oop;

/**
 * An animal (or a litter of orphans sharing one cage) in residence at the
 * rescue centre, as recorded in the ANIMALS database table. Each Animal
 * occupies exactly one cage.
 *
 * @author Jung Park, assisted with Claude Opus 5.5
 * @version 1.0
 * @since 1.0
 */
public class Animal {
    private final int animalId;
    private final String nickname;
    private final AnimalSpecies species;

    /**
     * Creates an animal.
     *
     * @param animalId the database ID; must be positive
     * @param nickname the animal's nickname; must not be blank
     * @param species  the animal's species; must not be null
     * @throws IllegalArgumentException if any argument is invalid
     */
    public Animal(int animalId, String nickname, AnimalSpecies species) {
        if (animalId <= 0) {
            throw new IllegalArgumentException("An animal ID must be positive, but was " + animalId + ".");
        }
        if (nickname == null || nickname.isBlank()) {
            throw new IllegalArgumentException("Animal " + animalId + " has no nickname.");
        }
        if (species == null) {
            throw new IllegalArgumentException("Animal " + animalId + " has no species.");
        }
        this.animalId = animalId;
        this.nickname = nickname.trim();
        this.species = species;
    }

    /** @return the database ID of the animal */
    public int getAnimalId() {
        return animalId;
    }

    /** @return the animal's nickname, e.g. "Slinky" */
    public String getNickname() {
        return nickname;
    }

    /** @return the animal's species */
    public AnimalSpecies getSpecies() {
        return species;
    }

    /**
     * @return a description such as "Slinky (fox)"
     */
    @Override
    public String toString() {
        return nickname + " (" + species.getDisplayName() + ")";
    }
}
