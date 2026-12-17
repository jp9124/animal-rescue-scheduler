package edu.ucalgary.oop;

import java.awt.Color;
import java.awt.Font;
import java.awt.Insets;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;
import javax.swing.border.Border;

/**
 * The colours, fonts and look and feel shared by the program's windows. The
 * modern look comes from the FlatLaf library. It is loaded by name, so if its
 * jar is missing the program still runs with the operating system's look.
 *
 * @author Jung Park, assisted with Claude Opus 5.5
 * @version 1.0
 * @since 1.0
 */
public final class Theme {

    /** Background of the windows, behind the cards. */
    public static final Color PAGE = new Color(0xF5F6F8);
    /** Background of cards, tables and the timeline. */
    public static final Color SURFACE = Color.WHITE;
    /** Main text. */
    public static final Color INK = new Color(0x191919);
    /** Less important text. */
    public static final Color SECONDARY_INK = new Color(0x666666);
    /** Thin lines around cards. */
    public static final Color LINE = new Color(0xE1E4E8);

    private static final String FLATLAF_CLASS = "com.formdev.flatlaf.FlatLightLaf";
    /** FlatLaf reads this property from a component; other looks ignore it. */
    private static final String STYLE_PROPERTY = "FlatLaf.style";

    private Theme() {
        // Static utility class; not meant to be instantiated.
    }

    /**
     * Applies the modern look, or the operating system's if it is unavailable.
     * Call before creating any window.
     */
    public static void install() {
        // Everything needed is drawn by Java; this avoids native-code warnings on recent versions.
        System.setProperty("flatlaf.useNativeLibrary", "false");
        if (!applyLookAndFeel(FLATLAF_CLASS)) {
            applyLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            return;
        }
        UIManager.put("Button.arc", 10);
        UIManager.put("Component.arc", 10);
        UIManager.put("ScrollBar.thumbArc", 999);
        UIManager.put("ScrollBar.width", 12);
        UIManager.put("TableHeader.cellMargins", new Insets(6, 10, 6, 10));
    }

    /**
     * @return true if the look and feel was applied
     */
    private static boolean applyLookAndFeel(String className) {
        try {
            UIManager.setLookAndFeel(className);
            return true;
        } catch (ClassNotFoundException | InstantiationException | IllegalAccessException
                 | UnsupportedLookAndFeelException e) {
            return false;
        }
    }

    /**
     * Creates a button.
     *
     * @param text    the button's text
     * @param primary true for the main action of a window, which is filled with colour
     * @param action  what the button does
     * @return the button
     */
    public static JButton createButton(String text, boolean primary, Runnable action) {
        JButton button = new JButton(text);
        button.addActionListener(event -> action.run());
        button.putClientProperty(STYLE_PROPERTY, primary
                ? "margin: 7,16,7,16; font: bold; background: #2370cd; foreground: #ffffff; borderColor: #2370cd; "
                    + "hoverBackground: #1b64be; pressedBackground: #1757ac; hoverBorderColor: #1b64be; "
                    + "focusedBackground: #2370cd"
                : "margin: 7,14,7,14");
        return button;
    }

    /**
     * @param buttons the buttons, from left to right
     * @return the buttons side by side, lining up with the edges of whatever is above or below
     */
    public static JComponent createButtonRow(JButton... buttons) {
        Box row = Box.createHorizontalBox();
        for (JButton button : buttons) {
            if (row.getComponentCount() > 0) {
                row.add(Box.createHorizontalStrut(8));
            }
            row.add(button);
        }
        return row;
    }

    /**
     * Creates a label whose size is relative to the normal text size.
     *
     * @param text       the text
     * @param style      a {@link Font} style, such as {@link Font#BOLD}
     * @param sizeChange points to add to the normal size
     * @param colour     the text colour
     * @return the label
     */
    public static JLabel createLabel(String text, int style, float sizeChange, Color colour) {
        JLabel label = new JLabel(text);
        label.setFont(label.getFont().deriveFont(style, label.getFont().getSize2D() + sizeChange));
        label.setForeground(colour);
        return label;
    }

    /**
     * @param vertical   padding above and below the contents
     * @param horizontal padding left and right of the contents
     * @return a thin outline with padding inside it
     */
    public static Border cardBorder(int vertical, int horizontal) {
        return BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(LINE),
                BorderFactory.createEmptyBorder(vertical, horizontal, vertical, horizontal));
    }
}
