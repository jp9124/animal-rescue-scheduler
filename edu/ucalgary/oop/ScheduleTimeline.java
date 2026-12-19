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
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JPanel;

/**
 * Draws a {@link Schedule} as a 0-60 minute timeline so that busy and free
 * hours can be seen at a glance. Normal hours occupy one row. Hours requiring
 * the backup volunteer expand into a highlighted dual-lane band (Main and
 * Backup, 60 minutes each) so both volunteers' parallel work is shown without
 * shrinking the rest of the day. Pointing at a block shows its full details.
 *
 * @author Jung Park, assisted with Claude Opus 5.5
 * @version 1.2
 * @since 1.0
 */
public class ScheduleTimeline extends JPanel {
    private static final long serialVersionUID = 1L;

    /** Shown before a schedule has been generated, or when none was possible. */
    public static final String NO_SCHEDULE_TEXT = "No schedule to show yet.";

    private static final Font PLAIN = new Font(Font.SANS_SERIF, Font.PLAIN, 12);
    private static final Font BOLD = PLAIN.deriveFont(Font.BOLD);
    private static final Font PILL_PLAIN = new Font(Font.SANS_SERIF, Font.PLAIN, 11);
    private static final Font PILL_BOLD = PILL_PLAIN.deriveFont(Font.BOLD);

    private static final int HEADER_HEIGHT = 60;
    private static final int ROW_HEIGHT = 26;
    private static final int BAR_HEIGHT = 20;
    private static final int BAND_OUTER_MARGIN = 4;
    private static final int BAND_INNER_PAD = 5;
    private static final int LANE_GAP = 2;
    private static final int BACKUP_ROW_HEIGHT =
            2 * ROW_HEIGHT + LANE_GAP + 2 * BAND_INNER_PAD + 2 * BAND_OUTER_MARGIN;
    private static final int BOTTOM_MARGIN = 12;

    private static final int NORMAL_PLOT_LEFT = 64;
    private static final int BACKUP_PLOT_LEFT = 116;
    private static final int NORMAL_NOTE_WIDTH = 116;
    private static final int BACKUP_NOTE_WIDTH = 144;
    private static final int PREFERRED_WIDTH = 960;
    private static final int BAND_SIDE_MARGIN = 6;
    private static final int BAND_ACCENT_WIDTH = 4;
    private static final int BAND_ARC = 10;
    private static final int GAP = 2;
    private static final int LABEL_PADDING = 6;
    private static final int PILL_HORIZONTAL_PAD = 8;
    private static final int PILL_HEIGHT = 18;
    private static final int LANE_TAG_HEIGHT = 16;
    private static final int LANE_TAG_PAD = 6;
    private static final int TICK_MINUTES = 15;

    private transient Schedule schedule;

    /**
     * Creates an empty timeline.
     */
    public ScheduleTimeline() {
        updatePreferredSize();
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
        updatePreferredSize();
        revalidate();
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
     * Finds where an entry's primary block is drawn at the component's current size.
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
        HourSlot slot = schedule.getSlot(hour);
        for (BlockSpan span : layoutSlot(slot)) {
            if (span.entryIndex == index) {
                return barBounds(hour, span.lane, span.startMinute, span.startMinute + span.minutes);
            }
        }
        throw new IndexOutOfBoundsException("No entry at index " + index + " in hour " + hour);
    }

    /** Shows the details of the block, or the free time in the hour, under the mouse. */
    @Override
    public String getToolTipText(MouseEvent event) {
        if (schedule == null) {
            return null;
        }
        int hour = hourAt(event.getY());
        if (!Hours.isValid(hour)) {
            return null;
        }
        HourSlot slot = schedule.getSlot(hour);
        for (BlockSpan span : layoutSlot(slot)) {
            Rectangle block = barBounds(hour, span.lane, span.startMinute, span.startMinute + span.minutes);
            if (event.getX() >= block.x && event.getX() < block.x + block.width + GAP
                    && event.getY() >= block.y && event.getY() <= block.y + block.height) {
                String hourLabel = slot.isBackupRequired()
                        ? Hours.format(hour) + (span.lane == 0 ? " (Main volunteer)" : " (Backup volunteer)")
                        : Hours.format(hour);
                return "<html><b>" + escapeHtml(span.entry.getLabel()) + "</b><br>" + hourLabel + ", "
                        + span.entry.getMinutes() + " min, "
                        + nameOf(span.entry.getSource().getCategory()) + "</html>";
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
            g.setColor(Theme.surface());
            g.fillRect(0, 0, getWidth(), getHeight());
            if (schedule == null) {
                drawText(g, NO_SCHEDULE_TEXT, PLAIN, Theme.secondaryInk(), LABEL_PADDING * 2, 24);
                return;
            }
            paintHeader(g);
            paintGridLines(g);
            for (HourSlot slot : schedule.getSlots()) {
                if (slot.isBackupRequired()) {
                    paintBackupRow(g, slot);
                } else {
                    paintNormalRow(g, slot);
                }
            }
        } finally {
            g.dispose();
        }
    }

    /**
     * Draws the colour legend and the 0-60 minute axis.
     */
    private void paintHeader(Graphics2D g) {
        int x = LABEL_PADDING * 2;
        for (TaskCategory category : TaskCategory.values()) {
            x = paintLegendItem(g, Theme.taskBackground(category), nameOf(category), x, false);
        }
        paintLegendItem(g, Theme.freeTime(), "Free time", x, true);
        g.setFont(PLAIN);
        for (int minute = 0; minute <= HourSlot.MINUTES_PER_VOLUNTEER; minute += TICK_MINUTES) {
            String label = minute == HourSlot.MINUTES_PER_VOLUNTEER ? minute + " min" : String.valueOf(minute);
            int width = g.getFontMetrics().stringWidth(String.valueOf(minute));
            drawText(g, label, PLAIN, Theme.secondaryInk(), xOf(minute) - width / 2, HEADER_HEIGHT - 8);
        }
    }

    /**
     * Draws faint vertical 15-minute guide lines behind the hour rows.
     */
    private void paintGridLines(Graphics2D g) {
        int top = HEADER_HEIGHT;
        int bottom = totalContentHeight() - BOTTOM_MARGIN;
        g.setColor(Theme.gridLine());
        g.setStroke(new BasicStroke(1f));
        for (int minute = 0; minute <= HourSlot.MINUTES_PER_VOLUNTEER; minute += TICK_MINUTES) {
            int x = xOf(minute);
            g.drawLine(x, top, x, bottom);
        }
    }

    /**
     * Draws one legend swatch and its name.
     *
     * @return where the next legend item starts
     */
    private static int paintLegendItem(Graphics2D g, Color colour, String name, int x, boolean outline) {
        g.setColor(colour);
        g.fillRoundRect(x, 11, 12, 12, 4, 4);
        if (outline) {
            g.setColor(Theme.line());
            g.drawRoundRect(x, 11, 12, 12, 4, 4);
        }
        drawText(g, name, PLAIN, Theme.ink(), x + 18, 22);
        return x + 18 + g.getFontMetrics(PLAIN).stringWidth(name) + 20;
    }

    /**
     * Draws a standard single-volunteer hour row.
     */
    private void paintNormalRow(Graphics2D g, HourSlot slot) {
        int hour = slot.getHour();
        Rectangle whole = barBounds(hour, 0, 0, HourSlot.MINUTES_PER_VOLUNTEER);
        int baseline = textBaseline(g, whole.y);
        String label = Hours.format(hour);
        drawText(g, label, PLAIN, Theme.ink(),
                plotLeft() - 10 - g.getFontMetrics(PLAIN).stringWidth(label), baseline);
        if (slot.getAvailableMinutes() > 0) {
            fillBlock(g, barBounds(hour, 0, slot.getUsedMinutes(), HourSlot.MINUTES_PER_VOLUNTEER), Theme.freeTime());
        }
        for (BlockSpan span : layoutSlot(slot)) {
            paintSpan(g, span, barBounds(hour, 0, span.startMinute, span.startMinute + span.minutes), baseline);
        }
        boolean isFull = slot.getAvailableMinutes() == 0;
        paintPill(g, describeSlot(slot), isFull ? PILL_BOLD : PILL_PLAIN,
                isFull ? Theme.pillFullBackground() : Theme.pillFreeBackground(),
                isFull ? Theme.pillFullForeground() : Theme.pillFreeForeground(),
                xOf(HourSlot.MINUTES_PER_VOLUNTEER) + 10, whole.y + (BAR_HEIGHT - PILL_HEIGHT) / 2);
    }

    /**
     * Draws a backup hour as a softly highlighted two-lane band (Main + Backup, 0-60 min each).
     */
    private void paintBackupRow(Graphics2D g, HourSlot slot) {
        int hour = slot.getHour();
        int bandY = rowTop(hour) + BAND_OUTER_MARGIN;
        int bandH = BACKUP_ROW_HEIGHT - 2 * BAND_OUTER_MARGIN;
        int bandW = Math.max(1, getWidth() - 2 * BAND_SIDE_MARGIN);
        RoundRectangle2D bandShape = new RoundRectangle2D.Double(
                BAND_SIDE_MARGIN + 0.5, bandY + 0.5, bandW - 1.0, bandH - 1.0, BAND_ARC, BAND_ARC);

        g.setColor(Theme.backupBandBackground());
        g.fill(bandShape);
        Graphics2D clipped = (Graphics2D) g.create();
        try {
            clipped.setClip(bandShape);
            clipped.setColor(Theme.backupBandAccent());
            clipped.fillRect(BAND_SIDE_MARGIN, bandY, BAND_ACCENT_WIDTH, bandH);
            // Redraw subtle 15-min guides inside the tinted band.
            clipped.setColor(Theme.backupBandBorder());
            clipped.setStroke(new BasicStroke(0.75f));
            for (int minute = 0; minute <= HourSlot.MINUTES_PER_VOLUNTEER; minute += TICK_MINUTES) {
                int gx = xOf(minute);
                clipped.drawLine(gx, bandY, gx, bandY + bandH);
            }
        } finally {
            clipped.dispose();
        }
        g.setColor(Theme.backupBandBorder());
        g.setStroke(new BasicStroke(1f));
        g.draw(bandShape);

        List<BlockSpan> spans = layoutSlot(slot);
        int[] laneUsed = new int[2];
        for (BlockSpan span : spans) {
            laneUsed[span.lane] = Math.max(laneUsed[span.lane], span.startMinute + span.minutes);
        }

        // Lane 0 (Main) & Lane 1 (Backup) labels and free-time tracks.
        Rectangle mainWhole = barBounds(hour, 0, 0, HourSlot.MINUTES_PER_VOLUNTEER);
        Rectangle backupWhole = barBounds(hour, 1, 0, HourSlot.MINUTES_PER_VOLUNTEER);
        int mainBaseline = textBaseline(g, mainWhole.y);
        int backupBaseline = textBaseline(g, backupWhole.y);

        int mainTagW = paintLaneTag(g, "Main", Theme.pillFullBackground(), Theme.pillFullForeground(),
                plotLeft() - 10, mainWhole.y + (BAR_HEIGHT - LANE_TAG_HEIGHT) / 2);
        String hourLabel = Hours.format(hour);
        drawText(g, hourLabel, BOLD, Theme.ink(),
                plotLeft() - 10 - mainTagW - 6 - g.getFontMetrics(BOLD).stringWidth(hourLabel), mainBaseline);

        paintLaneTag(g, "Backup", Theme.pillBackupBackground(), Theme.pillBackupForeground(),
                plotLeft() - 10, backupWhole.y + (BAR_HEIGHT - LANE_TAG_HEIGHT) / 2);

        for (int lane = 0; lane < 2; lane++) {
            if (laneUsed[lane] < HourSlot.MINUTES_PER_VOLUNTEER) {
                fillBlock(g, barBounds(hour, lane, laneUsed[lane], HourSlot.MINUTES_PER_VOLUNTEER), Theme.freeTime());
            }
        }

        for (BlockSpan span : spans) {
            Rectangle rect = barBounds(hour, span.lane, span.startMinute, span.startMinute + span.minutes);
            paintSpan(g, span, rect, span.lane == 0 ? mainBaseline : backupBaseline);
        }

        int noteX = xOf(HourSlot.MINUTES_PER_VOLUNTEER) + 10;
        String totalWorkNote = "Backup \u00b7 " + slot.getUsedMinutes() + " min";
        paintPill(g, totalWorkNote, PILL_BOLD, Theme.pillBackupBackground(), Theme.pillBackupForeground(),
                noteX, mainWhole.y + (BAR_HEIGHT - PILL_HEIGHT) / 2);

        int available = slot.getAvailableMinutes();
        String freeNote = available == 0 ? "Both full" : available + " min free";
        drawText(g, freeNote, PLAIN, Theme.secondaryInk(), noteX + 4, backupBaseline);
    }

    /**
     * Draws a compact right-aligned lane tag ("Main" or "Backup") ending at {@code rightEdge}.
     *
     * @return the width of the drawn tag
     */
    private static int paintLaneTag(Graphics2D g, String text, Color bg, Color fg, int rightEdge, int y) {
        FontMetrics metrics = g.getFontMetrics(PILL_BOLD);
        int width = metrics.stringWidth(text) + 2 * LANE_TAG_PAD;
        int x = rightEdge - width;
        g.setColor(bg);
        g.fillRoundRect(x, y, width, LANE_TAG_HEIGHT, 6, 6);
        int baseline = y + (LANE_TAG_HEIGHT + metrics.getAscent() - metrics.getDescent()) / 2;
        drawText(g, text, PILL_BOLD, fg, x + LANE_TAG_PAD, baseline);
        return width;
    }

    /**
     * Draws a rounded status pill badge.
     */
    private static void paintPill(Graphics2D g, String text, Font font, Color bg, Color fg, int x, int y) {
        FontMetrics metrics = g.getFontMetrics(font);
        int width = metrics.stringWidth(text) + 2 * PILL_HORIZONTAL_PAD;
        g.setColor(bg);
        g.fillRoundRect(x, y, width, PILL_HEIGHT, PILL_HEIGHT, PILL_HEIGHT);
        int baseline = y + (PILL_HEIGHT + metrics.getAscent() - metrics.getDescent()) / 2;
        drawText(g, text, font, fg, x + PILL_HORIZONTAL_PAD, baseline);
    }

    /**
     * Draws one task block with the longest label that fits inside it.
     */
    private static void paintSpan(Graphics2D g, BlockSpan span, Rectangle block, int baseline) {
        TaskCategory category = span.entry.getSource().getCategory();
        fillBlock(g, block, Theme.taskBackground(category));
        FontMetrics metrics = g.getFontMetrics(PLAIN);
        for (String label : new String[] {span.entry.getLabel(), span.entry.getDescription(),
                span.entry.getAnimalNames()}) {
            if (metrics.stringWidth(label) <= block.width - 2 * LABEL_PADDING) {
                drawText(g, label, PLAIN, Theme.taskForeground(category), block.x + LABEL_PADDING, baseline);
                return;
            }
        }
    }

    /**
     * Partitions a slot's entries into one lane (normal hour) or two 60-minute
     * lanes (backup hour). Prefers assigning whole tasks without splitting; falls
     * back to wrapping across the 60-minute mark only if no whole-task 2-bin split
     * exists (for example, three 40-minute tasks).
     */
    static List<BlockSpan> layoutSlot(HourSlot slot) {
        List<ScheduleEntry> entries = slot.getEntries();
        List<BlockSpan> spans = new ArrayList<>();
        if (!slot.isBackupRequired()) {
            int start = 0;
            for (int i = 0; i < entries.size(); i++) {
                ScheduleEntry entry = entries.get(i);
                spans.add(new BlockSpan(entry, i, 0, start, entry.getMinutes()));
                start += entry.getMinutes();
            }
            return spans;
        }

        int cap = HourSlot.MINUTES_PER_VOLUNTEER;
        boolean[] inMain = findWholeTaskPartition(entries, cap);
        if (inMain != null) {
            int mainStart = 0;
            int backupStart = 0;
            for (int i = 0; i < entries.size(); i++) {
                ScheduleEntry entry = entries.get(i);
                if (inMain[i]) {
                    spans.add(new BlockSpan(entry, i, 0, mainStart, entry.getMinutes()));
                    mainStart += entry.getMinutes();
                } else {
                    spans.add(new BlockSpan(entry, i, 1, backupStart, entry.getMinutes()));
                    backupStart += entry.getMinutes();
                }
            }
            return spans;
        }

        // Unpartitionable whole-task set (e.g. 40 + 40 + 40 = 120): wrap cleanly at 60 min.
        int cursor = 0;
        for (int i = 0; i < entries.size(); i++) {
            ScheduleEntry entry = entries.get(i);
            int remaining = entry.getMinutes();
            while (remaining > 0) {
                int lane = cursor < cap ? 0 : 1;
                int offset = cursor - lane * cap;
                int chunk = Math.min(remaining, cap - offset);
                spans.add(new BlockSpan(entry, i, lane, offset, chunk));
                cursor += chunk;
                remaining -= chunk;
            }
        }
        return spans;
    }

    /**
     * Finds a subset of entries assigned to the Main lane so both Main and Backup
     * stay within {@code cap} minutes. Tries preserving entry order first, then
     * falls back to exact subset-sum dynamic programming.
     *
     * @return boolean mask of entries in Main, or null if no whole-task partition exists
     */
    private static boolean[] findWholeTaskPartition(List<ScheduleEntry> entries, int cap) {
        int n = entries.size();
        int total = 0;
        for (ScheduleEntry entry : entries) {
            total += entry.getMinutes();
        }
        if (total > 2 * cap) {
            return null;
        }
        // 1. Greedy in original order (fills Main first while keeping remainder <= cap).
        boolean[] greedy = new boolean[n];
        int mainSum = 0;
        for (int i = 0; i < n; i++) {
            int minutes = entries.get(i).getMinutes();
            if (mainSum + minutes <= cap) {
                greedy[i] = true;
                mainSum += minutes;
            }
        }
        if (total - mainSum <= cap) {
            return greedy;
        }

        // 2. Subset-sum DP: find any subset summing to [total - cap, cap].
        int minMain = Math.max(0, total - cap);
        boolean[][] dp = new boolean[n + 1][cap + 1];
        dp[0][0] = true;
        for (int i = 1; i <= n; i++) {
            int w = entries.get(i - 1).getMinutes();
            for (int s = 0; s <= cap; s++) {
                dp[i][s] = dp[i - 1][s] || (s >= w && dp[i - 1][s - w]);
            }
        }
        int best = -1;
        for (int s = cap; s >= minMain; s--) {
            if (dp[n][s]) {
                best = s;
                break;
            }
        }
        if (best < 0) {
            return null;
        }
        boolean[] chosen = new boolean[n];
        int s = best;
        for (int i = n; i >= 1; i--) {
            int w = entries.get(i - 1).getMinutes();
            if (s >= w && dp[i - 1][s - w]) {
                chosen[i - 1] = true;
                s -= w;
            }
        }
        return chosen;
    }

    private void updatePreferredSize() {
        setPreferredSize(new Dimension(PREFERRED_WIDTH, totalContentHeight()));
    }

    private int totalContentHeight() {
        int height = HEADER_HEIGHT + BOTTOM_MARGIN;
        if (schedule == null) {
            return height + Hours.HOURS_PER_DAY * ROW_HEIGHT;
        }
        for (HourSlot slot : schedule.getSlots()) {
            height += slot.isBackupRequired() ? BACKUP_ROW_HEIGHT : ROW_HEIGHT;
        }
        return height;
    }

    private int rowTop(int hour) {
        int y = HEADER_HEIGHT;
        for (int h = 0; h < hour; h++) {
            y += (schedule != null && schedule.getSlot(h).isBackupRequired()) ? BACKUP_ROW_HEIGHT : ROW_HEIGHT;
        }
        return y;
    }

    private int hourAt(int y) {
        if (y < HEADER_HEIGHT || schedule == null) {
            return -1;
        }
        int top = HEADER_HEIGHT;
        for (int h = 0; h < Hours.HOURS_PER_DAY; h++) {
            int height = schedule.getSlot(h).isBackupRequired() ? BACKUP_ROW_HEIGHT : ROW_HEIGHT;
            if (y < top + height) {
                return h;
            }
            top += height;
        }
        return -1;
    }

    private int laneBarY(int hour, int lane) {
        int top = rowTop(hour);
        if (schedule != null && schedule.getSlot(hour).isBackupRequired()) {
            int firstLaneTop = top + BAND_OUTER_MARGIN + BAND_INNER_PAD;
            int laneTop = firstLaneTop + lane * (ROW_HEIGHT + LANE_GAP);
            return laneTop + (ROW_HEIGHT - BAR_HEIGHT) / 2;
        }
        return top + (ROW_HEIGHT - BAR_HEIGHT) / 2;
    }

    private Rectangle barBounds(int hour, int lane, int fromMinute, int toMinute) {
        int x = xOf(fromMinute);
        return new Rectangle(x, laneBarY(hour, lane),
                Math.max(1, xOf(toMinute) - x - GAP), BAR_HEIGHT);
    }

    private int plotLeft() {
        return (schedule != null && schedule.requiresBackup()) ? BACKUP_PLOT_LEFT : NORMAL_PLOT_LEFT;
    }

    private int noteWidth() {
        return (schedule != null && schedule.requiresBackup()) ? BACKUP_NOTE_WIDTH : NORMAL_NOTE_WIDTH;
    }

    private int xOf(int minute) {
        int left = plotLeft();
        int plotWidth = Math.max(HourSlot.MINUTES_PER_VOLUNTEER, getWidth() - left - noteWidth());
        return left + minute * plotWidth / HourSlot.MINUTES_PER_VOLUNTEER;
    }

    private static int textBaseline(Graphics2D g, int barY) {
        return barY + (BAR_HEIGHT + g.getFontMetrics(PLAIN).getAscent()) / 2 - 1;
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

    /** A rendered segment of a {@link ScheduleEntry} placed in lane 0 (Main) or lane 1 (Backup). */
    static final class BlockSpan {
        final ScheduleEntry entry;
        final int entryIndex;
        final int lane;
        final int startMinute;
        final int minutes;

        BlockSpan(ScheduleEntry entry, int entryIndex, int lane, int startMinute, int minutes) {
            this.entry = entry;
            this.entryIndex = entryIndex;
            this.lane = lane;
            this.startMinute = startMinute;
            this.minutes = minutes;
        }
    }
}
