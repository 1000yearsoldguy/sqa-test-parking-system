import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
class WalletTest {
    Wallet wallet, receiver;

    @BeforeEach
    void setUp() {
        wallet = new Wallet(100.0);
        receiver = new Wallet(50.0);
    }

    @Test
    void testNegativeConstructor() {
        assertThrows(InvalidAmountException.class, () -> new Wallet(-10.0));
    }

    @Test
    void nullWalletExceptionCheck() {
        assertThrows(IllegalArgumentException.class, () -> wallet.transferFunds(null, 10.0));
    }

    @Test
    void defaultConstructorSetZeroBalance() {
        Wallet w = new Wallet();
        assertEquals(0.0, w.getBalance());
    }

    @Test
    void parameterizedConstructorSetsBalance() {
        Wallet w = new Wallet(200.55);
        assertEquals(200.55, w.getBalance());
    }

    @Test
    void addFunds_IncreaseBalance_Test() {
        wallet.addFunds(50.0);
        assertEquals(150.0, wallet.getBalance());
    }

    @Test
    void addFundsZeroOrNegative() {
        assertThrows(InvalidAmountException.class, () -> wallet.addFunds(0.0));
        assertThrows(InvalidAmountException.class, () -> wallet.addFunds(-10.0));
    }

    @Test
    void deductFunds_DecreaseBalance_Test() {
        wallet.deductFunds(50.0);
        assertEquals(50.0, wallet.getBalance());
    }

    @Test
    void deductInsufficientFunds() {
        double before = wallet.getBalance();
        assertThrows(InsufficientFundsException.class, () -> wallet.deductFunds(200.0));
        assertEquals(before, wallet.getBalance());
    }

    @Test
    void deductFundsZeroOrNegative() {
        assertThrows(InvalidAmountException.class, () -> wallet.deductFunds(0.0));
        assertThrows(InvalidAmountException.class, () -> wallet.deductFunds(-10.0));
    }

    @Test
    void transferFundsTest() {
        wallet.transferFunds(receiver, 50.0);
        assertEquals(50.0, wallet.getBalance());
        assertEquals(100.0, receiver.getBalance());
    }

    @Test
    void transferInsufficientFunds() {
        double beforeWallet = wallet.getBalance();
        double beforeReceiver = receiver.getBalance();
        assertThrows(InsufficientFundsException.class, () -> wallet.transferFunds(receiver, 1000.0));
        assertEquals(beforeWallet, wallet.getBalance());
        assertEquals(beforeReceiver, receiver.getBalance());
    }

    @Test
    void transferFundsZeroOrNegativeShouldThrow() {
        assertThrows(InvalidAmountException.class, () -> wallet.transferFunds(receiver, 0.0));
        assertThrows(InvalidAmountException.class, () -> wallet.transferFunds(receiver, -10.0));
    }

    @Test
        // Monetary precision tests (double vs BigDecimal)
    void transferPrecisionTest() {
        Wallet a = new Wallet(0.1 + 0.2); // floating point trap
        Wallet b = new Wallet(0.0);
        a.transferFunds(b, 0.3);
        assertEquals(0.0, a.getBalance());
        assertEquals(0.3, b.getBalance());
    }

    @Test
    void deductPrecisionTest() {
        Wallet a = new Wallet(0.4 - 0.1); // floating point trap
        a.deductFunds(0.2);
        assertEquals(0.1, a.getBalance());
    }
}
