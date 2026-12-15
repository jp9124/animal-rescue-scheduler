package edu.ucalgary.oop;

/**
 * A task prescribed by the vet for one animal at a given start hour, as
 * recorded in the TREATMENTS database table. Treatment is the association
 * class between {@link Animal} and {@link Task}. Instances are immutable.
 *
 * @author Jung Park, assisted with Claude Opus 5.5
 * @version 1.0
 * @since 1.0
 */
public class Treatment {
    private final int treatmentId;
    private final Animal animal;
    private final Task task;
    private final int startHour;

    /**
     * Creates a treatment.
     *
     * @param treatmentId the database ID; must be positive
     * @param animal      the animal being treated; must not be null
     * @param task        the task to perform; must not be null
     * @param startHour   the first hour (0-23) in which the task may be done
     * @throws IllegalArgumentException if any argument is invalid
     */
    public Treatment(int treatmentId, Animal animal, Task task, int startHour) {
        if (treatmentId <= 0) {
            throw new IllegalArgumentException("A treatment ID must be positive, but was " + treatmentId + ".");
        }
        if (animal == null || task == null) {
            throw new IllegalArgumentException("Treatment " + treatmentId + " must have an animal and a task.");
        }
        Hours.validate(startHour);
        this.treatmentId = treatmentId;
        this.animal = animal;
        this.task = task;
        this.startHour = startHour;
    }

    /** @return the database ID of the treatment */
    public int getTreatmentId() {
        return treatmentId;
    }

    /** @return the animal receiving the treatment */
    public Animal getAnimal() {
        return animal;
    }

    /** @return the task to perform */
    public Task getTask() {
        return task;
    }

    /** @return the first hour (0-23) in which the task may be done */
    public int getStartHour() {
        return startHour;
    }

    /**
     * Creates a copy of this treatment with a different start hour. This
     * treatment is not changed.
     *
     * @param newStartHour the new start hour (0-23)
     * @return a new Treatment with the same ID, animal and task
     * @throws IllegalArgumentException if the hour is invalid
     */
    public Treatment withStartHour(int newStartHour) {
        return new Treatment(treatmentId, animal, task, newStartHour);
    }

    /**
     * @return a label such as "Eyedrops (Loner)"
     */
    public String getLabel() {
        return task.getDescription() + " (" + animal.getNickname() + ")";
    }
}
