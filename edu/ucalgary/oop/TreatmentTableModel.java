package edu.ucalgary.oop;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.swing.table.AbstractTableModel;

/**
 * Table model behind the treatment editor. It shows each treatment and lets
 * only the start hour be changed. Changes are kept in memory until the user
 * saves them, so nothing reaches the database by accident.
 *
 * @author Jung Park, assisted with Claude Opus 5.5
 * @version 1.0
 * @since 1.0
 */
public class TreatmentTableModel extends AbstractTableModel {
    private static final long serialVersionUID = 1L;

    /** Column showing the animal's nickname. */
    public static final int ANIMAL_COLUMN = 0;
    /** Column showing the species. */
    public static final int SPECIES_COLUMN = 1;
    /** Column showing the treatment description. */
    public static final int TREATMENT_COLUMN = 2;
    /** Column showing how long the treatment takes. */
    public static final int MINUTES_COLUMN = 3;
    /** Column showing the hours the treatment may be done in. */
    public static final int ALLOWED_HOURS_COLUMN = 4;
    /** The only editable column: the start hour. */
    public static final int START_HOUR_COLUMN = 5;

    private static final String[] COLUMN_NAMES =
            {"Animal", "Species", "Treatment", "Minutes", "May be done at", "Start hour"};

    private final transient List<Treatment> treatments;
    private final transient Set<Integer> highlightedIds;
    private final transient Map<Integer, Integer> newStartHours = new HashMap<>();

    /**
     * @param treatments     the treatments to show; must not be null or contain null
     * @param highlightedIds IDs of treatments to highlight (e.g. those causing a conflict); must not be null
     * @throws IllegalArgumentException if an argument is null
     */
    public TreatmentTableModel(List<Treatment> treatments, Set<Integer> highlightedIds) {
        if (treatments == null || treatments.contains(null) || highlightedIds == null) {
            throw new IllegalArgumentException("The treatments and highlighted treatments are required.");
        }
        this.treatments = List.copyOf(treatments);
        this.highlightedIds = Set.copyOf(highlightedIds);
    }

    /** {@inheritDoc} */
    @Override
    public int getRowCount() {
        return treatments.size();
    }

    /** {@inheritDoc} */
    @Override
    public int getColumnCount() {
        return COLUMN_NAMES.length;
    }

    /** {@inheritDoc} */
    @Override
    public String getColumnName(int column) {
        return COLUMN_NAMES[column];
    }

    /** Only the start hour can be edited. */
    @Override
    public boolean isCellEditable(int row, int column) {
        return column == START_HOUR_COLUMN;
    }

    /** {@inheritDoc} */
    @Override
    public Object getValueAt(int row, int column) {
        Treatment treatment = treatments.get(row);
        switch (column) {
            case ANIMAL_COLUMN:
                return treatment.getAnimal().getNickname();
            case SPECIES_COLUMN:
                return treatment.getAnimal().getSpecies().getDisplayName();
            case TREATMENT_COLUMN:
                return treatment.getTask().getDescription();
            case MINUTES_COLUMN:
                return treatment.getTask().getDurationMinutes();
            case ALLOWED_HOURS_COLUMN:
                return describeAllowedHours(row);
            default:
                return Hours.format(getStartHour(row));
        }
    }

    /**
     * Records a new start hour typed or chosen by the user. Values that are
     * not recognisable hours are ignored, leaving the previous value.
     *
     * @param value  the new start hour, e.g. "10 PM"
     * @param row    the row being edited
     * @param column must be the start hour column; other columns are ignored
     */
    @Override
    public void setValueAt(Object value, int row, int column) {
        if (column != START_HOUR_COLUMN || value == null) {
            return;
        }
        try {
            setStartHour(row, Hours.parse(value.toString()));
        } catch (IllegalArgumentException e) {
            return; // Keep the previous hour; the editor only offers valid hours anyway.
        }
    }

    /**
     * Changes the start hour of a row (in memory only).
     *
     * @param row  the row to change
     * @param hour the new start hour (0-23)
     * @throws IllegalArgumentException  if the hour is invalid
     * @throws IndexOutOfBoundsException if the row does not exist
     */
    public void setStartHour(int row, int hour) {
        Hours.validate(hour);
        Treatment treatment = treatments.get(row);
        if (hour == treatment.getStartHour()) {
            newStartHours.remove(treatment.getTreatmentId());
        } else {
            newStartHours.put(treatment.getTreatmentId(), hour);
        }
        fireTableRowsUpdated(row, row);
    }

    /**
     * @param row the row
     * @return the start hour shown for the row, including unsaved changes
     */
    public int getStartHour(int row) {
        Treatment treatment = treatments.get(row);
        return newStartHours.getOrDefault(treatment.getTreatmentId(), treatment.getStartHour());
    }

    /**
     * @param row the row
     * @return a description of the hours the treatment may be done in, based on the shown start hour
     */
    public String describeAllowedHours(int row) {
        Treatment treatment = treatments.get(row);
        int start = getStartHour(row);
        int window = treatment.getTask().getMaxWindowHours();
        if (window == 1) {
            return "Exactly " + Hours.format(start);
        }
        return Hours.format(start) + " to " + Hours.format(Hours.wrap(start + window - 1));
    }

    /**
     * @param row the row
     * @return true if the row's start hour has an unsaved change
     */
    public boolean isChanged(int row) {
        return newStartHours.containsKey(treatments.get(row).getTreatmentId());
    }

    /**
     * @param row the row
     * @return true if the row should be highlighted as part of a scheduling conflict
     */
    public boolean isHighlighted(int row) {
        return highlightedIds.contains(treatments.get(row).getTreatmentId());
    }

    /** @return the unsaved changes: new start hour keyed by treatment ID */
    public Map<Integer, Integer> getChangedStartHours() {
        return Map.copyOf(newStartHours);
    }

    /**
     * @return one line per unsaved change, e.g. "Eyedrops (Loner): 10 PM -> 9 PM", in table order
     */
    public List<String> describeChanges() {
        Map<Integer, String> lines = new LinkedHashMap<>();
        for (Treatment treatment : treatments) {
            Integer newHour = newStartHours.get(treatment.getTreatmentId());
            if (newHour != null) {
                lines.put(treatment.getTreatmentId(), treatment.getLabel() + ": "
                        + Hours.format(treatment.getStartHour()) + " -> " + Hours.format(newHour));
            }
        }
        return new ArrayList<>(lines.values());
    }
}
