/**
 * Defines the contract for anything that staff can inspect for safety.
 *
 * <p>Rides and toilets are unrelated in the class hierarchy, but both must be
 * inspectable. A shared interface lets {@link Staff#performInspection(Inspectable, String)}
 * accept either of them, and any future inspectable type, without knowing what
 * the concrete object is. Only inspection-related behaviour belongs here; things
 * such as waiting lines or running cycles are deliberately excluded.</p>
 *
 * @author Student
 */
public interface Inspectable {

    /**
     * Returns a readable name for the object being inspected.
     *
     * @return the object's description
     */
    String getInspectableName();

    /**
     * Closes the object so that it cannot be used while the inspection is underway.
     */
    void startInspection();

    /**
     * Records the outcome of the inspection.
     *
     * @param result a short description of the result
     */
    void recordInspectionResult(String result);

    /**
     * Reopens the object after the inspection has finished.
     */
    void finishInspection();

    /**
     * Reports whether the object is currently closed for an inspection.
     *
     * @return true while an inspection is underway
     */
    boolean isClosedForInspection();

    /**
     * Returns the most recently recorded inspection result.
     *
     * @return the inspection result
     */
    String getInspectionResult();
}
