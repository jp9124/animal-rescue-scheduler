package edu.ucalgary.oop;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.junit.Test;

/**
 * Tests for {@link CareTaskFactory}: one medical task per treatment, one
 * feeding per species (excluding orphans fed by the vet), and one cage
 * cleaning per animal, checked against the inferred tasks in the handout.
 *
 * @author Jung Park, assisted with Claude Opus 5.5
 * @version 1.0
 */
public class CareTaskFactoryTest {

    private final List<Animal> animals = TestData.sampleAnimals();
    private final List<Treatment> treatments = TestData.sampleTreatments(animals);

    /** Every treatment becomes a medical task. */
    @Test
    public void testCreateMedicalTasks() {
        List<MedicalTask> tasks = CareTaskFactory.createMedicalTasks(treatments);
        assertEquals("There should be one medical task per treatment", treatments.size(), tasks.size());
        assertEquals("Order should be kept", treatments.get(0), tasks.get(0).getTreatment().get());
    }

    /** Animals with a feeding treatment (the orphaned kits) are found. */
    @Test
    public void testFindAnimalsFedByTreatments() {
        assertEquals("Only Annie, Oliver and Mowgli (ID 6) are fed by the vet",
                Collections.singleton(6), CareTaskFactory.findAnimalsFedByTreatments(treatments));
    }

    /** Sample data: coyotes (8), foxes (Slinky only) and porcupines (5) get one feeding each. */
    @Test
    public void testCreateFeedingTasksForSampleData() {
        List<FeedingTask> feedings = CareTaskFactory.createFeedingTasks(animals,
                CareTaskFactory.findAnimalsFedByTreatments(treatments));
        assertEquals("There should be one feeding per species present", 3, feedings.size());
        assertEquals("Coyotes come first (species order)", AnimalSpecies.COYOTE, feedings.get(0).getSpecies());
        assertEquals("All 8 coyotes should be fed", 8, feedings.get(0).getQuantity());
        assertEquals("Only Slinky should get a regular fox feeding", "Slinky", feedings.get(1).getAnimalNames());
        assertEquals("Slinky's feeding takes 5 + 5 prep minutes", 10, feedings.get(1).getTotalMinutes());
        assertEquals("All 5 porcupines should be fed", 5, feedings.get(2).getQuantity());
    }

    /** Species with no animals to feed get no feeding task. */
    @Test
    public void testNoFeedingForExcludedOnlyAnimal() {
        Animal kits = TestData.animal("Kits", AnimalSpecies.FOX);
        Set<Integer> excluded = new HashSet<>(Collections.singletonList(kits.getAnimalId()));
        assertTrue("An excluded animal alone should produce no feeding",
                CareTaskFactory.createFeedingTasks(Collections.singletonList(kits), excluded).isEmpty());
    }

    /** Every animal record, including the litter of orphans, has one cage to clean. */
    @Test
    public void testCreateCleaningTasks() {
        List<CleaningTask> cleanings = CareTaskFactory.createCleaningTasks(animals);
        assertEquals("There should be one cage per animal record", 15, cleanings.size());
        assertTrue("The orphans' shared cage should be cleaned", cleanings.stream()
                .anyMatch(c -> c.getAnimalNames().equals("Annie, Oliver and Mowgli")));
        int total = cleanings.stream().mapToInt(CareTask::getTotalMinutes).sum();
        assertEquals("Cleaning should take 8x5 + 2x5 + 5x10 = 100 minutes", 100, total);
    }

    /** createAllTasks() combines medical, feeding and cleaning tasks. */
    @Test
    public void testCreateAllTasks() {
        List<CareTask> all = CareTaskFactory.createAllTasks(animals, treatments);
        assertEquals("29 treatments + 3 feedings + 15 cleanings", 47, all.size());
    }

    /** No animals or treatments gives no tasks. */
    @Test
    public void testCreateAllTasksEmpty() {
        assertTrue("Empty input should give no tasks",
                CareTaskFactory.createAllTasks(Collections.emptyList(), Collections.emptyList()).isEmpty());
    }

    /** Raccoons and beavers get feedings in their own windows. */
    @Test
    public void testFeedingForOtherSpecies() {
        List<Animal> others = Arrays.asList(TestData.animal("Bandit", AnimalSpecies.RACCOON),
                TestData.animal("Chomp", AnimalSpecies.BEAVER));
        List<FeedingTask> feedings = CareTaskFactory.createFeedingTasks(others, Collections.emptySet());
        assertEquals("Raccoons should be fed from midnight", 0, feedings.get(0).getStartHour());
        assertEquals("Beavers should be fed from 8 AM", 8, feedings.get(1).getStartHour());
        assertFalse("Feedings are not vet treatments", feedings.get(0).getTreatment().isPresent());
    }

    /** A null treatment list is rejected. */
    @Test(expected = IllegalArgumentException.class)
    public void testCreateMedicalTasksRejectsNull() {
        CareTaskFactory.createMedicalTasks(null);
    }

    /** A null animal list is rejected. */
    @Test(expected = IllegalArgumentException.class)
    public void testCreateCleaningTasksRejectsNull() {
        CareTaskFactory.createCleaningTasks(null);
    }

    /** A list containing null is rejected. */
    @Test(expected = IllegalArgumentException.class)
    public void testCreateFeedingTasksRejectsNullAnimal() {
        CareTaskFactory.createFeedingTasks(Arrays.asList(animals.get(0), null), Collections.emptySet());
    }

    /** A null exclusion set is rejected. */
    @Test(expected = IllegalArgumentException.class)
    public void testCreateFeedingTasksRejectsNullExclusions() {
        CareTaskFactory.createFeedingTasks(animals, null);
    }
}
