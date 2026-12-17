# EWR Volunteer Scheduler

Version 1.0. ENSF 380 W23 final project: a daily volunteer task scheduler for Example Wildlife Rescue (EWR).

The program reads the staff vet's treatments from the EWR MySQL database and adds each species' feeding
and daily cage cleaning. It then builds a schedule for the next day, one hour at a time. The schedule is
shown in a window and saved to a text file. If the backup volunteer is needed, the program will not
finish until the volunteer scheduler confirms they have been called for each such hour. If no schedule is
possible, the program explains which treatments are in conflict. Treatment start hours can then be changed
in the database on the vet's advice, and the schedule is regenerated.

## Project layout

```
edu/ucalgary/oop/   all source files (package edu.ucalgary.oop)
test/edu/ucalgary/oop/  unit tests and test helpers (package edu.ucalgary.oop)
lib/                junit-4.13.2.jar, hamcrest-core-1.3.jar, mysql-connector-j-8.4.0.jar,
                    flatlaf-3.8.jar (modern window theme, Apache 2.0 licence)
treatments.sql      the EWR database (reconstructed from the handout's task list)
sample_schedule.txt the schedule produced from treatments.sql
docs/UML.md         UML class diagram (Mermaid source) and design notes
docs/timeline.png   the main window showing the sample schedule
docs/uml.svg, uml.png  the rendered UML diagram
```

## Running the program (for users)

1. **Load the database** (MySQL user `oop`, password `password`, as in the course):
   ```
   mysql -u oop -p < treatments.sql
   ```
2. **Compile** from the project folder:
   ```
   javac -cp ".:lib/*" edu/ucalgary/oop/*.java
   ```
3. **Run**:
   ```
   java -cp ".:lib/*" edu.ucalgary.oop.EWRScheduler
   ```
   To use a different database, pass the JDBC URL, user and password:
   ```
   java -cp ".:lib/*" edu.ucalgary.oop.EWRScheduler jdbc:mysql://localhost/EWR oop password
   ```
   On Windows, use `;` instead of `:` in class paths.

### Using the program

1. Click **Generate Tomorrow's Schedule**. The schedule appears in the window and is saved as
   `schedule_YYYY-MM-DD.txt` in the folder you started the program from. If that file can't be written,
   you'll be asked to choose another location.
   The tiles at the top total the day's work, free time, and full, empty and backup hours.
   The **Timeline** tab shows the day at a glance: one row per hour, with blocks sized by minutes and
   coloured by kind of work (vet treatment, feeding or cage cleaning). Grey is free time, and the note
   beside each row says how much is left or that the backup volunteer is needed. Point at a block for its
   details. The **Details** tab has the full text table.

   ![Timeline of the sample schedule](docs/timeline.png)
2. If the backup volunteer is needed, a dialog appears for each hour. Call the backup volunteer and click
   **I have called the backup volunteer**. The program keeps asking until you confirm.
3. If no schedule is possible, you'll see which hour is over-full and which vet treatments could be
   moved. After speaking with the staff vet, click **Edit treatment start hours**. Treatments involved in
   the conflict are highlighted in red. Choose new start hours from the drop-down lists, then click
   **Save changes and regenerate schedule**. The changes are saved to the database and a new schedule is
   built.
4. You can change start hours at any time with **Edit Treatment Start Hours**.

## Running the tests

```
javac -cp ".:lib/*" -d build edu/ucalgary/oop/*.java test/edu/ucalgary/oop/*.java
java -cp "build:lib/junit-4.13.2.jar:lib/hamcrest-core-1.3.jar" org.junit.runner.JUnitCore edu.ucalgary.oop.AllTests
```

The suite has 200 tests across 12 test classes. They don't need a database: database row mapping is
tested with a fake `ResultSet`, and failing connections aren't unit tested, as the handout allows.

## How the schedule is built (for programmers)

The scheduler follows the volunteer scheduler's manual process (`Scheduler`):

1. **Tasks.** `CareTaskFactory` creates one `MedicalTask` per treatment and one `FeedingTask` per species.
   Animals whose feeding is already a vet treatment, such as bottle-fed orphans, are left out of the
   regular feeding. It also creates one `CleaningTask` per animal record, since a litter shares one cage.
2. **Order.** Tasks are scheduled least flexible first: window size, then medical, feeding, cleaning,
   then start hour, then longest first (`CareTask.SCHEDULING_ORDER`).
3. **Placement.** Each task goes in the earliest allowed hour with enough time. A feeding first tries to
   feed the whole group in one hour, because preparation is done once. Only if no hour has room is it
   split into sessions across its window, each with its own preparation time. Windows that cross
   midnight wrap around (11 PM for 3 hours means 11 PM, 12 AM, 1 AM).
4. **Backup volunteer.** It's called only when a task can't fit in any allowed hour. It's called for the
   allowed hour with the most free time, and the rest of that hour is then filled assuming two people
   (120 minutes).
5. **Impossible schedules.** If a task still doesn't fit, a `ScheduleImpossibleException` names the
   over-full hours and the treatments that could be moved.

Planning is free of side effects: `CareTask.planPlacement` returns `Placement`s without changing the
schedule, and only `Schedule.addPlacements` and `HourSlot.requireBackup` change state.

### Extending the program

- **A new species:** add a constant to `AnimalSpecies` with its activity pattern, feeding, prep and
  cleaning times.
- **A new kind of care task:** subclass `CareTask`. Override `planPlacement` if the task can be split.
- **A different output format:** write another formatter alongside `ScheduleFormatter`.

### Database schema

`ANIMALS(AnimalID, AnimalNickname, AnimalSpecies)`, `TASKS(TaskID, Description, Duration, MaxWindow)` and
`TREATMENTS(TreatmentID, AnimalID, TaskID, StartHour)`. `MaxWindow` is the number of consecutive hours,
starting at `StartHour`, in which the task may be done. A task whose description contains "feed" (such as
"Kit feeding") is treated as the animal's feeding.

## Assumptions

- The original `treatments.sql` wasn't available, so it was rebuilt from the handout's full task list.
  Table and column names follow the original EWR schema.
- Cage cleaning has no preparation time, so cages are cleaned individually in whatever free time remains.
- The schedule is for the day after the program is run, since the volunteer scheduler runs it each evening.

## Authors

Claude (Opus 5.5), one-shot solution.
