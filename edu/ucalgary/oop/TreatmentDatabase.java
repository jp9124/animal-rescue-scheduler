package edu.ucalgary.oop;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Reads animals, tasks and treatments from the EWR database and saves
 * changes to treatment start hours. A short-lived connection is opened for
 * each operation, so the application recovers if the database restarts
 * while it is open.
 * <p>
 * Expected schema (see treatments.sql):
 * ANIMALS(AnimalID, AnimalNickname, AnimalSpecies),
 * TASKS(TaskID, Description, Duration, MaxWindow),
 * TREATMENTS(TreatmentID, AnimalID, TaskID, StartHour).
 *
 * @author Jung Park, assisted with Claude Opus 5.5
 * @version 1.0
 * @since 1.0
 */
public class TreatmentDatabase {

    /** Default JDBC URL of the EWR database. */
    public static final String DEFAULT_URL = "jdbc:mysql://localhost/EWR";
    /** Default database user. */
    public static final String DEFAULT_USERNAME = "oop";
    /** Default database password. */
    public static final String DEFAULT_PASSWORD = "password";

    static final String SELECT_ANIMALS =
            "SELECT AnimalID, AnimalNickname, AnimalSpecies FROM ANIMALS ORDER BY AnimalID";
    static final String SELECT_TASKS =
            "SELECT TaskID, Description, Duration, MaxWindow FROM TASKS ORDER BY TaskID";
    static final String SELECT_TREATMENTS =
            "SELECT TreatmentID, AnimalID, TaskID, StartHour FROM TREATMENTS ORDER BY StartHour, TreatmentID";
    static final String UPDATE_START_HOUR =
            "UPDATE TREATMENTS SET StartHour = ? WHERE TreatmentID = ?";

    private final String url;
    private final String username;
    private final String password;

    /**
     * Uses the default URL and credentials.
     */
    public TreatmentDatabase() {
        this(DEFAULT_URL, DEFAULT_USERNAME, DEFAULT_PASSWORD);
    }

    /**
     * @param url      the JDBC URL; must not be blank
     * @param username the database user; must not be null
     * @param password the database password; must not be null
     * @throws IllegalArgumentException if an argument is invalid
     */
    public TreatmentDatabase(String url, String username, String password) {
        if (url == null || url.isBlank() || username == null || password == null) {
            throw new IllegalArgumentException("A database URL, user name and password are required.");
        }
        this.url = url.trim();
        this.username = username;
        this.password = password;
    }

    /** @return the JDBC URL */
    public String getUrl() {
        return url;
    }

    /** @return the database user name */
    public String getUsername() {
        return username;
    }

    /**
     * Opens a new connection; the caller must close it.
     *
     * @return an open connection
     * @throws SQLException if the database cannot be reached
     */
    protected Connection openConnection() throws SQLException {
        return DriverManager.getConnection(url, username, password);
    }

    /**
     * @return every animal in residence, in ID order
     * @throws SQLException if the database cannot be read
     */
    public List<Animal> loadAnimals() throws SQLException {
        try (Connection connection = openConnection();
             Statement statement = connection.createStatement();
             ResultSet results = statement.executeQuery(SELECT_ANIMALS)) {
            return readAnimals(results);
        }
    }

    /**
     * @return every task, keyed by task ID
     * @throws SQLException if the database cannot be read
     */
    public Map<Integer, Task> loadTasks() throws SQLException {
        try (Connection connection = openConnection();
             Statement statement = connection.createStatement();
             ResultSet results = statement.executeQuery(SELECT_TASKS)) {
            return readTasks(results);
        }
    }

    /**
     * Loads every treatment, linking each to its animal and task.
     *
     * @param animals the animals previously loaded; must not be null
     * @return the treatments ordered by start hour
     * @throws SQLException             if the database cannot be read or refers to an unknown animal or task
     * @throws IllegalArgumentException if the animal list is null
     */
    public List<Treatment> loadTreatments(List<Animal> animals) throws SQLException {
        if (animals == null) {
            throw new IllegalArgumentException("The animals must be loaded before their treatments.");
        }
        Map<Integer, Task> tasks = loadTasks();
        try (Connection connection = openConnection();
             Statement statement = connection.createStatement();
             ResultSet results = statement.executeQuery(SELECT_TREATMENTS)) {
            return readTreatments(results, indexById(animals), tasks);
        }
    }

    /**
     * Saves new start hours for treatments. Either every change is saved or,
     * if any fails, none are.
     *
     * @param newStartHours new start hour (0-23) keyed by treatment ID; must not be null
     * @throws SQLException             if the database cannot be updated or a treatment no longer exists
     * @throws IllegalArgumentException if the map is null or contains an invalid hour
     */
    public void updateStartHours(Map<Integer, Integer> newStartHours) throws SQLException {
        validateStartHours(newStartHours);
        try (Connection connection = openConnection()) {
            connection.setAutoCommit(false);
            try {
                applyStartHourUpdates(connection, newStartHours);
                connection.commit();
            } catch (SQLException e) {
                connection.rollback();
                throw e;
            }
        }
    }

    /**
     * Runs one UPDATE per changed treatment on the given connection.
     */
    private static void applyStartHourUpdates(Connection connection, Map<Integer, Integer> newStartHours)
            throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(UPDATE_START_HOUR)) {
            for (Map.Entry<Integer, Integer> change : newStartHours.entrySet()) {
                statement.setInt(1, change.getValue());
                statement.setInt(2, change.getKey());
                if (statement.executeUpdate() != 1) {
                    throw new SQLException("Treatment " + change.getKey() + " no longer exists in the database.");
                }
            }
        }
    }

    /**
     * Checks that a map of new start hours is usable.
     *
     * @param newStartHours the map to check
     * @throws IllegalArgumentException if the map is null or holds a null or invalid value
     */
    public static void validateStartHours(Map<Integer, Integer> newStartHours) {
        if (newStartHours == null) {
            throw new IllegalArgumentException("No start hour changes were given.");
        }
        for (Map.Entry<Integer, Integer> change : newStartHours.entrySet()) {
            if (change.getKey() == null || change.getValue() == null) {
                throw new IllegalArgumentException("Every change needs a treatment and an hour.");
            }
            Hours.validate(change.getValue());
        }
    }

    /**
     * Converts rows of the ANIMALS query to animals.
     *
     * @param results the open result set positioned before the first row
     * @return the animals in row order
     * @throws SQLException if the rows cannot be read
     */
    public static List<Animal> readAnimals(ResultSet results) throws SQLException {
        List<Animal> animals = new ArrayList<>();
        while (results.next()) {
            animals.add(new Animal(results.getInt("AnimalID"), results.getString("AnimalNickname"),
                    AnimalSpecies.fromDatabaseValue(results.getString("AnimalSpecies"))));
        }
        return animals;
    }

    /**
     * Converts rows of the TASKS query to tasks.
     *
     * @param results the open result set positioned before the first row
     * @return the tasks keyed by ID
     * @throws SQLException if the rows cannot be read
     */
    public static Map<Integer, Task> readTasks(ResultSet results) throws SQLException {
        Map<Integer, Task> tasks = new HashMap<>();
        while (results.next()) {
            Task task = new Task(results.getInt("TaskID"), results.getString("Description"),
                    results.getInt("Duration"), results.getInt("MaxWindow"));
            tasks.put(task.getTaskId(), task);
        }
        return tasks;
    }

    /**
     * Converts rows of the TREATMENTS query to treatments.
     *
     * @param results the open result set positioned before the first row
     * @param animals the animals keyed by ID
     * @param tasks   the tasks keyed by ID
     * @return the treatments in row order
     * @throws SQLException if the rows cannot be read or refer to an unknown animal or task
     */
    public static List<Treatment> readTreatments(ResultSet results, Map<Integer, Animal> animals,
                                                 Map<Integer, Task> tasks) throws SQLException {
        List<Treatment> treatments = new ArrayList<>();
        while (results.next()) {
            int treatmentId = results.getInt("TreatmentID");
            Animal animal = animals.get(results.getInt("AnimalID"));
            Task task = tasks.get(results.getInt("TaskID"));
            if (animal == null || task == null) {
                throw new SQLException("Treatment " + treatmentId + " refers to an animal or task "
                        + "that is not in the database.");
            }
            treatments.add(new Treatment(treatmentId, animal, task, results.getInt("StartHour")));
        }
        return treatments;
    }

    /**
     * Indexes animals by their IDs.
     *
     * @param animals the animals; must not be null
     * @return a new map from ID to animal
     */
    public static Map<Integer, Animal> indexById(List<Animal> animals) {
        Map<Integer, Animal> index = new HashMap<>();
        for (Animal animal : animals) {
            index.put(animal.getAnimalId(), animal);
        }
        return index;
    }
}
