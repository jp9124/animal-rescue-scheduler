package edu.ucalgary.oop;

import java.util.List;

/**
 * Thrown when the day's care tasks cannot all be fitted into the schedule,
 * even with the backup volunteer. The message is written for the volunteer
 * scheduler and explains which hours are over-full and which vet treatments
 * could be moved to fix the problem.
 *
 * @author Jung Park, assisted with Claude Opus 5.5
 * @version 1.0
 * @since 1.0
 */
public class ScheduleImpossibleException extends Exception {
    private static final long serialVersionUID = 1L;

    private final transient List<Integer> problemHours;
    private final transient List<Treatment> movableTreatments;

    /**
     * @param message           a user-facing explanation of the problem and how to fix it
     * @param problemHours      the hours that are over-full; must not be null
     * @param movableTreatments the vet treatments that could be moved; must not be null
     * @throws IllegalArgumentException if a list is null
     */
    public ScheduleImpossibleException(String message, List<Integer> problemHours,
                                       List<Treatment> movableTreatments) {
        super(message);
        if (problemHours == null || movableTreatments == null) {
            throw new IllegalArgumentException("The problem hours and treatments must be provided.");
        }
        this.problemHours = List.copyOf(problemHours);
        this.movableTreatments = List.copyOf(movableTreatments);
    }

    /** @return the over-full hours (0-23) */
    public List<Integer> getProblemHours() {
        return problemHours;
    }

    /** @return the vet treatments in the over-full hours that could be moved */
    public List<Treatment> getMovableTreatments() {
        return movableTreatments;
    }
}
