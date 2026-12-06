import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Saves a park to a text file and restores it again.
 *
 * <p>The file holds one record per line and uses commas to separate values. The
 * supported record types are PARK, STAFF, VISITOR, ATTRACTION, QUEUE, HISTORY
 * and CYCLES. Reading is deliberately tolerant: a missing or unreadable file is
 * reported and load returns null, while an individual malformed line is reported
 * and skipped so that the rest of the park's data is still restored.</p>
 *
 * @author Student
 */
public class ParkStorage {

    /** The first line written to every backup file. */
    private static final String HEADER = "# PROG2004 Assessment 2 park backup (v1)";

    /**
     * Saves the park, its attractions, operators, waiting lines and histories.
     *
     * @param park     the park to save
     * @param fileName the file to write
     * @return true when the park was saved successfully
     */
    public static boolean save(Park park, String fileName) {
        if (park == null || fileName == null || fileName.trim().isEmpty()) {
            System.out.println("BACKUP | ERROR: a park and a file name are required.");
            return false;
        }

        // Collect unique staff and visitors so each person is written only once.
        Map<String, Staff> staffById = new LinkedHashMap<>();
        Map<String, Visitor> visitorsById = new LinkedHashMap<>();

        try {
            requireNoCommas(park.getName(), "park name");
            for (Attraction attraction : park.getAllAttractions()) {
                requireNoCommas(attraction.getId(), "attraction ID");
                requireNoCommas(attraction.getName(), "attraction name");
                if (attraction.getOperator() != null) {
                    Staff operator = attraction.getOperator();
                    requireNoCommas(operator.getId(), "staff ID");
                    requireNoCommas(operator.getName(), "staff name");
                    requireNoCommas(operator.getRole(), "staff role");
                    staffById.put(operator.getId(), operator);
                }
                for (Visitor visitor : attraction.getWaitingVisitors()) {
                    addVisitorForSaving(visitorsById, visitor);
                }
                for (Visitor visitor : attraction.getHistorySnapshot()) {
                    addVisitorForSaving(visitorsById, visitor);
                }
            }
        } catch (IllegalArgumentException ex) {
            System.out.println("BACKUP | ERROR: " + ex.getMessage() + " The park was not saved.");
            return false;
        }

        try (PrintWriter writer = new PrintWriter(new BufferedWriter(new FileWriter(fileName)))) {
            writer.println(HEADER);
            writer.println("# One record per line; values are separated by commas.");
            writer.println("PARK," + park.getName());

            for (Staff staff : staffById.values()) {
                writer.println("STAFF," + staff.getId() + "," + staff.getName() + ","
                        + staff.getAge() + "," + staff.getRole());
            }
            for (Visitor visitor : visitorsById.values()) {
                writer.println("VISITOR," + visitor.getId() + "," + visitor.getName() + ","
                        + visitor.getAge() + "," + visitor.getTicketType());
            }
            for (Attraction attraction : park.getAllAttractions()) {
                String operatorId = attraction.getOperator() == null
                        ? "none" : attraction.getOperator().getId();
                writer.println("ATTRACTION," + attraction.getType().toUpperCase() + ","
                        + attraction.getId() + "," + attraction.getName() + ","
                        + attraction.getMaxVisitorsPerCycle() + "," + operatorId);
            }
            for (Attraction attraction : park.getAllAttractions()) {
                for (Visitor visitor : attraction.getWaitingVisitors()) {
                    writer.println("QUEUE," + attraction.getId() + "," + visitor.getId());
                }
            }
            for (Attraction attraction : park.getAllAttractions()) {
                for (Visitor visitor : attraction.getHistorySnapshot()) {
                    writer.println("HISTORY," + attraction.getId() + "," + visitor.getId());
                }
            }
            for (Attraction attraction : park.getAllAttractions()) {
                writer.println("CYCLES," + attraction.getId() + "," + attraction.getCyclesRun());
            }
        } catch (IOException ex) {
            System.out.println("BACKUP | ERROR: could not write \"" + fileName + "\": " + ex.getMessage());
            return false;
        }

        System.out.println("BACKUP | Saved \"" + park.getName() + "\" with " + park.getAttractionCount()
                + " attraction(s), " + staffById.size() + " staff member(s) and "
                + visitorsById.size() + " visitor(s) to \"" + fileName + "\".");
        return true;
    }

    /**
     * Loads a park from a backup file.
     *
     * <p>Malformed records are skipped and reported. If the file itself cannot be
     * read, the method reports the problem and returns null.</p>
     *
     * @param fileName the file to read
     * @return the restored park, or null when the file could not be read
     */
    public static Park load(String fileName) {
        if (fileName == null || fileName.trim().isEmpty()) {
            System.out.println("RESTORE | ERROR: a file name is required.");
            return null;
        }

        Map<String, Staff> staffById = new HashMap<>();
        Map<String, Visitor> visitorsById = new HashMap<>();
        List<String[]> attractionRecords = new ArrayList<>();
        List<String[]> queueRecords = new ArrayList<>();
        List<String[]> historyRecords = new ArrayList<>();
        List<String[]> cycleRecords = new ArrayList<>();

        String parkName = "Restored Park";
        int malformedLines = 0;

        try (BufferedReader reader = new BufferedReader(new FileReader(fileName))) {
            String line;
            int lineNumber = 0;

            while ((line = reader.readLine()) != null) {
                lineNumber++;
                String trimmed = line.trim();
                if (trimmed.isEmpty() || trimmed.startsWith("#")) {
                    continue;
                }

                String[] parts = trimmed.split(",", -1);
                try {
                    switch (parts[0].trim()) {
                        case "PARK":
                            requireFieldCount(parts, 2);
                            String loadedName = parts[1].trim();
                            if (loadedName.isEmpty() || loadedName.contains(",")) {
                                throw new IllegalArgumentException("invalid park name");
                            }
                            parkName = loadedName;
                            break;
                        case "STAFF":
                            requireFieldCount(parts, 5);
                            Staff staff = new Staff(parts[1].trim(), parts[2].trim(),
                                    Integer.parseInt(parts[3].trim()), parts[4].trim());
                            staffById.put(staff.getId(), staff);
                            break;
                        case "VISITOR":
                            requireFieldCount(parts, 5);
                            Visitor visitor = new Visitor(parts[1].trim(), parts[2].trim(),
                                    Integer.parseInt(parts[3].trim()), parts[4].trim());
                            visitorsById.put(visitor.getId(), visitor);
                            break;
                        case "ATTRACTION":
                            attractionRecords.add(parts);
                            break;
                        case "QUEUE":
                            queueRecords.add(parts);
                            break;
                        case "HISTORY":
                            historyRecords.add(parts);
                            break;
                        case "CYCLES":
                            cycleRecords.add(parts);
                            break;
                        default:
                            throw new IllegalArgumentException(
                                    "unknown record type '" + parts[0].trim() + "'");
                    }
                } catch (RuntimeException ex) {
                    malformedLines++;
                    System.out.println("RESTORE | WARNING: skipped malformed line " + lineNumber
                            + " (" + ex.getMessage() + "): " + trimmed);
                }
            }
        } catch (FileNotFoundException ex) {
            System.out.println("RESTORE | ERROR: the file \"" + fileName + "\" does not exist.");
            return null;
        } catch (IOException ex) {
            System.out.println("RESTORE | ERROR: could not read \"" + fileName + "\": " + ex.getMessage());
            return null;
        }

        Park park = new Park(parkName);
        Map<String, Attraction> attractionsById = new HashMap<>();

        // Build the attractions first so that queue and history records can refer to them.
        for (String[] parts : attractionRecords) {
            try {
                requireFieldCount(parts, 6);
                String type = parts[1].trim();
                String id = parts[2].trim();
                String name = parts[3].trim();
                int maxVisitors = Integer.parseInt(parts[4].trim());

                Attraction attraction;
                if (type.equalsIgnoreCase("RIDE")) {
                    attraction = new Ride(id, name, maxVisitors);
                } else if (type.equalsIgnoreCase("SHOW")) {
                    attraction = new Show(id, name, maxVisitors);
                } else {
                    throw new IllegalArgumentException("unknown attraction type '" + type + "'");
                }

                String operatorId = parts[5].trim();
                if (!operatorId.equalsIgnoreCase("none")) {
                    Staff operator = staffById.get(operatorId);
                    if (operator == null) {
                        System.out.println("RESTORE | WARNING: operator " + operatorId
                                + " for attraction " + id + " was not found; no operator restored.");
                    } else {
                        attraction.assignOperator(operator);
                    }
                }

                if (park.addAttraction(attraction)) {
                    attractionsById.put(attraction.getId(), attraction);
                } else {
                    throw new IllegalArgumentException(
                            "duplicate attraction ID '" + attraction.getId() + "'");
                }
            } catch (RuntimeException ex) {
                malformedLines++;
                System.out.println("RESTORE | WARNING: skipped malformed attraction record ("
                        + ex.getMessage() + "): " + String.join(",", parts));
            }
        }

        malformedLines += restoreQueueRecords(queueRecords, attractionsById, visitorsById);
        malformedLines += restoreHistoryRecords(historyRecords, attractionsById, visitorsById);
        malformedLines += restoreCycleRecords(cycleRecords, attractionsById);

        System.out.println("RESTORE | Loaded \"" + park.getName() + "\" with "
                + park.getAttractionCount() + " attraction(s)."
                + (malformedLines == 0 ? " All records were valid."
                        : " " + malformedLines + " malformed line(s) were skipped."));
        return park;
    }

    /**
     * Restores the saved waiting lines.
     *
     * @return the number of malformed records
     */
    private static int restoreQueueRecords(List<String[]> records,
                                           Map<String, Attraction> attractionsById,
                                           Map<String, Visitor> visitorsById) {
        int malformed = 0;
        for (String[] parts : records) {
            try {
                requireFieldCount(parts, 3);
                Attraction attraction = requireAttraction(parts[1].trim(), attractionsById);
                Visitor visitor = requireVisitor(parts[2].trim(), visitorsById);
                attraction.addToLine(visitor);
            } catch (RuntimeException ex) {
                malformed++;
                System.out.println("RESTORE | WARNING: skipped malformed queue record ("
                        + ex.getMessage() + "): " + String.join(",", parts));
            }
        }
        return malformed;
    }

    /**
     * Restores the saved visit histories.
     *
     * @return the number of malformed records
     */
    private static int restoreHistoryRecords(List<String[]> records,
                                             Map<String, Attraction> attractionsById,
                                             Map<String, Visitor> visitorsById) {
        int malformed = 0;
        for (String[] parts : records) {
            try {
                requireFieldCount(parts, 3);
                Attraction attraction = requireAttraction(parts[1].trim(), attractionsById);
                Visitor visitor = requireVisitor(parts[2].trim(), visitorsById);
                attraction.recordVisit(visitor);
            } catch (RuntimeException ex) {
                malformed++;
                System.out.println("RESTORE | WARNING: skipped malformed history record ("
                        + ex.getMessage() + "): " + String.join(",", parts));
            }
        }
        return malformed;
    }

    /**
     * Restores the saved cycle counts.
     *
     * @return the number of malformed records
     */
    private static int restoreCycleRecords(List<String[]> records,
                                           Map<String, Attraction> attractionsById) {
        int malformed = 0;
        for (String[] parts : records) {
            try {
                requireFieldCount(parts, 3);
                Attraction attraction = requireAttraction(parts[1].trim(), attractionsById);
                attraction.restoreCyclesRun(Integer.parseInt(parts[2].trim()));
            } catch (RuntimeException ex) {
                malformed++;
                System.out.println("RESTORE | WARNING: skipped malformed cycle record ("
                        + ex.getMessage() + "): " + String.join(",", parts));
            }
        }
        return malformed;
    }

    /**
     * Finds an attraction or reports that the saved identifier is unknown.
     *
     * @return the matching attraction
     * @throws IllegalArgumentException if the identifier is unknown
     */
    private static Attraction requireAttraction(String id, Map<String, Attraction> attractionsById) {
        Attraction attraction = attractionsById.get(id);
        if (attraction == null) {
            throw new IllegalArgumentException("unknown attraction ID '" + id + "'");
        }
        return attraction;
    }

    /**
     * Finds a visitor or reports that the saved identifier is unknown.
     *
     * @return the matching visitor
     * @throws IllegalArgumentException if the identifier is unknown
     */
    private static Visitor requireVisitor(String id, Map<String, Visitor> visitorsById) {
        Visitor visitor = visitorsById.get(id);
        if (visitor == null) {
            throw new IllegalArgumentException("unknown visitor ID '" + id + "'");
        }
        return visitor;
    }

    /**
     * Adds a visitor to the save map, validating fields that will be written.
     */
    private static void addVisitorForSaving(Map<String, Visitor> visitorsById, Visitor visitor) {
        requireNoCommas(visitor.getId(), "visitor ID");
        requireNoCommas(visitor.getName(), "visitor name");
        requireNoCommas(visitor.getTicketType(), "ticket type");
        visitorsById.put(visitor.getId(), visitor);
    }

    /**
     * Rejects a value that would break the comma-separated file format.
     *
     * @throws IllegalArgumentException if the value contains a comma
     */
    private static void requireNoCommas(String value, String fieldName) {
        if (value != null && value.contains(",")) {
            throw new IllegalArgumentException("The " + fieldName + " contains a comma.");
        }
    }

    /**
     * Checks that a record has exactly the expected number of fields.
     *
     * @throws IllegalArgumentException if the field count is wrong
     */
    private static void requireFieldCount(String[] parts, int expected) {
        if (parts.length != expected) {
            throw new IllegalArgumentException("expected " + expected + " fields but found " + parts.length);
        }
    }
}
