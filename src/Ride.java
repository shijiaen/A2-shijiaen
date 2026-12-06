/**
 * Represents a ride, such as a roller coaster or a Ferris wheel.
 *
 * <p>A ride only runs when it has an operator, at least one visitor waiting, and
 * it is not closed for an inspection. It also implements {@link Inspectable},
 * because rides must be inspected for technical safety.</p>
 *
 * @author Student
 */
public class Ride extends Attraction implements Inspectable {

    /** True while the ride is closed for an inspection. */
    private boolean closedForInspection;

    /** The most recently recorded inspection result. */
    private String inspectionResult;

    /**
     * Creates a ride.
     *
     * @param id                  the ride's unique identifier
     * @param name                the ride's name
     * @param maxVisitorsPerCycle the number of visitors served per cycle
     */
    public Ride(String id, String name, int maxVisitorsPerCycle) {
        super(id, name, maxVisitorsPerCycle);
        this.inspectionResult = "No inspection recorded";
    }

    /**
     * A ride runs only with an operator, a non-empty line and no active inspection.
     *
     * @return true when a cycle may run
     */
    @Override
    protected boolean canRun() {
        return getOperator() != null
                && !closedForInspection
                && getWaitingCount() > 0;
    }

    /**
     * Explains which of the ride's conditions is not met.
     *
     * @return the reason a cycle cannot run
     */
    @Override
    protected String getRefusalReason() {
        if (getOperator() == null) {
            return "no operator is assigned";
        }
        if (closedForInspection) {
            return "the ride is closed for inspection";
        }
        return "no visitors are waiting in the line";
    }

    /**
     * Returns the kind of attraction.
     *
     * @return "Ride"
     */
    @Override
    public String getType() {
        return "Ride";
    }

    /**
     * Returns the ride's description for inspection messages.
     *
     * @return the type, name and identifier
     */
    @Override
    public String getInspectableName() {
        return describe();
    }

    /**
     * Closes the ride while an inspection is underway.
     */
    @Override
    public void startInspection() {
        if (closedForInspection) {
            System.out.println("INSPECTION | " + describe() + " is already closed for inspection.");
            return;
        }
        closedForInspection = true;
        System.out.println("INSPECTION | " + describe() + " is now CLOSED for inspection.");
    }

    /**
     * Records the outcome of the current inspection.
     *
     * @param result a short description of the result
     */
    @Override
    public void recordInspectionResult(String result) {
        if (result == null || result.trim().isEmpty()) {
            inspectionResult = "No issues reported";
        } else {
            inspectionResult = result.trim();
        }
        System.out.println("INSPECTION | Result recorded for " + describe() + ": " + inspectionResult + ".");
    }

    /**
     * Reopens the ride after the inspection has finished.
     */
    @Override
    public void finishInspection() {
        if (!closedForInspection) {
            System.out.println("INSPECTION | " + describe() + " is not currently closed.");
            return;
        }
        closedForInspection = false;
        System.out.println("INSPECTION | " + describe() + " has been REOPENED after inspection.");
    }

    /**
     * Reports whether the ride is closed for an inspection.
     *
     * @return true while closed
     */
    @Override
    public boolean isClosedForInspection() {
        return closedForInspection;
    }

    /**
     * Returns the most recently recorded inspection result.
     *
     * @return the inspection result
     */
    @Override
    public String getInspectionResult() {
        return inspectionResult;
    }
}
