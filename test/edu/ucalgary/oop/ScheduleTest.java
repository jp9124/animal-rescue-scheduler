package edu.ucalgary.oop;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import org.junit.Test;

/**
 * Tests for the schedule structure: {@link HourSlot}, {@link Schedule},
 * {@link ScheduleEntry} and {@link Placement}, including capacity
 * boundaries with and without the backup volunteer.
 *
 * @author Jung Park, assisted with Claude Opus 5.5
 * @version 1.0
 */
public class ScheduleTest {

    private final MedicalTask source = TestData.medical("Loner", 25, 22, 1);

    // ----- HourSlot -----

    /** A new hour has one volunteer: 60 minutes, nothing used. */
    @Test
    public void testNewHourSlot() {
        HourSlot slot = new HourSlot(7);
        assertEquals("Hour was not stored", 7, slot.getHour());
        assertEquals("One volunteer gives 60 minutes", 60, slot.getCapacityMinutes());
        assertEquals("Nothing should be used yet", 0, slot.getUsedMinutes());
        assertEquals("All 60 minutes should be available", 60, slot.getAvailableMinutes());
        assertFalse("Backup should not be required yet", slot.isBackupRequired());
        assertTrue("The hour should be empty", slot.isEmpty());
    }

    /** Hours outside 0-23 are rejected. */
    @Test(expected = IllegalArgumentException.class)
    public void testHourSlotRejectsInvalidHour() {
        new HourSlot(24);
    }

    /** canFit() accepts exactly the time available and rejects one minute more. */
    @Test
    public void testCanFitBoundaries() {
        HourSlot slot = new HourSlot(0);
        assertTrue("60 minutes should fit in an empty hour", slot.canFit(60));
        assertFalse("61 minutes should not fit in an empty hour", slot.canFit(61));
        assertTrue("0 minutes should always fit", slot.canFit(0));
    }

    /** A negative duration is rejected. */
    @Test(expected = IllegalArgumentException.class)
    public void testCanFitRejectsNegative() {
        new HourSlot(0).canFit(-1);
    }

    /** Adding entries uses up the hour. */
    @Test
    public void testAddEntryUsesTime() {
        HourSlot slot = new HourSlot(22);
        slot.addEntry(entry(25));
        slot.addEntry(entry(10));
        assertEquals("25 + 10 minutes should be used", 35, slot.getUsedMinutes());
        assertEquals("25 minutes should remain", 25, slot.getAvailableMinutes());
        assertEquals("Both entries should be kept", 2, slot.getEntries().size());
    }

    /** An entry that does not fit is rejected and the hour is unchanged. */
    @Test
    public void testAddEntryRejectsOverfill() {
        HourSlot slot = new HourSlot(22);
        slot.addEntry(entry(50));
        try {
            slot.addEntry(entry(11));
            org.junit.Assert.fail("Adding 11 minutes to an hour with 10 free should throw");
        } catch (IllegalArgumentException expected) {
            assertEquals("The rejected entry should not be added", 50, slot.getUsedMinutes());
        }
    }

    /** A missing entry is rejected. */
    @Test(expected = IllegalArgumentException.class)
    public void testAddEntryRejectsNull() {
        new HourSlot(1).addEntry(null);
    }

    /** With the backup volunteer the hour holds 120 minutes, as in the handout's 11 AM example. */
    @Test
    public void testBackupDoublesCapacity() {
        HourSlot slot = new HourSlot(11);
        slot.addEntry(entry(35));
        slot.requireBackup();
        slot.addEntry(entry(35));
        assertTrue("Backup should be recorded", slot.isBackupRequired());
        assertEquals("Two volunteers give 120 minutes", 120, slot.getCapacityMinutes());
        assertEquals("70 minutes should be used", 70, slot.getUsedMinutes());
        assertEquals("50 minutes should remain, as in the handout", 50, slot.getAvailableMinutes());
    }

    /** The entry list cannot be changed from outside. */
    @Test(expected = UnsupportedOperationException.class)
    public void testEntriesAreUnmodifiable() {
        HourSlot slot = new HourSlot(1);
        slot.addEntry(entry(5));
        slot.getEntries().clear();
    }

    // ----- Schedule -----

    /** A schedule has 24 empty one-volunteer hours in order. */
    @Test
    public void testNewSchedule() {
        Schedule schedule = new Schedule();
        assertEquals("There should be 24 hours", 24, schedule.getSlots().size());
        for (int hour = 0; hour < 24; hour++) {
            assertEquals("Slot " + hour + " is out of order", hour, schedule.getSlots().get(hour).getHour());
        }
        assertFalse("A new schedule needs no backup", schedule.requiresBackup());
        assertEquals("A new schedule has no work", 0, schedule.getTotalScheduledMinutes());
    }

    /** getSlot() rejects hours outside the day. */
    @Test(expected = IllegalArgumentException.class)
    public void testGetSlotRejectsInvalidHour() {
        new Schedule().getSlot(-1);
    }

    /** addPlacements() puts each entry in its hour. */
    @Test
    public void testAddPlacements() {
        Schedule schedule = new Schedule();
        ScheduleEntry first = entry(20);
        ScheduleEntry second = entry(30);
        schedule.addPlacements(Arrays.asList(new Placement(19, first), new Placement(20, second)));
        assertSame("The first entry should be at 7 PM", first, schedule.getSlot(19).getEntries().get(0));
        assertSame("The second entry should be at 8 PM", second, schedule.getSlot(20).getEntries().get(0));
        assertEquals("All entries should be listed in hour order", Arrays.asList(first, second),
                schedule.getAllEntries());
        assertEquals("Total minutes should be 50", 50, schedule.getTotalScheduledMinutes());
    }

    /** addPlacements() rejects a null list. */
    @Test(expected = IllegalArgumentException.class)
    public void testAddPlacementsRejectsNull() {
        new Schedule().addPlacements(null);
    }

    /** addPlacements() rejects a list containing null. */
    @Test(expected = IllegalArgumentException.class)
    public void testAddPlacementsRejectsNullElement() {
        new Schedule().addPlacements(Collections.singletonList(null));
    }

    /** Backup hours are reported in hour order. */
    @Test
    public void testHoursRequiringBackup() {
        Schedule schedule = new Schedule();
        schedule.getSlot(22).requireBackup();
        schedule.getSlot(11).requireBackup();
        List<Integer> hours = schedule.getHoursRequiringBackup();
        assertEquals("Backup hours should be listed in order", Arrays.asList(11, 22), hours);
        assertTrue("The schedule should require backup", schedule.requiresBackup());
    }

    // ----- ScheduleEntry and Placement -----

    /** Entries format their label and quantity. */
    @Test
    public void testScheduleEntryLabels() {
        ScheduleEntry medical = new ScheduleEntry(source, "Eyedrops", "Loner", 0, 25);
        ScheduleEntry feeding = new ScheduleEntry(source, "Feed coyotes", "A, B", 2, 20);
        ScheduleEntry unnamed = new ScheduleEntry(source, "Prepare food", "", 0, 5);
        assertEquals("Label should include the animal", "Eyedrops (Loner)", medical.getLabel());
        assertEquals("Quantity 0 should show as '-'", "-", medical.getQuantityLabel());
        assertEquals("Quantity should show as a number", "2", feeding.getQuantityLabel());
        assertEquals("No names means no brackets", "Prepare food", unnamed.getLabel());
        assertSame("Source task should be kept", source, medical.getSource());
    }

    /** Entries must take some time. */
    @Test(expected = IllegalArgumentException.class)
    public void testScheduleEntryRejectsZeroMinutes() {
        new ScheduleEntry(source, "Eyedrops", "Loner", 0, 0);
    }

    /** Entries cannot have a negative quantity. */
    @Test(expected = IllegalArgumentException.class)
    public void testScheduleEntryRejectsNegativeQuantity() {
        new ScheduleEntry(source, "Eyedrops", "Loner", -1, 5);
    }

    /** Entries must come from a task. */
    @Test(expected = IllegalArgumentException.class)
    public void testScheduleEntryRejectsNullSource() {
        new ScheduleEntry(null, "Eyedrops", "Loner", 0, 5);
    }

    /** Placements store their hour and entry. */
    @Test
    public void testPlacement() {
        ScheduleEntry item = entry(5);
        Placement placement = new Placement(23, item);
        assertEquals("Hour was not stored", 23, placement.getHour());
        assertSame("Entry was not stored", item, placement.getEntry());
    }

    /** Placements reject invalid hours. */
    @Test(expected = IllegalArgumentException.class)
    public void testPlacementRejectsInvalidHour() {
        new Placement(24, entry(5));
    }

    /** Placements reject a missing entry. */
    @Test(expected = IllegalArgumentException.class)
    public void testPlacementRejectsNullEntry() {
        new Placement(3, null);
    }

    /**
     * Creates an entry of the given length.
     */
    private ScheduleEntry entry(int minutes) {
        return new ScheduleEntry(source, "Task", "Animal", 0, minutes);
    }
}
