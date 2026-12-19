package edu.ucalgary.oop;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.LayoutManager;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;
import javax.swing.border.Border;

/**
 * The Forest Sanctuary light colour palette, typography and FlatLaf styling
 * shared by the program's windows. FlatLaf is loaded by name, so if its jar is
 * missing the program still runs with the operating system's look.
 *
 * @author Jung Park, assisted with Claude Opus 5.5
 * @version 1.2
 * @since 1.0
 */
public final class Theme {

    /** Warm birch-linen background of the windows, behind the cards. */
    public static final Color PAGE = new Color(0xF4F5F0);
    /** Background of cards, tables and the timeline. */
    public static final Color SURFACE = Color.WHITE;
    /** Subtle inset / table header surface. */
    public static final Color SURFACE_ALT = new Color(0xF4F6F1);
    /** Main text (deep pine charcoal). */
    public static final Color INK = new Color(0x1B2A22);
    /** Less important text (muted moss). */
    public static final Color SECONDARY_INK = new Color(0x596B60);
    /** Thin sage lines around cards and rows. */
    public static final Color LINE = new Color(0xDCE2D8);

    private static final Color PRIMARY = new Color(0x2D6A4F);
    private static final Color PRIMARY_HOVER = new Color(0x23553E);
    private static final Color PRIMARY_PRESSED = new Color(0x1C4633);
    private static final Color SECONDARY_BTN_BG = Color.WHITE;
    private static final Color SECONDARY_BTN_HOVER = new Color(0xF0F3ED);
    private static final Color SECONDARY_BTN_PRESSED = new Color(0xE4EAE0);
    private static final Color SECONDARY_BTN_BORDER = new Color(0xCED6CA);

    private static final Color FREE_TIME = new Color(0xEBF0E8);
    private static final Color GRID_LINE = new Color(0xE5EBE2);

    /** Checked for colour-blind safety as a set; validate again before changing any of them. */
    private static final Color MEDICAL_BG = new Color(0x256B94);
    private static final Color MEDICAL_FG = Color.WHITE;
    private static final Color FEEDING_BG = new Color(0xE0862B);
    private static final Color FEEDING_FG = new Color(0x1F160B);
    private static final Color CLEANING_BG = new Color(0x237B61);
    private static final Color CLEANING_FG = Color.WHITE;

    private static final Color PILL_FULL_BG = new Color(0xE4EFE8);
    private static final Color PILL_FULL_FG = new Color(0x1F563D);
    private static final Color PILL_FREE_BG = new Color(0xEEF2EC);
    private static final Color PILL_FREE_FG = new Color(0x55685D);
    private static final Color PILL_BACKUP_BG = new Color(0xFBE8E0);
    private static final Color PILL_BACKUP_FG = new Color(0x9A3412);
    private static final Color BACKUP_BAND_BG = new Color(0xFDF6F2);
    private static final Color BACKUP_BAND_BORDER = new Color(0xF0C7B4);
    private static final Color BACKUP_BAND_ACCENT = new Color(0xC85A32);

    private static final Color[] KPI_ACCENTS = {
        new Color(0x2D6A4F), new Color(0x256B94), new Color(0xE0862B),
        new Color(0x83948A), new Color(0xC85A32)
    };

    private static final Color CONFLICT_BG = new Color(0xFCE8E6);
    private static final Color CONFLICT_FG = new Color(0x7F1D1D);
    private static final Color CHANGED_BG = new Color(0xE3F3E8);
    private static final Color CHANGED_FG = new Color(0x1B4332);

    private static final String FLATLAF_CLASS = "com.formdev.flatlaf.FlatLightLaf";
    /** FlatLaf reads this property from a component; other looks ignore it. */
    private static final String STYLE_PROPERTY = "FlatLaf.style";
    private static final int CARD_ARC = 12;
    private static final int ACCENT_HEIGHT = 3;

    private Theme() {
        // Static utility class; not meant to be instantiated.
    }

    /**
     * Applies the Forest Sanctuary light look, or the operating system's if
     * FlatLaf is unavailable. Call before creating any window.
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
        UIManager.put("Component.focusColor", PRIMARY);
        UIManager.put("Component.focusedBorderColor", PRIMARY);
        UIManager.put("ScrollBar.thumbArc", 999);
        UIManager.put("ScrollBar.width", 10);
        UIManager.put("ScrollBar.thumbInsets", new Insets(2, 2, 2, 2));
        UIManager.put("ScrollBar.track", SURFACE);
        UIManager.put("ScrollBar.thumb", LINE);
        UIManager.put("ScrollBar.hoverThumbColor", SECONDARY_BTN_BORDER);
        UIManager.put("TableHeader.cellMargins", new Insets(8, 10, 8, 10));
        UIManager.put("TableHeader.background", SURFACE_ALT);
        UIManager.put("TableHeader.foreground", SECONDARY_INK);
        UIManager.put("TableHeader.bottomSeparatorColor", LINE);
        UIManager.put("Panel.background", PAGE);
        UIManager.put("OptionPane.background", PAGE);
        UIManager.put("OptionPane.messageForeground", INK);
        UIManager.put("ToolTip.background", SURFACE);
        UIManager.put("ToolTip.foreground", INK);
        UIManager.put("ToolTip.border", BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(LINE),
                BorderFactory.createEmptyBorder(5, 8, 5, 8)));
    }

    /** @return window page background */
    public static Color page() {
        return PAGE;
    }

    /** @return card, table and timeline background */
    public static Color surface() {
        return SURFACE;
    }

    /** @return subtle inset / table header background */
    public static Color surfaceAlt() {
        return SURFACE_ALT;
    }

    /** @return primary text colour */
    public static Color ink() {
        return INK;
    }

    /** @return secondary / muted text colour */
    public static Color secondaryInk() {
        return SECONDARY_INK;
    }

    /** @return hairline border and divider colour */
    public static Color line() {
        return LINE;
    }

    /** @return timeline free-time track colour */
    public static Color freeTime() {
        return FREE_TIME;
    }

    /** @return faint timeline vertical guide-line colour */
    public static Color gridLine() {
        return GRID_LINE;
    }

    /** @return timeline bar fill colour for a task category */
    public static Color taskBackground(TaskCategory category) {
        switch (category) {
            case MEDICAL:
                return MEDICAL_BG;
            case FEEDING:
                return FEEDING_BG;
            default:
                return CLEANING_BG;
        }
    }

    /** @return high-contrast text colour on a timeline bar */
    public static Color taskForeground(TaskCategory category) {
        switch (category) {
            case MEDICAL:
                return MEDICAL_FG;
            case FEEDING:
                return FEEDING_FG;
            default:
                return CLEANING_FG;
        }
    }

    /** @return background colour for a full-hour status pill */
    public static Color pillFullBackground() {
        return PILL_FULL_BG;
    }

    /** @return text colour for a full-hour status pill */
    public static Color pillFullForeground() {
        return PILL_FULL_FG;
    }

    /** @return background colour for a free-minutes status pill */
    public static Color pillFreeBackground() {
        return PILL_FREE_BG;
    }

    /** @return text colour for a free-minutes status pill */
    public static Color pillFreeForeground() {
        return PILL_FREE_FG;
    }

    /** @return background colour for a backup-needed status pill */
    public static Color pillBackupBackground() {
        return PILL_BACKUP_BG;
    }

    /** @return text colour for a backup-needed status pill */
    public static Color pillBackupForeground() {
        return PILL_BACKUP_FG;
    }

    /** @return soft tinted fill behind a dual-lane backup hour */
    public static Color backupBandBackground() {
        return BACKUP_BAND_BG;
    }

    /** @return border colour around a dual-lane backup hour */
    public static Color backupBandBorder() {
        return BACKUP_BAND_BORDER;
    }

    /** @return left accent stripe colour on a dual-lane backup hour */
    public static Color backupBandAccent() {
        return BACKUP_BAND_ACCENT;
    }

    /**
     * @param index KPI tile index (0-4)
     * @return the top-stripe accent colour for that summary tile
     */
    public static Color kpiAccent(int index) {
        return KPI_ACCENTS[Math.floorMod(index, KPI_ACCENTS.length)];
    }

    /** @return treatment-editor conflict row background */
    public static Color conflictBackground() {
        return CONFLICT_BG;
    }

    /** @return treatment-editor conflict row text colour */
    public static Color conflictForeground() {
        return CONFLICT_FG;
    }

    /** @return treatment-editor modified row background */
    public static Color changedBackground() {
        return CHANGED_BG;
    }

    /** @return treatment-editor modified row text colour */
    public static Color changedForeground() {
        return CHANGED_FG;
    }

    /**
     * Formats a {@link Color} as a CSS hex string, e.g. {@code #2d6a4f}.
     *
     * @param colour the colour; must not be null
     * @return hex representation prefixed with {@code #}
     */
    public static String toHex(Color colour) {
        return String.format("#%02x%02x%02x", colour.getRed(), colour.getGreen(), colour.getBlue());
    }

    /**
     * Creates a button styled in the Forest Sanctuary palette.
     *
     * @param text    the button's text
     * @param primary true for the main action of a window, which is filled with pine green
     * @param action  what the button does
     * @return the button
     */
    public static JButton createButton(String text, boolean primary, Runnable action) {
        JButton button = new JButton(text);
        button.addActionListener(event -> action.run());
        button.putClientProperty(STYLE_PROPERTY, primary
                ? "margin: 7,16,7,16; font: bold; background: " + toHex(PRIMARY)
                        + "; foreground: #ffffff; borderColor: " + toHex(PRIMARY)
                        + "; hoverBackground: " + toHex(PRIMARY_HOVER)
                        + "; pressedBackground: " + toHex(PRIMARY_PRESSED)
                        + "; hoverBorderColor: " + toHex(PRIMARY_HOVER)
                        + "; focusedBackground: " + toHex(PRIMARY)
                : "margin: 7,14,7,14; background: " + toHex(SECONDARY_BTN_BG)
                        + "; foreground: " + toHex(INK)
                        + "; borderColor: " + toHex(SECONDARY_BTN_BORDER)
                        + "; hoverBackground: " + toHex(SECONDARY_BTN_HOVER)
                        + "; pressedBackground: " + toHex(SECONDARY_BTN_PRESSED));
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
     * Creates a rounded card panel painted with the surface fill and hairline border.
     *
     * @param layout     the card's layout manager
     * @param vertical   padding above and below the contents
     * @param horizontal padding left and right of the contents
     * @return the rounded card panel
     */
    public static JPanel createCard(LayoutManager layout, int vertical, int horizontal) {
        return new RoundedCardPanel(layout, vertical, horizontal, -1);
    }

    /**
     * Creates a rounded card panel with a 3px top colour-accent stripe (used for summary KPI tiles).
     *
     * @param layout      the card's layout manager
     * @param vertical    padding above and below the contents
     * @param horizontal  padding left and right of the contents
     * @param accentIndex KPI accent index (0-4)
     * @return the accented rounded card panel
     */
    public static JPanel createAccentCard(LayoutManager layout, int vertical, int horizontal, int accentIndex) {
        return new RoundedCardPanel(layout, vertical, horizontal, accentIndex);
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
     * Rounded surface panel with optional 3px coloured top-edge accent bar.
     */
    private static final class RoundedCardPanel extends JPanel {
        private static final long serialVersionUID = 1L;
        private final int accentIndex;

        RoundedCardPanel(LayoutManager layout, int vertical, int horizontal, int accentIndex) {
            super(layout);
            this.accentIndex = accentIndex;
            setOpaque(false);
            int top = accentIndex >= 0 ? vertical + ACCENT_HEIGHT : vertical;
            setBorder(BorderFactory.createEmptyBorder(top, horizontal, vertical, horizontal));
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();
            try {
                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int w = getWidth();
                int h = getHeight();
                RoundRectangle2D shape = new RoundRectangle2D.Double(0.5, 0.5, w - 1.0, h - 1.0, CARD_ARC, CARD_ARC);
                g.setColor(SURFACE);
                g.fill(shape);
                if (accentIndex >= 0) {
                    Graphics2D clipped = (Graphics2D) g.create();
                    try {
                        clipped.setClip(shape);
                        clipped.setColor(kpiAccent(accentIndex));
                        clipped.fillRect(0, 0, w, ACCENT_HEIGHT + 1);
                    } finally {
                        clipped.dispose();
                    }
                }
                g.setColor(LINE);
                g.draw(shape);
            } finally {
                g.dispose();
            }
            super.paintComponent(graphics);
        }
    }
}
