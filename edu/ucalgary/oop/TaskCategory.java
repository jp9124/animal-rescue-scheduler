package edu.ucalgary.oop;

/**
 * The kinds of care task that can appear in a schedule. The declaration
 * order is also the priority used to break ties between equally flexible
 * tasks: medical care first, then feeding, then cage cleaning.
 *
 * @author Jung Park, assisted with Claude Opus 5.5
 * @version 1.0
 * @since 1.0
 */
public enum TaskCategory {
    /** A treatment prescribed by the vet (including feeding orphans). */
    MEDICAL,
    /** Routine feeding of a group of animals of one species. */
    FEEDING,
    /** Daily cleaning of one cage. */
    CLEANING
}
