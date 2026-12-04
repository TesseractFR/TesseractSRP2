package onl.tesseract.srp.market.domain.model.shop;

import onl.tesseract.srp.common.domain.model.MoneyValue;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ShopTermsTest {

    @Test
    void constructor_throwsWithoutMode() {
        // given
        MoneyValue price = MoneyValue.of(10);

        // when / then
        assertThrows(NullPointerException.class, () -> new ShopTerms(null, price));
    }

    @Test
    void isSellingAndIsBuying_followTheMode() {
        // given
        ShopTerms selling = new ShopTerms(ShopMode.SELLING, MoneyValue.of(10));

        // when / then
        assertTrue(selling.isSelling());
        assertFalse(selling.isBuying());
    }
}
