import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
class VehicleTest {

    @Test
    void constructorWithWalletShouldSetFields() {
        Wallet w = new Wallet(150.0);
        Vehicle v = new Vehicle(101, VehicleType.CAR, w);

        assertEquals(101, v.getVehicleId());
        assertEquals(VehicleType.CAR, v.getVehicleType());
        assertSame(w, v.getWallet());
        assertEquals(150.0, v.getBalance());
    }

    @Test
    void constructorWithNegativeVehicleId() {
        assertThrows(IllegalArgumentException.class, () -> new Vehicle(-101, VehicleType.CAR, new Wallet(150.0)));
    }

    @Test
    void nullTypeVehicleCheck() {
        assertThrows(IllegalArgumentException.class, () -> new Vehicle(101, null, new Wallet(150.0)));
    }

    @Test
    void constructorWithInitialBalanceShouldCreateWallet() {
        Vehicle v = new Vehicle(101, VehicleType.MOTORCYCLE, 150.0);
        assertEquals(150.0, v.getWallet().getBalance());
    }

    @Test
    void toString_KeyInfoCheck() {
        Vehicle v = new Vehicle(101, VehicleType.BUS, 150.0);
        String s = v.toString();
        assertTrue(s.contains("vehicleId=" + 101));
        assertTrue(s.contains("BUS"));
        assertTrue(s.contains("walletBalance="));
    }
}