import java.util.Comparator;

/**
 * Orders visitors by name and then by ticket type.
 *
 * <p>This is the second, age-independent ordering required for the visit history.
 * Implementing {@link Comparator} in its own class keeps the ordering separate
 * from {@link Visitor}'s natural (age-based) ordering.</p>
 *
 * @author Student
 */
public class VisitorNameComparator implements Comparator<Visitor> {

    /**
     * Compares two visitors by name, using ticket type to break ties.
     *
     * @param first  the first visitor
     * @param second the second visitor
     * @return a negative value, zero or a positive value based on the order
     */
    @Override
    public int compare(Visitor first, Visitor second) {
        int byName = first.getName().compareToIgnoreCase(second.getName());
        if (byName != 0) {
            return byName;
        }
        return first.getTicketType().compareToIgnoreCase(second.getTicketType());
    }
}
