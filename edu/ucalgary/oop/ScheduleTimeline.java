package edu.ucalgary.oop;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.MouseEvent;
import java.util.List;
import javax.swing.JPanel;

/**
 * Draws a {@link Schedule} as a timeline so that busy and free hours can be
 * seen at a glance. Each hour is one row. Every entry is a block whose width
 * is the minutes it takes and whose colour is its {@link TaskCategory}; the
 * grey remainder of the row is time still free. Hours worked with the backup
 * volunteer hold 120 minutes of work and are labelled. Pointing at a block
 * shows its full details.
 *
 * @author Jung Park, assisted with Claude Opus 5.5
 * @version 1.0
 * @since 1.0
 */
public class ScheduleTimeline extends JPanel {
    private static final long serialVersionUID = 1L;

    /** Shown before a schedule has been generated, or when none was possible. */
    public static final String NO_SCHEDULE_TEXT = "No schedule to show yet.";

    private static final Color SURFACE = Theme.SURFACE;
    private static final Color INK = Theme.INK;
    private static final Color SECONDARY_INK = Theme.SECONDARY_INK;
    private static final Color FREE_TIME = new Color(0xEFEFEF);
    /** Checked for colour-blind safety as a set; validate again before changing any of them. */
    private static final Color MEDICAL_COLOUR = new Color(0x257DE0);
    private static final Color FEEDING_COLOUR = new Color(0xF47230);
    private static final Color CLEANING_COLOUR = new Color(0x00B894);

    private static final Font PLAIN = new Font(Font.SANS_SERIF, Font.PLAIN, 12);
    private static final Font BOLD = PLAIN.deriveFont(Font.BOLD);

    private static final int HEADER_HEIGHT = 66;
    private static final int ROW_HEIGHT = 24;
    private static final int BAR_HEIGHT = 18;
    private static final int BOTTOM_MARGIN = 10;
    private static final int PLOT_LEFT = 64;
    private static final int NOTE_WIDTH = 100;
    private static final int BACKUP_NOTE_WIDTH = 190;
    private static final int PREFERRED_WIDTH = 960;
    private static final int GAP = 2;
    private static final int LABEL_PADDING = 5;
    private static final int TICK_MINUTES = 15;

    private transient Schedule schedule;

    /**
     * Creates an empty timeline.
     */
    public ScheduleTimeline() {
        setPreferredSize(new Dimension(PREFERRED_WIDTH,
                HEADER_HEIGHT + Hours.HOURS_PER_DAY * ROW_HEIGHT + BOTTOM_MARGIN));
        setToolTipText(""); // Registers for tooltips; the text comes from getToolTipText(MouseEvent).
    }

    /**
     * Changes the schedule being drawn.
     *
     * @param schedule the schedule, or null to clear the timeline
     */
    public void setSchedule(Schedule schedule) {
        this.schedule = schedule;
        getAccessibleContext().setAccessibleDescription(
                schedule == null ? NO_SCHEDULE_TEXT : describeDay(schedule));
        repaint();
    }

    /**
     * Summarises how the day's time is used.
     *
     * @param schedule the schedule; must not be null
     * @return e.g. "Work: 10 h 5 min   |   Free: 13 h 55 min   |   Full hours: 7   |   Empty hours: 6"
     * @throws IllegalArgumentException if the schedule is null
     */
    public static String describeDay(Schedule schedule) {
        if (schedule == null) {
            throw new IllegalArgumentException("A schedule is required.");
        }
        return "Work: " + formatDuration(schedule.getTotalScheduledMinutes()) + "   |   Free: "
                + formatDuration(schedule.getTotalAvailableMinutes()) + "   |   Full hours: "
                + schedule.countFullHours() + "   |   Empty hours: " + schedule.countEmptyHours();
    }

    /**
     * @param minutes a number of minutes; must not be negative
     * @return the duration for people, e.g. "45 min", "2 h" or "1 h 5 min"
     * @throws IllegalArgumentException if minutes is negative
     */
    public static String formatDuration(int minutes) {
        if (minutes < 0) {
            throw new IllegalArgumentException("A duration cannot be negative.");
        }
        int hours = minutes / 60;
        int rest = minutes % 60;
        if (hours == 0) {
            return rest + " min";
        }
        return rest == 0 ? hours + " h" : hours + " h " + rest + " min";
    }

    /**
     * @param slot the hour; must not be null
     * @return how much of the hour is left, and whether the backup volunteer is needed
     */
    public static String describeSlot(HourSlot slot) {
        int available = slot.getAvailableMinutes();
        String free = available == 0 ? "Full" : available + " min free";
        return slot.isBackupRequired() ? "Backup needed, " + (available == 0 ? "full" : free) : free;
    }

    /**
     * Finds where an entry's block is drawn at the component's current size.
     *
     * @param hour  the hour (0-23)
     * @param index the position of the entry within the hour
     * @return the bounds of the block
     * @throws IllegalStateException if there is no schedule
     */
    Rectangle blockBounds(int hour, int index) {
        if (schedule == null) {
            throw new IllegalStateException(NO_SCHEDULE_TEXT);
        }
        List<ScheduleEntry> entries = schedule.getSlot(hour).getEntries();
        int start = 0;
        for (ScheduleEntry earlier : entries.subList(0, index)) {
            start += earlier.getMinutes();
        }
        return barBounds(hour, start, start + entries.get(index).getMinutes());
    }

    /** Shows the details of the block, or the free time in the hour, under the mouse. */
    @Override
    public String getToolTipText(MouseEvent event) {
        int hour = Math.floorDiv(event.getY() - HEADER_HEIGHT, ROW_HEIGHT);
        if (schedule == null || !Hours.isValid(hour)) {
            return null;
        }
        HourSlot slot = schedule.getSlot(hour);
        List<ScheduleEntry> entries = slot.getEntries();
        for (int i = 0; i < entries.size(); i++) {
            Rectangle block = blockBounds(hour, i);
            if (event.getX() >= block.x && event.getX() < block.x + block.width + GAP) {
                ScheduleEntry entry = entries.get(i);
                return "<html><b>" + escapeHtml(entry.getLabel()) + "</b><br>" + Hours.format(hour) + ", "
                        + entry.getMinutes() + " min, " + nameOf(entry.getSource().getCategory()) + "</html>";
            }
        }
        return Hours.format(hour) + ": " + describeSlot(slot);
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        Graphics2D g = (Graphics2D) graphics.create();
        try {
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g.setColor(SURFACE);
            g.fillRect(0, 0, getWidth(), getHeight());
            if (schedule == null) {
                drawText(g, NO_SCHEDULE_TEXT, PLAIN, SECONDARY_INK, LABEL_PADDING * 2, 24);
                return;
            }
            paintHeader(g);
            if (schedule.requiresBackup()) {
                paintOneVolunteerLine(g); // Drawn first so it never crosses the text in a block.
            }
            for (HourSlot slot : schedule.getSlots()) {
                paintRow(g, slot);
            }
        } finally {
            g.dispose();
        }
    }

    /**
     * Draws the colour legend and the minutes axis.
     */
    private void paintHeader(Graphics2D g) {
        int x = LABEL_PADDING * 2;
        for (TaskCategory category : TaskCategory.values()) {
            x = paintLegendItem(g, colourOf(category), nameOf(category), x);
        }
        paintLegendItem(g, FREE_TIME, "Free time", x);
        g.setFont(PLAIN);
        for (int minute = 0; minute <= axisMinutes(); minute += TICK_MINUTES) {
            String label = minute == axisMinutes() ? minute + " min" : String.valueOf(minute);
            int width = g.getFontMetrics().stringWidth(String.valueOf(minute));
            drawText(g, label, PLAIN, SECONDARY_INK, xOf(minute) - width / 2, HEADER_HEIGHT - 8);
        }
    }

    /**
     * Draws one legend swatch and its name.
     *
     * @return where the next legend item starts
     */
    private static int paintLegendItem(Graphics2D g, Color colour, String name, int x) {
        g.setColor(colour);
        g.fillRoundRect(x, 11, 12, 12, 4, 4);
        drawText(g, name, PLAIN, INK, x + 18, 22);
        return x + 18 + g.getFontMetrics(PLAIN).stringWidth(name) + 20;
    }

    /**
     * Draws one hour: its label, free time, entries and remaining minutes.
     */
    private void paintRow(Graphics2D g, HourSlot slot) {
        int hour = slot.getHour();
        Rectangle whole = barBounds(hour, 0, slot.getCapacityMinutes());
        int baseline = whole.y + (BAR_HEIGHT + g.getFontMetrics(PLAIN).getAscent()) / 2 - 1;
        String label = Hours.format(hour);
        drawText(g, label, PLAIN, INK,
                PLOT_LEFT - 10 - g.getFontMetrics(PLAIN).stringWidth(label), baseline);
        if (slot.getAvailableMinutes() > 0) {
            fillBlock(g, barBounds(hour, slot.getUsedMinutes(), slot.getCapacityMinutes()), FREE_TIME);
        }
        List<ScheduleEntry> entries = slot.getEntries();
        for (int i = 0; i < entries.size(); i++) {
            paintEntry(g, entries.get(i), blockBounds(hour, i), baseline);
        }
        drawText(g, describeSlot(slot), slot.isBackupRequired() ? BOLD : PLAIN,
                slot.isBackupRequired() ? INK : SECONDARY_INK, xOf(axisMinutes()) + 12, baseline);
    }

    /**
     * Draws one entry, with the longest of its labels that fits inside it.
     */
    private static void paintEntry(Graphics2D g, ScheduleEntry entry, Rectangle block, int baseline) {
        TaskCategory category = entry.getSource().getCategory();
        fillBlock(g, block, colourOf(category));
        FontMetrics metrics = g.getFontMetrics(PLAIN);
        for (String label : new String[] {entry.getLabel(), entry.getDescription(), entry.getAnimalNames()}) {
            if (metrics.stringWidth(label) <= block.width - 2 * LABEL_PADDING) {
                drawText(g, label, PLAIN, category == TaskCategory.MEDICAL ? Color.WHITE : INK,
                        block.x + LABEL_PADDING, baseline);
                return;
            }
        }
    }

    /**
     * Marks where one volunteer's hour ends on days when the axis runs to 120 minutes.
     */
    private void paintOneVolunteerLine(Graphics2D g) {
        int x = xOf(HourSlot.MINUTES_PER_VOLUNTEER) - GAP / 2;
        g.setColor(SECONDARY_INK);
        g.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10f,
                new float[] {6f, 4f}, 0f));
        g.drawLine(x, HEADER_HEIGHT, x, HEADER_HEIGHT + Hours.HOURS_PER_DAY * ROW_HEIGHT);
        String label = "One volunteer: " + HourSlot.MINUTES_PER_VOLUNTEER + " min";
        drawText(g, label, PLAIN, SECONDARY_INK,
                x - g.getFontMetrics(PLAIN).stringWidth(label) / 2, HEADER_HEIGHT - 24);
    }

    private static void fillBlock(Graphics2D g, Rectangle block, Color colour) {
        g.setColor(colour);
        g.fillRoundRect(block.x, block.y, block.width, block.height, 6, 6);
    }

    private static void drawText(Graphics2D g, String text, Font font, Color colour, int x, int baseline) {
        g.setFont(font);
        g.setColor(colour);
        g.drawString(text, x, baseline);
    }

    /** @return the bounds of a span of minutes within an hour's row, less the gap that separates blocks */
    private Rectangle barBounds(int hour, int fromMinute, int toMinute) {
        int x = xOf(fromMinute);
        return new Rectangle(x, HEADER_HEIGHT + hour * ROW_HEIGHT + (ROW_HEIGHT - BAR_HEIGHT) / 2,
                Math.max(1, xOf(toMinute) - x - GAP), BAR_HEIGHT);
    }

    private int xOf(int minute) {
        int noteWidth = schedule.requiresBackup() ? BACKUP_NOTE_WIDTH : NOTE_WIDTH;
        int plotWidth = Math.max(axisMinutes(), getWidth() - PLOT_LEFT - noteWidth);
        return PLOT_LEFT + minute * plotWidth / axisMinutes();
    }

    /** @return the minutes the axis covers: 60, or 120 when any hour needs the backup volunteer */
    private int axisMinutes() {
        return schedule.requiresBackup() ? 2 * HourSlot.MINUTES_PER_VOLUNTEER : HourSlot.MINUTES_PER_VOLUNTEER;
    }

    private static Color colourOf(TaskCategory category) {
        switch (category) {
            case MEDICAL:
                return MEDICAL_COLOUR;
            case FEEDING:
                return FEEDING_COLOUR;
            default:
                return CLEANING_COLOUR;
        }
    }

    private static String nameOf(TaskCategory category) {
        switch (category) {
            case MEDICAL:
                return "Vet treatment";
            case FEEDING:
                return "Feeding";
            default:
                return "Cage cleaning";
        }
    }

    private static String escapeHtml(String text) {
        return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}
