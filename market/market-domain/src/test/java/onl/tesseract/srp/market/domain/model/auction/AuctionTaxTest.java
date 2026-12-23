package onl.tesseract.srp.market.domain.model.auction;

import onl.tesseract.srp.common.domain.model.MoneyValue;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class AuctionTaxTest {

    private static final AuctionTax TAX = new AuctionTax(5);

    @Test
    void computeTaxOn_takesTheRateOfThePrice() {
        // when / then
        assertEquals(MoneyValue.of(100), TAX.computeTaxOn(MoneyValue.of(2000)));
    }

    @Test
    void computeTaxOn_roundsDownToTheUnit() {
        // when / then : 5 % de 39 lys font 1,95 lys
        assertEquals(MoneyValue.of(1), TAX.computeTaxOn(MoneyValue.of(39)));
    }

    @Test
    void applyTo_leavesTheSellerThePriceMinusTheTax() {
        // when
        TaxedSale sale = TAX.applyTo(MoneyValue.of(2000));

        // then
        assertEquals(MoneyValue.of(1900), sale.getSellerEarnings());
    }

    @Test
    void constructor_throwsForARateAboveOneHundredPercent() {
        // when / then
        assertThrows(IllegalArgumentException.class, () -> new AuctionTax(101));
    }
}
