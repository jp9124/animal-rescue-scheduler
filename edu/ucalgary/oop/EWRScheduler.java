package edu.ucalgary.oop;

import java.awt.GraphicsEnvironment;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;

/**
 * Entry point of the Example Wildlife Rescue volunteer scheduler.
 *
 * <h2>Running the program</h2>
 * <ol>
 * <li>Load the database into MySQL: {@code mysql -u oop -p < treatments.sql}</li>
 * <li>Compile from the project folder:
 *     {@code javac -cp ".:lib/*" edu/ucalgary/oop/*.java}</li>
 * <li>Run: {@code java -cp ".:lib/mysql-connector-j-8.4.0.jar" edu.ucalgary.oop.EWRScheduler}</li>
 * </ol>
 * On Windows use {@code ;} instead of {@code :} in the class path.
 * <p>
 * By default the program connects to {@value TreatmentDatabase#DEFAULT_URL} as user
 * {@value TreatmentDatabase#DEFAULT_USERNAME}. A different database can be given as
 * arguments: {@code java ... edu.ucalgary.oop.EWRScheduler <jdbc-url> <user> <password>}
 *
 * <h2>Using the program</h2>
 * Click "Generate Tomorrow's Schedule". The schedule is displayed and saved as
 * {@code schedule_YYYY-MM-DD.txt} in the folder the program was started from.
 * If the backup volunteer is needed you must confirm that you have called them
 * for each hour. If no schedule is possible, the program explains which
 * treatments conflict; after speaking with the vet, use "Edit Treatment Start
 * Hours" to change them and a new schedule is generated.
 *
 * @author Jung Park, assisted with Claude Opus 5.5
 * @version 1.0
 * @since 1.0
 */
public final class EWRScheduler {

    private EWRScheduler() {
        // Holds main only; not meant to be instantiated.
    }

    /**
     * Starts the scheduler window.
     *
     * @param args optional: JDBC URL, user name and password, in that order
     */
    public static void main(String[] args) {
        if (GraphicsEnvironment.isHeadless()) {
            System.err.println("The EWR scheduler needs a graphical display to run.");
            return;
        }
        TreatmentDatabase database = createDatabase(args);
        SwingUtilities.invokeLater(() -> {
            useSystemLookAndFeel();
            new SchedulerGUI(database).setVisible(true);
        });
    }

    /**
     * Creates the database connection settings from the command line.
     *
     * @param args the command line arguments; must not be null
     * @return the default database when fewer than three arguments are given,
     *         otherwise the database named by the first three arguments
     */
    public static TreatmentDatabase createDatabase(String[] args) {
        if (args == null || args.length < 3) {
            return new TreatmentDatabase();
        }
        return new TreatmentDatabase(args[0], args[1], args[2]);
    }

    /**
     * Uses the operating system's look and feel when available.
     */
    private static void useSystemLookAndFeel() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (ClassNotFoundException | InstantiationException | IllegalAccessException
                 | UnsupportedLookAndFeelException e) {
            // The default look and feel is perfectly usable; nothing to do.
        }
    }
}
