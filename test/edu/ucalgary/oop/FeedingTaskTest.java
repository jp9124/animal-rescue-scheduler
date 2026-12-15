package edu.ucalgary.oop;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import org.junit.Test;

/**
 * Tests for {@link FeedingTask}: feeding times with preparation, how many
 * animals fit in a given time, grouping, and splitting a feeding across
 * hours, using the coyote and porcupine numbers from the handout.
 *
 * @author Jung Park, assisted with Claude Opus 5.5
 * @version 1.0
 */
public class FeedingTaskTest {

    private final List<Animal> coyotes = TestData.animals("Coyote", AnimalSpecies.COYOTE, 8);
    private final FeedingTask coyoteFeeding = new FeedingTask(AnimalSpecies.COYOTE, coyotes);

    /** Feeding is scheduled in the species' 3 hour window. */
    @Test
    public void testFeedingWindowsBySpecies() {
        assertEquals("Coyotes (crepuscular) are fed 7-9 PM", Arrays.asList(19, 20, 21),
                coyoteFeeding.getAllowedHours());
        assertEquals("Foxes (nocturnal) are fed 12-2 AM", Arrays.asList(0, 1, 2),
                feeding(AnimalSpecies.FOX, 1).getAllowedHours());
        assertEquals("Beavers (diurnal) are fed 8-10 AM", Arrays.asList(8, 9, 10),
                feeding(AnimalSpecies.BEAVER, 1).getAllowedHours());
    }

    /** 8 coyotes fed together: 10 + 5 * 8 = 50 minutes, as in the handout. */
    @Test
    public void testTotalMinutesForEightCoyotes() {
        assertEquals("Feeding 8 coyotes together should take 50 minutes", 50, coyoteFeeding.getTotalMinutes());
        assertEquals("Quantity should be the number of coyotes", 8, coyoteFeeding.getQuantity());
        assertEquals("Category should be FEEDING", TaskCategory.FEEDING, coyoteFeeding.getCategory());
    }

    /** Session times include preparation; zero animals take no time. */
    @Test
    public void testMinutesToFeed() {
        assertEquals("Feeding no coyotes should take no time", 0, coyoteFeeding.minutesToFeed(0));
        assertEquals("One coyote: 10 prep + 5", 15, coyoteFeeding.minutesToFeed(1));
        assertEquals("Four coyotes: 10 prep + 20", 30, coyoteFeeding.minutesToFeed(4));
        assertEquals("Five porcupines: no prep, 25", 25, feeding(AnimalSpecies.PORCUPINE, 5).minutesToFeed(5));
    }

    /** More animals than the group cannot be fed. */
    @Test(expected = IllegalArgumentException.class)
    public void testMinutesToFeedRejectsMoreThanGroup() {
        coyoteFeeding.minutesToFeed(9);
    }

    /** A negative number of animals is rejected. */
    @Test(expected = IllegalArgumentException.class)
    public void testMinutesToFeedRejectsNegative() {
        coyoteFeeding.minutesToFeed(-1);
    }

    /** The number of animals that fit accounts for preparation and is capped at the group size. */
    @Test
    public void testMaxAnimalsFeedableIn() {
        assertEquals("No coyote fits in the 10 minute preparation time", 0, coyoteFeeding.maxAnimalsFeedableIn(10));
        assertEquals("One coyote fits in 15 minutes", 1, coyoteFeeding.maxAnimalsFeedableIn(15));
        assertEquals("Seven coyotes fit in 49 minutes", 7, coyoteFeeding.maxAnimalsFeedableIn(49));
        assertEquals("All eight fit in 50 minutes", 8, coyoteFeeding.maxAnimalsFeedableIn(50));
        assertEquals("Never more than the group", 8, coyoteFeeding.maxAnimalsFeedableIn(120));
        assertEquals("Without preparation, 2 porcupines fit in 10 minutes", 2,
                feeding(AnimalSpecies.PORCUPINE, 5).maxAnimalsFeedableIn(10));
        assertEquals("Nothing fits in 0 minutes", 0, feeding(AnimalSpecies.PORCUPINE, 5).maxAnimalsFeedableIn(0));
    }

    /** A negative amount of time is rejected. */
    @Test(expected = IllegalArgumentException.class)
    public void testMaxAnimalsFeedableInRejectsNegative() {
        coyoteFeeding.maxAnimalsFeedableIn(-5);
    }

    /** Descriptions use the singular for one animal and the plural otherwise. */
    @Test
    public void testDescriptions() {
        assertEquals("Plural description expected", "Feed coyotes", coyoteFeeding.getDescription());
        assertEquals("Singular description expected", "Feed fox", feeding(AnimalSpecies.FOX, 1).getDescription());
        assertEquals("Names should be listed", "Coyote1, Coyote2",
                new FeedingTask(AnimalSpecies.COYOTE, coyotes.subList(0, 2)).getAnimalNames());
    }

    /** The whole group is fed together when an hour has room. */
    @Test
    public void testPlanFeedsGroupTogetherWhenPossible() {
        Schedule schedule = new Schedule();
        schedule.addPlacements(TestData.medical("Slinky", 20, 19, 1).planPlacement(schedule));
        List<Placement> plan = coyoteFeeding.planPlacement(schedule);
        assertEquals("The coyotes should be fed in one session", 1, plan.size());
        assertEquals("7 PM has only 40 minutes, so they should be fed at 8 PM", 20, plan.get(0).getHour());
        assertEquals("All 8 should be fed", 8, plan.get(0).getEntry().getQuantity());
    }

    /** When no hour can hold the whole group, the feeding is split, with prep in each session. */
    @Test
    public void testPlanSplitsFeedingWhenNecessary() {
        Schedule schedule = scheduleWithBusyEvenings(30);
        List<Placement> plan = coyoteFeeding.planPlacement(schedule);
        assertEquals("The feeding should be split into two sessions", 2, plan.size());
        assertEquals("First session at 7 PM", 19, plan.get(0).getHour());
        assertEquals("4 coyotes fit in 30 minutes with prep", 4, plan.get(0).getEntry().getQuantity());
        assertEquals("Second session at 8 PM", 20, plan.get(1).getHour());
        assertEquals("The remaining 4 coyotes are fed second", 4, plan.get(1).getEntry().getQuantity());
        assertEquals("Each session includes prep: 10 + 4 * 5", 30, plan.get(1).getEntry().getMinutes());
    }

    /** Nothing is planned if the window cannot hold every animal. */
    @Test
    public void testPlanReturnsEmptyWhenWindowTooFull() {
        Schedule schedule = scheduleWithBusyEvenings(55);
        assertTrue("No coyote fits in 5 minutes, so nothing should be planned",
                coyoteFeeding.planPlacement(schedule).isEmpty());
    }

    /** Splitting stops at the end of the window if animals remain (boundary). */
    @Test
    public void testSplitPlanRequiresEveryAnimalFed() {
        Schedule schedule = scheduleWithBusyEvenings(40);
        assertTrue("Only 2 coyotes fit per hour (6 total), so 8 cannot all be fed",
                coyoteFeeding.planSplitPlacement(schedule).isEmpty());
    }

    /** Planning does not change the schedule. */
    @Test
    public void testPlanDoesNotChangeSchedule() {
        Schedule schedule = scheduleWithBusyEvenings(30);
        int before = schedule.getTotalScheduledMinutes();
        coyoteFeeding.planPlacement(schedule);
        assertEquals("Planning should not add anything", before, schedule.getTotalScheduledMinutes());
    }

    /** Session entries describe the animals in that session only. */
    @Test
    public void testCreateSessionEntry() {
        ScheduleEntry entry = coyoteFeeding.createSessionEntry(coyotes.subList(0, 1));
        assertEquals("Singular for one coyote", "Feed coyote", entry.getDescription());
        assertEquals("One coyote with prep is 15 minutes", 15, entry.getMinutes());
        assertEquals("Names should only include the session", "Coyote1", entry.getAnimalNames());
    }

    /** A session must feed someone. */
    @Test(expected = IllegalArgumentException.class)
    public void testCreateSessionEntryRejectsEmptyGroup() {
        coyoteFeeding.createSessionEntry(Collections.emptyList());
    }

    /** A feeding needs at least one animal. */
    @Test(expected = IllegalArgumentException.class)
    public void testConstructorRejectsEmptyList() {
        new FeedingTask(AnimalSpecies.COYOTE, new ArrayList<>());
    }

    /** All animals must be of the feeding's species. */
    @Test(expected = IllegalArgumentException.class)
    public void testConstructorRejectsMixedSpecies() {
        new FeedingTask(AnimalSpecies.COYOTE, Arrays.asList(coyotes.get(0),
                TestData.animal("Slinky", AnimalSpecies.FOX)));
    }

    /** A feeding needs a species. */
    @Test(expected = IllegalArgumentException.class)
    public void testConstructorRejectsNullSpecies() {
        new FeedingTask(null, coyotes);
    }

    /** The animal list cannot be changed from outside. */
    @Test(expected = UnsupportedOperationException.class)
    public void testAnimalsAreUnmodifiable() {
        coyoteFeeding.getAnimals().clear();
    }

    /**
     * Creates a feeding of new animals of a species.
     */
    private static FeedingTask feeding(AnimalSpecies species, int count) {
        return new FeedingTask(species, TestData.animals("A", species, count));
    }

    /**
     * Fills 7, 8 and 9 PM with a fixed treatment of the given length.
     */
    private static Schedule scheduleWithBusyEvenings(int minutesUsed) {
        Schedule schedule = new Schedule();
        for (int hour = 19; hour <= 21; hour++) {
            schedule.addPlacements(TestData.medical("Busy" + hour, minutesUsed, hour, 1).planPlacement(schedule));
        }
        return schedule;
    }
}
