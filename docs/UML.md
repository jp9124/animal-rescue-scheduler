# EWR Volunteer Scheduler: UML Class Diagram

All classes are in package `edu.ucalgary.oop`. Notation: `+` public, `-` private, `#` protected,
`~` package-private, `$` static (shown underlined in rendered UML), `*` abstract.
Constants are `static final` and written in UPPER_CASE. Default values are shown with `= value`.
Exceptions thrown are listed after each method with `throws`.

The diagram is Mermaid, which GitHub renders directly. In VS Code, use a Mermaid preview extension.

```mermaid
classDiagram
    direction TB

    %% ===================== Domain records (database) =====================
    class Animal {
        -animalId : int
        -nickname : String
        -species : AnimalSpecies
        +Animal(animalId : int, nickname : String, species : AnimalSpecies) throws IllegalArgumentException
        +getAnimalId() int
        +getNickname() String
        +getSpecies() AnimalSpecies
        +toString() String
    }

    class Task {
        +FEEDING_KEYWORD : String$ = "feed"
        -taskId : int
        -description : String
        -durationMinutes : int
        -maxWindowHours : int
        +Task(taskId : int, description : String, durationMinutes : int, maxWindowHours : int) throws IllegalArgumentException
        +getTaskId() int
        +getDescription() String
        +getDurationMinutes() int
        +getMaxWindowHours() int
        +isFeedingTask() boolean
    }

    class Treatment {
        <<association class>>
        -treatmentId : int
        -animal : Animal
        -task : Task
        -startHour : int
        +Treatment(treatmentId : int, animal : Animal, task : Task, startHour : int) throws IllegalArgumentException
        +getTreatmentId() int
        +getAnimal() Animal
        +getTask() Task
        +getStartHour() int
        +withStartHour(newStartHour : int) Treatment throws IllegalArgumentException
        +getLabel() String
    }

    class AnimalSpecies {
        <<enumeration>>
        COYOTE
        FOX
        PORCUPINE
        RACCOON
        BEAVER
        -databaseValue : String
        -pluralName : String
        -activityPattern : ActivityPattern
        -feedingMinutesPerAnimal : int
        -feedingPrepMinutes : int
        -cageCleaningMinutes : int
        +fromDatabaseValue(value : String)$ AnimalSpecies throws IllegalArgumentException
        +getDisplayName() String
        +getPluralName() String
        +getActivityPattern() ActivityPattern
        +getFeedingMinutesPerAnimal() int
        +getFeedingPrepMinutes() int
        +getCageCleaningMinutes() int
    }

    class ActivityPattern {
        <<enumeration>>
        NOCTURNAL = 0
        DIURNAL = 8
        CREPUSCULAR = 19
        +FEEDING_WINDOW_HOURS : int$ = 3
        -feedingStartHour : int
        +getFeedingStartHour() int
    }

    class TaskCategory {
        <<enumeration>>
        MEDICAL
        FEEDING
        CLEANING
    }

    %% ===================== Care tasks (inheritance) =====================
    class Comparable~T~ {
        <<interface>>
        +compareTo(other : T) int
    }

    class CareTask {
        <<abstract>>
        +SCHEDULING_ORDER : Comparator~CareTask~$
        -category : TaskCategory
        -startHour : int
        -windowHours : int
        #CareTask(category : TaskCategory, startHour : int, windowHours : int) throws IllegalArgumentException
        +getDescription()* String
        +getAnimalNames()* String
        +getTotalMinutes()* int
        +getQuantity()* int
        +getTreatment() Optional~Treatment~
        +getCategory() TaskCategory
        +getStartHour() int
        +getWindowHours() int
        +getLabel() String
        +getAllowedHours() List~Integer~
        +planPlacement(schedule : Schedule) List~Placement~ throws IllegalArgumentException
        +createEntry() ScheduleEntry
        +compareTo(other : CareTask) int
    }

    class MedicalTask {
        -treatment : Treatment
        +MedicalTask(treatment : Treatment) throws IllegalArgumentException
        -startHourOf(treatment : Treatment)$ int
        +getDescription() String
        +getAnimalNames() String
        +getTotalMinutes() int
        +getQuantity() int
        +getTreatment() Optional~Treatment~
    }

    class FeedingTask {
        -species : AnimalSpecies
        -animals : List~Animal~
        +FeedingTask(species : AnimalSpecies, animals : List~Animal~) throws IllegalArgumentException
        -feedingStartHourOf(species : AnimalSpecies)$ int
        -validateAnimals(species : AnimalSpecies, animals : List~Animal~)$ void
        +getSpecies() AnimalSpecies
        +getAnimals() List~Animal~
        +getDescription() String
        +getAnimalNames() String
        +getTotalMinutes() int
        +getQuantity() int
        +minutesToFeed(animalCount : int) int throws IllegalArgumentException
        +maxAnimalsFeedableIn(availableMinutes : int) int throws IllegalArgumentException
        +planPlacement(schedule : Schedule) List~Placement~
        +planSplitPlacement(schedule : Schedule) List~Placement~ throws IllegalArgumentException
        +createSessionEntry(group : List~Animal~) ScheduleEntry throws IllegalArgumentException
        -describeFeeding(count : int) String
        -joinNicknames(group : List~Animal~)$ String
    }

    class CleaningTask {
        +DESCRIPTION : String$ = "Clean cage"
        -animal : Animal
        +CleaningTask(animal : Animal) throws IllegalArgumentException
        +getAnimal() Animal
        +getDescription() String
        +getAnimalNames() String
        +getTotalMinutes() int
        +getQuantity() int
    }

    %% ===================== Schedule structure (composition) =====================
    class Schedule {
        -slots : List~HourSlot~
        +Schedule()
        +getSlot(hour : int) HourSlot throws IllegalArgumentException
        +getSlots() List~HourSlot~
        +addPlacements(placements : List~Placement~) void throws IllegalArgumentException
        +getHoursRequiringBackup() List~Integer~
        +requiresBackup() boolean
        +getAllEntries() List~ScheduleEntry~
        +getTotalScheduledMinutes() int
        +getTotalAvailableMinutes() int
        +countFullHours() int
        +countEmptyHours() int
    }

    class HourSlot {
        +MINUTES_PER_VOLUNTEER : int$ = 60
        -hour : int
        -entries : List~ScheduleEntry~ = new ArrayList
        -backupRequired : boolean = false
        +HourSlot(hour : int) throws IllegalArgumentException
        +getHour() int
        +isBackupRequired() boolean
        +requireBackup() void
        +getCapacityMinutes() int
        +getUsedMinutes() int
        +getAvailableMinutes() int
        +canFit(minutes : int) boolean throws IllegalArgumentException
        +addEntry(entry : ScheduleEntry) void throws IllegalArgumentException
        +getEntries() List~ScheduleEntry~
        +isEmpty() boolean
    }

    class ScheduleEntry {
        -source : CareTask
        -description : String
        -animalNames : String
        -quantity : int
        -minutes : int
        +ScheduleEntry(source : CareTask, description : String, animalNames : String, quantity : int, minutes : int) throws IllegalArgumentException
        +getSource() CareTask
        +getDescription() String
        +getAnimalNames() String
        +getQuantity() int
        +getMinutes() int
        +getLabel() String
        +getQuantityLabel() String
    }

    class Placement {
        -hour : int
        -entry : ScheduleEntry
        +Placement(hour : int, entry : ScheduleEntry) throws IllegalArgumentException
        +getHour() int
        +getEntry() ScheduleEntry
    }

    %% ===================== Scheduling logic =====================
    class Scheduler {
        -tasks : List~CareTask~
        +Scheduler(tasks : List~CareTask~) throws IllegalArgumentException
        +getTasks() List~CareTask~
        +getTasksInSchedulingOrder() List~CareTask~
        +createSchedule() Schedule throws ScheduleImpossibleException
        +placeTaskCallingBackupIfNeeded(task : CareTask, schedule : Schedule)$ boolean throws IllegalArgumentException
        +chooseHourForBackup(task : CareTask, schedule : Schedule)$ OptionalInt throws IllegalArgumentException
        +findMovableTreatments(task : CareTask, schedule : Schedule, unscheduled : List~CareTask~)$ List~Treatment~ throws IllegalArgumentException
        +createImpossibleException(task : CareTask, schedule : Schedule, unscheduled : List~CareTask~)$ ScheduleImpossibleException throws IllegalArgumentException
        +describeImpossibleTask(task : CareTask, movable : List~Treatment~)$ String throws IllegalArgumentException
    }

    class ScheduleImpossibleException {
        -serialVersionUID : long$ = 1
        -problemHours : List~Integer~
        -movableTreatments : List~Treatment~
        +ScheduleImpossibleException(message : String, problemHours : List~Integer~, movableTreatments : List~Treatment~) throws IllegalArgumentException
        +getProblemHours() List~Integer~
        +getMovableTreatments() List~Treatment~
    }

    class Exception {
        <<java.lang>>
    }

    class CareTaskFactory {
        <<utility>>
        -CareTaskFactory()
        +createAllTasks(animals : List~Animal~, treatments : List~Treatment~)$ List~CareTask~ throws IllegalArgumentException
        +createMedicalTasks(treatments : List~Treatment~)$ List~MedicalTask~ throws IllegalArgumentException
        +findAnimalsFedByTreatments(treatments : List~Treatment~)$ Set~Integer~ throws IllegalArgumentException
        +createFeedingTasks(animals : List~Animal~, excludedAnimalIds : Set~Integer~)$ List~FeedingTask~ throws IllegalArgumentException
        +createCleaningTasks(animals : List~Animal~)$ List~CleaningTask~ throws IllegalArgumentException
        -groupBySpecies(animals : List~Animal~, excluded : Set~Integer~)$ Map
        -requireNoNulls(list : List, name : String)$ void
    }

    class Hours {
        <<utility>>
        +HOURS_PER_DAY : int$ = 24
        -HOUR_PATTERN : Pattern$
        -Hours()
        +isValid(hour : int)$ boolean
        +validate(hour : int)$ void throws IllegalArgumentException
        +wrap(hour : int)$ int
        +format(hour : int)$ String throws IllegalArgumentException
        +formatList(hours : List~Integer~)$ String throws IllegalArgumentException
        +allLabels()$ String[]
        +parse(text : String)$ int throws IllegalArgumentException
        -parse24HourValue(value : int, original : String)$ int
        -parse12HourValue(value : int, suffix : String, original : String)$ int
        -invalidHour(original : String)$ IllegalArgumentException
    }

    %% ===================== Input / output =====================
    class TreatmentDatabase {
        +DEFAULT_URL : String$ = "jdbc:mysql://localhost/EWR"
        +DEFAULT_USERNAME : String$ = "oop"
        +DEFAULT_PASSWORD : String$ = "password"
        ~SELECT_ANIMALS : String$
        ~SELECT_TASKS : String$
        ~SELECT_TREATMENTS : String$
        ~UPDATE_START_HOUR : String$
        -url : String
        -username : String
        -password : String
        +TreatmentDatabase()
        +TreatmentDatabase(url : String, username : String, password : String) throws IllegalArgumentException
        +getUrl() String
        +getUsername() String
        #openConnection() Connection throws SQLException
        +loadAnimals() List~Animal~ throws SQLException
        +loadTasks() Map~Integer, Task~ throws SQLException
        +loadTreatments(animals : List~Animal~) List~Treatment~ throws SQLException, IllegalArgumentException
        +updateStartHours(newStartHours : Map~Integer, Integer~) void throws SQLException, IllegalArgumentException
        -applyStartHourUpdates(connection : Connection, newStartHours : Map~Integer, Integer~)$ void throws SQLException
        +validateStartHours(newStartHours : Map~Integer, Integer~)$ void throws IllegalArgumentException
        +readAnimals(results : ResultSet)$ List~Animal~ throws SQLException
        +readTasks(results : ResultSet)$ Map~Integer, Task~ throws SQLException
        +readTreatments(results : ResultSet, animals : Map~Integer, Animal~, tasks : Map~Integer, Task~)$ List~Treatment~ throws SQLException
        +indexById(animals : List~Animal~)$ Map~Integer, Animal~
    }

    class ScheduleFormatter {
        +TITLE : String$
        +BACKUP_MARKER : String$ = "*"
        +NO_TASKS_TEXT : String$
        -NEWLINE : String$
        -DATE_FORMAT : DateTimeFormatter$
        -TIME_WIDTH : int$ = 7
        -MIN_TASK_WIDTH : int$ = 30
        +format(schedule : Schedule, date : LocalDate) String throws IllegalArgumentException
        +calculateTaskColumnWidth(schedule : Schedule) int
        +formatSlot(slot : HourSlot, taskWidth : int) String
        +formatTimeLabel(slot : HourSlot) String
        +formatBackupSummary(schedule : Schedule) String
        -joinHours(hours : List~Integer~)$ String
        -formatRow(time, task, qty, spent, available : String, taskWidth : int)$ String
        -formatSeparator(taskWidth : int)$ String
    }

    class Theme {
        <<utility>>
        +PAGE : Color$
        +SURFACE : Color$
        +INK : Color$
        +SECONDARY_INK : Color$
        +LINE : Color$
        -Theme()
        +install()$ void
        -applyLookAndFeel(className : String)$ boolean
        +createButton(text : String, primary : boolean, action : Runnable)$ JButton
        +createButtonRow(buttons : JButton...)$ JComponent
        +createLabel(text : String, style : int, sizeChange : float, colour : Color)$ JLabel
        +cardBorder(vertical : int, horizontal : int)$ Border
    }

    class DaySummaryPanel {
        -work : JLabel
        -free : JLabel
        -full : JLabel
        -empty : JLabel
        -backup : JLabel
        +DaySummaryPanel()
        +showSchedule(schedule : Schedule) void throws IllegalArgumentException
        -createValueLabel()$ JLabel
        -addTile(name : String, value : JLabel) void
    }

    class ScheduleTimeline {
        +NO_SCHEDULE_TEXT : String$
        -schedule : Schedule
        +ScheduleTimeline()
        +setSchedule(schedule : Schedule) void
        +describeDay(schedule : Schedule)$ String throws IllegalArgumentException
        +formatDuration(minutes : int)$ String throws IllegalArgumentException
        +describeSlot(slot : HourSlot)$ String
        ~blockBounds(hour : int, index : int) Rectangle throws IllegalStateException
        +getToolTipText(event : MouseEvent) String
        #paintComponent(graphics : Graphics) void
    }

    class ScheduleWriter {
        <<utility>>
        +FILE_PREFIX : String$ = "schedule_"
        +FILE_EXTENSION : String$ = ".txt"
        -ScheduleWriter()
        +defaultFileName(date : LocalDate)$ String throws IllegalArgumentException
        +write(text : String, file : Path)$ void throws IOException, IllegalArgumentException
    }

    %% ===================== GUI =====================
    class JFrame {
        <<javax.swing>>
    }
    class JPanel {
        <<javax.swing>>
    }
    class JDialog {
        <<javax.swing>>
    }
    class AbstractTableModel {
        <<javax.swing.table>>
    }

    class EWRScheduler {
        -EWRScheduler()
        +main(args : String[])$ void
        +createDatabase(args : String[])$ TreatmentDatabase
    }

    class SchedulerGUI {
        +WINDOW_TITLE : String$
        -INSTRUCTIONS : String$
        -EMPTY_SCHEDULE_TEXT : String$
        -database : TreatmentDatabase
        -scheduleArea : JTextArea
        -timeline : ScheduleTimeline
        -scheduleViews : JTabbedPane
        -summary : DaySummaryPanel
        -views : JPanel
        -dateLabel : JLabel
        -statusLabel : JLabel
        -scheduleSaved : boolean = false
        +SchedulerGUI(database : TreatmentDatabase) throws IllegalArgumentException
        -createContent() JPanel
        -createHeader() JPanel
        -createWelcome()$ JPanel
        -createResults() JPanel
        -createFooter() JPanel
        -showSchedule(schedule : Schedule, text : String, date : LocalDate) void
        -showResults(details : String, tab : int) void
        -generateSchedule() void
        -buildScheduleFromDatabase() Schedule throws SQLException, ScheduleImpossibleException
        -saveSchedule(text : String, file : Path) void
        -askForAnotherLocation(failed : Path) Path
        -confirmBackupVolunteers(hours : List~Integer~) void
        -confirmBackupForHour(hour : int) void
        +describeBackupRequest(hour : int)$ String
        -reportImpossibleSchedule(e : ScheduleImpossibleException) void
        -editTreatments(highlightedIds : Set~Integer~) void
        +treatmentIdsOf(treatments : List~Treatment~)$ Set~Integer~
        +describeDatabaseProblem(e : SQLException)$ String
        -requestExit() void
        -showError(message : String, title : String) void
        -setStatus(message : String) void
    }

    class TreatmentEditorDialog {
        -CONFLICT_COLOUR : Color$
        -CHANGED_COLOUR : Color$
        -INSTRUCTIONS : String$
        -model : TreatmentTableModel
        -table : JTable
        -saved : boolean = false
        +TreatmentEditorDialog(owner : Frame, treatments : List~Treatment~, highlightedIds : Set~Integer~) throws IllegalArgumentException
        +showAndGetChanges() Map~Integer, Integer~
        -createTable() JTable
        -createContent() JPanel
        -createButtons() JPanel
        -confirmAndClose() void
    }

    class TreatmentTableModel {
        +ANIMAL_COLUMN : int$ = 0
        +SPECIES_COLUMN : int$ = 1
        +TREATMENT_COLUMN : int$ = 2
        +MINUTES_COLUMN : int$ = 3
        +ALLOWED_HOURS_COLUMN : int$ = 4
        +START_HOUR_COLUMN : int$ = 5
        -COLUMN_NAMES : String[]$
        -treatments : List~Treatment~
        -highlightedIds : Set~Integer~
        -newStartHours : Map~Integer, Integer~ = new HashMap
        +TreatmentTableModel(treatments : List~Treatment~, highlightedIds : Set~Integer~) throws IllegalArgumentException
        +getRowCount() int
        +getColumnCount() int
        +getColumnName(column : int) String
        +isCellEditable(row : int, column : int) boolean
        +getValueAt(row : int, column : int) Object
        +setValueAt(value : Object, row : int, column : int) void
        +setStartHour(row : int, hour : int) void throws IllegalArgumentException
        +getStartHour(row : int) int
        +describeAllowedHours(row : int) String
        +isChanged(row : int) boolean
        +isHighlighted(row : int) boolean
        +getChangedStartHours() Map~Integer, Integer~
        +describeChanges() List~String~
    }

    %% ===================== Relationships =====================
    Comparable <|.. CareTask : implements
    CareTask <|-- MedicalTask
    CareTask <|-- FeedingTask
    CareTask <|-- CleaningTask
    Exception <|-- ScheduleImpossibleException
    JFrame <|-- SchedulerGUI
    JPanel <|-- ScheduleTimeline
    JPanel <|-- DaySummaryPanel
    JDialog <|-- TreatmentEditorDialog
    AbstractTableModel <|-- TreatmentTableModel

    Animal "0..*" -- "0..*" Task : is prescribed
    Treatment .. Animal
    Treatment .. Task
    Treatment "0..*" --> "1" Animal : animal
    Treatment "0..*" --> "1" Task : task
    Animal "0..*" --> "1" AnimalSpecies : species
    AnimalSpecies "0..*" --> "1" ActivityPattern : activityPattern
    CareTask "0..*" --> "1" TaskCategory : category

    MedicalTask "0..1" --> "1" Treatment : treatment
    FeedingTask "0..1" o-- "1..*" Animal : animals
    FeedingTask "0..*" --> "1" AnimalSpecies : species
    CleaningTask "0..1" --> "1" Animal : animal

    Schedule "1" *-- "24" HourSlot : slots
    HourSlot "1" *-- "0..*" ScheduleEntry : entries
    ScheduleEntry "1..*" --> "1" CareTask : source
    Placement "0..*" --> "1" ScheduleEntry : entry

    Scheduler "0..*" o-- "0..*" CareTask : tasks
    Scheduler ..> Schedule : creates
    Scheduler ..> ScheduleImpossibleException : throws
    ScheduleImpossibleException "0..*" --> "0..*" Treatment : movableTreatments
    CareTask ..> Placement : plans
    CareTaskFactory ..> CareTask : creates
    TreatmentDatabase ..> Treatment : loads and updates
    ScheduleFormatter ..> Schedule : formats
    ScheduleTimeline --> "0..1" Schedule : schedule

    EWRScheduler ..> SchedulerGUI : starts
    EWRScheduler ..> TreatmentDatabase : creates
    SchedulerGUI "0..*" --> "1" TreatmentDatabase : database
    SchedulerGUI ..> Scheduler : uses
    SchedulerGUI ..> CareTaskFactory : uses
    SchedulerGUI ..> ScheduleFormatter : uses
    SchedulerGUI *-- "1" ScheduleTimeline : timeline
    SchedulerGUI *-- "1" DaySummaryPanel : summary
    DaySummaryPanel ..> Schedule : summarises
    EWRScheduler ..> Theme : installs
    SchedulerGUI ..> Theme : uses
    TreatmentEditorDialog ..> Theme : uses
    ScheduleTimeline ..> Theme : uses
    DaySummaryPanel ..> Theme : uses
    SchedulerGUI ..> ScheduleWriter : uses
    SchedulerGUI ..> TreatmentEditorDialog : opens
    TreatmentEditorDialog "1" *-- "1" TreatmentTableModel : model
    TreatmentTableModel "0..*" o-- "0..*" Treatment : treatments
```

## Design notes

- **Association class.** `Treatment` is the association class between `Animal` and `Task`. In the
  analysis view it hangs off the many-to-many link (dotted lines); in the implementation it holds
  one reference to each.
- **Inheritance and interface.** The abstract `CareTask` implements `Comparable<CareTask>`. It
  provides the default "whole task in the earliest hour with room" planner. `FeedingTask`
  overrides it to group animals when possible and split them when necessary.
- **Composition.** A `Schedule` owns exactly 24 `HourSlot`s, each `HourSlot` owns its
  `ScheduleEntry`s, and each `TreatmentEditorDialog` owns its table model.
- **Aggregation.** `FeedingTask` and `TreatmentTableModel` refer to `Animal` and `Treatment` objects
  that exist independently. `Scheduler` aggregates the `CareTask`s it schedules.
- **Side-effect-free planning.** `planPlacement` returns `Placement`s without changing the schedule.
  Only `Schedule.addPlacements` and `HourSlot.requireBackup` change state, and their names say so.
- **Exceptions.** Invalid arguments raise `IllegalArgumentException`, database failures raise
  `SQLException`, and file failures raise `IOException`. A schedule that cannot fit even with the
  backup volunteer raises the checked `ScheduleImpossibleException`. The GUI catches all of them
  and shows the user a meaningful message.
