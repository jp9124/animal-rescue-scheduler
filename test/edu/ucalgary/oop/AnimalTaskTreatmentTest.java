package edu.ucalgary.oop;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/**
 * Tests for the database records {@link Animal}, {@link Task} and
 * {@link Treatment}: construction, validation and boundary values.
 *
 * @author Jung Park, assisted with Claude Opus 5.5
 * @version 1.0
 */
public class AnimalTaskTreatmentTest {

    private final Animal slinky = new Animal(7, "Slinky", AnimalSpecies.FOX);
    private final Task rebandage = new Task(2, "Rebandage leg wound", 20, 1);

    // ----- Animal -----

    /** The constructor stores every value; the nickname is trimmed. */
    @Test
    public void testAnimalConstructorAndGetters() {
        Animal animal = new Animal(1, "  Loner ", AnimalSpecies.COYOTE);
        assertEquals("Animal ID was not stored", 1, animal.getAnimalId());
        assertEquals("Nickname should be trimmed", "Loner", animal.getNickname());
        assertEquals("Species was not stored", AnimalSpecies.COYOTE, animal.getSpecies());
        assertEquals("toString should give nickname and species", "Loner (coyote)", animal.toString());
    }

    /** An animal ID of zero is rejected. */
    @Test(expected = IllegalArgumentException.class)
    public void testAnimalRejectsZeroId() {
        new Animal(0, "Loner", AnimalSpecies.COYOTE);
    }

    /** A blank nickname is rejected. */
    @Test(expected = IllegalArgumentException.class)
    public void testAnimalRejectsBlankNickname() {
        new Animal(1, " ", AnimalSpecies.COYOTE);
    }

    /** A null nickname is rejected. */
    @Test(expected = IllegalArgumentException.class)
    public void testAnimalRejectsNullNickname() {
        new Animal(1, null, AnimalSpecies.COYOTE);
    }

    /** A null species is rejected. */
    @Test(expected = IllegalArgumentException.class)
    public void testAnimalRejectsNullSpecies() {
        new Animal(1, "Loner", null);
    }

    // ----- Task -----

    /** The constructor stores every value. */
    @Test
    public void testTaskConstructorAndGetters() {
        assertEquals("Task ID was not stored", 2, rebandage.getTaskId());
        assertEquals("Description was not stored", "Rebandage leg wound", rebandage.getDescription());
        assertEquals("Duration was not stored", 20, rebandage.getDurationMinutes());
        assertEquals("Window was not stored", 1, rebandage.getMaxWindowHours());
    }

    /** Windows of 1 and 24 hours are the boundaries and are accepted. */
    @Test
    public void testTaskAcceptsWindowBoundaries() {
        assertEquals("A 1 hour window should be accepted", 1, new Task(1, "A", 5, 1).getMaxWindowHours());
        assertEquals("A 24 hour window should be accepted", 24, new Task(1, "A", 5, 24).getMaxWindowHours());
    }

    /** A zero hour window is rejected. */
    @Test(expected = IllegalArgumentException.class)
    public void testTaskRejectsZeroWindow() {
        new Task(1, "Eyedrops", 25, 0);
    }

    /** A window longer than a day is rejected. */
    @Test(expected = IllegalArgumentException.class)
    public void testTaskRejects25HourWindow() {
        new Task(1, "Eyedrops", 25, 25);
    }

    /** A task must take at least a minute. */
    @Test(expected = IllegalArgumentException.class)
    public void testTaskRejectsZeroDuration() {
        new Task(1, "Eyedrops", 0, 1);
    }

    /** A task needs a description. */
    @Test(expected = IllegalArgumentException.class)
    public void testTaskRejectsBlankDescription() {
        new Task(1, "", 5, 1);
    }

    /** A task ID must be positive. */
    @Test(expected = IllegalArgumentException.class)
    public void testTaskRejectsNegativeId() {
        new Task(-3, "Eyedrops", 25, 1);
    }

    /** Tasks mentioning feeding (in any case) are recognised as feedings. */
    @Test
    public void testIsFeedingTask() {
        assertTrue("'Kit feeding' should be a feeding task", new Task(1, "Kit feeding", 30, 2).isFeedingTask());
        assertTrue("'FEED orphans' should be a feeding task", new Task(1, "FEED orphans", 30, 2).isFeedingTask());
        assertFalse("'Eyedrops' should not be a feeding task", new Task(1, "Eyedrops", 25, 1).isFeedingTask());
    }

    // ----- Treatment -----

    /** The constructor stores every value and builds a readable label. */
    @Test
    public void testTreatmentConstructorAndGetters() {
        Treatment treatment = new Treatment(19, slinky, rebandage, 19);
        assertEquals("Treatment ID was not stored", 19, treatment.getTreatmentId());
        assertSame("Animal was not stored", slinky, treatment.getAnimal());
        assertSame("Task was not stored", rebandage, treatment.getTask());
        assertEquals("Start hour was not stored", 19, treatment.getStartHour());
        assertEquals("Label should be task (animal)", "Rebandage leg wound (Slinky)", treatment.getLabel());
    }

    /** Start hours 0 and 23 are the boundaries and are accepted. */
    @Test
    public void testTreatmentAcceptsHourBoundaries() {
        assertEquals("Midnight should be accepted", 0, new Treatment(1, slinky, rebandage, 0).getStartHour());
        assertEquals("11 PM should be accepted", 23, new Treatment(1, slinky, rebandage, 23).getStartHour());
    }

    /** A start hour of 24 is rejected. */
    @Test(expected = IllegalArgumentException.class)
    public void testTreatmentRejectsHour24() {
        new Treatment(1, slinky, rebandage, 24);
    }

    /** A negative start hour is rejected. */
    @Test(expected = IllegalArgumentException.class)
    public void testTreatmentRejectsNegativeHour() {
        new Treatment(1, slinky, rebandage, -1);
    }

    /** A treatment needs an animal. */
    @Test(expected = IllegalArgumentException.class)
    public void testTreatmentRejectsNullAnimal() {
        new Treatment(1, null, rebandage, 5);
    }

    /** A treatment needs a task. */
    @Test(expected = IllegalArgumentException.class)
    public void testTreatmentRejectsNullTask() {
        new Treatment(1, slinky, null, 5);
    }

    /** withStartHour() returns a changed copy and leaves the original alone (no side effects). */
    @Test
    public void testWithStartHourReturnsCopy() {
        Treatment original = new Treatment(19, slinky, rebandage, 19);
        Treatment moved = original.withStartHour(20);
        assertNotSame("A new object should be returned", original, moved);
        assertEquals("The copy should have the new hour", 20, moved.getStartHour());
        assertEquals("The copy should keep the ID", 19, moved.getTreatmentId());
        assertEquals("The original should be unchanged", 19, original.getStartHour());
    }

    /** withStartHour() validates the new hour. */
    @Test(expected = IllegalArgumentException.class)
    public void testWithStartHourRejectsInvalidHour() {
        new Treatment(19, slinky, rebandage, 19).withStartHour(30);
    }
}
