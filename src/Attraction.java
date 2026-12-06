import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;

/**
 * Stores the state and behaviour shared by every theme park attraction.
 *
 * <p>An attraction owns a waiting line (a FIFO queue), a visit history (a list),
 * the staff member operating it, the maximum number of visitors it serves in one
 * cycle, and a count of how many cycles it has run. The template method
 * {@link #runCycle()} contains the shared cycle machinery, while each subclass
 * supplies its own rule through {@link #canRun()} and {@link #getRefusalReason()}.</p>
 *
 * @author Student
 */
public abstract class Attraction {

    /** The attraction's unique identifier. */
    private final String id;

    /** The attraction's name. */
    private final String name;

    /** The maximum number of visitors the attraction serves in one cycle. */
    private final int maxVisitorsPerCycle;

    /** Visitors waiting to be served, in arrival order. */
    private final Queue<Visitor> waitingLine;

    /** Visitors already served, in the order they were served. */
    private final List<Visitor> visitHistory;

    /** The staff member currently operating the attraction, or null. */
    private Staff operator;

    /** The number of cycles the attraction has run today. */
    private int cyclesRun;

    /**
     * Creates an attraction and validates its core values.
     *
     * @param id                  the unique identifier; must not be blank
     * @param name                the attraction's name; must not be blank
     * @param maxVisitorsPerCycle the number of visitors served per cycle; must be positive
     * @throws IllegalArgumentException if any value is invalid
     */
    protected Attraction(String id, String name, int maxVisitorsPerCycle) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("An attraction's ID must not be blank.");
        }
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("An attraction's name must not be blank.");
        }
        if (maxVisitorsPerCycle <= 0) {
            throw new IllegalArgumentException("An attraction must serve at least one visitor per cycle.");
        }
        this.id = id.trim();
        this.name = name.trim();
        this.maxVisitorsPerCycle = maxVisitorsPerCycle;
        this.waitingLine = new LinkedList<>();
        this.visitHistory = new ArrayList<>();
    }

    /**
     * Returns the attraction's unique identifier.
     *
     * @return the identifier
     */
    public final String getId() {
        return id;
    }

    /**
     * Returns the attraction's name.
     *
     * @return the name
     */
    public final String getName() {
        return name;
    }

    /**
     * Returns the maximum number of visitors served in one cycle.
     *
     * @return the cycle capacity
     */
    public final int getMaxVisitorsPerCycle() {
        return maxVisitorsPerCycle;
    }

    /**
     * Returns the staff member operating the attraction.
     *
     * @return the operator, or null when nobody is assigned
     */
    public final Staff getOperator() {
        return operator;
    }

    /**
     * Returns how many cycles the attraction has run.
     *
     * @return the cycle count
     */
    public final int getCyclesRun() {
        return cyclesRun;
    }

    /**
     * Returns how many visitors are currently waiting.
     *
     * @return the number of waiting visitors
     */
    public final int getWaitingCount() {
        return waitingLine.size();
    }

    /**
     * Returns how many visitors are recorded in the visit history.
     *
     * @return the number of history records
     */
    public final int getHistoryCount() {
        return visitHistory.size();
    }

    /**
     * Assigns a staff member to operate the attraction.
     *
     * @param staff the staff member; must not be null
     * @throws IllegalArgumentException if the staff member is null
     */
    public final void assignOperator(Staff staff) {
        if (staff == null) {
            throw new IllegalArgumentException("An attraction needs a staff member to operate it.");
        }
        this.operator = staff;
        System.out.println("OPERATOR | " + staff.getName() + " (ID " + staff.getId()
                + ") is now operating " + describe() + ".");
    }

    /**
     * Removes the current operator from the attraction.
     *
     * <p>If nobody is assigned, the attempt is reported and the attraction is
     * left unchanged.</p>
     */
    public final void removeOperator() {
        if (operator == null) {
            System.out.println("OPERATOR | " + describe() + " has no operator to remove.");
            return;
        }
        Staff previous = operator;
        operator = null;
        System.out.println("OPERATOR | " + previous.getName() + " (ID " + previous.getId()
                + ") is no longer operating " + describe() + ".");
    }

    /**
     * Adds a visitor to the back of the waiting line.
     *
     * @param visitor the visitor joining the line; must not be null
     */
    public final void addToLine(Visitor visitor) {
        if (visitor == null) {
            System.out.println("LINE | A null visitor cannot join the line for " + describe() + ".");
            return;
        }
        waitingLine.add(visitor);
        System.out.println("LINE | " + visitor.getName() + " (ID " + visitor.getId()
                + ") joined the line for " + describe() + ". Waiting: " + waitingLine.size() + ".");
    }

    /**
     * Removes and returns the visitor at the front of the waiting line.
     *
     * @return the next visitor, or null when the line is empty
     */
    public final Visitor removeNextVisitor() {
        Visitor next = waitingLine.poll();
        if (next == null) {
            System.out.println("LINE | Cannot remove a visitor: the line for " + describe() + " is empty.");
            return null;
        }
        System.out.println("LINE | Next visitor for " + describe() + ": " + next.getName()
                + " (ID " + next.getId() + "). Waiting: " + waitingLine.size() + ".");
        return next;
    }

    /**
     * Prints every waiting visitor in the order in which they joined the line.
     */
    public final void displayLine() {
        System.out.println("LINE | Waiting for " + describe() + " (" + waitingLine.size() + " visitor(s)):");
        if (waitingLine.isEmpty()) {
            System.out.println("  (no visitors waiting)");
            return;
        }
        int position = 1;
        for (Visitor visitor : waitingLine) {
            System.out.println("  " + position + ". " + visitor);
            position++;
        }
    }

    /**
     * Records a visitor in the visit history.
     *
     * <p>The same visitor may legitimately appear more than once, because a
     * visitor can be served on several cycles.</p>
     *
     * @param visitor the visitor to record; must not be null
     */
    public final void recordVisit(Visitor visitor) {
        if (visitor == null) {
            System.out.println("HISTORY | A null visitor cannot be recorded for " + describe() + ".");
            return;
        }
        visitHistory.add(visitor);
        System.out.println("HISTORY | Recorded " + visitor.getName() + " (ID " + visitor.getId()
                + ") in the history of " + describe() + ". Records: " + visitHistory.size() + ".");
    }

    /**
     * Reports whether a visitor already appears in the history.
     *
     * <p>The comparison uses {@link Visitor#equals(Object)}, so another object
     * describing the same person is still found.</p>
     *
     * @param visitor the visitor to look for
     * @return true when the visitor is already recorded
     */
    public final boolean hasVisited(Visitor visitor) {
        boolean found = visitor != null && visitHistory.contains(visitor);
        String visitorName = visitor == null ? "null" : visitor.getName() + " (ID " + visitor.getId() + ")";
        System.out.println("HISTORY | " + visitorName + " has visited " + describe() + ": " + found + ".");
        return found;
    }

    /**
     * Prints and returns how many records the visit history holds.
     *
     * @return the number of history records
     */
    public final int displayHistoryCount() {
        System.out.println("HISTORY | " + describe() + " has " + visitHistory.size()
                + " record(s) in its visit history.");
        return visitHistory.size();
    }

    /**
     * Prints the visit history in the order in which visitors were served.
     */
    public final void displayHistory() {
        System.out.println("HISTORY | Visit history for " + describe()
                + " (" + visitHistory.size() + " record(s), in service order):");
        if (visitHistory.isEmpty()) {
            System.out.println("  (no visitors served yet)");
            return;
        }
        for (Visitor visitor : visitHistory) {
            System.out.println("  " + visitor);
        }
    }

    /**
     * Prints the visit history ordered by the visitors' age.
     *
     * <p>This uses the natural ordering supplied by {@link Visitor#compareTo(Visitor)}.</p>
     */
    public final void displayHistoryByAge() {
        List<Visitor> ordered = new ArrayList<>(visitHistory);
        Collections.sort(ordered);
        System.out.println("HISTORY | Visit history for " + describe() + " ordered by age:");
        if (ordered.isEmpty()) {
            System.out.println("  (no visitors served yet)");
            return;
        }
        for (Visitor visitor : ordered) {
            System.out.println("  " + visitor);
        }
    }

    /**
     * Prints the visit history ordered by name and then by ticket type.
     *
     * <p>This uses a separate {@link VisitorNameComparator}, which is completely
     * independent of the age ordering.</p>
     */
    public final void displayHistoryByNameThenTicket() {
        List<Visitor> ordered = new ArrayList<>(visitHistory);
        Collections.sort(ordered, new VisitorNameComparator());
        System.out.println("HISTORY | Visit history for " + describe()
                + " ordered by name and then ticket type:");
        if (ordered.isEmpty()) {
            System.out.println("  (no visitors served yet)");
            return;
        }
        for (Visitor visitor : ordered) {
            System.out.println("  " + visitor);
        }
    }

    /**
     * Runs one cycle of the attraction.
     *
     * <p>This is the shared template method. It asks the subclass whether a cycle
     * may run and why not, then moves up to the cycle capacity from the front of
     * the waiting line into the visit history. A successful cycle always increments
     * the cycle count, even when no visitors were served (an empty show).</p>
     *
     * @return the number of visitors served during this cycle
     */
    public final int runCycle() {
        System.out.println("CYCLE | " + describe() + " is attempting to run a cycle...");

        if (!canRun()) {
            System.out.println("CYCLE | REFUSED: " + describe() + " cannot run because "
                    + getRefusalReason() + ".");
            return 0;
        }

        int served = 0;
        while (served < maxVisitorsPerCycle && !waitingLine.isEmpty()) {
            Visitor visitor = waitingLine.poll();
            visitHistory.add(visitor);
            served++;
            System.out.println("CYCLE | " + describe() + " served " + visitor.getName()
                    + " (ID " + visitor.getId() + ").");
        }

        cyclesRun++;

        if (served == 0) {
            System.out.println("CYCLE | " + describe() + " completed an empty cycle (nobody was waiting)."
                    + " Total cycles: " + cyclesRun + ".");
        } else {
            System.out.println("CYCLE | " + describe() + " completed a cycle with " + served
                    + " visitor(s). Total cycles: " + cyclesRun + ".");
        }
        return served;
    }

    /**
     * Returns a snapshot of the waiting line in its current order.
     *
     * @return a new list containing the waiting visitors
     */
    public final List<Visitor> getWaitingVisitors() {
        return new ArrayList<>(waitingLine);
    }

    /**
     * Returns a snapshot of the visit history in service order.
     *
     * @return a new list containing the history records
     */
    public final List<Visitor> getHistorySnapshot() {
        return new ArrayList<>(visitHistory);
    }

    /**
     * Restores the cycle count when a park is loaded from storage.
     *
     * @param cyclesRun the saved cycle count; must not be negative
     */
    public final void restoreCyclesRun(int cyclesRun) {
        if (cyclesRun < 0) {
            throw new IllegalArgumentException("A cycle count cannot be negative.");
        }
        this.cyclesRun = cyclesRun;
    }

    /**
     * Decides whether the attraction may run a cycle right now.
     *
     * @return true when a cycle may run
     */
    protected abstract boolean canRun();

    /**
     * Explains why the attraction cannot run a cycle.
     *
     * @return a short reason suitable for the console log
     */
    protected abstract String getRefusalReason();

    /**
     * Returns the kind of attraction, for example "Ride" or "Show".
     *
     * @return the attraction type
     */
    public abstract String getType();

    /**
     * Returns a readable description used in log messages.
     *
     * @return the type, name and identifier
     */
    public final String describe() {
        return getType() + " \"" + name + "\" (ID " + id + ")";
    }

    /**
     * Returns the attraction's description.
     *
     * @return the type, name and identifier
     */
    @Override
    public String toString() {
        return describe();
    }
}
