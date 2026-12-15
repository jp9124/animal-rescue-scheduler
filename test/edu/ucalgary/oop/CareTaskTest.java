package edu.ucalgary.oop;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import org.junit.Test;

/**
 * Tests for the {@link CareTask} hierarchy's shared behaviour and for
 * {@link MedicalTask} and {@link CleaningTask}: allowed hours (including
 * windows that cross midnight), planning without side effects, and the
 * scheduling order.
 *
 * @author Jung Park, assisted with Claude Opus 5.5
 * @version 1.0
 */
public class CareTaskTest {

    // ----- MedicalTask -----

    /** A medical task takes its timing and description from the treatment. */
    @Test
    public void testMedicalTaskReflectsTreatment() {
        Animal loner = new Animal(1, "Loner", AnimalSpecies.COYOTE);
        Treatment treatment = new Treatment(13, loner, new Task(8, "Eyedrops", 25, 1), 22);
        MedicalTask task = new MedicalTask(treatment);
        assertEquals("Category should be MEDICAL", TaskCategory.MEDICAL, task.getCategory());
        assertEquals("Start hour should come from the treatment", 22, task.getStartHour());
        assertEquals("Window should come from the task", 1, task.getWindowHours());
        assertEquals("Duration should come from the task", 25, task.getTotalMinutes());
        assertEquals("Description should come from the task", "Eyedrops", task.getDescription());
        assertEquals("Animal names should be the nickname", "Loner", task.getAnimalNames());
        assertEquals("Label should combine both", "Eyedrops (Loner)", task.getLabel());
        assertEquals("Medical tasks have no quantity", 0, task.getQuantity());
        assertSame("The treatment should be available", treatment, task.getTreatment().get());
    }

    /** A medical task needs a treatment. */
    @Test(expected = IllegalArgumentException.class)
    public void testMedicalTaskRejectsNull() {
        new MedicalTask(null);
    }

    /** A one hour window allows exactly the start hour. */
    @Test
    public void testAllowedHoursForFixedTask() {
        assertEquals("A fixed task may only be done at its start hour", Arrays.asList(22),
                TestData.medical("A", 10, 22, 1).getAllowedHours());
    }

    /** A window crossing midnight wraps around: 11 PM for 5 hours is 11 PM to 3 AM. */
    @Test
    public void testAllowedHoursWrapPastMidnight() {
        assertEquals("The window should wrap past midnight", Arrays.asList(23, 0, 1, 2, 3),
                TestData.medical("Gatekeeper", 5, 23, 5).getAllowedHours());
    }

    // ----- CleaningTask -----

    /** Cage cleaning may happen at any hour and its time depends on the species. */
    @Test
    public void testCleaningTaskTimingBySpecies() {
        CleaningTask porcupine = new CleaningTask(TestData.animal("Spike", AnimalSpecies.PORCUPINE));
        CleaningTask coyote = new CleaningTask(TestData.animal("Loner", AnimalSpecies.COYOTE));
        assertEquals("Porcupine cages take 10 minutes", 10, porcupine.getTotalMinutes());
        assertEquals("Coyote cages take 5 minutes", 5, coyote.getTotalMinutes());
        assertEquals("Cleaning may happen in any of the 24 hours", 24, porcupine.getAllowedHours().size());
        assertEquals("Category should be CLEANING", TaskCategory.CLEANING, porcupine.getCategory());
        assertEquals("Label should name the cage", "Clean cage (Spike)", porcupine.getLabel());
        assertFalse("Cleaning is not a vet treatment", porcupine.getTreatment().isPresent());
    }

    /** A cleaning task needs an animal. */
    @Test(expected = IllegalArgumentException.class)
    public void testCleaningTaskRejectsNull() {
        new CleaningTask(null);
    }

    // ----- Planning -----

    /** A task is planned into the earliest allowed hour with room. */
    @Test
    public void testPlanPlacementUsesEarliestHourWithRoom() {
        Schedule schedule = new Schedule();
        schedule.addPlacements(TestData.medical("Busy", 50, 13, 1).planPlacement(schedule));
        List<Placement> plan = TestData.medical("Spin", 15, 13, 4).planPlacement(schedule);
        assertEquals("The whole task should be one placement", 1, plan.size());
        assertEquals("1 PM only has 10 minutes left, so 2 PM should be used", 14, plan.get(0).getHour());
        assertEquals("The entry should take the task's full time", 15, plan.get(0).getEntry().getMinutes());
    }

    /** A task that exactly fills the remaining time is placed (boundary). */
    @Test
    public void testPlanPlacementAcceptsExactFit() {
        Schedule schedule = new Schedule();
        schedule.addPlacements(TestData.medical("Busy", 35, 10, 1).planPlacement(schedule));
        List<Placement> plan = TestData.medical("Exact", 25, 10, 1).planPlacement(schedule);
        assertEquals("25 minutes should fit into the 25 that remain", 10, plan.get(0).getHour());
    }

    /** Planning returns nothing when no allowed hour has room. */
    @Test
    public void testPlanPlacementReturnsEmptyWhenNoRoom() {
        Schedule schedule = new Schedule();
        schedule.addPlacements(TestData.medical("Busy", 40, 11, 1).planPlacement(schedule));
        assertTrue("A 35 minute task cannot fit into 20 minutes",
                TestData.medical("Late", 35, 11, 1).planPlacement(schedule).isEmpty());
    }

    /** Planning does not change the schedule (free of side effects). */
    @Test
    public void testPlanPlacementDoesNotChangeSchedule() {
        Schedule schedule = new Schedule();
        TestData.medical("A", 30, 5, 1).planPlacement(schedule);
        assertEquals("Planning alone should not add anything", 0, schedule.getTotalScheduledMinutes());
    }

    /** Planning needs a schedule. */
    @Test(expected = IllegalArgumentException.class)
    public void testPlanPlacementRejectsNullSchedule() {
        TestData.medical("A", 30, 5, 1).planPlacement(null);
    }

    // ----- Scheduling order -----

    /** Less flexible tasks come first; medical beats feeding beats cleaning on equal windows. */
    @Test
    public void testSchedulingOrder() {
        CareTask fixed = TestData.medical("Fixed", 5, 13, 1);
        CareTask twoHour = TestData.medical("TwoHour", 30, 0, 2);
        CareTask medicalThreeHour = TestData.medical("Ointment", 10, 23, 3);
        CareTask feeding = new FeedingTask(AnimalSpecies.COYOTE, TestData.animals("C", AnimalSpecies.COYOTE, 2));
        CareTask cleaning = new CleaningTask(TestData.animal("Cage", AnimalSpecies.FOX));
        List<CareTask> tasks = new ArrayList<>(Arrays.asList(cleaning, feeding, medicalThreeHour, twoHour, fixed));
        Collections.sort(tasks);
        assertEquals("Tasks should be ordered by flexibility, then category",
                Arrays.asList(fixed, twoHour, medicalThreeHour, feeding, cleaning), tasks);
    }

    /** On equal window and category, the earlier start hour comes first. */
    @Test
    public void testSchedulingOrderByStartHour() {
        CareTask early = TestData.medical("Early", 5, 6, 1);
        CareTask late = TestData.medical("Late", 5, 18, 1);
        assertTrue("A 6 AM task should be scheduled before a 6 PM task", early.compareTo(late) < 0);
    }

    /** On equal window, category and start hour, the longer task comes first. */
    @Test
    public void testSchedulingOrderByDuration() {
        CareTask longer = TestData.medical("Longer", 25, 22, 1);
        CareTask shorter = TestData.medical("Shorter", 10, 22, 1);
        assertTrue("The 25 minute task should be scheduled before the 10 minute task",
                longer.compareTo(shorter) < 0);
    }
}
