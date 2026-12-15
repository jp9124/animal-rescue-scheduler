package edu.ucalgary.oop;

import org.junit.runner.RunWith;
import org.junit.runners.Suite;

/**
 * Runs every unit test in the project:
 * {@code java -cp "build:lib/junit-4.13.2.jar:lib/hamcrest-core-1.3.jar" org.junit.runner.JUnitCore edu.ucalgary.oop.AllTests}
 *
 * @author Claude (Opus 5.5) - one-shot solution
 * @version 1.0
 */
@RunWith(Suite.class)
@Suite.SuiteClasses({
    HoursTest.class,
    AnimalSpeciesTest.class,
    AnimalTaskTreatmentTest.class,
    CareTaskTest.class,
    FeedingTaskTest.class,
    ScheduleTest.class,
    SchedulerTest.class,
    CareTaskFactoryTest.class,
    ScheduleOutputTest.class,
    TreatmentDatabaseTest.class,
    UserInterfaceTest.class
})
public class AllTests {
}
