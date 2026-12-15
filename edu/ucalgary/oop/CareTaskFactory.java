package edu.ucalgary.oop;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Turns the animals and treatments read from the database into the full
 * list of care tasks for a day:
 * <ul>
 * <li>one {@link MedicalTask} per treatment;</li>
 * <li>one {@link FeedingTask} per species in residence, covering every animal
 *     of that species except those (such as orphans) whose feeding is already
 *     a vet treatment;</li>
 * <li>one {@link CleaningTask} per animal, since each animal record
 *     (including a litter of orphans) occupies one cage.</li>
 * </ul>
 * All methods are free of side effects.
 *
 * @author Jung Park, assisted with Claude Opus 5.5
 * @version 1.0
 * @since 1.0
 */
public final class CareTaskFactory {

    private CareTaskFactory() {
        // Static utility class; not meant to be instantiated.
    }

    /**
     * Creates every care task for the day.
     *
     * @param animals    the animals in residence; must not be null or contain null
     * @param treatments the vet treatments; must not be null or contain null
     * @return medical tasks, then feeding tasks, then cleaning tasks
     * @throws IllegalArgumentException if a list is null or contains null
     */
    public static List<CareTask> createAllTasks(List<Animal> animals, List<Treatment> treatments) {
        List<CareTask> tasks = new ArrayList<>(createMedicalTasks(treatments));
        tasks.addAll(createFeedingTasks(animals, findAnimalsFedByTreatments(treatments)));
        tasks.addAll(createCleaningTasks(animals));
        return tasks;
    }

    /**
     * @param treatments the vet treatments; must not be null or contain null
     * @return one medical task per treatment, in the same order
     * @throws IllegalArgumentException if the list is null or contains null
     */
    public static List<MedicalTask> createMedicalTasks(List<Treatment> treatments) {
        requireNoNulls(treatments, "treatments");
        List<MedicalTask> tasks = new ArrayList<>();
        for (Treatment treatment : treatments) {
            tasks.add(new MedicalTask(treatment));
        }
        return tasks;
    }

    /**
     * Finds the animals whose feeding is a vet treatment (e.g. orphaned kits
     * that are bottle fed) and so must not also get a regular feeding.
     *
     * @param treatments the vet treatments; must not be null or contain null
     * @return the IDs of those animals
     * @throws IllegalArgumentException if the list is null or contains null
     */
    public static Set<Integer> findAnimalsFedByTreatments(List<Treatment> treatments) {
        requireNoNulls(treatments, "treatments");
        Set<Integer> ids = new HashSet<>();
        for (Treatment treatment : treatments) {
            if (treatment.getTask().isFeedingTask()) {
                ids.add(treatment.getAnimal().getAnimalId());
            }
        }
        return ids;
    }

    /**
     * Creates one feeding task per species, in species declaration order.
     *
     * @param animals          the animals in residence; must not be null or contain null
     * @param excludedAnimalIds animals that must not get a regular feeding; must not be null
     * @return the feeding tasks; species with no animals to feed get no task
     * @throws IllegalArgumentException if an argument is null or the list contains null
     */
    public static List<FeedingTask> createFeedingTasks(List<Animal> animals, Set<Integer> excludedAnimalIds) {
        requireNoNulls(animals, "animals");
        if (excludedAnimalIds == null) {
            throw new IllegalArgumentException("The set of excluded animals cannot be null.");
        }
        List<FeedingTask> tasks = new ArrayList<>();
        for (Map.Entry<AnimalSpecies, List<Animal>> group : groupBySpecies(animals, excludedAnimalIds).entrySet()) {
            tasks.add(new FeedingTask(group.getKey(), group.getValue()));
        }
        return tasks;
    }

    /**
     * @param animals the animals in residence; must not be null or contain null
     * @return one cage cleaning task per animal, in the same order
     * @throws IllegalArgumentException if the list is null or contains null
     */
    public static List<CleaningTask> createCleaningTasks(List<Animal> animals) {
        requireNoNulls(animals, "animals");
        List<CleaningTask> tasks = new ArrayList<>();
        for (Animal animal : animals) {
            tasks.add(new CleaningTask(animal));
        }
        return tasks;
    }

    /**
     * Groups the animals that are not excluded by species, keeping their order.
     */
    private static Map<AnimalSpecies, List<Animal>> groupBySpecies(List<Animal> animals, Set<Integer> excluded) {
        Map<AnimalSpecies, List<Animal>> groups = new EnumMap<>(AnimalSpecies.class);
        for (Animal animal : animals) {
            if (!excluded.contains(animal.getAnimalId())) {
                groups.computeIfAbsent(animal.getSpecies(), species -> new ArrayList<>()).add(animal);
            }
        }
        return groups;
    }

    /**
     * Rejects null lists and lists containing null.
     */
    private static void requireNoNulls(List<?> list, String name) {
        if (list == null || list.contains(null)) {
            throw new IllegalArgumentException("The list of " + name + " cannot be null or contain gaps.");
        }
    }
}
