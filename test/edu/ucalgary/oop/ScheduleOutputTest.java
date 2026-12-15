package edu.ucalgary.oop;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

/**
 * Tests for schedule output: {@link ScheduleFormatter} (required content,
 * alignment and backup marking) and {@link ScheduleWriter} (file names,
 * writing and failure).
 *
 * @author Jung Park, assisted with Claude Opus 5.5
 * @version 1.0
 */
public class ScheduleOutputTest {

    private static final LocalDate DATE = LocalDate.of(2023, 4, 7);

    /** Creates temporary folders that are deleted after each test. */
    @Rule
    public TemporaryFolder folder = new TemporaryFolder();

    private final ScheduleFormatter formatter = new ScheduleFormatter();

    // ----- ScheduleFormatter -----

    /** The output has a title, the date and the column headings. */
    @Test
    public void testFormatIncludesHeading() {
        String text = formatter.format(new Schedule(), DATE);
        assertTrue("The title should be shown", text.startsWith(ScheduleFormatter.TITLE));
        assertTrue("The date should be shown", text.contains("Friday, April 7, 2023"));
        for (String heading : new String[] {"Time", "Task", "Qty", "Time spent", "Time available"}) {
            assertTrue("The heading '" + heading + "' should be shown", text.contains(heading));
        }
    }

    /** Every hour of the day appears, including empty ones. */
    @Test
    public void testFormatListsEveryHour() {
        String text = formatter.format(new Schedule(), DATE);
        for (int hour = 0; hour < 24; hour++) {
            assertTrue(Hours.format(hour) + " should be listed", text.contains(Hours.format(hour) + " "));
        }
        assertTrue("Empty hours should say so", text.contains(ScheduleFormatter.NO_TASKS_TEXT));
        assertTrue("With no backup, the summary should say so", text.contains("No backup volunteer is required."));
    }

    /** Time available counts down within an hour; the time label appears only on the first row. */
    @Test
    public void testFormatSlotCountsDown() {
        Schedule schedule = new Schedule();
        schedule.addPlacements(TestData.medical("Slinky", 20, 19, 1).planPlacement(schedule));
        schedule.addPlacements(TestData.medical("Kits", 30, 19, 1).planPlacement(schedule));
        String[] rows = formatter.formatSlot(schedule.getSlot(19), 30).split(System.lineSeparator());
        assertEquals("Two rows expected", 2, rows.length);
        assertTrue("First row should show 7 PM", rows[0].startsWith("7 PM"));
        assertTrue("First row should show 40 minutes left", rows[0].trim().endsWith("40"));
        assertTrue("Second row should not repeat the time", rows[1].startsWith("    "));
        assertTrue("Second row should show 10 minutes left", rows[1].trim().endsWith("10"));
        assertTrue("Medical tasks should show '-' for quantity", rows[0].contains("|   - |"));
    }

    /** Hours needing backup are marked and listed in the summary. */
    @Test
    public void testFormatMarksBackupHours() {
        Schedule schedule = new Schedule();
        schedule.getSlot(11).requireBackup();
        String text = formatter.format(schedule, DATE);
        assertTrue("11 AM should be marked with an asterisk", text.contains("11 AM *"));
        assertTrue("The summary should list 11 AM",
                text.contains(ScheduleFormatter.BACKUP_MARKER + " Backup volunteer required at: 11 AM"));
        assertFalse("10 AM should not be marked", text.contains("10 AM *"));
    }

    /** The backup summary lists several hours with commas. */
    @Test
    public void testBackupSummaryWithSeveralHours() {
        Schedule schedule = new Schedule();
        schedule.getSlot(22).requireBackup();
        schedule.getSlot(11).requireBackup();
        assertEquals("Both hours should be listed in order",
                "* Backup volunteer required at: 11 AM, 10 PM" + System.lineSeparator(),
                formatter.formatBackupSummary(schedule));
    }

    /** The Task column widens to fit long labels but never shrinks below its minimum. */
    @Test
    public void testTaskColumnWidth() {
        Schedule schedule = new Schedule();
        assertEquals("An empty schedule uses the minimum width", 30, formatter.calculateTaskColumnWidth(schedule));
        List<Animal> coyotes = TestData.animals("VeryLongCoyoteName", AnimalSpecies.COYOTE, 3);
        FeedingTask feeding = new FeedingTask(AnimalSpecies.COYOTE, coyotes);
        schedule.addPlacements(feeding.planPlacement(schedule));
        assertEquals("The column should fit the longest label", feeding.getLabel().length(),
                formatter.calculateTaskColumnWidth(schedule));
    }

    /** Formatting needs a schedule. */
    @Test(expected = IllegalArgumentException.class)
    public void testFormatRejectsNullSchedule() {
        formatter.format(null, DATE);
    }

    /** Formatting needs a date. */
    @Test(expected = IllegalArgumentException.class)
    public void testFormatRejectsNullDate() {
        formatter.format(new Schedule(), null);
    }

    // ----- ScheduleWriter -----

    /** Files are named after the day of the schedule. */
    @Test
    public void testDefaultFileName() {
        assertEquals("File name should include the date", "schedule_2023-04-07.txt",
                ScheduleWriter.defaultFileName(DATE));
    }

    /** A file name needs a date. */
    @Test(expected = IllegalArgumentException.class)
    public void testDefaultFileNameRejectsNull() {
        ScheduleWriter.defaultFileName(null);
    }

    /** The schedule text is written to the file exactly. */
    @Test
    public void testWriteCreatesFile() throws IOException {
        Path file = folder.getRoot().toPath().resolve("schedule.txt");
        String text = formatter.format(new Schedule(), DATE);
        ScheduleWriter.write(text, file);
        assertEquals("The file should contain the schedule", text,
                new String(Files.readAllBytes(file), StandardCharsets.UTF_8));
    }

    /** Writing again replaces the previous schedule. */
    @Test
    public void testWriteReplacesExistingFile() throws IOException {
        Path file = folder.newFile("schedule.txt").toPath();
        ScheduleWriter.write("old schedule that is longer", file);
        ScheduleWriter.write("new", file);
        assertEquals("Only the new schedule should remain", "new",
                new String(Files.readAllBytes(file), StandardCharsets.UTF_8));
    }

    /** Writing into a folder that does not exist fails with an IOException. */
    @Test(expected = IOException.class)
    public void testWriteToMissingFolderThrows() throws IOException {
        ScheduleWriter.write("text", folder.getRoot().toPath().resolve("missing").resolve("schedule.txt"));
    }

    /** Writing needs text. */
    @Test(expected = IllegalArgumentException.class)
    public void testWriteRejectsNullText() throws IOException {
        ScheduleWriter.write(null, folder.getRoot().toPath().resolve("schedule.txt"));
    }

    /** Writing needs a file. */
    @Test(expected = IllegalArgumentException.class)
    public void testWriteRejectsNullFile() throws IOException {
        ScheduleWriter.write("text", null);
    }
}
