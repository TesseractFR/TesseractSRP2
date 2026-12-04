package onl.tesseract.srp.market.domain.model.shop;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ShopModeTest {

    @Test
    void getOpposite_switchesBetweenSellingAndBuying() {
        // when / then
        assertEquals(ShopMode.BUYING, ShopMode.SELLING.getOpposite());
        assertEquals(ShopMode.SELLING, ShopMode.BUYING.getOpposite());
    }
}
