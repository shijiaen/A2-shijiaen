/**
 * Represents a park facility that staff can inspect.
 *
 * <p>A toilet is deliberately not an attraction: it has no waiting line, no
 * visitors and no operator. It shares only the {@link Inspectable} contract with
 * a ride, which shows why an interface is a better fit than a common superclass
 * here.</p>
 *
 * @author Student
 */
public class Toilet implements Inspectable {

    /** The toilet's unique identifier. */
    private final String id;

    /** The toilet's name or location. */
    private final String name;

    /** True while the toilet is closed for an inspection. */
    private boolean closedForInspection;

    /** The most recently recorded inspection result. */
    private String inspectionResult;

    /**
     * Creates a toilet.
     *
     * @param id   the unique identifier; must not be blank
     * @param name the name or location; must not be blank
     * @throws IllegalArgumentException if either value is blank
     */
    public Toilet(String id, String name) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("A toilet's ID must not be blank.");
        }
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("A toilet's name must not be blank.");
        }
        this.id = id.trim();
        this.name = name.trim();
        this.inspectionResult = "No inspection recorded";
    }

    /**
     * Returns the facility's identifier.
     *
     * @return the identifier
     */
    public String getId() {
        return id;
    }

    /**
     * Returns the facility's name.
     *
     * @return the name
     */
    public String getName() {
        return name;
    }

    /**
     * Returns a readable description used in inspection messages.
     *
     * @return the type, name and identifier
     */
    @Override
    public String getInspectableName() {
        return describe();
    }

    /**
     * Closes the toilet while an inspection is underway.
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
     * Reopens the toilet after the inspection has finished.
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
     * Reports whether the toilet is closed for an inspection.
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

    /**
     * Returns a readable description of the facility.
     *
     * @return the type, name and identifier
     */
    public String describe() {
        return "Toilet \"" + name + "\" (ID " + id + ")";
    }

    /**
     * Returns the facility's description.
     *
     * @return the type, name and identifier
     */
    @Override
    public String toString() {
        return describe();
    }
}
