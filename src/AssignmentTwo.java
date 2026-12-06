import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Entry point for the PROG2004 Assessment 2 theme park simulation.
 *
 * <p>The main method is divided into eight logical parts, one for each part of
 * the assessment brief. Each part is demonstrated independently with fresh
 * objects and prints its results to the console, which is the only window into
 * the running system.</p>
 *
 * @author Student
 */
public class AssignmentTwo {

    /**
     * Runs the scripted simulation that demonstrates all eight parts.
     *
     * @param args command-line arguments (not used)
     */
    public static void main(String[] args) {
        printBanner();

        // Part 1 - modelling the park's people.
        demonstratePartOne();

        // Part 2 - modelling the park's attractions and inspectable facilities.
        demonstratePartTwo();

        // Part 3 - the waiting line.
        demonstratePartThree();

        // Part 4 - the visit history.
        demonstratePartFour();

        // Part 5 - operating an attraction.
        demonstratePartFive();

        // Part 6 - managing the whole park.
        demonstratePartSix();

        // Part 7 - backing up and restoring the park.
        demonstratePartSeven();

        // Part 8 - running several attractions concurrently.
        demonstratePartEight();

        System.out.println();
        System.out.println("============================================================");
        System.out.println("SIMULATION FINISHED");
        System.out.println("============================================================");
    }

    /**
     * Part 1: creates staff and visitors, prints them and orders visitors by age.
     */
    private static void demonstratePartOne() {
        printPartHeader(1, "MODELLING THE PARK'S PEOPLE");

        // The four-argument constructor is used here; the three-argument
        // constructors below show the overload that supplies a default value.
        Staff alice = new Staff("1", "Alice", 34, "Ride Operator");
        Staff ben = new Staff("2", "Ben", 28);

        Visitor chloe = new Visitor("101", "Chloe", 25, "VIP");
        Visitor daniel = new Visitor("102", "Daniel", 22, "Standard");
        Visitor eva = new Visitor("103", "Eva", 40, "Standard");
        Visitor farid = new Visitor("104", "Farid", 19, "VIP");
        Visitor grace = new Visitor("105", "Grace", 30);

        System.out.println("STAFF DETAILS");
        System.out.println(alice);
        System.out.println(ben);

        System.out.println();
        System.out.println("VISITOR DETAILS");
        System.out.println(chloe);
        System.out.println(daniel);
        System.out.println(eva);
        System.out.println(farid);
        System.out.println(grace);

        // Visitors are Comparable, so Collections.sort orders them by age.
        List<Visitor> visitors = new ArrayList<>();
        visitors.add(chloe);
        visitors.add(daniel);
        visitors.add(eva);
        visitors.add(farid);
        visitors.add(grace);

        System.out.println();
        System.out.println("VISITORS BEFORE ORDERING");
        for (Visitor visitor : visitors) {
            System.out.println("  " + visitor);
        }

        Collections.sort(visitors);

        System.out.println();
        System.out.println("VISITORS ORDERED BY AGE (YOUNGEST FIRST)");
        for (Visitor visitor : visitors) {
            System.out.println("  " + visitor);
        }

        // The same person is recognised through equals(), which compares IDs.
        Visitor duplicateChloe = new Visitor("101", "Chloe", 25, "VIP");
        System.out.println();
        System.out.println("IDENTITY CHECK | chloe.equals(duplicateChloe) = "
                + chloe.equals(duplicateChloe));
    }

    /**
     * Part 2: creates a ride, a show and a toilet, manages the operator and
     * demonstrates that staff can inspect a ride and a toilet.
     */
    private static void demonstratePartTwo() {
        printPartHeader(2, "MODELLING THE PARK'S ATTRACTIONS");

        Staff operator = new Staff("201", "Hannah", 31, "Attraction Operator");
        Ride coaster = new Ride("R1", "Thunder Coaster", 4);
        Show magicShow = new Show("S1", "Magic Show", 20);
        Toilet toilet = new Toilet("T1", "Main Plaza Toilet");

        System.out.println("CREATED OBJECTS");
        System.out.println("  " + coaster);
        System.out.println("  " + magicShow);
        System.out.println("  " + toilet);

        System.out.println();
        System.out.println("OPERATOR MANAGEMENT");
        coaster.assignOperator(operator);
        coaster.removeOperator();
        coaster.assignOperator(operator);

        System.out.println();
        System.out.println("INSPECTIONS THROUGH THE Inspectable INTERFACE");
        // A ride and a toilet share no superclass, but both implement
        // Inspectable, so Staff.performInspection accepts either one.
        operator.performInspection(coaster, "Passed - restraints and brakes checked");
        operator.performInspection(toilet, "Passed - cleaned and restocked");

        // A Show does not implement Inspectable, so this would not compile:
        // operator.performInspection(magicShow, "Not allowed");
        System.out.println();
        System.out.println("NOTE | A show is not inspectable: Show does not implement Inspectable.");
    }

    /**
     * Part 3: demonstrates the FIFO waiting line.
     */
    private static void demonstratePartThree() {
        printPartHeader(3, "THE WAITING LINE");

        Ride wheel = new Ride("R2", "Ferris Wheel", 3);
        wheel.addToLine(new Visitor("301", "Ivy", 26, "Standard"));
        wheel.addToLine(new Visitor("302", "Jack", 34, "VIP"));
        wheel.addToLine(new Visitor("303", "Kai", 21, "Standard"));
        wheel.addToLine(new Visitor("304", "Lena", 29, "VIP"));

        System.out.println();
        wheel.displayLine();

        System.out.println();
        System.out.println("REMOVING THE NEXT VISITOR TO BE SERVED");
        wheel.removeNextVisitor();

        System.out.println();
        wheel.displayLine();

        System.out.println();
        System.out.println("DRAINING THE LINE UNTIL IT IS EMPTY");
        // The loop's final call also demonstrates what happens when the
        // operation cannot be performed because nobody is waiting.
        while (wheel.removeNextVisitor() != null) {
            // Keep removing until every waiting visitor has been served.
        }
    }

    /**
     * Part 4: demonstrates recording, searching and ordering the visit history.
     */
    private static void demonstratePartFour() {
        printPartHeader(4, "THE VISIT HISTORY");

        Show dolphinShow = new Show("S2", "Dolphin Show", 10);

        Visitor ivy = new Visitor("210", "Ivy", 27, "Standard");
        Visitor ivyVip = new Visitor("212", "Ivy", 24, "VIP");
        Visitor jack = new Visitor("211", "Jack", 35, "VIP");
        Visitor kate = new Visitor("213", "Kate", 31, "Standard");

        // The same visitor may be served more than once, so repeated records
        // are allowed in the history.
        dolphinShow.recordVisit(ivy);
        dolphinShow.recordVisit(jack);
        dolphinShow.recordVisit(ivyVip);
        dolphinShow.recordVisit(ivy);
        dolphinShow.recordVisit(kate);

        System.out.println();
        System.out.println("SEARCHING THE HISTORY");
        // A different object describing the same visitor is still found,
        // because equality is based on the visitor's ID.
        dolphinShow.hasVisited(new Visitor("211", "Jack", 35, "VIP"));
        dolphinShow.hasVisited(new Visitor("999", "Zoe", 20, "Standard"));

        System.out.println();
        dolphinShow.displayHistoryCount();

        System.out.println();
        dolphinShow.displayHistory();

        System.out.println();
        dolphinShow.displayHistoryByAge();

        System.out.println();
        dolphinShow.displayHistoryByNameThenTicket();
    }

    /**
     * Part 5: runs cycles for a ride and a show, including the refusal cases.
     */
    private static void demonstratePartFive() {
        printPartHeader(5, "OPERATING AN ATTRACTION");

        Ride dragon = new Ride("R3", "Dragon Ride", 3);
        Show nightShow = new Show("S3", "Night Magic", 8);
        Staff rideOperator = new Staff("301", "Liam", 29, "Ride Operator");
        Staff showOperator = new Staff("302", "Mia", 26, "Show Operator");

        System.out.println("RIDE WITHOUT AN OPERATOR");
        dragon.runCycle();

        System.out.println();
        System.out.println("RIDE WITH AN OPERATOR AND FIVE WAITING VISITORS");
        dragon.assignOperator(rideOperator);
        dragon.addToLine(new Visitor("310", "Mona", 23, "Standard"));
        dragon.addToLine(new Visitor("311", "Nate", 27, "VIP"));
        dragon.addToLine(new Visitor("312", "Olga", 31, "Standard"));
        dragon.addToLine(new Visitor("313", "Pete", 19, "Standard"));
        dragon.addToLine(new Visitor("314", "Quincy", 44, "VIP"));

        System.out.println("Before cycles: waiting = " + dragon.getWaitingCount()
                + ", history = " + dragon.getHistoryCount()
                + ", cycles = " + dragon.getCyclesRun());

        dragon.runCycle(); // serves 3
        dragon.runCycle(); // serves 2
        dragon.runCycle(); // refuses: the line is now empty

        System.out.println("After cycles: waiting = " + dragon.getWaitingCount()
                + ", history = " + dragon.getHistoryCount()
                + ", cycles = " + dragon.getCyclesRun());

        System.out.println();
        System.out.println("RIDE CLOSED FOR INSPECTION");
        dragon.startInspection();
        dragon.addToLine(new Visitor("315", "Nina", 21, "Standard"));
        dragon.runCycle(); // refuses: closed for inspection
        dragon.finishInspection();
        dragon.runCycle(); // reopens and serves the waiting visitor

        System.out.println();
        System.out.println("SHOW WITHOUT AN OPERATOR");
        nightShow.runCycle();

        System.out.println();
        System.out.println("SHOW WITH AN OPERATOR AND AN EMPTY QUEUE");
        nightShow.assignOperator(showOperator);
        nightShow.runCycle(); // an empty performance still counts as a cycle

        nightShow.addToLine(new Visitor("320", "Oscar", 28, "Standard"));
        nightShow.addToLine(new Visitor("321", "Priya", 33, "VIP"));
        nightShow.runCycle();

        System.out.println();
        System.out.println("FINAL STATE");
        System.out.println("  " + dragon.describe() + " -> waiting = " + dragon.getWaitingCount()
                + ", history = " + dragon.getHistoryCount()
                + ", cycles = " + dragon.getCyclesRun());
        System.out.println("  " + nightShow.describe() + " -> waiting = " + nightShow.getWaitingCount()
                + ", history = " + nightShow.getHistoryCount()
                + ", cycles = " + nightShow.getCyclesRun());
    }

    /**
     * Part 6: registers attractions with a park, looks one up by ID and reports
     * seat counts and distinct visitors.
     */
    private static void demonstratePartSix() {
        printPartHeader(6, "MANAGING THE PARK");

        Park park = new Park("Dream World");
        Ride skyDrop = new Ride("R10", "Sky Drop", 4);
        Ride wildCoaster = new Ride("R11", "Wild Coaster", 6);
        Show fireworks = new Show("S10", "Fireworks Show", 50);

        Staff rideOperator = new Staff("401", "Quinn", 35, "Ride Operator");
        Staff showOperator = new Staff("402", "Rosa", 30, "Show Operator");

        skyDrop.assignOperator(rideOperator);
        wildCoaster.assignOperator(rideOperator);
        fireworks.assignOperator(showOperator);

        park.addAttraction(skyDrop);
        park.addAttraction(wildCoaster);
        park.addAttraction(fireworks);

        Visitor sam = new Visitor("501", "Sam", 24, "Standard");
        Visitor tara = new Visitor("502", "Tara", 29, "VIP");
        Visitor uma = new Visitor("503", "Uma", 22, "Standard");
        Visitor victor = new Visitor("504", "Victor", 41, "Standard");

        // Sam attends three attractions and Tara attends two, so the number of
        // seats is larger than the number of distinct visitors.
        skyDrop.recordVisit(sam);
        skyDrop.recordVisit(tara);

        wildCoaster.recordVisit(sam);
        wildCoaster.recordVisit(uma);
        wildCoaster.recordVisit(victor);

        fireworks.recordVisit(sam);
        fireworks.recordVisit(tara);
        fireworks.recordVisit(tara);

        System.out.println();
        System.out.println("LOOKING UP AN ATTRACTION BY ID");
        park.findAttraction("R11");
        park.findAttraction("X99");

        System.out.println();
        System.out.println("SEATS SERVED BY EACH ATTRACTION");
        for (Attraction attraction : park.getAllAttractions()) {
            System.out.println("  " + attraction.describe() + " served "
                    + park.getSeatsServed(attraction) + " seat(s).");
        }

        System.out.println();
        System.out.println("DISTINCT VISITORS ACROSS THE PARK: "
                + park.getDistinctVisitorCount());
    }

    /**
     * Part 7: saves a park, restores it into a fresh park, compares the state
     * and tests missing and corrupted files.
     */
    private static void demonstratePartSeven() {
        printPartHeader(7, "BACKING UP AND RESTORING THE PARK");

        Park originalPark = new Park("Sunset Park");
        Ride comet = new Ride("R20", "Comet", 2);
        Show stuntShow = new Show("S20", "Stunt Show", 5);

        Staff noah = new Staff("601", "Noah", 33, "Operator");
        Staff olga = new Staff("602", "Olga", 37, "Show Operator");

        comet.assignOperator(noah);
        stuntShow.assignOperator(olga);

        originalPark.addAttraction(comet);
        originalPark.addAttraction(stuntShow);

        Visitor amir = new Visitor("701", "Amir", 25, "Standard");
        Visitor bella = new Visitor("702", "Bella", 31, "VIP");
        Visitor chen = new Visitor("703", "Chen", 27, "Standard");
        Visitor dora = new Visitor("704", "Dora", 35, "VIP");
        Visitor ethan = new Visitor("705", "Ethan", 20, "Standard");

        comet.addToLine(amir);
        comet.addToLine(bella);
        comet.recordVisit(chen);
        comet.recordVisit(dora);
        comet.restoreCyclesRun(2);

        stuntShow.addToLine(ethan);
        stuntShow.recordVisit(amir);
        stuntShow.recordVisit(bella);
        stuntShow.restoreCyclesRun(1);

        String fileName = "park_backup.txt";
        System.out.println();
        boolean saved = ParkStorage.save(originalPark, fileName);

        if (saved) {
            System.out.println();
            Park restoredPark = ParkStorage.load(fileName);

            if (restoredPark == null) {
                System.out.println("CHECK | The backup could not be restored.");
            } else {
                System.out.println();
                System.out.println("COMPARING THE ORIGINAL PARK WITH THE RESTORED PARK");
                boolean allMatch = restoredPark.getName().equals(originalPark.getName())
                        && restoredPark.getAttractionCount() == originalPark.getAttractionCount();

                for (Attraction expected : originalPark.getAllAttractions()) {
                    Attraction actual = restoredPark.getAttraction(expected.getId());
                    boolean match = sameAttractionState(expected, actual);
                    System.out.println("CHECK | " + expected.describe()
                            + " restored with the same state: " + match);
                    allMatch = allMatch && match;
                }
                System.out.println("CHECK | Restored park matches the original: " + allMatch);
            }
        }

        System.out.println();
        System.out.println("TESTING A MISSING FILE");
        Park missingPark = ParkStorage.load("park_backup_missing.txt");
        System.out.println("RESULT | Missing file returned "
                + (missingPark == null ? "null - handled gracefully." : "a park - unexpected."));

        System.out.println();
        System.out.println("TESTING A CORRUPTED FILE");
        createCorruptedBackupFile();
        Park corruptedPark = ParkStorage.load("park_backup_corrupted.txt");
        if (corruptedPark != null) {
            System.out.println("RESULT | The valid records were recovered: "
                    + corruptedPark.getAttractionCount() + " attraction(s), "
                    + corruptedPark.getDistinctVisitorCount() + " distinct visitor(s).");
        } else {
            System.out.println("RESULT | The corrupted file could not be read at all.");
        }
    }

    /**
     * Part 8: runs a ride and a show concurrently and reports the park-wide total.
     */
    private static void demonstratePartEight() {
        printPartHeader(8, "RUNNING THE PARK CONCURRENTLY");

        Ride cometRacer = new Ride("R30", "Comet Racer", 2);
        Show stuntShow = new Show("S30", "Stunt Spectacular", 3);

        Staff rideOperator = new Staff("901", "Sara", 32, "Ride Operator");
        Staff showOperator = new Staff("902", "Tom", 28, "Show Operator");
        cometRacer.assignOperator(rideOperator);
        stuntShow.assignOperator(showOperator);

        for (int i = 0; i < 8; i++) {
            cometRacer.addToLine(new Visitor(String.valueOf(910 + i),
                    "Racer" + (i + 1), 20 + i, "Standard"));
        }
        for (int i = 0; i < 8; i++) {
            stuntShow.addToLine(new Visitor(String.valueOf(920 + i),
                    "Fan" + (i + 1), 21 + i, "VIP"));
        }

        AtomicInteger parkWideTotal = new AtomicInteger(0);
        ExecutorService pool = Executors.newFixedThreadPool(2);

        System.out.println();
        System.out.println("Starting 4 cycles for each attraction on a pool of 2 worker threads...");

        // Each task runs its attraction's cycles on a worker thread and adds
        // the served visitors to the shared AtomicInteger.
        pool.submit(new AttractionTask(cometRacer, 4, parkWideTotal));
        pool.submit(new AttractionTask(stuntShow, 4, parkWideTotal));
        pool.shutdown();

        boolean finished = false;
        try {
            finished = pool.awaitTermination(30, TimeUnit.SECONDS);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
        }
        if (!finished) {
            pool.shutdownNow();
        }

        System.out.println();
        System.out.println("ALL TASKS FINISHED: " + finished);
        System.out.println("PARK-WIDE VISITORS SERVED: " + parkWideTotal.get());
        System.out.println("  " + cometRacer.describe() + " -> history = "
                + cometRacer.getHistoryCount() + ", cycles = " + cometRacer.getCyclesRun());
        System.out.println("  " + stuntShow.describe() + " -> history = "
                + stuntShow.getHistoryCount() + ", cycles = " + stuntShow.getCyclesRun());
    }

    /**
     * Creates a deliberately corrupted backup file for the Part 7 demonstration.
     */
    private static void createCorruptedBackupFile() {
        String fileName = "park_backup_corrupted.txt";
        try (PrintWriter writer = new PrintWriter(new BufferedWriter(new FileWriter(fileName)))) {
            writer.println("# Deliberately corrupted backup used by the demonstration");
            writer.println("PARK,Corrupted Test Park");
            writer.println("STAFF,801,Noah,33,Operator");
            writer.println("VISITOR,not-a-number,Broken Record,20,Standard");
            writer.println("ATTRACTION,RIDE,R90,Broken Ride,not-a-number,none");
            writer.println("ATTRACTION,SHOW,S90,Working Show,5,801");
            writer.println("VISITOR,802,Valid Visitor,25,VIP");
            writer.println("QUEUE,S90,802");
            writer.println("HISTORY,S90,802");
            writer.println("THIS,RECORD,IS,NOT,VALID");
            writer.println("CYCLES,S90,3");
        } catch (IOException ex) {
            System.out.println("DEMO | Could not create the corrupted test file: " + ex.getMessage());
        }
    }

    /**
     * Compares the restorable state of two attractions.
     *
     * @param expected the original attraction
     * @param actual   the restored attraction, or null
     * @return true when the type, operator, queues, histories and cycle counts match
     */
    private static boolean sameAttractionState(Attraction expected, Attraction actual) {
        if (expected == null || actual == null) {
            return false;
        }

        String expectedOperator = expected.getOperator() == null
                ? "none" : expected.getOperator().getId();
        String actualOperator = actual.getOperator() == null
                ? "none" : actual.getOperator().getId();

        return expected.getType().equals(actual.getType())
                && expected.getName().equals(actual.getName())
                && expected.getMaxVisitorsPerCycle() == actual.getMaxVisitorsPerCycle()
                && expectedOperator.equals(actualOperator)
                && visitorDescriptions(expected.getWaitingVisitors())
                        .equals(visitorDescriptions(actual.getWaitingVisitors()))
                && visitorDescriptions(expected.getHistorySnapshot())
                        .equals(visitorDescriptions(actual.getHistorySnapshot()))
                && expected.getCyclesRun() == actual.getCyclesRun();
    }

    /**
     * Extracts full visitor descriptions so two lists can be compared by content.
     *
     * @param visitors the visitors to inspect
     * @return their details in the same order
     */
    private static List<String> visitorDescriptions(List<Visitor> visitors) {
        List<String> descriptions = new ArrayList<>();
        for (Visitor visitor : visitors) {
            descriptions.add(visitor.toString());
        }
        return descriptions;
    }

    /**
     * Prints the welcome banner.
     */
    private static void printBanner() {
        System.out.println("============================================================");
        System.out.println(" PROG2004 ASSESSMENT 2 - THEME PARK MANAGEMENT SIMULATION");
        System.out.println("============================================================");
    }

    /**
     * Prints a clear heading before each part of the demonstration.
     *
     * @param part  the part number
     * @param title the part's title
     */
    private static void printPartHeader(int part, String title) {
        System.out.println();
        System.out.println("============================================================");
        System.out.println("PART " + part + " - " + title);
        System.out.println("============================================================");
    }
}
