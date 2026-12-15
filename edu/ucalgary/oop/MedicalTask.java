package edu.ucalgary.oop;

import java.util.Optional;

/**
 * A care task prescribed by the vet. Its timing comes directly from the
 * treatment's start hour and the task's maximum window, so the scheduler
 * never moves it outside what the vet specified.
 *
 * @author Jung Park, assisted with Claude Opus 5.5
 * @version 1.0
 * @since 1.0
 */
public class MedicalTask extends CareTask {
    private final Treatment treatment;

    /**
     * @param treatment the treatment to perform; must not be null
     * @throws IllegalArgumentException if the treatment is null
     */
    public MedicalTask(Treatment treatment) {
        super(TaskCategory.MEDICAL, startHourOf(treatment), treatment.getTask().getMaxWindowHours());
        this.treatment = treatment;
    }

    /**
     * Validates the treatment before the superclass constructor uses it.
     */
    private static int startHourOf(Treatment treatment) {
        if (treatment == null) {
            throw new IllegalArgumentException("A medical task needs a treatment.");
        }
        return treatment.getStartHour();
    }

    /** {@inheritDoc} */
    @Override
    public String getDescription() {
        return treatment.getTask().getDescription();
    }

    /** {@inheritDoc} */
    @Override
    public String getAnimalNames() {
        return treatment.getAnimal().getNickname();
    }

    /** {@inheritDoc} */
    @Override
    public int getTotalMinutes() {
        return treatment.getTask().getDurationMinutes();
    }

    /** Medical tasks have no quantity; always 0. */
    @Override
    public int getQuantity() {
        return 0;
    }

    /** @return the treatment this task performs (never empty) */
    @Override
    public Optional<Treatment> getTreatment() {
        return Optional.of(treatment);
    }
}
