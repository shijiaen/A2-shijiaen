/**
 * Represents a member of the theme park's staff.
 *
 * <p>A staff member can operate an attraction and can also inspect anything that
 * implements {@link Inspectable}, such as a ride or a toilet. The inspection
 * method accepts the interface rather than a concrete class, so new inspectable
 * types can be added later without changing this class.</p>
 *
 * @author Student
 */
public class Staff extends Person {

    /** The staff member's job role, for example "Ride Operator". */
    private String role;

    /**
     * Creates a staff member with an explicit role.
     *
     * @param id   the staff member's identifier; digits only
     * @param name the staff member's name
     * @param age  the staff member's age
     * @param role the staff member's job role
     */
    public Staff(String id, String name, int age, String role) {
        super(id, name, age);
        setRole(role);
    }

    /**
     * Creates a staff member with the default role "Attendant".
     *
     * <p>This overloaded constructor demonstrates that an object can be created
     * without forcing the caller to supply every value.</p>
     *
     * @param id   the staff member's identifier; digits only
     * @param name the staff member's name
     * @param age  the staff member's age
     */
    public Staff(String id, String name, int age) {
        this(id, name, age, "Attendant");
    }

    /**
     * Returns the staff member's role.
     *
     * @return the role
     */
    public String getRole() {
        return role;
    }

    /**
     * Changes the staff member's role after validating it.
     *
     * @param role the new role; must not be blank
     * @throws IllegalArgumentException if the role is blank
     */
    public final void setRole(String role) {
        if (role == null || role.trim().isEmpty()) {
            throw new IllegalArgumentException("A staff member's role must not be blank.");
        }
        if (role.contains(",")) {
            throw new IllegalArgumentException("A staff member's role must not contain a comma.");
        }
        this.role = role.trim();
    }

    /**
     * Inspects any object that implements {@link Inspectable}.
     *
     * <p>The target is closed while the inspection is underway and reopened when
     * it is finished. The result is recorded before the object is reopened.</p>
     *
     * @param target the ride, toilet or other inspectable object
     * @param result a short description of the inspection's outcome
     * @throws IllegalArgumentException if the target is null
     */
    public void performInspection(Inspectable target, String result) {
        if (target == null) {
            throw new IllegalArgumentException("An inspection needs a target.");
        }

        System.out.println("INSPECTION | " + getName() + " (ID " + getId() + ", " + role
                + ") starts inspecting " + target.getInspectableName() + ".");

        target.startInspection();
        System.out.println("INSPECTION | " + target.getInspectableName()
                + " closed for inspection: " + target.isClosedForInspection());

        target.recordInspectionResult(result);
        target.finishInspection();

        System.out.println("INSPECTION | Finished. Result: " + target.getInspectionResult()
                + " | closed now: " + target.isClosedForInspection());
    }

    /**
     * Returns all of the staff member's details in a readable form.
     *
     * @return a formatted description of the staff member
     */
    @Override
    public String toString() {
        return super.toString() + " | Role: " + role;
    }
}
