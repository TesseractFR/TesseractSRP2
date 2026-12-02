package onl.tesseract.srp.market.domain.model.auction;

import onl.tesseract.srp.common.domain.model.MoneyValue;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class AuctionTaxTest {

    // 5 % jusqu'à 1 000 lys, 10 % de 1 000 à 10 000, 15 % au-delà
    private static final AuctionTax TAX = new AuctionTax(List.of(
            new AuctionTaxBracket(MoneyValue.of(0), 5), new AuctionTaxBracket(MoneyValue.of(1000), 10), new AuctionTaxBracket(MoneyValue.of(10000), 15)));

    @Test
    void computeTaxOn_appliesTheFirstRateBelowTheSecondBracket() {
        // when / then
        assertEquals(MoneyValue.of(25), TAX.computeTaxOn(MoneyValue.of(500)));
    }

    @Test
    void computeTaxOn_taxesEachPartOfThePriceAtTheRateOfItsBracket() {
        // given : 1 000 à 5 % puis 1 000 à 10 %
        int price = 2000;

        // when / then
        assertEquals(MoneyValue.of(150), TAX.computeTaxOn(MoneyValue.of(price)));
    }

    @Test
    void computeTaxOn_neverJumpsWhenThePriceCrossesABracket() {
        // when / then : 1 lys de plus au-dessus du seuil ne coûte que 10 % de ce lys
        assertEquals(MoneyValue.of(50), TAX.computeTaxOn(MoneyValue.of(1000)));
        assertEquals(MoneyValue.of(50), TAX.computeTaxOn(MoneyValue.of(1001)));
        assertEquals(MoneyValue.of(51), TAX.computeTaxOn(MoneyValue.of(1010)));
    }

    @Test
    void constructor_throwsWhenTheFirstBracketDoesNotStartAtZero() {
        // given
        List<AuctionTaxBracket> brackets = List.of(new AuctionTaxBracket(MoneyValue.of(100), 5));

        // when / then
        assertThrows(IllegalArgumentException.class, () -> new AuctionTax(brackets));
    }

    @Test
    void constructor_throwsWhenTheBracketsAreNotInIncreasingOrder() {
        // given
        List<AuctionTaxBracket> brackets = List.of(new AuctionTaxBracket(MoneyValue.of(0), 5), new AuctionTaxBracket(MoneyValue.of(0), 10));

        // when / then
        assertThrows(IllegalArgumentException.class, () -> new AuctionTax(brackets));
    }
}
