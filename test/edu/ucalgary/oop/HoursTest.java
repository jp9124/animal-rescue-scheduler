package edu.ucalgary.oop;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.Arrays;
import java.util.Collections;
import org.junit.Test;

/**
 * Tests for {@link Hours}: validation, wrap-around, formatting and parsing
 * of user input, including the boundaries 0, 11, 12 and 23.
 *
 * @author Jung Park, assisted with Claude Opus 5.5
 * @version 1.0
 */
public class HoursTest {

    /** 0 and 23 are the first and last valid hours; -1 and 24 are invalid. */
    @Test
    public void testIsValidBoundaries() {
        assertTrue("0 (midnight) should be a valid hour", Hours.isValid(0));
        assertTrue("23 (11 PM) should be a valid hour", Hours.isValid(23));
        assertFalse("-1 should not be a valid hour", Hours.isValid(-1));
        assertFalse("24 should not be a valid hour", Hours.isValid(24));
    }

    /** validate() rejects an hour below the range. */
    @Test(expected = IllegalArgumentException.class)
    public void testValidateRejectsNegativeHour() {
        Hours.validate(-1);
    }

    /** validate() rejects an hour above the range. */
    @Test(expected = IllegalArgumentException.class)
    public void testValidateRejects24() {
        Hours.validate(24);
    }

    /** wrap() maps any integer onto 0-23, which windows crossing midnight rely on. */
    @Test
    public void testWrap() {
        assertEquals("24 should wrap to midnight", 0, Hours.wrap(24));
        assertEquals("25 should wrap to 1 AM", 1, Hours.wrap(25));
        assertEquals("-1 should wrap to 11 PM", 23, Hours.wrap(-1));
        assertEquals("An hour in range should be unchanged", 13, Hours.wrap(13));
    }

    /** format() uses the 12-hour clock, including the 12 AM / 12 PM edge cases. */
    @Test
    public void testFormat() {
        assertEquals("Hour 0 should be 12 AM", "12 AM", Hours.format(0));
        assertEquals("Hour 1 should be 1 AM", "1 AM", Hours.format(1));
        assertEquals("Hour 11 should be 11 AM", "11 AM", Hours.format(11));
        assertEquals("Hour 12 should be 12 PM", "12 PM", Hours.format(12));
        assertEquals("Hour 13 should be 1 PM", "1 PM", Hours.format(13));
        assertEquals("Hour 23 should be 11 PM", "11 PM", Hours.format(23));
    }

    /** format() rejects invalid hours. */
    @Test(expected = IllegalArgumentException.class)
    public void testFormatRejectsInvalidHour() {
        Hours.format(24);
    }

    /** formatList() joins labels with commas and "or". */
    @Test
    public void testFormatList() {
        assertEquals("An empty list should give empty text", "", Hours.formatList(Collections.emptyList()));
        assertEquals("One hour should be shown alone", "7 PM", Hours.formatList(Arrays.asList(19)));
        assertEquals("Two hours should be joined with 'or'", "7 PM or 8 PM",
                Hours.formatList(Arrays.asList(19, 20)));
        assertEquals("Three hours should use commas then 'or'", "11 PM, 12 AM or 1 AM",
                Hours.formatList(Arrays.asList(23, 0, 1)));
    }

    /** formatList() rejects a null list. */
    @Test(expected = IllegalArgumentException.class)
    public void testFormatListRejectsNull() {
        Hours.formatList(null);
    }

    /** allLabels() gives 24 labels whose index is the hour. */
    @Test
    public void testAllLabels() {
        String[] labels = Hours.allLabels();
        assertEquals("There should be one label per hour", 24, labels.length);
        assertEquals("Index 0 should be 12 AM", "12 AM", labels[0]);
        assertEquals("Index 23 should be 11 PM", "11 PM", labels[23]);
        assertArrayEquals("Each call should give the same labels", labels, Hours.allLabels());
    }

    /** parse() accepts 24-hour values including both boundaries. */
    @Test
    public void testParse24HourValues() {
        assertEquals("\"0\" should be midnight", 0, Hours.parse("0"));
        assertEquals("\"22\" should be 10 PM", 22, Hours.parse("22"));
        assertEquals("\"23\" should be 11 PM", 23, Hours.parse("23"));
    }

    /** parse() normalises case, spacing and periods in 12-hour input. */
    @Test
    public void testParseNormalises12HourInput() {
        assertEquals("\"10 PM\" should be 22", 22, Hours.parse("10 PM"));
        assertEquals("\"10pm\" should be 22", 22, Hours.parse("10pm"));
        assertEquals("\" 10 p.m. \" should be 22", 22, Hours.parse(" 10 p.m. "));
        assertEquals("\"10:00 PM\" should be 22", 22, Hours.parse("10:00 PM"));
        assertEquals("\"9 am\" should be 9", 9, Hours.parse("9 am"));
    }

    /** parse() handles 12 AM, 12 PM, noon and midnight. */
    @Test
    public void testParseMidnightAndNoon() {
        assertEquals("\"12 AM\" should be 0", 0, Hours.parse("12 AM"));
        assertEquals("\"12 PM\" should be 12", 12, Hours.parse("12 PM"));
        assertEquals("\"Midnight\" should be 0", 0, Hours.parse("Midnight"));
        assertEquals("\"noon\" should be 12", 12, Hours.parse("noon"));
    }

    /** parse() rejects 24, which is outside the day. */
    @Test(expected = IllegalArgumentException.class)
    public void testParseRejects24() {
        Hours.parse("24");
    }

    /** parse() rejects 13 PM, which does not exist on a 12-hour clock. */
    @Test(expected = IllegalArgumentException.class)
    public void testParseRejects13Pm() {
        Hours.parse("13 PM");
    }

    /** parse() rejects 0 AM, which does not exist on a 12-hour clock. */
    @Test(expected = IllegalArgumentException.class)
    public void testParseRejectsZeroAm() {
        Hours.parse("0 AM");
    }

    /** parse() rejects text that is not an hour. */
    @Test(expected = IllegalArgumentException.class)
    public void testParseRejectsWords() {
        Hours.parse("evening");
    }

    /** parse() rejects empty input. */
    @Test(expected = IllegalArgumentException.class)
    public void testParseRejectsEmpty() {
        Hours.parse("   ");
    }

    /** parse() rejects null. */
    @Test(expected = IllegalArgumentException.class)
    public void testParseRejectsNull() {
        Hours.parse(null);
    }

    /** Every label produced by format() can be parsed back to its hour. */
    @Test
    public void testFormatAndParseRoundTrip() {
        for (int hour = 0; hour < Hours.HOURS_PER_DAY; hour++) {
            assertEquals("Parsing " + Hours.format(hour) + " should give back " + hour,
                    hour, Hours.parse(Hours.format(hour)));
        }
    }
}
