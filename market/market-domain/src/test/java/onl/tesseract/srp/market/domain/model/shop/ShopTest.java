package onl.tesseract.srp.market.domain.model.shop;

import onl.tesseract.srp.common.domain.model.MoneyValue;
import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.common.domain.model.item.ItemQuantity;
import onl.tesseract.srp.common.domain.model.item.MaterialName;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ShopTest {

    private static final PlayerShopOwner OWNER = new PlayerShopOwner(new PlayerId(UUID.randomUUID()));
    private static final ShopLocation LOCATION = new ShopLocation("world", 0, 64, 0);
    private static final MaterialName STONE = new MaterialName("STONE");
    private static final Shop SHOP = new Shop(new ShopId(1), OWNER, LOCATION, STONE, new ShopTerms(ShopMode.SELLING, MoneyValue.of(10)));

    @Test
    void priceFor_multipliesTheUnitPriceByTheQuantity() {
        // when / then
        assertEquals(MoneyValue.of(30), SHOP.priceFor(new ItemQuantity(3)));
    }

    @Test
    void priceFor_isZeroWithoutAnyItem() {
        // given
        ItemQuantity noItem = new ItemQuantity(0);

        // when / then
        assertEquals(0, SHOP.priceFor(noItem).value().signum());
    }

    @Test
    void changeTerms_replacesTheModeAndThePrice() {
        // given
        Shop shop = new Shop(new ShopId(2), OWNER, LOCATION, STONE, new ShopTerms(ShopMode.SELLING, MoneyValue.of(10)));
        ShopTerms newTerms = new ShopTerms(ShopMode.BUYING, MoneyValue.of(4));

        // when
        shop.changeTerms(newTerms);

        // then
        assertEquals(newTerms, shop.getTerms());
    }

    @Test
    void constructor_throwsWithoutTerms() {
        // given
        ShopId shopId = new ShopId(3);

        // when / then
        assertThrows(NullPointerException.class, () -> new Shop(shopId, OWNER, LOCATION, STONE, null));
    }

    @Test
    void toChunkCoord_givesTheChunkOfTheChest() {
        // given
        ShopLocation location = new ShopLocation("world", -1, 64, 33);

        // when / then
        assertEquals(-1, location.toChunkCoord().x());
        assertEquals(2, location.toChunkCoord().z());
    }
}
