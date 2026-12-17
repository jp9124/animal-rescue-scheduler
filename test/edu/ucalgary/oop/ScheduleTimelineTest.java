package edu.ucalgary.oop;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.awt.Rectangle;
import java.awt.event.MouseEvent;
import java.util.List;
import org.junit.Before;
import org.junit.Test;

/**
 * Tests for {@link ScheduleTimeline}: its time summaries, block layout and
 * tooltips. None of them need a display.
 *
 * @author Jung Park, assisted with Claude Opus 5.5
 * @version 1.0
 */
public class ScheduleTimelineTest {

    private final Schedule schedule = new Schedule();
    private final ScheduleTimeline timeline = new ScheduleTimeline();

    /** Uses 60 minutes at 9 AM (40 + 20) and 15 minutes at 10 AM. */
    @Before
    public void setUp() {
        add(9, "Loner", 40);
        add(9, "Biter", 20);
        add(10, "R&B <3", 15);
        timeline.setSize(960, 700);
        timeline.setSchedule(schedule);
    }

    private void add(int hour, String nickname, int minutes) {
        schedule.addPlacements(List.of(
                new Placement(hour, TestData.medical(nickname, minutes, hour, 1).createEntry())));
    }

    private String tooltipAt(int x, int y) {
        return timeline.getToolTipText(
                new MouseEvent(timeline, MouseEvent.MOUSE_MOVED, 0, 0, x, y, 0, false));
    }

    /** Durations are written in hours and minutes. */
    @Test
    public void testFormatDuration() {
        assertEquals("0 min", ScheduleTimeline.formatDuration(0));
        assertEquals("45 min", ScheduleTimeline.formatDuration(45));
        assertEquals("2 h", ScheduleTimeline.formatDuration(120));
        assertEquals("1 h 5 min", ScheduleTimeline.formatDuration(65));
    }

    /** A negative duration is rejected. */
    @Test(expected = IllegalArgumentException.class)
    public void testFormatDurationRejectsNegative() {
        ScheduleTimeline.formatDuration(-1);
    }

    /** The summary adds up work, free time, full hours and empty hours. */
    @Test
    public void testDescribeDay() {
        assertEquals("Work: 1 h 15 min   |   Free: 22 h 45 min   |   Full hours: 1   |   Empty hours: 22",
                ScheduleTimeline.describeDay(schedule));
    }

    /** The summary needs a schedule. */
    @Test(expected = IllegalArgumentException.class)
    public void testDescribeDayRejectsNull() {
        ScheduleTimeline.describeDay(null);
    }

    /** Each hour says how much time is left and whether the backup is needed. */
    @Test
    public void testDescribeSlot() {
        assertEquals("Full", ScheduleTimeline.describeSlot(schedule.getSlot(9)));
        assertEquals("45 min free", ScheduleTimeline.describeSlot(schedule.getSlot(10)));
        schedule.getSlot(9).requireBackup();
        assertEquals("Backup needed, 60 min free", ScheduleTimeline.describeSlot(schedule.getSlot(9)));
    }

    /** Blocks are as wide as their minutes and follow one another without overlapping. */
    @Test
    public void testBlockBounds() {
        Rectangle first = timeline.blockBounds(9, 0);
        Rectangle second = timeline.blockBounds(9, 1);
        assertEquals("40 minutes should be twice as wide as 20", 2.0, (double) first.width / second.width, 0.05);
        assertTrue("The second block should start after the first", second.x >= first.x + first.width);
    }

    /** When the backup volunteer is needed the axis doubles, so blocks are at most half as wide. */
    @Test
    public void testBackupDoublesAxis() {
        int before = timeline.blockBounds(9, 0).width;
        schedule.getSlot(9).requireBackup();
        double ratio = (double) timeline.blockBounds(9, 0).width / before;
        assertTrue("Blocks should be about half as wide, less room for the note", ratio > 0.4 && ratio <= 0.5);
    }

    /** Pointing at a block names it, and names from the database are escaped. */
    @Test
    public void testTooltipDescribesEntry() {
        Rectangle block = timeline.blockBounds(10, 0);
        String tooltip = tooltipAt(block.x + 1, block.y + 1);
        assertTrue("The animal should be named safely", tooltip.contains("R&amp;B &lt;3"));
        assertTrue("The time should be given", tooltip.contains("10 AM, 15 min"));
    }

    /** Pointing at free time says how much there is; outside the rows there is no tooltip. */
    @Test
    public void testTooltipElsewhere() {
        Rectangle block = timeline.blockBounds(10, 0);
        assertEquals("10 AM: 45 min free", tooltipAt(block.x + block.width + 50, block.y + 1));
        assertNull("The header has no tooltip", tooltipAt(block.x, 0));
        timeline.setSchedule(null);
        assertNull("An empty timeline has no tooltip", tooltipAt(block.x, block.y));
    }

    /** The schedule counts its free minutes and its full and empty hours. */
    @Test
    public void testScheduleTotals() {
        assertEquals("24 hours less 75 minutes", 24 * 60 - 75, schedule.getTotalAvailableMinutes());
        assertEquals("Only 9 AM is full", 1, schedule.countFullHours());
        assertEquals("All but 9 AM and 10 AM are empty", 22, schedule.countEmptyHours());
    }

    /** The summary tiles need a schedule. */
    @Test(expected = IllegalArgumentException.class)
    public void testSummaryRejectsNull() {
        new DaySummaryPanel().showSchedule(null);
    }
}
