package edu.ucalgary.oop;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

/**
 * Tests for {@link AnimalSpecies} and {@link ActivityPattern}: the care
 * requirements given in the design specifications and the conversion of
 * database values.
 *
 * @author Jung Park, assisted with Claude Opus 5.5
 * @version 1.0
 */
public class AnimalSpeciesTest {

    /** Each of the five database values maps to its species. */
    @Test
    public void testFromDatabaseValueForEverySpecies() {
        assertEquals("'coyote' should be COYOTE", AnimalSpecies.COYOTE, AnimalSpecies.fromDatabaseValue("coyote"));
        assertEquals("'fox' should be FOX", AnimalSpecies.FOX, AnimalSpecies.fromDatabaseValue("fox"));
        assertEquals("'porcupine' should be PORCUPINE", AnimalSpecies.PORCUPINE,
                AnimalSpecies.fromDatabaseValue("porcupine"));
        assertEquals("'raccoon' should be RACCOON", AnimalSpecies.RACCOON, AnimalSpecies.fromDatabaseValue("raccoon"));
        assertEquals("'beaver' should be BEAVER", AnimalSpecies.BEAVER, AnimalSpecies.fromDatabaseValue("beaver"));
    }

    /** Case and surrounding whitespace are ignored. */
    @Test
    public void testFromDatabaseValueNormalisesInput() {
        assertEquals("' Coyote ' should be COYOTE", AnimalSpecies.COYOTE, AnimalSpecies.fromDatabaseValue(" Coyote "));
        assertEquals("'FOX' should be FOX", AnimalSpecies.FOX, AnimalSpecies.fromDatabaseValue("FOX"));
    }

    /** An unsupported species is rejected. */
    @Test(expected = IllegalArgumentException.class)
    public void testFromDatabaseValueRejectsUnknownSpecies() {
        AnimalSpecies.fromDatabaseValue("wolf");
    }

    /** Plural forms are not valid database values. */
    @Test(expected = IllegalArgumentException.class)
    public void testFromDatabaseValueRejectsPlural() {
        AnimalSpecies.fromDatabaseValue("coyotes");
    }

    /** A missing species is rejected. */
    @Test(expected = IllegalArgumentException.class)
    public void testFromDatabaseValueRejectsNull() {
        AnimalSpecies.fromDatabaseValue(null);
    }

    /** Coyotes: crepuscular, 5 min each, 10 min prep, 5 min cage. */
    @Test
    public void testCoyoteRequirements() {
        assertSpecies(AnimalSpecies.COYOTE, ActivityPattern.CREPUSCULAR, 5, 10, 5);
    }

    /** Foxes: nocturnal, 5 min each, 5 min prep, 5 min cage. */
    @Test
    public void testFoxRequirements() {
        assertSpecies(AnimalSpecies.FOX, ActivityPattern.NOCTURNAL, 5, 5, 5);
    }

    /** Porcupines: crepuscular, 5 min each, no prep, 10 min cage. */
    @Test
    public void testPorcupineRequirements() {
        assertSpecies(AnimalSpecies.PORCUPINE, ActivityPattern.CREPUSCULAR, 5, 0, 10);
    }

    /** Raccoons: nocturnal, 5 min each, no prep, 5 min cage. */
    @Test
    public void testRaccoonRequirements() {
        assertSpecies(AnimalSpecies.RACCOON, ActivityPattern.NOCTURNAL, 5, 0, 5);
    }

    /** Beavers: diurnal, 5 min each, no prep, 5 min cage. */
    @Test
    public void testBeaverRequirements() {
        assertSpecies(AnimalSpecies.BEAVER, ActivityPattern.DIURNAL, 5, 0, 5);
    }

    /** Names used in schedules. */
    @Test
    public void testNames() {
        assertEquals("Singular name should be the database value", "fox", AnimalSpecies.FOX.getDisplayName());
        assertEquals("Plural of fox should be foxes", "foxes", AnimalSpecies.FOX.getPluralName());
        assertEquals("Plural of coyote should be coyotes", "coyotes", AnimalSpecies.COYOTE.getPluralName());
    }

    /** Feeding windows start at midnight, 8 AM and 7 PM and last 3 hours. */
    @Test
    public void testActivityPatternFeedingWindows() {
        assertEquals("Nocturnal feeding should start at midnight", 0,
                ActivityPattern.NOCTURNAL.getFeedingStartHour());
        assertEquals("Diurnal feeding should start at 8 AM", 8, ActivityPattern.DIURNAL.getFeedingStartHour());
        assertEquals("Crepuscular feeding should start at 7 PM", 19,
                ActivityPattern.CREPUSCULAR.getFeedingStartHour());
        assertEquals("Feeding windows should last 3 hours", 3, ActivityPattern.FEEDING_WINDOW_HOURS);
    }

    /**
     * Checks every requirement of one species.
     */
    private static void assertSpecies(AnimalSpecies species, ActivityPattern pattern, int feed, int prep,
                                      int clean) {
        assertEquals(species + " has the wrong activity pattern", pattern, species.getActivityPattern());
        assertEquals(species + " has the wrong feeding time per animal", feed, species.getFeedingMinutesPerAnimal());
        assertEquals(species + " has the wrong feeding preparation time", prep, species.getFeedingPrepMinutes());
        assertEquals(species + " has the wrong cage cleaning time", clean, species.getCageCleaningMinutes());
    }
}
