package edu.ucalgary.oop;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Font;
import java.awt.GraphicsEnvironment;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.Rectangle;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTextArea;

/**
 * Main window of the EWR volunteer scheduler. From here the volunteer
 * scheduler generates tomorrow's schedule, which is shown on screen and saved
 * to a text file; confirms that the backup volunteer has been called for each
 * hour that needs one; and, when no schedule is possible, changes treatment
 * start hours on the advice of the staff vet before trying again.
 *
 * @author Jung Park, assisted with Claude Opus 5.5
 * @version 1.0
 * @since 1.0
 */
public class SchedulerGUI extends JFrame {
    private static final long serialVersionUID = 1L;

    /** Title of the main window. */
    public static final String WINDOW_TITLE = "Example Wildlife Rescue - Volunteer Scheduler";

    private static final String INSTRUCTIONS = "<html><div style='width:430px'>"
            + "<p><b>1. Generate.</b> Click <b>Generate Tomorrow's Schedule</b>. The schedule is built from the "
            + "vet's treatments in the database, plus feeding and cage cleaning, and saved to a text file.</p><br>"
            + "<p><b>2. Call the backup volunteer if needed.</b> You will be asked to confirm that you have "
            + "called them for each hour.</p><br>"
            + "<p><b>3. Resolve conflicts.</b> If no schedule is possible, speak with the staff vet, then use "
            + "<b>Edit Treatment Start Hours</b> to enter the new start hours. A new schedule is generated "
            + "automatically.</p></div></html>";
    private static final String WELCOME_CARD = "welcome";
    private static final String RESULTS_CARD = "results";
    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("EEEE, MMMM d, yyyy", Locale.CANADA);
    private static final String EMPTY_SCHEDULE_TEXT = "No schedule has been generated yet.";
    private static final int TIMELINE_TAB = 0;
    private static final int DETAILS_TAB = 1;

    private final transient TreatmentDatabase database;
    private final JTextArea scheduleArea = new JTextArea(EMPTY_SCHEDULE_TEXT, 30, 110);
    private final ScheduleTimeline timeline = new ScheduleTimeline();
    private final JTabbedPane scheduleViews = new JTabbedPane();
    private final DaySummaryPanel summary = new DaySummaryPanel();
    private final JPanel views = new JPanel(new CardLayout());
    private final JLabel dateLabel = Theme.createLabel("Planning for "
            + LocalDate.now().plusDays(1).format(DATE_FORMAT), Font.PLAIN, 1f, Theme.SECONDARY_INK);
    private final JLabel statusLabel = Theme.createLabel("Ready.", Font.PLAIN, 0f, Theme.SECONDARY_INK);
    private boolean scheduleSaved;

    /**
     * @param database where treatments are read from and saved to; must not be null
     * @throws IllegalArgumentException if the database is null
     */
    public SchedulerGUI(TreatmentDatabase database) {
        super(WINDOW_TITLE);
        if (database == null) {
            throw new IllegalArgumentException("The scheduler needs a database.");
        }
        this.database = database;
        setContentPane(createContent());
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent event) {
                requestExit();
            }
        });
        pack();
        Rectangle screen = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        setSize(Math.min(getWidth(), screen.width), Math.min(getHeight(), screen.height));
        setLocationRelativeTo(null);
    }

    /**
     * Lays out the header, the welcome or results view, and the footer.
     */
    private JPanel createContent() {
        JPanel content = new JPanel(new BorderLayout(0, 14));
        content.setBackground(Theme.PAGE);
        content.setBorder(BorderFactory.createEmptyBorder(16, 20, 12, 20));
        content.add(createHeader(), BorderLayout.NORTH);
        views.setOpaque(false);
        views.add(createWelcome(), WELCOME_CARD);
        views.add(createResults(), RESULTS_CARD);
        content.add(views, BorderLayout.CENTER);
        content.add(createFooter(), BorderLayout.SOUTH);
        return content;
    }

    /**
     * Creates the title, the date being planned and the main buttons.
     */
    private JPanel createHeader() {
        JPanel titles = new JPanel(new GridLayout(0, 1));
        titles.setOpaque(false);
        titles.add(Theme.createLabel("Daily Volunteer Schedule", Font.BOLD, 9f, Theme.INK));
        titles.add(dateLabel);
        JComponent buttons = Theme.createButtonRow(
                Theme.createButton("Edit Treatment Start Hours", false,
                        () -> editTreatments(Collections.emptySet())),
                Theme.createButton("Generate Tomorrow's Schedule", true, this::generateSchedule));
        JPanel header = new JPanel(new BorderLayout(20, 0));
        header.setOpaque(false);
        header.add(titles, BorderLayout.WEST);
        header.add(buttons, BorderLayout.EAST);
        return header;
    }

    /**
     * Creates the instructions shown until the first schedule is generated.
     */
    private static JPanel createWelcome() {
        JPanel steps = new JPanel(new BorderLayout(0, 16));
        steps.setOpaque(false);
        steps.add(Theme.createLabel("How it works", Font.BOLD, 5f, Theme.INK), BorderLayout.NORTH);
        steps.add(new JLabel(INSTRUCTIONS), BorderLayout.CENTER);
        JPanel welcome = new JPanel(new GridBagLayout());
        welcome.setBackground(Theme.SURFACE);
        welcome.setBorder(Theme.cardBorder(20, 20));
        welcome.add(steps);
        return welcome;
    }

    /**
     * Creates the summary tiles and the two views of the schedule.
     */
    private JPanel createResults() {
        scheduleArea.setEditable(false);
        scheduleArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        scheduleArea.setBackground(Theme.SURFACE);
        scheduleArea.setMargin(new Insets(10, 12, 10, 12));
        JScrollPane timelineScroller = new JScrollPane(timeline);
        timelineScroller.getVerticalScrollBar().setUnitIncrement(24);
        timelineScroller.setBorder(BorderFactory.createEmptyBorder());
        JScrollPane detailsScroller = new JScrollPane(scheduleArea);
        detailsScroller.setBorder(BorderFactory.createEmptyBorder());
        scheduleViews.setBackground(Theme.SURFACE);
        scheduleViews.addTab("Timeline", timelineScroller);
        scheduleViews.addTab("Details", detailsScroller);
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Theme.SURFACE);
        card.setBorder(Theme.cardBorder(2, 6));
        card.add(scheduleViews, BorderLayout.CENTER);
        JPanel results = new JPanel(new BorderLayout(0, 12));
        results.setOpaque(false);
        results.add(summary, BorderLayout.NORTH);
        results.add(card, BorderLayout.CENTER);
        return results;
    }

    /**
     * Creates the status line and the less important buttons.
     */
    private JPanel createFooter() {
        JComponent buttons = Theme.createButtonRow(
                Theme.createButton("Help", false, () -> JOptionPane.showMessageDialog(this,
                        new JLabel(INSTRUCTIONS), "How it works", JOptionPane.PLAIN_MESSAGE)),
                Theme.createButton("Exit", false, this::requestExit));
        JPanel footer = new JPanel(new BorderLayout(12, 0));
        footer.setOpaque(false);
        footer.add(statusLabel, BorderLayout.CENTER);
        footer.add(buttons, BorderLayout.EAST);
        return footer;
    }

    /**
     * Shows a new schedule in place of the welcome text or an earlier result.
     */
    private void showSchedule(Schedule schedule, String text, LocalDate date) {
        dateLabel.setText(date.format(DATE_FORMAT));
        summary.showSchedule(schedule);
        summary.setVisible(true);
        timeline.setSchedule(schedule);
        showResults(text, TIMELINE_TAB);
    }

    /**
     * Switches to the results, with the given text in the details tab.
     */
    private void showResults(String details, int tab) {
        scheduleArea.setText(details);
        scheduleArea.setCaretPosition(0);
        scheduleViews.setSelectedIndex(tab);
        ((CardLayout) views.getLayout()).show(views, RESULTS_CARD);
    }

    /**
     * Generates tomorrow's schedule from the database, shows it, saves it and
     * collects the backup volunteer confirmations. Problems are reported to
     * the user rather than ending the program.
     */
    private void generateSchedule() {
        LocalDate date = LocalDate.now().plusDays(1);
        try {
            Schedule schedule = buildScheduleFromDatabase();
            String text = new ScheduleFormatter().format(schedule, date);
            showSchedule(schedule, text, date);
            saveSchedule(text, Path.of(ScheduleWriter.defaultFileName(date)));
            confirmBackupVolunteers(schedule.getHoursRequiringBackup());
        } catch (SQLException e) {
            showError(describeDatabaseProblem(e), "Database problem");
        } catch (ScheduleImpossibleException e) {
            reportImpossibleSchedule(e);
        } catch (IllegalArgumentException e) {
            showError("The database contains information the scheduler cannot use:\n\n" + e.getMessage()
                    + "\n\nPlease ask the staff vet to correct the record, then try again.", "Invalid data");
        }
    }

    /**
     * Loads the animals and treatments and schedules every care task.
     */
    private Schedule buildScheduleFromDatabase() throws SQLException, ScheduleImpossibleException {
        List<Animal> animals = database.loadAnimals();
        List<Treatment> treatments = database.loadTreatments(animals);
        return new Scheduler(CareTaskFactory.createAllTasks(animals, treatments)).createSchedule();
    }

    /**
     * Saves the schedule, letting the user choose another location until it
     * succeeds or they give up.
     */
    private void saveSchedule(String text, Path file) {
        Path target = file;
        while (target != null) {
            try {
                ScheduleWriter.write(text, target);
                scheduleSaved = true;
                setStatus("Schedule saved to " + target.toAbsolutePath());
                return;
            } catch (IOException e) {
                target = askForAnotherLocation(target);
            }
        }
        setStatus("The schedule is shown above but was NOT saved. Generate it again to retry saving.");
    }

    /**
     * Explains that saving failed and asks where else to save.
     *
     * @return the chosen file, or null if the user cancelled
     */
    private Path askForAnotherLocation(Path failed) {
        showError("The schedule could not be saved to:\n" + failed.toAbsolutePath()
                + "\n\nThe folder may not exist, or you may not have permission to write there. "
                + "Please choose another folder.", "Could not save schedule");
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File(failed.getFileName().toString()));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return null;
        }
        return chooser.getSelectedFile().toPath();
    }

    /**
     * Asks the user to confirm, hour by hour, that the backup volunteer has
     * been called. The program does not continue until every hour is confirmed.
     */
    private void confirmBackupVolunteers(List<Integer> hours) {
        for (int hour : hours) {
            confirmBackupForHour(hour);
        }
        if (!hours.isEmpty()) {
            setStatus("Schedule saved. Backup volunteer confirmed for " + Hours.formatList(hours) + ".");
        }
    }

    /**
     * Repeats the confirmation question for one hour until the user confirms.
     */
    private void confirmBackupForHour(int hour) {
        Object[] options = {"I have called the backup volunteer", "Not yet"};
        String message = describeBackupRequest(hour);
        int choice;
        do {
            choice = JOptionPane.showOptionDialog(this, message, "Backup volunteer needed",
                    JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE, null, options, options[0]);
            message = describeBackupRequest(hour) + "\n\nThe schedule cannot be finished until you confirm.";
        } while (choice != 0);
    }

    /**
     * Writes the request to call the backup volunteer for an hour.
     *
     * @param hour the hour (0-23) the backup volunteer is needed
     * @return the message shown to the user
     */
    public static String describeBackupRequest(int hour) {
        return "There is too much work at " + Hours.format(hour) + " for one volunteer.\n\n"
                + "Please call the backup volunteer and ask them to work from " + Hours.format(hour)
                + " to " + Hours.format(Hours.wrap(hour + 1)) + ".\nConfirm below once you have called them.";
    }

    /**
     * Shows why no schedule was possible and offers to edit the treatments involved.
     */
    private void reportImpossibleSchedule(ScheduleImpossibleException e) {
        summary.setVisible(false);
        timeline.setSchedule(null);
        showResults("No schedule could be created.\n\n" + e.getMessage(), DETAILS_TAB);
        setStatus("No schedule was created. Speak with the staff vet, then edit the treatment start hours.");
        Object[] options = {"Edit treatment start hours", "Close"};
        int choice = JOptionPane.showOptionDialog(this, e.getMessage(), "Schedule could not be completed",
                JOptionPane.YES_NO_OPTION, JOptionPane.ERROR_MESSAGE, null, options, options[0]);
        if (choice == 0) {
            editTreatments(treatmentIdsOf(e.getMovableTreatments()));
        }
    }

    /**
     * Lets the user change treatment start hours, saves the changes to the
     * database and then generates a new schedule.
     */
    private void editTreatments(Set<Integer> highlightedIds) {
        try {
            List<Treatment> treatments = database.loadTreatments(database.loadAnimals());
            Map<Integer, Integer> changes =
                    new TreatmentEditorDialog(this, treatments, highlightedIds).showAndGetChanges();
            if (changes.isEmpty()) {
                return;
            }
            database.updateStartHours(changes);
            setStatus(changes.size() + " treatment start hour(s) saved. Generating a new schedule...");
            generateSchedule();
        } catch (SQLException e) {
            showError(describeDatabaseProblem(e), "Database problem");
        } catch (IllegalArgumentException e) {
            showError("The database contains information the scheduler cannot use:\n\n" + e.getMessage(),
                    "Invalid data");
        }
    }

    /**
     * @param treatments the treatments; must not be null
     * @return the set of their IDs
     */
    public static Set<Integer> treatmentIdsOf(List<Treatment> treatments) {
        Set<Integer> ids = new HashSet<>();
        for (Treatment treatment : treatments) {
            ids.add(treatment.getTreatmentId());
        }
        return ids;
    }

    /**
     * Turns a database exception into an explanation for the user.
     *
     * @param e the exception; must not be null
     * @return what went wrong and how to fix it
     */
    public static String describeDatabaseProblem(SQLException e) {
        String details = e.getMessage() == null ? "No details were provided." : e.getMessage();
        if (details.contains("No suitable driver")) {
            return "The MySQL database driver could not be found.\n\nPlease start the program with "
                    + "lib/mysql-connector-j-8.4.0.jar on the class path (see README.md).";
        }
        return "The treatment database could not be read or updated.\n\nDetails: " + details
                + "\n\nPlease check that the MySQL server is running, that the EWR database has been loaded "
                + "from treatments.sql, and that the user name and password are correct. Then try again.";
    }

    /**
     * Closes the program, first checking with the user if no schedule has been saved.
     */
    private void requestExit() {
        if (!scheduleSaved) {
            int choice = JOptionPane.showConfirmDialog(this,
                    "No schedule has been generated and saved yet.\nAre you sure you want to exit?",
                    "Exit without a schedule?", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (choice != JOptionPane.YES_OPTION) {
                return;
            }
        }
        dispose();
    }

    /**
     * Shows an error dialog.
     */
    private void showError(String message, String title) {
        JOptionPane.showMessageDialog(this, message, title, JOptionPane.ERROR_MESSAGE);
    }

    /**
     * Updates the status line at the bottom of the window.
     */
    private void setStatus(String message) {
        statusLabel.setText(message);
    }
}
