package flight;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for the FlightSearch class.
 * Each test checks one or more validation rules as specified in the assignment.
 */
public class FlightSearchTest {

    // Rule 1: total passengers must be between 1 and 9
    @Test
    void testTotalPassengersZero() {
        FlightSearch fs = new FlightSearch();
        boolean result = fs.runFlightSearch("20/12/2025", "mel", false,
                "25/12/2025", "pvg", "economy", 0, 0, 0);
        assertFalse(result);
    }

    @Test
    void testTotalPassengersTooMany() {
        FlightSearch fs = new FlightSearch();
        boolean result = fs.runFlightSearch("20/12/2025", "mel", false,
                "25/12/2025", "pvg", "economy", 9, 1, 0);
        assertFalse(result);
    }

    // Rule 2: children cannot sit in emergency row or first class
    @Test
    void testChildrenInEmergencyRow() {
        FlightSearch fs = new FlightSearch();
        boolean result = fs.runFlightSearch("20/12/2025", "mel", true,
                "25/12/2025", "pvg", "economy", 1, 1, 0);
        assertFalse(result);
    }

    @Test
    void testChildrenInFirstClass() {
        FlightSearch fs = new FlightSearch();
        boolean result = fs.runFlightSearch("20/12/2025", "mel", false,
                "25/12/2025", "pvg", "first", 1, 1, 0);
        assertFalse(result);
    }

    // Rule 3: infants cannot sit in emergency row or business class
    @Test
    void testInfantInEmergencyRow() {
        FlightSearch fs = new FlightSearch();
        boolean result = fs.runFlightSearch("20/12/2025", "mel", true,
                "25/12/2025", "pvg", "economy", 1, 0, 1);
        assertFalse(result);
    }

    @Test
    void testInfantInBusinessClass() {
        FlightSearch fs = new FlightSearch();
        boolean result = fs.runFlightSearch("20/12/2025", "mel", false,
                "25/12/2025", "pvg", "business", 1, 0, 1);
        assertFalse(result);
    }

    // Rule 4 and 5: child and infant ratios per adult
    @Test
    void testTooManyChildrenPerAdult() {
        FlightSearch fs = new FlightSearch();
        boolean result = fs.runFlightSearch("20/12/2025", "mel", false,
                "25/12/2025", "pvg", "economy", 1, 3, 0);
        assertFalse(result);
    }

    @Test
    void testTooManyInfantsPerAdult() {
        FlightSearch fs = new FlightSearch();
        boolean result = fs.runFlightSearch("20/12/2025", "mel", false,
                "25/12/2025", "pvg", "economy", 1, 0, 2);
        assertFalse(result);
    }

    // Rule 6–8: date validation
    @Test
    void testDepartureInPast() {
        // simulate today's date as 21/12/2025 to make departure 20/12/2025 invalid
        FlightSearch fs = new FlightSearch(() -> java.time.LocalDate.of(2025, 12, 21));
        boolean result = fs.runFlightSearch("20/12/2025", "mel", false,
                "25/12/2025", "pvg", "economy", 1, 0, 0);
        assertFalse(result);
    }

    @Test
    void testReturnBeforeDeparture() {
        FlightSearch fs = new FlightSearch();
        boolean result = fs.runFlightSearch("25/12/2025", "mel", false,
                "20/12/2025", "pvg", "economy", 1, 0, 0);
        assertFalse(result);
    }

    // Rule 9–11: invalid airports or classes
    @Test
    void testInvalidAirportCode() {
        FlightSearch fs = new FlightSearch();
        boolean result = fs.runFlightSearch("20/12/2025", "xyz", false,
                "25/12/2025", "pvg", "economy", 1, 0, 0);
        assertFalse(result);
    }

    // All valid input should return true
    @Test
    void testAllValid() {
        FlightSearch fs = new FlightSearch();
        boolean result = fs.runFlightSearch("20/12/2025", "mel", false,
                "25/12/2025", "pvg", "economy", 2, 2, 1);
        assertTrue(result);
    }
}
