package edu.ucalgary.oop;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.sql.SQLException;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.junit.Test;

/**
 * Tests for the user interface logic that can run without a display:
 * {@link TreatmentTableModel} (editing start hours safely), the message
 * helpers in {@link SchedulerGUI}, and command line handling in
 * {@link EWRScheduler}.
 *
 * @author Jung Park, assisted with Claude Opus 5.5
 * @version 1.0
 */
public class UserInterfaceTest {

    private final Animal loner = new Animal(1, "Loner", AnimalSpecies.COYOTE);
    private final Animal gatekeeper = new Animal(10, "Gatekeeper", AnimalSpecies.PORCUPINE);
    private final Treatment eyedrops = new Treatment(13, loner, new Task(8, "Eyedrops", 25, 1), 22);
    private final Treatment vitamin = new Treatment(24, gatekeeper, new Task(6, "Give vitamin injection", 5, 5), 23);
    private final TreatmentTableModel model =
            new TreatmentTableModel(Arrays.asList(eyedrops, vitamin), Collections.singleton(13));

    // ----- TreatmentTableModel -----

    /** The table has one row per treatment and six columns. */
    @Test
    public void testTableShape() {
        assertEquals("One row per treatment", 2, model.getRowCount());
        assertEquals("Six columns", 6, model.getColumnCount());
        assertEquals("Last column should be the start hour", "Start hour",
                model.getColumnName(TreatmentTableModel.START_HOUR_COLUMN));
    }

    /** Only the start hour can be edited, limiting opportunities for mistakes. */
    @Test
    public void testOnlyStartHourEditable() {
        for (int column = 0; column < model.getColumnCount(); column++) {
            assertEquals("Only the start hour column should be editable",
                    column == TreatmentTableModel.START_HOUR_COLUMN, model.isCellEditable(0, column));
        }
    }

    /** Cells show the treatment's details. */
    @Test
    public void testCellValues() {
        assertEquals("Animal column", "Loner", model.getValueAt(0, TreatmentTableModel.ANIMAL_COLUMN));
        assertEquals("Species column", "coyote", model.getValueAt(0, TreatmentTableModel.SPECIES_COLUMN));
        assertEquals("Treatment column", "Eyedrops", model.getValueAt(0, TreatmentTableModel.TREATMENT_COLUMN));
        assertEquals("Minutes column", 25, model.getValueAt(0, TreatmentTableModel.MINUTES_COLUMN));
        assertEquals("Start hour column", "10 PM", model.getValueAt(0, TreatmentTableModel.START_HOUR_COLUMN));
    }

    /** Allowed hours are described for fixed and flexible treatments, wrapping past midnight. */
    @Test
    public void testDescribeAllowedHours() {
        assertEquals("A 1 hour window is exact", "Exactly 10 PM", model.describeAllowedHours(0));
        assertEquals("A 5 hour window from 11 PM ends at 3 AM", "11 PM to 3 AM", model.describeAllowedHours(1));
    }

    /** Choosing a new hour records a change without touching the treatment. */
    @Test
    public void testSetValueRecordsChange() {
        model.setValueAt("9 PM", 0, TreatmentTableModel.START_HOUR_COLUMN);
        assertTrue("The row should be marked as changed", model.isChanged(0));
        assertEquals("The new hour should be shown", 21, model.getStartHour(0));
        assertEquals("The window should move with the hour", "Exactly 9 PM", model.describeAllowedHours(0));
        assertEquals("The change should be reported", Collections.singletonMap(13, 21), model.getChangedStartHours());
        assertEquals("The original treatment should be unchanged", 22, eyedrops.getStartHour());
    }

    /** Typed input is normalised. */
    @Test
    public void testSetValueNormalisesInput() {
        model.setValueAt(" 21 ", 0, TreatmentTableModel.START_HOUR_COLUMN);
        assertEquals("'21' should mean 9 PM", 21, model.getStartHour(0));
    }

    /** Changing back to the original hour removes the change. */
    @Test
    public void testSettingOriginalHourClearsChange() {
        model.setStartHour(0, 21);
        model.setStartHour(0, 22);
        assertFalse("The row should no longer be changed", model.isChanged(0));
        assertTrue("No changes should remain", model.getChangedStartHours().isEmpty());
    }

    /** Unrecognisable input is ignored, keeping the previous hour. */
    @Test
    public void testSetValueIgnoresInvalidInput() {
        model.setValueAt("tomorrow", 0, TreatmentTableModel.START_HOUR_COLUMN);
        assertEquals("The hour should be unchanged", 22, model.getStartHour(0));
        assertFalse("No change should be recorded", model.isChanged(0));
    }

    /** Edits to read-only columns are ignored. */
    @Test
    public void testSetValueIgnoresOtherColumns() {
        model.setValueAt("9 PM", 0, TreatmentTableModel.ANIMAL_COLUMN);
        assertFalse("No change should be recorded", model.isChanged(0));
    }

    /** An invalid hour is rejected by setStartHour(). */
    @Test(expected = IllegalArgumentException.class)
    public void testSetStartHourRejectsInvalidHour() {
        model.setStartHour(0, 24);
    }

    /** Changes are described for the confirmation dialog. */
    @Test
    public void testDescribeChanges() {
        model.setStartHour(1, 0);
        List<String> changes = model.describeChanges();
        assertEquals("One change expected", 1, changes.size());
        assertEquals("The change should show old and new hours",
                "Give vitamin injection (Gatekeeper): 11 PM -> 12 AM", changes.get(0));
    }

    /** Treatments involved in a conflict are highlighted. */
    @Test
    public void testHighlighting() {
        assertTrue("Treatment 13 was passed as highlighted", model.isHighlighted(0));
        assertFalse("Treatment 24 was not highlighted", model.isHighlighted(1));
    }

    /** The model needs treatments. */
    @Test(expected = IllegalArgumentException.class)
    public void testModelRejectsNullTreatments() {
        new TreatmentTableModel(null, Collections.emptySet());
    }

    /** The model needs a (possibly empty) highlight set. */
    @Test(expected = IllegalArgumentException.class)
    public void testModelRejectsNullHighlights() {
        new TreatmentTableModel(Collections.emptyList(), null);
    }

    // ----- SchedulerGUI helpers -----

    /** A missing JDBC driver gets a specific explanation. */
    @Test
    public void testDescribeMissingDriver() {
        String message = SchedulerGUI.describeDatabaseProblem(new SQLException("No suitable driver found"));
        assertTrue("The message should mention the driver", message.contains("driver"));
        assertTrue("The message should say how to fix it", message.contains("class path"));
    }

    /** Other database errors explain what to check and include the details. */
    @Test
    public void testDescribeOtherDatabaseProblem() {
        String message = SchedulerGUI.describeDatabaseProblem(new SQLException("Access denied"));
        assertTrue("The details should be included", message.contains("Access denied"));
        assertTrue("The message should say what to check", message.contains("MySQL server is running"));
    }

    /** The backup request names the hour and the end of the shift, wrapping at midnight. */
    @Test
    public void testDescribeBackupRequest() {
        String message = SchedulerGUI.describeBackupRequest(23);
        assertTrue("The hour should be named", message.contains("from 11 PM to 12 AM"));
    }

    /** Treatment IDs are collected for highlighting. */
    @Test
    public void testTreatmentIdsOf() {
        Set<Integer> ids = SchedulerGUI.treatmentIdsOf(Arrays.asList(eyedrops, vitamin));
        assertEquals("Both IDs should be collected", Set.of(13, 24), ids);
    }

    // ----- EWRScheduler -----

    /** With no arguments the default database is used. */
    @Test
    public void testCreateDatabaseWithDefaults() {
        assertEquals("Default URL expected", TreatmentDatabase.DEFAULT_URL,
                EWRScheduler.createDatabase(new String[0]).getUrl());
    }

    /** Three arguments give the URL, user and password. */
    @Test
    public void testCreateDatabaseFromArguments() {
        TreatmentDatabase database = EWRScheduler.createDatabase(
                new String[] {"jdbc:mysql://example/EWR", "sara", "secret"});
        assertEquals("URL should come from the arguments", "jdbc:mysql://example/EWR", database.getUrl());
        assertEquals("User should come from the arguments", "sara", database.getUsername());
    }

    /** Changes map is immutable so callers cannot corrupt the model. */
    @Test(expected = UnsupportedOperationException.class)
    public void testChangedStartHoursUnmodifiable() {
        Map<Integer, Integer> changes = model.getChangedStartHours();
        changes.put(1, 1);
    }
}
