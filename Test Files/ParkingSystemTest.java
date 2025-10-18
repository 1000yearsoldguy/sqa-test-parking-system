import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import java.time.LocalDateTime;
import java.util.List;
class ParkingSystemTest {
    ParkingSystem system;
    Vehicle car, bus;
    ParkingSlot regular, large;
    LocalDateTime start, end;

    @BeforeEach
    void setUp() throws Exception {
        // Reset singleton instance (private static) using reflection to ensure test isolation
        Field instanceField = ParkingSystem.class.getDeclaredField("instance");
        instanceField.setAccessible(true);
        instanceField.set(null, null);
        system = ParkingSystem.getInstance();

        car = new Vehicle(101, VehicleType.CAR, 500.0);
        bus = new Vehicle(102, VehicleType.BUS, 1000.0);

        regular = new ParkingSlot("R1", ParkingSlotType.REGULAR);
        large = new ParkingSlot("L1", ParkingSlotType.LARGE);

        system.addVehicle(car);
        system.addVehicle(bus);
        system.addParkingSlot(regular);
        system.addParkingSlot(large);

        start = LocalDateTime.now();
        end = start.plusHours(3);
    }

    @Test
    void getAvailableParkingSlotsByCompatibility() {
        List<ParkingSlot> availForCar = system.getAvailableParkingSlots(car, start, end);
        assertTrue(availForCar.contains(regular));
        assertTrue(availForCar.contains(large));

        List<ParkingSlot> tempBusSlot = system.getAvailableParkingSlots(bus, start, end);
        assertTrue(tempBusSlot.contains(large));
        assertFalse(tempBusSlot.contains(regular));
    }

    @Test
    void bookingDeductionFunds_AddBookingToSlot() {
        double beforeVehicle = car.getWallet().getBalance();
        double hours = java.time.Duration.between(start, end).toHours(); // hours = 3
        double expectedAmount = hours * system.getPARKING_RATE_PER_HOUR() * 1.0 * 1.0; // car & regular multiplier
        Booking booking = system.book(car, regular, start, end);

        assertNotNull(booking);
        assertEquals(BookingStatus.ACTIVE, booking.getBookingStatus());
        assertTrue(regular.getBookings().contains(booking));
        assertEquals(expectedAmount, booking.getAmount());
        assertEquals(beforeVehicle - expectedAmount, car.getWallet().getBalance());
    }

    @Test
    void bookWithEndBeforeOrEqualStartTest() {
        assertThrows(IllegalBookingTimeException.class, () -> system.book(car, regular, start, start));
        assertThrows(IllegalBookingTimeException.class, () -> system.book(car, regular, end, start));
    }

    @Test
    void bookWithIncompatibleSlotTest() {
        ParkingSlot compact = new ParkingSlot("C1", ParkingSlotType.COMPACT);
        system.addParkingSlot(compact);
        assertThrows(IllegalArgumentException.class, () -> system.book(bus, compact, start, end));
    }

    @Test
    void fractionalHourBookingShouldWork() {
        LocalDateTime newStart = start;
        LocalDateTime newEnd = newStart.plusMinutes(30);// 0.5 hour
        assertDoesNotThrow(() -> system.book(car, regular, newStart, newEnd),
                "Fractional hour booking should work as no prohibition in this");
    }

    @Test
    void fractionalHourBookingShouldChargeFractionally() {
        LocalDateTime newStart = start;
        LocalDateTime newEnd = newStart.plusMinutes(30);// 0.5 hour
        double desired = 0.5 * 1.0 * system.getPARKING_RATE_PER_HOUR() * 1.0;// Desired value: charge 0.5 * rate * multipliers
        Booking temp = system.book(car, regular, newStart, newEnd);
        assertEquals(desired, temp.getAmount(),
                "Expected fractional-hour billing but implementation truncates to whole hours (Duration.toHours())");
    }

    @Test
    void completeBooking_Pay80PercentToSlotWallet() {
        Booking b = system.book(car, regular, start, end);
        double systemBefore = system.getBalance();
        system.completeBooking(b);
        assertEquals(BookingStatus.COMPLETED, b.getBookingStatus());
        double expectedToSlot = b.getAmount() * 0.8;
        assertEquals(expectedToSlot, regular.getWallet().getBalance());
        assertEquals(systemBefore - expectedToSlot, system.getBalance());
    }

    @Test
    void cancelBooking_Refund90PercentToVehicle() {
        Booking b = system.book(car, regular, start, end);
        double vehicleBefore = car.getWallet().getBalance();
        double systemBefore = system.getBalance();
        system.cancelBooking(b);
        assertEquals(BookingStatus.CANCELLED, b.getBookingStatus());
        double expectedRefund = b.getAmount() * 0.9;
        assertEquals(vehicleBefore + expectedRefund, car.getWallet().getBalance());
        assertEquals(systemBefore - expectedRefund, system.getBalance());
    }

    @Test
    void bookingOverlappingShouldBeRejected() {
        system.book(car, regular, start, end);
        assertThrows(IllegalArgumentException.class, () -> system.book(car, regular, start.plusHours(1), end.plusHours(1)));
    }

    @Test
    void bookingShouldFailIfVehicleInsufficient() {
        Vehicle poor = new Vehicle(99, VehicleType.CAR, 0.0);
        system.addVehicle(poor);
        assertThrows(InsufficientBalanceException.class, () -> system.book(poor, regular, start, end),
                "Current exception not matching with desired destined exception, it is throwing InsufficientFundsException");
    }
}
