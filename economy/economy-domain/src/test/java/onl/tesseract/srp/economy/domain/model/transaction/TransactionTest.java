package onl.tesseract.srp.economy.domain.model.transaction;

import onl.tesseract.srp.common.domain.model.MoneyValue;
import onl.tesseract.srp.economy.domain.model.AccountId;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class TransactionTest {
    private static final AccountId ACCOUNT = AccountId.generate();
    private static final AccountId OTHER_ACCOUNT = AccountId.generate();

    @Test
    void constructor_acceptsServerAsSource() {
        assertDoesNotThrow(() -> transaction(AccountId.SERVER, ACCOUNT, "détail"));
    }

    @Test
    void constructor_acceptsServerAsDestination() {
        assertDoesNotThrow(() -> transaction(ACCOUNT, AccountId.SERVER, "détail"));
    }

    @Test
    void constructor_rejectsServerAsSourceAndDestination() {
        assertThrows(IllegalArgumentException.class, () -> transaction(AccountId.SERVER, AccountId.SERVER, "détail"));
    }

    @Test
    void constructor_rejectsSameAccountAsSourceAndDestination() {
        AccountId sameAccount = new AccountId(ACCOUNT.value());

        assertThrows(IllegalArgumentException.class, () -> transaction(ACCOUNT, sameAccount, "détail"));
    }

    @Test
    void constructor_rejectsNullSource() {
        assertThrows(NullPointerException.class, () -> transaction(null, ACCOUNT, "détail"));
    }

    @Test
    void constructor_rejectsNullDestination() {
        assertThrows(NullPointerException.class, () -> transaction(ACCOUNT, null, "détail"));
    }

    @Test
    void constructor_acceptsEmptyDetail() {
        assertDoesNotThrow(() -> transaction(ACCOUNT, OTHER_ACCOUNT, ""));
    }

    @Test
    void constructor_rejectsNullDetail() {
        assertThrows(NullPointerException.class, () -> transaction(ACCOUNT, OTHER_ACCOUNT, null));
    }

    private static Transaction transaction(AccountId source, AccountId destination, String detail) {
        return new Transaction(source, destination, MoneyValue.of(30), new TransactionReason("MARKET"),
                new TransactionSubReason("SHOP_TRADE"), detail, Instant.EPOCH);
    }
}
