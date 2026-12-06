import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * Manages the whole collection of attractions in the park.
 *
 * <p>Attractions are stored in a {@link HashMap} keyed by their identifier, so
 * any attraction can be found directly without searching the whole collection.
 * The park can also report how many seats each attraction has served and how many
 * distinct visitors the park has admitted across the day.</p>
 *
 * @author Student
 */
public class Park {

    /** The park's name. */
    private final String name;

    /** All attractions, keyed by their unique identifier. */
    private final Map<String, Attraction> attractions;

    /**
     * Creates an empty park.
     *
     * @param name the park's name; must not be blank
     * @throws IllegalArgumentException if the name is blank or contains a comma
     */
    public Park(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("A park's name must not be blank.");
        }
        if (name.contains(",")) {
            throw new IllegalArgumentException("A park's name must not contain a comma.");
        }
        this.name = name.trim();
        this.attractions = new HashMap<>();
    }

    /**
     * Returns the park's name.
     *
     * @return the name
     */
    public String getName() {
        return name;
    }

    /**
     * Registers an attraction with the park.
     *
     * @param attraction the attraction to add; must not be null
     * @return true when the attraction was registered, or false when its ID is
     *         already in use
     * @throws IllegalArgumentException if the attraction is null
     */
    public boolean addAttraction(Attraction attraction) {
        if (attraction == null) {
            throw new IllegalArgumentException("A null attraction cannot be registered.");
        }
        if (attractions.containsKey(attraction.getId())) {
            System.out.println("PARK | WARNING: an attraction with ID " + attraction.getId()
                    + " is already registered. " + attraction.describe() + " was not added.");
            return false;
        }
        attractions.put(attraction.getId(), attraction);
        System.out.println("PARK | Registered " + attraction.describe() + " with " + name + ".");
        return true;
    }

    /**
     * Looks up an attraction by its identifier and reports the result.
     *
     * @param id the identifier to search for
     * @return the matching attraction, or null when it is not registered
     */
    public Attraction findAttraction(String id) {
        Attraction attraction = getAttraction(id);
        if (attraction == null) {
            System.out.println("PARK | No attraction with ID " + id + " is registered with " + name + ".");
        } else {
            System.out.println("PARK | Found " + attraction.describe() + " by ID " + id + ".");
        }
        return attraction;
    }

    /**
     * Looks up an attraction by its identifier without printing a message.
     *
     * <p>This is used by the storage layer and by state comparisons, where a log
     * line for every lookup would make the console output harder to follow.</p>
     *
     * @param id the identifier to search for
     * @return the matching attraction, or null when it is not registered
     */
    public Attraction getAttraction(String id) {
        if (id == null) {
            return null;
        }
        return attractions.get(id);
    }

    /**
     * Returns every registered attraction.
     *
     * @return a new collection containing all attractions
     */
    public Collection<Attraction> getAllAttractions() {
        return new ArrayList<>(attractions.values());
    }

    /**
     * Returns how many attractions are registered.
     *
     * @return the number of attractions
     */
    public int getAttractionCount() {
        return attractions.size();
    }

    /**
     * Reports how many seats an attraction has served.
     *
     * <p>The same visitor attending several times counts as several seats.</p>
     *
     * @param attraction the attraction to report on
     * @return the number of history records, or 0 when the attraction is null
     */
    public int getSeatsServed(Attraction attraction) {
        if (attraction == null) {
            return 0;
        }
        return attraction.getHistoryCount();
    }

    /**
     * Counts the distinct visitors admitted across the whole park.
     *
     * <p>The histories of all attractions are united in a {@link HashSet}, so a
     * visitor who attended several attractions is counted only once.</p>
     *
     * @return the number of distinct visitors
     */
    public int getDistinctVisitorCount() {
        Set<Visitor> distinctVisitors = new HashSet<>();
        for (Attraction attraction : attractions.values()) {
            distinctVisitors.addAll(attraction.getHistorySnapshot());
        }
        return distinctVisitors.size();
    }
}
