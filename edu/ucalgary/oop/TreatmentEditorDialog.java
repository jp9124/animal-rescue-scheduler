package edu.ucalgary.oop;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Frame;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.swing.BorderFactory;
import javax.swing.DefaultCellEditor;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableCellRenderer;

/**
 * Modal dialog in which the volunteer scheduler changes the start hours of
 * treatments after speaking with the staff vet. Start hours are chosen from
 * a drop-down list of the 24 hours, so only valid values can be entered, and
 * the changes are confirmed before they are returned.
 *
 * @author Jung Park, assisted with Claude Opus 5.5
 * @version 1.0
 * @since 1.0
 */
public class TreatmentEditorDialog extends JDialog {
    private static final long serialVersionUID = 1L;

    private static final Color CONFLICT_COLOUR = new Color(255, 222, 222);
    private static final Color CHANGED_COLOUR = new Color(222, 245, 222);
    /** Starting widths of the columns, in the order of {@link TreatmentTableModel}. */
    private static final int[] COLUMN_WIDTHS = {210, 95, 190, 80, 150, 110};
    private static final String INSTRUCTIONS = "<html>Only change a start hour on the advice of the staff vet. Click a value in the "
            + "<i>Start hour</i> column and choose the new hour from the list.<br>"
            + "Rows in <span style='background-color:#ffdede'>red</span> are involved in the scheduling problem; "
            + "rows in <span style='background-color:#def5de'>green</span> have been changed but not yet saved.</html>";

    private final TreatmentTableModel model;
    private final JTable table;
    private boolean saved;

    /**
     * @param owner          the main window
     * @param treatments     the treatments to edit; must not be null
     * @param highlightedIds IDs of treatments to highlight; must not be null
     * @throws IllegalArgumentException if a list or set is null
     */
    public TreatmentEditorDialog(Frame owner, List<Treatment> treatments, Set<Integer> highlightedIds) {
        super(owner, "Edit Treatment Start Hours", true);
        this.model = new TreatmentTableModel(treatments, highlightedIds);
        this.table = createTable();
        setContentPane(createContent());
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        pack();
        setLocationRelativeTo(owner);
    }

    /**
     * Shows the dialog and waits for the user to finish.
     *
     * @return the confirmed changes (new start hour keyed by treatment ID), or an empty map if cancelled
     */
    public Map<Integer, Integer> showAndGetChanges() {
        setVisible(true);
        return saved ? model.getChangedStartHours() : Collections.emptyMap();
    }

    /**
     * Builds the table, with a drop-down editor for start hours and row colouring.
     */
    private JTable createTable() {
        JTable created = new JTable(model);
        created.setRowHeight(30);
        created.setShowVerticalLines(false);
        created.setShowHorizontalLines(true);
        created.setGridColor(Theme.LINE);
        created.setFillsViewportHeight(true);
        created.getColumnModel().getColumn(TreatmentTableModel.START_HOUR_COLUMN)
                .setCellEditor(new DefaultCellEditor(new JComboBox<>(Hours.allLabels())));
        created.setDefaultRenderer(Object.class, new HighlightingRenderer());
        created.setDefaultRenderer(Integer.class, new HighlightingRenderer());
        created.getTableHeader().setReorderingAllowed(false);
        if (created.getTableHeader().getDefaultRenderer() instanceof JLabel) {
            ((JLabel) created.getTableHeader().getDefaultRenderer()).setHorizontalAlignment(JLabel.LEADING);
        }
        for (int column = 0; column < COLUMN_WIDTHS.length; column++) {
            created.getColumnModel().getColumn(column).setPreferredWidth(COLUMN_WIDTHS[column]);
        }
        return created;
    }

    /**
     * Lays out the instructions, table and buttons.
     */
    private JPanel createContent() {
        JPanel heading = new JPanel(new BorderLayout(0, 8));
        heading.setOpaque(false);
        heading.add(Theme.createLabel("Change treatment start hours", Font.BOLD, 5f, Theme.INK),
                BorderLayout.NORTH);
        heading.add(new JLabel(INSTRUCTIONS), BorderLayout.CENTER);
        JPanel content = new JPanel(new BorderLayout(0, 14));
        content.setBackground(Theme.PAGE);
        content.setBorder(BorderFactory.createEmptyBorder(16, 20, 12, 20));
        content.add(heading, BorderLayout.NORTH);
        JScrollPane scroll = new JScrollPane(table);
        scroll.setPreferredSize(new Dimension(860, 460));
        scroll.setBorder(BorderFactory.createLineBorder(Theme.LINE));
        content.add(scroll, BorderLayout.CENTER);
        content.add(createButtons(), BorderLayout.SOUTH);
        return content;
    }

    /**
     * Creates the Save and Cancel buttons.
     */
    private JPanel createButtons() {
        JPanel buttons = new JPanel(new BorderLayout());
        buttons.setOpaque(false);
        buttons.add(Theme.createButtonRow(Theme.createButton("Cancel", false, this::dispose),
                Theme.createButton("Save changes and regenerate schedule", true, this::confirmAndClose)),
                BorderLayout.EAST);
        return buttons;
    }

    /**
     * Shows the pending changes and closes the dialog if the user confirms them.
     */
    private void confirmAndClose() {
        if (table.isEditing()) {
            table.getCellEditor().stopCellEditing();
        }
        List<String> changes = model.describeChanges();
        if (changes.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No start hours have been changed.",
                    "Nothing to save", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        String summary = "The following start hours will be saved to the database:\n\n  "
                + String.join("\n  ", changes) + "\n\nSave these changes?";
        int choice = JOptionPane.showConfirmDialog(this, summary, "Confirm changes",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (choice == JOptionPane.YES_OPTION) {
            saved = true;
            dispose();
        }
    }

    /**
     * Colours rows that are part of a conflict or have unsaved changes.
     */
    private final class HighlightingRenderer extends DefaultTableCellRenderer {
        private static final long serialVersionUID = 1L;

        @Override
        public Component getTableCellRendererComponent(JTable source, Object value, boolean isSelected,
                                                       boolean hasFocus, int row, int column) {
            Component cell = super.getTableCellRendererComponent(source, value, isSelected, hasFocus, row, column);
            setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
            if (!isSelected) {
                cell.setBackground(chooseRowColour(row));
            }
            return cell;
        }

        private Color chooseRowColour(int row) {
            if (model.isChanged(row)) {
                return CHANGED_COLOUR;
            }
            return model.isHighlighted(row) ? CONFLICT_COLOUR : Theme.SURFACE;
        }
    }
}
