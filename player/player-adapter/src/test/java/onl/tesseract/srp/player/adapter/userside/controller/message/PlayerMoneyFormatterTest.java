package onl.tesseract.srp.player.adapter.userside.controller.message;

import onl.tesseract.srp.common.domain.model.MoneyValue;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PlayerMoneyFormatterTest {
    private final PlayerMoneyFormatter formatter = new PlayerMoneyFormatter();

    @Test
    void formatAmount_hidesUselessDecimalsWithoutScientificNotation() {
        assertEquals("500", formatter.formatAmount(new MoneyValue(new BigDecimal("500.00"))));
        assertEquals("0", formatter.formatAmount(new MoneyValue(new BigDecimal("0.00"))));
        assertEquals("100000000", formatter.formatAmount(MoneyValue.of(100_000_000)));
    }

    @Test
    void formatAmount_keepsUsefulDecimals() {
        assertEquals("12.75", formatter.formatAmount(new MoneyValue(new BigDecimal("12.75"))));
    }
}
