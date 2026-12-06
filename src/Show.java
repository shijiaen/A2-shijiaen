/**
 * Represents a show, such as a live performance.
 *
 * <p>A show runs whenever it has an operator, whether or not anybody is waiting:
 * a performance still goes ahead in front of an empty house. Unlike a ride, a
 * show is not inspectable, so it does not implement {@link Inspectable}.</p>
 *
 * @author Student
 */
public class Show extends Attraction {

    /**
     * Creates a show.
     *
     * @param id                  the show's unique identifier
     * @param name                the show's name
     * @param maxVisitorsPerCycle the number of visitors admitted per performance
     */
    public Show(String id, String name, int maxVisitorsPerCycle) {
        super(id, name, maxVisitorsPerCycle);
    }

    /**
     * A show only needs an operator; an empty audience does not stop it.
     *
     * @return true when an operator is assigned
     */
    @Override
    protected boolean canRun() {
        return getOperator() != null;
    }

    /**
     * Explains why the show cannot run.
     *
     * @return the reason a cycle cannot run
     */
    @Override
    protected String getRefusalReason() {
        return "no operator is assigned";
    }

    /**
     * Returns the kind of attraction.
     *
     * @return "Show"
     */
    @Override
    public String getType() {
        return "Show";
    }
}
