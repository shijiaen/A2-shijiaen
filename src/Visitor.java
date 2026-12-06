/**
 * Represents a visitor to the theme park.
 *
 * <p>Visitors are ordered by age through {@link Comparable}. Two visitor objects
 * are considered the same person when they have the same identifier, which is
 * expressed through {@link #equals(Object)} and {@link #hashCode()}. That makes
 * visitor objects safe to use in sets and as keys in maps.</p>
 *
 * @author Student
 */
public class Visitor extends Person implements Comparable<Visitor> {

    /** The type of ticket the visitor holds, for example "Standard" or "VIP". */
    private String ticketType;

    /**
     * Creates a visitor with an explicit ticket type.
     *
     * @param id         the visitor's identifier; digits only
     * @param name       the visitor's name
     * @param age        the visitor's age
     * @param ticketType the visitor's ticket type
     */
    public Visitor(String id, String name, int age, String ticketType) {
        super(id, name, age);
        setTicketType(ticketType);
    }

    /**
     * Creates a visitor with the default ticket type "Standard".
     *
     * @param id   the visitor's identifier; digits only
     * @param name the visitor's name
     * @param age  the visitor's age
     */
    public Visitor(String id, String name, int age) {
        this(id, name, age, "Standard");
    }

    /**
     * Returns the visitor's ticket type.
     *
     * @return the ticket type
     */
    public String getTicketType() {
        return ticketType;
    }

    /**
     * Changes the visitor's ticket type after validating it.
     *
     * @param ticketType the new ticket type; must not be blank
     * @throws IllegalArgumentException if the ticket type is blank
     */
    public final void setTicketType(String ticketType) {
        if (ticketType == null || ticketType.trim().isEmpty()) {
            throw new IllegalArgumentException("A visitor's ticket type must not be blank.");
        }
        if (ticketType.contains(",")) {
            throw new IllegalArgumentException("A visitor's ticket type must not contain a comma.");
        }
        this.ticketType = ticketType.trim();
    }

    /**
     * Compares two visitors by age so that younger visitors come first.
     *
     * @param other the visitor to compare against
     * @return a negative value, zero or a positive value based on the age order
     */
    @Override
    public int compareTo(Visitor other) {
        return Integer.compare(getAge(), other.getAge());
    }

    /**
     * Decides whether another object refers to the same visitor.
     *
     * <p>Identity is based on the visitor's identifier, so two separate objects
     * that describe the same person are treated as equal.</p>
     *
     * @param other the object to compare with
     * @return true when both objects are visitors with the same identifier
     */
    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof Visitor)) {
            return false;
        }
        Visitor visitor = (Visitor) other;
        return getId().equals(visitor.getId());
    }

    /**
     * Returns a hash code consistent with {@link #equals(Object)}.
     *
     * @return the hash code of the visitor's identifier
     */
    @Override
    public int hashCode() {
        return getId().hashCode();
    }

    /**
     * Returns all of the visitor's details in a readable form.
     *
     * @return a formatted description of the visitor
     */
    @Override
    public String toString() {
        return super.toString() + " | Ticket: " + ticketType;
    }
}
