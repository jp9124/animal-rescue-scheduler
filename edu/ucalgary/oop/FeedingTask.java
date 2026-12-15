package edu.ucalgary.oop;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * The regular daily feeding of all (non-orphaned) animals of one species.
 * Feeding the group together is the most efficient because preparation is
 * only done once, so the planner first tries to fit the whole group into one
 * hour. If that is impossible, the feeding is split into several sessions in
 * different hours of the window, each with its own preparation time.
 *
 * @author Jung Park, assisted with Claude Opus 5.5
 * @version 1.0
 * @since 1.0
 */
public class FeedingTask extends CareTask {
    private final AnimalSpecies species;
    private final List<Animal> animals;

    /**
     * @param species the species being fed; must not be null
     * @param animals the animals to feed; must be non-empty, without nulls,
     *                and all of the given species
     * @throws IllegalArgumentException if any argument is invalid
     */
    public FeedingTask(AnimalSpecies species, List<Animal> animals) {
        super(TaskCategory.FEEDING, feedingStartHourOf(species), ActivityPattern.FEEDING_WINDOW_HOURS);
        validateAnimals(species, animals);
        this.species = species;
        this.animals = List.copyOf(animals);
    }

    /**
     * Validates the species before the superclass constructor uses it.
     */
    private static int feedingStartHourOf(AnimalSpecies species) {
        if (species == null) {
            throw new IllegalArgumentException("A feeding task needs a species.");
        }
        return species.getActivityPattern().getFeedingStartHour();
    }

    /**
     * Checks that the animal list is non-empty and contains only animals of the species.
     */
    private static void validateAnimals(AnimalSpecies species, List<Animal> animals) {
        if (animals == null || animals.isEmpty()) {
            throw new IllegalArgumentException("A feeding task needs at least one animal to feed.");
        }
        for (Animal animal : animals) {
            if (animal == null || animal.getSpecies() != species) {
                throw new IllegalArgumentException("Every animal in a " + species.getDisplayName()
                        + " feeding must be a " + species.getDisplayName() + ".");
            }
        }
    }

    /** @return the species being fed */
    public AnimalSpecies getSpecies() {
        return species;
    }

    /** @return an unmodifiable list of the animals to feed */
    public List<Animal> getAnimals() {
        return animals;
    }

    /** {@inheritDoc} */
    @Override
    public String getDescription() {
        return describeFeeding(animals.size());
    }

    /** {@inheritDoc} */
    @Override
    public String getAnimalNames() {
        return joinNicknames(animals);
    }

    /** {@inheritDoc} */
    @Override
    public int getTotalMinutes() {
        return minutesToFeed(animals.size());
    }

    /** @return the number of animals fed */
    @Override
    public int getQuantity() {
        return animals.size();
    }

    /**
     * Calculates the time for one feeding session, including preparation.
     *
     * @param animalCount the number of animals fed in the session (0 to the group size)
     * @return preparation plus per-animal minutes, or 0 when no animals are fed
     * @throws IllegalArgumentException if the count is negative or larger than the group
     */
    public int minutesToFeed(int animalCount) {
        if (animalCount < 0 || animalCount > animals.size()) {
            throw new IllegalArgumentException("Cannot feed " + animalCount + " of "
                    + animals.size() + " " + species.getPluralName() + ".");
        }
        if (animalCount == 0) {
            return 0;
        }
        return species.getFeedingPrepMinutes() + animalCount * species.getFeedingMinutesPerAnimal();
    }

    /**
     * Calculates how many animals of this group can be fed in a session
     * lasting at most the given time, including preparation.
     *
     * @param availableMinutes the time available; must not be negative
     * @return between 0 and the group size
     * @throws IllegalArgumentException if the time is negative
     */
    public int maxAnimalsFeedableIn(int availableMinutes) {
        if (availableMinutes < 0) {
            throw new IllegalArgumentException("Available minutes cannot be negative.");
        }
        int feedingMinutes = availableMinutes - species.getFeedingPrepMinutes();
        if (feedingMinutes <= 0) {
            return 0;
        }
        return Math.min(animals.size(), feedingMinutes / species.getFeedingMinutesPerAnimal());
    }

    /**
     * Plans the feeding: the whole group in one hour if possible, otherwise
     * split across the window. The schedule is not changed.
     *
     * @param schedule the schedule built so far; must not be null
     * @return the planned placements, or an empty list if the animals cannot all be fed
     */
    @Override
    public List<Placement> planPlacement(Schedule schedule) {
        List<Placement> together = super.planPlacement(schedule);
        return together.isEmpty() ? planSplitPlacement(schedule) : together;
    }

    /**
     * Plans the feeding as several sessions, feeding as many animals as fit
     * in each allowed hour in turn. The schedule is not changed.
     *
     * @param schedule the schedule built so far; must not be null
     * @return the sessions, or an empty list if the window cannot hold every animal
     * @throws IllegalArgumentException if the schedule is null
     */
    public List<Placement> planSplitPlacement(Schedule schedule) {
        if (schedule == null) {
            throw new IllegalArgumentException("A schedule is required to plan a task.");
        }
        List<Placement> sessions = new ArrayList<>();
        int fed = 0;
        for (int hour : getAllowedHours()) {
            int count = Math.min(maxAnimalsFeedableIn(schedule.getSlot(hour).getAvailableMinutes()),
                    animals.size() - fed);
            if (count > 0) {
                sessions.add(new Placement(hour, createSessionEntry(animals.subList(fed, fed + count))));
                fed += count;
            }
        }
        return fed == animals.size() ? sessions : Collections.emptyList();
    }

    /**
     * Creates the schedule entry for feeding part of the group in one session.
     *
     * @param group the animals fed in the session; a non-empty subset of this task's animals
     * @return the schedule entry
     * @throws IllegalArgumentException if the group is null or empty
     */
    public ScheduleEntry createSessionEntry(List<Animal> group) {
        if (group == null || group.isEmpty()) {
            throw new IllegalArgumentException("A feeding session must feed at least one animal.");
        }
        return new ScheduleEntry(this, describeFeeding(group.size()), joinNicknames(group),
                group.size(), minutesToFeed(group.size()));
    }

    /**
     * Describes a feeding of the given number of animals, e.g. "Feed fox" or "Feed foxes".
     */
    private String describeFeeding(int count) {
        return "Feed " + (count == 1 ? species.getDisplayName() : species.getPluralName());
    }

    /**
     * Joins the nicknames of the animals with commas.
     */
    private static String joinNicknames(List<Animal> group) {
        List<String> names = new ArrayList<>();
        for (Animal animal : group) {
            names.add(animal.getNickname());
        }
        return String.join(", ", names);
    }
}
