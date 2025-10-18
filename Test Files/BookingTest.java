import org.junit.jupiter.api.*;
import java.time.LocalDateTime;
import static org.junit.jupiter.api.Assertions.*;
class BookingTest {
    Vehicle myVehicle;
    ParkingSlot slot;
    LocalDateTime start, end;

    @BeforeEach
    void setUp() {
        myVehicle = new Vehicle(10, VehicleType.CAR, 40.00);
        slot = new ParkingSlot("R1", ParkingSlotType.REGULAR);
        start = LocalDateTime.now();
        end = start.plusHours(2);
    }

    @Test
    void bookingConstructorAndGetters() {
        Booking b = new Booking(101, myVehicle, slot, start, end, 40.0);
        assertEquals(101, b.getBookingId());
        assertSame(myVehicle, b.getVehicle());
        assertSame(slot, b.getParkingSlot());
        assertEquals(start, b.getStartTime());
        assertEquals(end, b.getEndTime());
        assertEquals(40.0, b.getAmount());
        assertEquals(BookingStatus.ACTIVE, b.getBookingStatus());
    }

    @Test
    void completeAndCancelChangeStatus() {
        Booking b = new Booking(101, myVehicle, slot, start, end, 40.0);
        b.completeBooking();
        assertEquals(BookingStatus.COMPLETED, b.getBookingStatus());
        b.cancelBooking();
        assertEquals(BookingStatus.CANCELLED, b.getBookingStatus(),
                "Cancelling after completing currently allowed; consider business rule");
    }

    @Test
    void bookingShouldValidateStartAndEnd() {
        LocalDateTime newStart = LocalDateTime.now();
        LocalDateTime newEnd = newStart;
        assertThrows(IllegalBookingTimeException.class, () -> new Booking(101, myVehicle, slot, newStart, newEnd, 40.0),
                "Booking constructor shouldn't allow same time as starting and ending");
    }

    @Test
    void bookingShouldRejectNullVehicleOrSlot() {
        assertThrows(IllegalArgumentException.class, () -> new Booking(101, null, slot, start, end, 40.0),
                "Shouldn't allow null vehicle");
        assertThrows(IllegalArgumentException.class, () -> new Booking(101, myVehicle, null, start, end, 40.0),
                "Shouldn't allow null parkingSlot");
    }

    @Test
    void constructorWithNegativeBookingId() {
        assertThrows(IllegalBookingArgumentException.class, () -> new Booking(-101, myVehicle, slot, start, end, 40.0),
                "Shouldn't allow negative BookingID");
    }
}