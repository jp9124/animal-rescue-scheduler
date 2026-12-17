package edu.ucalgary.oop;

import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;

/**
 * A row of tiles giving the headline numbers for a day: time spent working,
 * time free, and how many hours are full, empty or need the backup volunteer.
 *
 * @author Jung Park, assisted with Claude Opus 5.5
 * @version 1.0
 * @since 1.0
 */
public class DaySummaryPanel extends JPanel {
    private static final long serialVersionUID = 1L;

    private final JLabel work = createValueLabel();
    private final JLabel free = createValueLabel();
    private final JLabel full = createValueLabel();
    private final JLabel empty = createValueLabel();
    private final JLabel backup = createValueLabel();

    /**
     * Creates the tiles with no numbers in them.
     */
    public DaySummaryPanel() {
        super(new GridLayout(1, 0, 10, 0));
        setOpaque(false);
        addTile("Work scheduled", work);
        addTile("Free time", free);
        addTile("Full hours", full);
        addTile("Empty hours", empty);
        addTile("Backup hours", backup);
    }

    /**
     * Shows the numbers for a schedule.
     *
     * @param schedule the schedule; must not be null
     * @throws IllegalArgumentException if the schedule is null
     */
    public void showSchedule(Schedule schedule) {
        if (schedule == null) {
            throw new IllegalArgumentException("A schedule is required.");
        }
        work.setText(ScheduleTimeline.formatDuration(schedule.getTotalScheduledMinutes()));
        free.setText(ScheduleTimeline.formatDuration(schedule.getTotalAvailableMinutes()));
        full.setText(String.valueOf(schedule.countFullHours()));
        empty.setText(String.valueOf(schedule.countEmptyHours()));
        backup.setText(String.valueOf(schedule.getHoursRequiringBackup().size()));
    }

    private static JLabel createValueLabel() {
        return Theme.createLabel(" ", Font.BOLD, 7f, Theme.INK);
    }

    private void addTile(String name, JLabel value) {
        JPanel tile = new JPanel(new GridLayout(0, 1, 0, 0));
        tile.setBackground(Theme.SURFACE);
        tile.setBorder(Theme.cardBorder(8, 14));
        tile.add(Theme.createLabel(name, Font.PLAIN, 0f, Theme.SECONDARY_INK));
        tile.add(value);
        add(tile);
    }
}
