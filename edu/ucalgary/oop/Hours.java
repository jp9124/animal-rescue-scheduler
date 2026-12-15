package edu.ucalgary.oop;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Utility methods for working with the hours of a day (0 = midnight,
 * 23 = 11 PM). All schedules in the application are built at a one hour
 * granularity, so hours are represented as plain integers and this class
 * centralises their validation, wrap-around arithmetic, display and parsing.
 *
 * @author Jung Park, assisted with Claude Opus 5.5
 * @version 1.0
 * @since 1.0
 */
public final class Hours {

    /** Number of hours in a day; valid hours are 0 to 23 inclusive. */
    public static final int HOURS_PER_DAY = 24;

    /** Accepts e.g. "10", "22", "10pm", "10 pm", "10:00 PM". */
    private static final Pattern HOUR_PATTERN =
            Pattern.compile("^(\\d{1,2})(?::00)?\\s*(am|pm)?$");

    private Hours() {
        // Static utility class; not meant to be instantiated.
    }

    /**
     * Checks whether a value is a valid hour of the day.
     *
     * @param hour the value to check
     * @return true if {@code hour} is between 0 and 23 inclusive
     */
    public static boolean isValid(int hour) {
        return hour >= 0 && hour < HOURS_PER_DAY;
    }

    /**
     * Validates an hour of the day.
     *
     * @param hour the value to check
     * @throws IllegalArgumentException if the hour is not between 0 and 23
     */
    public static void validate(int hour) {
        if (!isValid(hour)) {
            throw new IllegalArgumentException("An hour must be between 0 (12 AM) and 23 (11 PM), but was "
                    + hour + ".");
        }
    }

    /**
     * Wraps any integer onto the 24 hour clock, so that 24 becomes 0 and
     * -1 becomes 23. Used for windows that cross midnight.
     *
     * @param hour any integer number of hours
     * @return the equivalent hour between 0 and 23
     */
    public static int wrap(int hour) {
        return Math.floorMod(hour, HOURS_PER_DAY);
    }

    /**
     * Formats an hour for people, e.g. 0 becomes "12 AM" and 19 becomes "7 PM".
     *
     * @param hour an hour between 0 and 23
     * @return the 12-hour clock label for the hour
     * @throws IllegalArgumentException if the hour is invalid
     */
    public static String format(int hour) {
        validate(hour);
        int clockHour = hour % 12 == 0 ? 12 : hour % 12;
        return clockHour + (hour < 12 ? " AM" : " PM");
    }

    /**
     * Formats a list of hours as readable text, e.g. "11 PM, 12 AM or 1 AM".
     *
     * @param hours the hours to list, in display order
     * @return the formatted list, or an empty string when the list is empty
     * @throws IllegalArgumentException if the list is null or contains an invalid hour
     */
    public static String formatList(List<Integer> hours) {
        if (hours == null) {
            throw new IllegalArgumentException("The list of hours cannot be null.");
        }
        List<String> labels = new ArrayList<>();
        for (int hour : hours) {
            labels.add(format(hour));
        }
        if (labels.size() <= 1) {
            return String.join("", labels);
        }
        String allButLast = String.join(", ", labels.subList(0, labels.size() - 1));
        return allButLast + " or " + labels.get(labels.size() - 1);
    }

    /**
     * Returns the display labels for every hour of the day, from "12 AM" to
     * "11 PM". The index of each label equals its hour.
     *
     * @return a new array with 24 labels
     */
    public static String[] allLabels() {
        String[] labels = new String[HOURS_PER_DAY];
        for (int hour = 0; hour < HOURS_PER_DAY; hour++) {
            labels[hour] = format(hour);
        }
        return labels;
    }

    /**
     * Parses an hour typed or chosen by a user. Input is normalised so that
     * case, surrounding spaces and periods are ignored. Accepted forms include
     * "22", "10 PM", "10pm", "10 p.m.", "10:00 PM", "noon" and "midnight".
     *
     * @param text the user's input
     * @return the hour between 0 and 23
     * @throws IllegalArgumentException if the text is not a recognisable hour
     */
    public static int parse(String text) {
        if (text == null) {
            throw new IllegalArgumentException("Please enter an hour such as 10 PM or 22.");
        }
        String normalised = text.trim().toLowerCase(Locale.ROOT).replace(".", "");
        if (normalised.equals("midnight")) {
            return 0;
        }
        if (normalised.equals("noon")) {
            return 12;
        }
        Matcher matcher = HOUR_PATTERN.matcher(normalised);
        if (!matcher.matches()) {
            throw invalidHour(text);
        }
        int value = Integer.parseInt(matcher.group(1));
        String suffix = matcher.group(2);
        return suffix == null ? parse24HourValue(value, text) : parse12HourValue(value, suffix, text);
    }

    /**
     * Converts a 24-hour clock value, checking its range.
     */
    private static int parse24HourValue(int value, String original) {
        if (!isValid(value)) {
            throw invalidHour(original);
        }
        return value;
    }

    /**
     * Converts a 12-hour clock value with an "am"/"pm" suffix to a 24-hour value.
     */
    private static int parse12HourValue(int value, String suffix, String original) {
        if (value < 1 || value > 12) {
            throw invalidHour(original);
        }
        int base = value % 12;
        return suffix.equals("pm") ? base + 12 : base;
    }

    /**
     * Builds the user-facing error for an unrecognised hour.
     */
    private static IllegalArgumentException invalidHour(String original) {
        return new IllegalArgumentException("\"" + original
                + "\" is not a valid hour. Please enter an hour such as 10 PM or 22.");
    }
}
