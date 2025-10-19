// src/main/java/flight/FlightSearch.java
package flight;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.ResolverStyle;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import java.util.function.Supplier;

/**
 * Validates flight search criteria for WorldWanderer.
 * If all inputs are valid, initializes attributes and returns true; otherwise returns false
 * and leaves attributes unchanged.
 *
 * NOTE: All string inputs must be lowercase (as per assignment statement).
 */
public class FlightSearch {

    // ----- attributes to initialize on success -----
    private String  departureDate;           // "dd/MM/uuuu"
    private String  departureAirportCode;    // e.g., "mel"
    private boolean emergencyRowSeating;     // true only allowed for economy
    private String  returnDate;              // "dd/MM/uuuu"
    private String  destinationAirportCode;  // e.g., "pvg"
    private String  seatingClass;            // one of allowedClasses
    private int     adultPassengerCount;
    private int     childPassengerCount;     // age 2-11
    private int     infantPassengerCount;    // <2

    // ----- support constants -----
    private static final Set<String> allowedAirports =
            new HashSet<>(Arrays.asList("syd","mel","lax","cdg","del","pvg","doh"));

    private static final Set<String> allowedClasses =
            new HashSet<>(Arrays.asList("economy","premium economy","business","first"));

    private static final DateTimeFormatter STRICT_DDMMYYYY =
            DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);

    // for testability (inject "today"); default uses LocalDate::now
    private final Supplier<LocalDate> nowProvider;

    public FlightSearch() {
        this(LocalDate::now);
    }

    public FlightSearch(Supplier<LocalDate> nowProvider) {
        this.nowProvider = Objects.requireNonNull(nowProvider);
    }

    /**
     * Validates all rules (1..11). On success, initializes attributes and returns true.
     * On failure, returns false and DOES NOT modify attributes.
     */
    public boolean runFlightSearch(String departureDate, String departureAirportCode, boolean emergencyRowSeating,
                                   String returnDate, String destinationAirportCode, String seatingClass,
                                   int adultPassengerCount, int childPassengerCount, int infantPassengerCount) {

        // ---- Rule 1: total passengers 1..9 ----
        int total = adultPassengerCount + childPassengerCount + infantPassengerCount;
        if (total < 1 || total > 9) return false;

        // ---- Rule 9: seating class must be valid ----
        if (!allowedClasses.contains(seatingClass)) return false;

        // ---- Rule 10: emergency row only for economy ----
        if (emergencyRowSeating && !"economy".equals(seatingClass)) return false;

        // ---- Rule 2: children not allowed in emergency row or first class ----
        if (childPassengerCount > 0 && (emergencyRowSeating || "first".equals(seatingClass))) return false;

        // ---- Rule 3: infants not allowed in emergency row or business class ----
        if (infantPassengerCount > 0 && (emergencyRowSeating || "business".equals(seatingClass))) return false;

        // ---- Rule 4: <= 2 children per adult ----
        if (childPassengerCount > 2 * adultPassengerCount) return false;

        // ---- Rule 5: <= 1 infant per adult ----
        if (infantPassengerCount > adultPassengerCount) return false;

        // ---- Rule 11: airports valid and not same ----
        if (!allowedAirports.contains(departureAirportCode)) return false;
        if (!allowedAirports.contains(destinationAirportCode)) return false;
        if (departureAirportCode.equals(destinationAirportCode)) return false;

        // ---- Rules 6,7,8: dates strict format; dep >= today; ret >= dep ----
        LocalDate dep;
        LocalDate ret;
        try {
            dep = LocalDate.parse(departureDate, STRICT_DDMMYYYY);
            ret = LocalDate.parse(returnDate,    STRICT_DDMMYYYY);
        } catch (Exception e) {
            return false; // Rule 7: strict invalid format or invalid combo (e.g., 29/02/2026)
        }

        LocalDate today = nowProvider.get();
        if (dep.isBefore(today)) return false;      // Rule 6
        if (ret.isBefore(dep))   return false;      // Rule 8

        // ---- all rules passed: initialize attributes ----
        this.departureDate = departureDate;
        this.departureAirportCode = departureAirportCode;
        this.emergencyRowSeating = emergencyRowSeating;
        this.returnDate = returnDate;
        this.destinationAirportCode = destinationAirportCode;
        this.seatingClass = seatingClass;
        this.adultPassengerCount = adultPassengerCount;
        this.childPassengerCount = childPassengerCount;
        this.infantPassengerCount = infantPassengerCount;

        return true;
    }

    // ----- getters used by tests -----
    public String getDepartureDate() { return departureDate; }
    public String getDepartureAirportCode() { return departureAirportCode; }
    public boolean isEmergencyRowSeating() { return emergencyRowSeating; }
    public String getReturnDate() { return returnDate; }
    public String getDestinationAirportCode() { return destinationAirportCode; }
    public String getSeatingClass() { return seatingClass; }
    public int getAdultPassengerCount() { return adultPassengerCount; }
    public int getChildPassengerCount() { return childPassengerCount; }
    public int getInfantPassengerCount() { return infantPassengerCount; }
}
