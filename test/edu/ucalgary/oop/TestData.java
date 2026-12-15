package edu.ucalgary.oop;

import java.lang.reflect.Proxy;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

/**
 * Shared fixtures for the unit tests: small factory methods for domain
 * objects, the sample EWR data set from the project handout (matching
 * treatments.sql), and a fake JDBC ResultSet.
 *
 * @author Jung Park, assisted with Claude Opus 5.5
 * @version 1.0
 * @since 1.0
 */
public final class TestData {

    private static int nextId = 1000;

    private TestData() {
    }

    /** @return a new task with a unique ID */
    public static Task task(String description, int minutes, int window) {
        return new Task(nextId++, description, minutes, window);
    }

    /** @return a new animal with a unique ID */
    public static Animal animal(String nickname, AnimalSpecies species) {
        return new Animal(nextId++, nickname, species);
    }

    /** @return a new treatment with a unique ID */
    public static Treatment treatment(Animal animal, Task task, int startHour) {
        return new Treatment(nextId++, animal, task, startHour);
    }

    /** @return a medical task for a new coyote with the given timing */
    public static MedicalTask medical(String nickname, int minutes, int startHour, int window) {
        return new MedicalTask(treatment(animal(nickname, AnimalSpecies.COYOTE),
                task("Treatment " + nickname, minutes, window), startHour));
    }

    /** @return the given number of new animals of one species, named prefix1, prefix2, ... */
    public static List<Animal> animals(String prefix, AnimalSpecies species, int count) {
        List<Animal> created = new ArrayList<>();
        for (int i = 1; i <= count; i++) {
            created.add(animal(prefix + i, species));
        }
        return created;
    }

    /** @return the 15 sample animals from the handout, IDs 1 to 15 */
    public static List<Animal> sampleAnimals() {
        String[] coyotes = {"Loner", "Biter", "Bitter", "Pencil", "Eraser"};
        List<Animal> animals = new ArrayList<>();
        for (int i = 0; i < coyotes.length; i++) {
            animals.add(new Animal(i + 1, coyotes[i], AnimalSpecies.COYOTE));
        }
        animals.add(new Animal(6, "Annie, Oliver and Mowgli", AnimalSpecies.FOX));
        animals.add(new Animal(7, "Slinky", AnimalSpecies.FOX));
        String[] porcupines = {"Spike", "Javelin", "Gatekeeper", "Sunshine", "Shadow"};
        for (int i = 0; i < porcupines.length; i++) {
            animals.add(new Animal(8 + i, porcupines[i], AnimalSpecies.PORCUPINE));
        }
        animals.add(new Animal(13, "Boots", AnimalSpecies.COYOTE));
        animals.add(new Animal(14, "Spin", AnimalSpecies.COYOTE));
        animals.add(new Animal(15, "Spot", AnimalSpecies.COYOTE));
        return animals;
    }

    /** @return the 10 sample tasks from treatments.sql, indexed by ID - 1 */
    public static List<Task> sampleTasks() {
        return Arrays.asList(new Task(1, "Kit feeding", 30, 2), new Task(2, "Rebandage leg wound", 20, 1),
                new Task(3, "Apply burn ointment", 10, 3), new Task(4, "Administer antibiotics", 5, 1),
                new Task(5, "Flush neck wound", 25, 1), new Task(6, "Give vitamin injection", 5, 5),
                new Task(7, "Give fluid injection", 10, 1), new Task(8, "Eyedrops", 25, 1),
                new Task(9, "Inspect broken leg", 5, 2), new Task(10, "Mange treatment", 15, 4));
    }

    /** @return the 29 sample treatments from treatments.sql */
    public static List<Treatment> sampleTreatments(List<Animal> animals) {
        List<Task> tasks = sampleTasks();
        int[][] rows = {{6, 1, 0}, {6, 1, 2}, {6, 1, 4}, {6, 1, 6}, {6, 1, 8}, {6, 1, 10}, {6, 1, 12},
            {6, 1, 14}, {6, 1, 16}, {6, 1, 18}, {6, 1, 20}, {6, 1, 22}, {1, 8, 22}, {2, 9, 13}, {2, 8, 13},
            {3, 6, 13}, {4, 6, 13}, {5, 5, 13}, {7, 2, 19}, {8, 5, 6}, {8, 4, 6}, {8, 4, 18}, {9, 8, 22},
            {10, 6, 23}, {11, 10, 23}, {12, 3, 23}, {13, 7, 22}, {14, 10, 13}, {15, 10, 13}};
        List<Treatment> treatments = new ArrayList<>();
        for (int i = 0; i < rows.length; i++) {
            treatments.add(new Treatment(i + 1, animals.get(rows[i][0] - 1), tasks.get(rows[i][1] - 1),
                    rows[i][2]));
        }
        return treatments;
    }

    /**
     * Creates a read-only fake ResultSet over the given rows. Supports next(),
     * getInt(column), getString(column) and close().
     *
     * @param rows each row maps column names to values
     * @return the fake result set
     */
    public static ResultSet resultSet(List<Map<String, Object>> rows) {
        Iterator<Map<String, Object>> iterator = rows.iterator();
        Object[] current = new Object[1];
        return (ResultSet) Proxy.newProxyInstance(ResultSet.class.getClassLoader(),
                new Class<?>[] {ResultSet.class}, (proxy, method, args) -> {
                switch (method.getName()) {
                    case "next":
                        current[0] = iterator.hasNext() ? iterator.next() : null;
                        return current[0] != null;
                    case "getInt":
                        return ((Number) ((Map<?, ?>) current[0]).get(args[0])).intValue();
                    case "getString":
                        return (String) ((Map<?, ?>) current[0]).get(args[0]);
                    case "close":
                        return null;
                    default:
                        throw new UnsupportedOperationException(method.getName());
                }
            });
    }
}
