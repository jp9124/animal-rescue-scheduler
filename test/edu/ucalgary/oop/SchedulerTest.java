package edu.ucalgary.oop;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.OptionalInt;
import org.junit.Test;

/**
 * Tests for {@link Scheduler}: the handout's worked examples, calling the
 * backup volunteer only when unavoidable, impossible schedules and their
 * error messages, windows crossing midnight, and the full sample data set.
 *
 * @author Jung Park, assisted with Claude Opus 5.5
 * @version 1.0
 */
public class SchedulerTest {

    /**
     * Sara's 7-9 PM example: the bandage change and kit feeding go first at
     * 7 PM, the 8 coyotes are fed together at 8 PM, and the porcupines fit
     * with the second kit feeding at 9 PM. No backup is needed.
     */
    @Test
    public void testSaraEveningExample() throws ScheduleImpossibleException {
        Animal kits = TestData.animal("Kits", AnimalSpecies.FOX);
        Task kitFeeding = TestData.task("Kit feeding", 30, 2);
        List<CareTask> tasks = Arrays.asList(
                new MedicalTask(TestData.treatment(kits, kitFeeding, 21)),
                new FeedingTask(AnimalSpecies.PORCUPINE, TestData.animals("P", AnimalSpecies.PORCUPINE, 5)),
                new FeedingTask(AnimalSpecies.COYOTE, TestData.animals("C", AnimalSpecies.COYOTE, 8)),
                new MedicalTask(TestData.treatment(kits, kitFeeding, 19)),
                TestData.medical("Slinky", 20, 19, 1));
        Schedule schedule = new Scheduler(tasks).createSchedule();
        assertEquals("7 PM should hold the bandage change (20) and kit feeding (30)", 50,
                schedule.getSlot(19).getUsedMinutes());
        assertEquals("8 PM should hold all 8 coyotes fed together (50)", 50, schedule.getSlot(20).getUsedMinutes());
        assertEquals("The coyotes should be one grouped feeding", 1, schedule.getSlot(20).getEntries().size());
        assertEquals("9 PM should hold kit feeding (30) and 5 porcupines (25)", 55,
                schedule.getSlot(21).getUsedMinutes());
        assertFalse("No backup volunteer should be needed", schedule.requiresBackup());
    }

    /**
     * The handout's backup example: two 35 minute treatments fixed at 11 AM
     * need the backup volunteer, leaving 50 minutes available.
     */
    @Test
    public void testBackupCalledWhenFixedTasksOverflow() throws ScheduleImpossibleException {
        Schedule schedule = new Scheduler(Arrays.asList(TestData.medical("A", 35, 11, 1),
                TestData.medical("B", 35, 11, 1))).createSchedule();
        assertEquals("Backup should be needed only at 11 AM", Arrays.asList(11), schedule.getHoursRequiringBackup());
        assertEquals("Both treatments should be at 11 AM (70 minutes)", 70, schedule.getSlot(11).getUsedMinutes());
        assertEquals("50 minutes should remain at 11 AM", 50, schedule.getSlot(11).getAvailableMinutes());
    }

    /** When a task can move to another hour, the backup volunteer is not called. */
    @Test
    public void testBackupAvoidedWhenTaskCanMove() throws ScheduleImpossibleException {
        Schedule schedule = new Scheduler(Arrays.asList(TestData.medical("A", 35, 11, 1),
                TestData.medical("B", 35, 11, 2))).createSchedule();
        assertFalse("The flexible treatment should move to 12 PM instead of calling backup",
                schedule.requiresBackup());
        assertEquals("12 PM should hold the moved treatment", 35, schedule.getSlot(12).getUsedMinutes());
    }

    /** Splitting a feeding is preferred over calling the backup volunteer. */
    @Test
    public void testFeedingSplitInsteadOfBackup() throws ScheduleImpossibleException {
        List<CareTask> tasks = new ArrayList<>(busyEvenings(30));
        tasks.add(new FeedingTask(AnimalSpecies.COYOTE, TestData.animals("C", AnimalSpecies.COYOTE, 8)));
        Schedule schedule = new Scheduler(tasks).createSchedule();
        assertFalse("No backup should be needed when the feeding can be split", schedule.requiresBackup());
        assertEquals("4 coyotes should be fed at 7 PM", 4, schedule.getSlot(19).getEntries().get(1).getQuantity());
        assertEquals("4 coyotes should be fed at 8 PM", 4, schedule.getSlot(20).getEntries().get(1).getQuantity());
        assertEquals("Splitting adds a second prep: 30 + 30 coyote minutes", 30 * 3 + 60,
                schedule.getTotalScheduledMinutes());
    }

    /** If even splitting fails, the backup is called for the window hour with the most room. */
    @Test
    public void testFeedingUsesBackupWhenSplittingFails() throws ScheduleImpossibleException {
        List<CareTask> tasks = new ArrayList<>(busyEvenings(55));
        tasks.add(new FeedingTask(AnimalSpecies.COYOTE, TestData.animals("C", AnimalSpecies.COYOTE, 8)));
        Schedule schedule = new Scheduler(tasks).createSchedule();
        assertEquals("Backup should be called for one hour only (7 PM, the first tie)", Arrays.asList(19),
                schedule.getHoursRequiringBackup());
        assertEquals("All coyotes should then be fed together at 7 PM", 55 + 50,
                schedule.getSlot(19).getUsedMinutes());
    }

    /** When work exceeds even two volunteers, the schedule is impossible and the problem is explained. */
    @Test
    public void testImpossibleScheduleExplainsProblem() {
        List<CareTask> tasks = Arrays.asList(TestData.medical("Spike", 35, 11, 1),
                TestData.medical("Shadow", 35, 11, 1), TestData.medical("Javelin", 35, 11, 1),
                TestData.medical("Boots", 35, 11, 1));
        try {
            new Scheduler(tasks).createSchedule();
            fail("140 minutes at 11 AM cannot fit even with backup, so an exception was expected");
        } catch (ScheduleImpossibleException e) {
            assertEquals("The problem hour should be 11 AM", Arrays.asList(11), e.getProblemHours());
            assertEquals("All four 11 AM treatments could be moved", 4, e.getMovableTreatments().size());
            assertTrue("The message should name the hour", e.getMessage().contains("11 AM"));
            for (String name : Arrays.asList("Spike", "Shadow", "Javelin", "Boots")) {
                assertTrue("The message should name " + name, e.getMessage().contains(name));
            }
        }
    }

    /** Fixed treatments not yet scheduled in the over-full hour are also listed as movable. */
    @Test
    public void testImpossibleScheduleListsUnscheduledFixedTreatments() {
        List<CareTask> tasks = Arrays.asList(TestData.medical("Big1", 50, 22, 1),
                TestData.medical("Big2", 50, 22, 1), TestData.medical("Big3", 25, 22, 1),
                TestData.medical("Small", 10, 22, 1), TestData.medical("Elsewhere", 10, 5, 1));
        try {
            new Scheduler(tasks).createSchedule();
            fail("135 minutes at 10 PM cannot fit, so an exception was expected");
        } catch (ScheduleImpossibleException e) {
            assertTrue("The not-yet-scheduled 10 PM treatment should be listed", e.getMessage().contains("Small"));
            assertFalse("Treatments in other hours should not be listed", e.getMessage().contains("Elsewhere"));
        }
    }

    /** A window that crosses midnight is honoured: a full 11 PM pushes the task to 12 AM. */
    @Test
    public void testWindowCrossingMidnight() throws ScheduleImpossibleException {
        Schedule schedule = new Scheduler(Arrays.asList(TestData.medical("Full", 60, 23, 1),
                TestData.medical("Shadow", 10, 23, 3))).createSchedule();
        assertEquals("The ointment should move to midnight", 10, schedule.getSlot(0).getUsedMinutes());
        assertFalse("No backup should be needed", schedule.requiresBackup());
    }

    /** Cage cleaning goes in the earliest hour with room, after everything else. */
    @Test
    public void testCleaningFillsEarliestFreeTime() throws ScheduleImpossibleException {
        CleaningTask cleaning = new CleaningTask(TestData.animal("Spike", AnimalSpecies.PORCUPINE));
        Schedule schedule = new Scheduler(Arrays.asList(cleaning, TestData.medical("Full", 55, 0, 1)))
                .createSchedule();
        assertEquals("Midnight only has 5 minutes, so the 10 minute cleaning should go at 1 AM", 10,
                schedule.getSlot(1).getUsedMinutes());
    }

    /** An empty list of tasks gives an empty schedule. */
    @Test
    public void testNoTasksGivesEmptySchedule() throws ScheduleImpossibleException {
        Schedule schedule = new Scheduler(Collections.emptyList()).createSchedule();
        assertEquals("Nothing should be scheduled", 0, schedule.getTotalScheduledMinutes());
    }

    /**
     * The full sample data set from the handout fits without the backup
     * volunteer, every minute of work is scheduled, and every treatment is
     * within the vet's window.
     */
    @Test
    public void testSampleDataSchedulesEverything() throws ScheduleImpossibleException {
        List<Animal> animals = TestData.sampleAnimals();
        List<CareTask> tasks = CareTaskFactory.createAllTasks(animals, TestData.sampleTreatments(animals));
        int expected = 0;
        for (CareTask task : tasks) {
            expected += task.getTotalMinutes();
        }
        Schedule schedule = new Scheduler(tasks).createSchedule();
        assertFalse("The sample data should not need the backup volunteer", schedule.requiresBackup());
        assertEquals("Every minute of work should be scheduled", expected, schedule.getTotalScheduledMinutes());
        assertTreatmentsWithinWindows(schedule);
    }

    /** In the sample data, Slinky's bandage is at 7 PM and the 8 coyotes are fed together. */
    @Test
    public void testSampleDataKeyPlacements() throws ScheduleImpossibleException {
        List<Animal> animals = TestData.sampleAnimals();
        Schedule schedule = new Scheduler(CareTaskFactory.createAllTasks(animals,
                TestData.sampleTreatments(animals))).createSchedule();
        assertTrue("Slinky's bandage should be changed at 7 PM", schedule.getSlot(19).getEntries().stream()
                .anyMatch(e -> e.getLabel().equals("Rebandage leg wound (Slinky)")));
        long coyoteSessions = schedule.getAllEntries().stream()
                .filter(e -> e.getDescription().equals("Feed coyotes") && e.getQuantity() == 8).count();
        assertEquals("All 8 coyotes should be fed in a single session", 1, coyoteSessions);
    }

    /** The scheduling order sorts by flexibility without changing the original list. */
    @Test
    public void testTasksInSchedulingOrder() {
        CareTask flexible = TestData.medical("Flexible", 5, 13, 5);
        CareTask fixed = TestData.medical("Fixed", 5, 13, 1);
        Scheduler scheduler = new Scheduler(Arrays.asList(flexible, fixed));
        assertEquals("The fixed task should be scheduled first", Arrays.asList(fixed, flexible),
                scheduler.getTasksInSchedulingOrder());
        assertEquals("The original order should be kept", Arrays.asList(flexible, fixed), scheduler.getTasks());
    }

    /** chooseHourForBackup() picks the allowed hour with the most free time. */
    @Test
    public void testChooseHourForBackupPicksMostRoom() {
        Schedule schedule = new Schedule();
        schedule.addPlacements(TestData.medical("A", 50, 13, 1).planPlacement(schedule));
        schedule.addPlacements(TestData.medical("B", 20, 14, 1).planPlacement(schedule));
        schedule.addPlacements(TestData.medical("C", 40, 15, 1).planPlacement(schedule));
        OptionalInt hour = Scheduler.chooseHourForBackup(TestData.medical("D", 45, 13, 3), schedule);
        assertEquals("2 PM has the most free time (40 minutes)", 14, hour.getAsInt());
    }

    /** chooseHourForBackup() skips hours that already have backup, and gives up when all do. */
    @Test
    public void testChooseHourForBackupSkipsHoursWithBackup() {
        Schedule schedule = new Schedule();
        schedule.getSlot(13).requireBackup();
        CareTask task = TestData.medical("D", 45, 13, 2);
        assertEquals("1 PM already has backup, so 2 PM should be chosen", 14,
                Scheduler.chooseHourForBackup(task, schedule).getAsInt());
        schedule.getSlot(14).requireBackup();
        assertFalse("No hour should be left", Scheduler.chooseHourForBackup(task, schedule).isPresent());
    }

    /** placeTaskCallingBackupIfNeeded() reports failure instead of overfilling. */
    @Test
    public void testPlaceTaskReportsFailure() {
        Schedule schedule = new Schedule();
        assertFalse("A 130 minute task cannot fit even with backup",
                Scheduler.placeTaskCallingBackupIfNeeded(TestData.medical("Huge", 130, 9, 1), schedule));
        assertEquals("Nothing should have been added", 0, schedule.getTotalScheduledMinutes());
    }

    /** The message for a problem with no movable treatments says so. */
    @Test
    public void testDescribeImpossibleTaskWithoutTreatments() {
        String message = Scheduler.describeImpossibleTask(
                new CleaningTask(TestData.animal("Spike", AnimalSpecies.PORCUPINE)), Collections.emptyList());
        assertTrue("The message should say no treatments can be moved", message.contains("No vet treatments"));
        assertTrue("The message should name the task", message.contains("Clean cage (Spike)"));
    }

    /** The scheduler needs a list of tasks. */
    @Test(expected = IllegalArgumentException.class)
    public void testConstructorRejectsNull() {
        new Scheduler(null);
    }

    /** The task list cannot contain gaps. */
    @Test(expected = IllegalArgumentException.class)
    public void testConstructorRejectsNullTask() {
        new Scheduler(Arrays.asList(TestData.medical("A", 5, 1, 1), null));
    }

    /** Placing needs a task and a schedule. */
    @Test(expected = IllegalArgumentException.class)
    public void testPlaceTaskRejectsNull() {
        Scheduler.placeTaskCallingBackupIfNeeded(null, new Schedule());
    }

    /**
     * Creates fixed treatments of the given length at 7, 8 and 9 PM.
     */
    private static List<CareTask> busyEvenings(int minutes) {
        return Arrays.asList(TestData.medical("Busy19", minutes, 19, 1),
                TestData.medical("Busy20", minutes, 20, 1), TestData.medical("Busy21", minutes, 21, 1));
    }

    /**
     * Checks every medical entry is in one of its treatment's allowed hours.
     */
    private static void assertTreatmentsWithinWindows(Schedule schedule) {
        for (HourSlot slot : schedule.getSlots()) {
            for (ScheduleEntry entry : slot.getEntries()) {
                assertTrue(entry.getLabel() + " was scheduled outside its window at " + Hours.format(slot.getHour()),
                        entry.getSource().getAllowedHours().contains(slot.getHour()));
            }
        }
    }
}
