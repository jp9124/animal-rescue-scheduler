package edu.ucalgary.oop;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertSame;

import java.sql.SQLException;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.Test;

/**
 * Tests for {@link TreatmentDatabase} that do not need a running database:
 * constructor validation, start hour validation and the conversion of query
 * rows into objects (using a fake ResultSet). As the handout allows,
 * connection failures are not unit tested.
 *
 * @author Jung Park, assisted with Claude Opus 5.5
 * @version 1.0
 */
public class TreatmentDatabaseTest {

    /** The default constructor uses the course's default database. */
    @Test
    public void testDefaults() {
        TreatmentDatabase database = new TreatmentDatabase();
        assertEquals("Default URL expected", TreatmentDatabase.DEFAULT_URL, database.getUrl());
        assertEquals("Default user expected", TreatmentDatabase.DEFAULT_USERNAME, database.getUsername());
    }

    /** A blank URL is rejected. */
    @Test(expected = IllegalArgumentException.class)
    public void testConstructorRejectsBlankUrl() {
        new TreatmentDatabase(" ", "oop", "password");
    }

    /** A null password is rejected. */
    @Test(expected = IllegalArgumentException.class)
    public void testConstructorRejectsNullPassword() {
        new TreatmentDatabase("jdbc:mysql://localhost/EWR", "oop", null);
    }

    /** Valid start hour changes, including the boundaries 0 and 23, are accepted. */
    @Test
    public void testValidateStartHoursAcceptsBoundaries() {
        Map<Integer, Integer> changes = new HashMap<>();
        changes.put(1, 0);
        changes.put(2, 23);
        TreatmentDatabase.validateStartHours(changes);
    }

    /** A start hour of 24 is rejected before touching the database. */
    @Test(expected = IllegalArgumentException.class)
    public void testValidateStartHoursRejectsInvalidHour() {
        TreatmentDatabase.validateStartHours(Collections.singletonMap(1, 24));
    }

    /** A missing hour is rejected. */
    @Test(expected = IllegalArgumentException.class)
    public void testValidateStartHoursRejectsNullHour() {
        TreatmentDatabase.validateStartHours(Collections.singletonMap(1, null));
    }

    /** A missing map is rejected. */
    @Test(expected = IllegalArgumentException.class)
    public void testValidateStartHoursRejectsNullMap() {
        TreatmentDatabase.validateStartHours(null);
    }

    /** ANIMALS rows become animals, with species normalised. */
    @Test
    public void testReadAnimals() throws SQLException {
        List<Animal> animals = TreatmentDatabase.readAnimals(TestData.resultSet(Arrays.asList(
                row("AnimalID", 1, "AnimalNickname", "Loner", "AnimalSpecies", "coyote"),
                row("AnimalID", 6, "AnimalNickname", "Annie, Oliver and Mowgli", "AnimalSpecies", "fox"))));
        assertEquals("Two animals expected", 2, animals.size());
        assertEquals("Nickname should be read", "Loner", animals.get(0).getNickname());
        assertEquals("Species should be read", AnimalSpecies.FOX, animals.get(1).getSpecies());
        assertEquals("ID should be read", 6, animals.get(1).getAnimalId());
    }

    /** An unknown species in the database is reported. */
    @Test(expected = IllegalArgumentException.class)
    public void testReadAnimalsRejectsUnknownSpecies() throws SQLException {
        TreatmentDatabase.readAnimals(TestData.resultSet(Collections.singletonList(
                row("AnimalID", 1, "AnimalNickname", "Wolfie", "AnimalSpecies", "wolf"))));
    }

    /** TASKS rows become tasks keyed by ID. */
    @Test
    public void testReadTasks() throws SQLException {
        Map<Integer, Task> tasks = TreatmentDatabase.readTasks(TestData.resultSet(Collections.singletonList(
                row("TaskID", 8, "Description", "Eyedrops", "Duration", 25, "MaxWindow", 1))));
        assertEquals("One task expected", 1, tasks.size());
        assertEquals("Duration should be read", 25, tasks.get(8).getDurationMinutes());
        assertEquals("Window should be read", 1, tasks.get(8).getMaxWindowHours());
    }

    /** TREATMENTS rows are linked to their animal and task. */
    @Test
    public void testReadTreatments() throws SQLException {
        Animal loner = new Animal(1, "Loner", AnimalSpecies.COYOTE);
        Task eyedrops = new Task(8, "Eyedrops", 25, 1);
        List<Treatment> treatments = TreatmentDatabase.readTreatments(
                TestData.resultSet(Collections.singletonList(
                        row("TreatmentID", 13, "AnimalID", 1, "TaskID", 8, "StartHour", 22))),
                Collections.singletonMap(1, loner), Collections.singletonMap(8, eyedrops));
        assertEquals("One treatment expected", 1, treatments.size());
        assertSame("The animal should be linked", loner, treatments.get(0).getAnimal());
        assertSame("The task should be linked", eyedrops, treatments.get(0).getTask());
        assertEquals("Start hour should be read", 22, treatments.get(0).getStartHour());
    }

    /** A treatment for an animal that does not exist is reported. */
    @Test(expected = SQLException.class)
    public void testReadTreatmentsRejectsUnknownAnimal() throws SQLException {
        TreatmentDatabase.readTreatments(TestData.resultSet(Collections.singletonList(
                row("TreatmentID", 13, "AnimalID", 99, "TaskID", 8, "StartHour", 22))),
                Collections.emptyMap(), Collections.singletonMap(8, new Task(8, "Eyedrops", 25, 1)));
    }

    /** indexById() maps every animal by ID. */
    @Test
    public void testIndexById() {
        List<Animal> animals = TestData.sampleAnimals();
        Map<Integer, Animal> index = TreatmentDatabase.indexById(animals);
        assertEquals("Every animal should be indexed", 15, index.size());
        assertEquals("ID 7 should be Slinky", "Slinky", index.get(7).getNickname());
    }

    /** loadTreatments() needs the animals first. */
    @Test(expected = IllegalArgumentException.class)
    public void testLoadTreatmentsRejectsNullAnimals() throws SQLException {
        new TreatmentDatabase().loadTreatments(null);
    }

    /**
     * Builds a row from alternating column names and values.
     */
    private static Map<String, Object> row(Object... namesAndValues) {
        Map<String, Object> row = new HashMap<>();
        for (int i = 0; i < namesAndValues.length; i += 2) {
            row.put((String) namesAndValues[i], namesAndValues[i + 1]);
        }
        return row;
    }
}
