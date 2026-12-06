/**
 * Stores the information shared by every person in the theme park.
 *
 * <p>This is the parent class of {@link Staff} and {@link Visitor}. It keeps the
 * fields private and exposes controlled getters and setters so that an object can
 * never be placed into an invalid state by external code.</p>
 *
 * @author Student
 */
public abstract class Person {

    /** The person's identifier. It may contain digits only. */
    private final String id;

    /** The person's full name. */
    private String name;

    /** The person's age in years. */
    private int age;

    /**
     * Creates a new person and validates all of the supplied values.
     *
     * @param id   the person's identifier; digits only
     * @param name the person's name; must not be blank
     * @param age  the person's age; must be between 0 and 120
     * @throws IllegalArgumentException if any value is invalid
     */
    protected Person(String id, String name, int age) {
        if (id == null || !id.matches("\\d+")) {
            throw new IllegalArgumentException("A person's ID must contain digits only.");
        }
        this.id = id;
        setName(name);
        setAge(age);
    }

    /**
     * Returns the person's identifier.
     *
     * @return the numeric identifier
     */
    public final String getId() {
        return id;
    }

    /**
     * Returns the person's name.
     *
     * @return the name
     */
    public String getName() {
        return name;
    }

    /**
     * Returns the person's age.
     *
     * @return the age in years
     */
    public int getAge() {
        return age;
    }

    /**
     * Changes the person's name after validating it.
     *
     * @param name the new name; must not be blank
     * @throws IllegalArgumentException if the name is blank
     */
    public final void setName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("A person's name must not be blank.");
        }
        if (name.contains(",")) {
            throw new IllegalArgumentException("A person's name must not contain a comma.");
        }
        this.name = name.trim();
    }

    /**
     * Changes the person's age after validating it.
     *
     * @param age the new age; must be between 0 and 120
     * @throws IllegalArgumentException if the age is out of range
     */
    public final void setAge(int age) {
        if (age < 0 || age > 120) {
            throw new IllegalArgumentException("A person's age must be between 0 and 120.");
        }
        this.age = age;
    }

    /**
     * Returns all of the person's details in a readable form.
     *
     * @return a formatted description of the person
     */
    @Override
    public String toString() {
        return "ID: " + id + " | Name: " + name + " | Age: " + age;
    }
}
