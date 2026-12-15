package edu.ucalgary.oop;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;

/**
 * Saves a formatted schedule to a text file.
 *
 * @author Jung Park, assisted with Claude Opus 5.5
 * @version 1.0
 * @since 1.0
 */
public final class ScheduleWriter {

    /** Start of every schedule file name. */
    public static final String FILE_PREFIX = "schedule_";
    /** Extension of every schedule file name. */
    public static final String FILE_EXTENSION = ".txt";

    private ScheduleWriter() {
        // Static utility class; not meant to be instantiated.
    }

    /**
     * @param date the day the schedule is for; must not be null
     * @return a file name such as "schedule_2023-04-07.txt"
     * @throws IllegalArgumentException if the date is null
     */
    public static String defaultFileName(LocalDate date) {
        if (date == null) {
            throw new IllegalArgumentException("A date is required to name the schedule file.");
        }
        return FILE_PREFIX + date + FILE_EXTENSION;
    }

    /**
     * Writes the text to a file, replacing any existing file of that name.
     *
     * @param text the schedule text; must not be null
     * @param file where to write it; must not be null
     * @throws IOException              if the file cannot be written
     * @throws IllegalArgumentException if an argument is null
     */
    public static void write(String text, Path file) throws IOException {
        if (text == null || file == null) {
            throw new IllegalArgumentException("Both the schedule text and a file are required.");
        }
        Files.writeString(file, text, StandardCharsets.UTF_8);
    }
}
