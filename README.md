# PROG2004 Assessment 2 - Theme Park Management System

**Student:** Shi Jia'en  
**Student ID:** 25259230  
**GitHub username:** shijiaen

Java console application modelling a single day of operation at a theme park.
The `main` method in `AssignmentTwo` is divided into eight sections that
demonstrate the eight parts of the assessment brief. Every operation that changes
state prints a log line, because the console is the only view into the system.

## How to run

Requires JDK 17 or newer.

```bash
# From the project root (the folder containing src/)
javac -d out src/*.java
java -cp out AssignmentTwo
```

On Windows:

```bat
javac -d out src\*.java
java -cp out AssignmentTwo
```

The program writes `park_backup.txt` and `park_backup_corrupted.txt` in the
working directory while demonstrating Part 7.

## Class overview

| Class | Responsibility |
|---|---|
| `Person` | Abstract parent holding the validated ID, name and age shared by people. |
| `Staff` | A staff member with a role; can operate an attraction and inspect any `Inspectable`. |
| `Visitor` | A visitor with a ticket type; ordered by age; equality by ID. |
| `Inspectable` | Interface for anything staff can inspect (closing, recording a result, reopening). |
| `Attraction` | Abstract parent with the waiting line, visit history, operator, cycle capacity and the shared `runCycle()` template method. |
| `Ride` | An attraction that runs only with an operator, a non-empty line and no active inspection; also `Inspectable`. |
| `Show` | An attraction that runs whenever it has an operator, even with an empty queue. |
| `Toilet` | A non-attraction facility that is `Inspectable`. |
| `VisitorNameComparator` | Orders visitors by name, then ticket type (the second history ordering). |
| `Park` | Holds attractions in a `HashMap` keyed by ID and reports seats and distinct visitors. |
| `ParkStorage` | Saves and restores the park as a comma-separated text file with tolerant reading. |
| `AttractionTask` | A `Runnable` that runs an attraction's cycles and updates a shared total. |
| `AssignmentTwo` | Entry point containing the eight scripted demonstrations. |

## Design decisions

- **Encapsulation** - fields are private, IDs are final, and setters validate
  every value so an object cannot enter an invalid state. `toString()` is
  overridden so printing an object shows all of its details.
- **Inheritance and abstraction** - `Person` shares people's data; `Attraction`
  shares the waiting line, history, operator and cycle machinery. Both are
  abstract, so no invalid "generic person" or "generic attraction" can be created.
- **Polymorphism** - `Attraction.runCycle()` is a template method. It holds the
  shared algorithm, while `canRun()` and `getRefusalReason()` are supplied by
  `Ride` and `Show`, giving each attraction its own running rule.
- **Interface** - `Inspectable` is implemented by both `Ride` and `Toilet`.
  They share no superclass, so an interface is the correct way to let
  `Staff.performInspection(Inspectable, String)` accept either of them.
- **Queue** (`LinkedList`) - visitors are served strictly first-in-first-out and
  the line has no fixed size, which is exactly queue behaviour.
- **List** (`ArrayList`) - the visit history grows without a fixed size and may
  contain the same visitor more than once, which a list allows.
- **HashMap** - the park looks attractions up directly by ID in one step.
- **HashSet** - distinct visitors across the park are counted by uniting all
  histories, so a visitor who attended several attractions counts once.
- **Comparable and Comparator** - `Visitor` implements `Comparable` for the
  natural age ordering; `VisitorNameComparator` provides the independent
  name-then-ticket ordering for the history.
- **Exceptions and I/O** - file reading and writing use try-with-resources so
  resources are always closed. A missing file returns `null` with a clear
  message; malformed lines are reported and skipped so one bad record does not
  destroy the rest of the park's data.
- **Concurrency** - attractions run on an `ExecutorService` thread pool. The
  park-wide total is an `AtomicInteger`, so concurrent updates cannot lose
  counts.

## Backup file format

One record per line, values separated by commas:

```
PARK,Sunset Park
STAFF,601,Noah,33,Operator
VISITOR,701,Amir,25,Standard
ATTRACTION,RIDE,R20,Comet,2,601
ATTRACTION,SHOW,S20,Stunt Show,5,602
QUEUE,R20,701
HISTORY,R20,703
CYCLES,R20,2
```

Lines beginning with `#` are comments. A missing, unreadable or malformed file
is handled without crashing the program.

## Before submitting

1. Rename the project folder and the zip to `A2-<your MySCU username>`.
2. Commit the project to GitHub regularly and invite the tutor/assessor if private.
3. Include the WakaTime report (`A2-username-WakaTime.png/jpg/pdf`).
4. Record the 5-minute video (four OOP pillars + collection choices) and share it.
5. Declare any Generative AI use in the submission comments.
