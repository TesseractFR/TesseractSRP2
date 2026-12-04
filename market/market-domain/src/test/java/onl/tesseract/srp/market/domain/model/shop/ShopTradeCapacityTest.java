package onl.tesseract.srp.market.domain.model.shop;

import onl.tesseract.srp.common.domain.model.item.ItemQuantity;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ShopTradeCapacityTest {

    @Test
    void getMaxQuantity_isTheSmallestOfTheShopAndThePlayer() {
        // given
        ItemQuantity playerQuantity = new ItemQuantity(20);

        // when / then
        assertEquals(playerQuantity, new ShopTradeCapacity(new ItemQuantity(64), playerQuantity).getMaxQuantity());
        assertEquals(new ItemQuantity(0), new ShopTradeCapacity(new ItemQuantity(0), playerQuantity).getMaxQuantity());
    }
}
