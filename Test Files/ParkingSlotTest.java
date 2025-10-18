import org.junit.jupiter.api.*;
import java.time.LocalDateTime;
import static org.junit.jupiter.api.Assertions.*;
class ParkingSlotTest {
    ParkingSlot compact, regular, large, handicapped;
    Vehicle car, microcar, truck;
    LocalDateTime start, end;

    @BeforeEach
    void setUp() {
        compact = new ParkingSlot("C1", ParkingSlotType.COMPACT);
        regular = new ParkingSlot("R1", ParkingSlotType.REGULAR);
        large = new ParkingSlot("L1", ParkingSlotType.LARGE);
        handicapped = new ParkingSlot("H1", ParkingSlotType.HANDICAPPED);

        car = new Vehicle(101, VehicleType.CAR, 100.0);
        microcar = new Vehicle(102, VehicleType.MICROCAR, 100.0);
        truck = new Vehicle(103, VehicleType.TRUCK, 100.0);

        start = LocalDateTime.now();
        end = start.plusHours(2);
    }

    @Test
    void constructorInitializesState() {
        assertEquals("C1", compact.getSlotId());
        assertEquals(ParkingSlotType.COMPACT, compact.getSlotType());
        assertTrue(compact.isActive());
        assertNotNull(compact.getWallet());
        assertNotNull(compact.getBookings());
        assertEquals(0.0, compact.getBalance());
    }


    @Test
    void activateDeactivateWorks() {
        compact.deactivate();
        assertFalse(compact.isActive());
        compact.activate();
        assertTrue(compact.isActive());
    }

    @Test
    void isAvailableNoBookingsTrue() {
        assertTrue(regular.isAvailable(start, end));
    }

    @Test
    void overlappingBookingMakesUnavailable() {
        Booking b = new Booking(101, car, regular, start, end, 50.0);
        regular.getBookings().add(b);

        LocalDateTime tempStart = start.plusMinutes(30);
        LocalDateTime tempEnd = end.plusMinutes(30);
        assertFalse(regular.isAvailable(tempStart, tempEnd));
    }

    @Test
    void boundaryBookingsShouldNotConflict_endEqualsStart() {
        Booking b = new Booking(101, car, compact, start, end, 50.0);
        compact.getBookings().add(b);

        // New booking starts exactly at end -> should be available
        assertTrue(compact.isAvailable(end, end.plusHours(1)));
    }

    @Test
    void startEndChecking() {
        Booking b = new Booking(101, car, compact, start, end, 50.0);
        compact.getBookings().add(b);

        assertFalse(compact.isAvailable(b.getEndTime(), b.getStartTime()),
                "Starting and ending time chronology isn't working properly");
    }

    @Test
    void carCompatibility() {
        assertFalse(compact.isCompatible(VehicleType.CAR, start, end));
        assertTrue(regular.isCompatible(VehicleType.CAR, start, end));
        assertTrue(large.isCompatible(VehicleType.CAR, start, end));
    }

    @Test
        //There's a bug in the source code but that doesn't showing any error
    void microcarCompatibility() {
        assertTrue(compact.isCompatible(VehicleType.MICROCAR, start, end),
                "Current code has missing break statement for MICROCAR");
        assertTrue(regular.isCompatible(VehicleType.MICROCAR, start, end),
                "Current code has missing break statement for MICROCAR");
    }

    @Test
    void truckCompatibility() {
        // Desired behavior: TRUCK should be allowed only in LARGE slots.
        assertFalse(compact.isCompatible(VehicleType.TRUCK, start, end));
        assertFalse(regular.isCompatible(VehicleType.TRUCK, start, end));
        assertTrue(large.isCompatible(VehicleType.TRUCK, start, end),
                "Expected TRUCK to be compatible with LARGE, current implementation is unable to handle this case");
    }

    @Test
    void inactiveSlotIsNotCompatible() {
        regular.deactivate();
        assertFalse(regular.isCompatible(VehicleType.CAR, start, end));
    }
}
