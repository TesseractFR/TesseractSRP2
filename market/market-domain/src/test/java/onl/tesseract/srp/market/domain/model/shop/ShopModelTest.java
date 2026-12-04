package onl.tesseract.srp.market.domain.model.shop;

import onl.tesseract.srp.common.domain.model.MoneyValue;
import onl.tesseract.srp.common.domain.model.item.ItemQuantity;
import onl.tesseract.srp.common.domain.model.item.MaterialName;
import onl.tesseract.srp.market.domain.model.exception.InvalidTradeQuantityException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertThrows;

class ShopModelTest {

    @Test
    void constructor_throwsForAShopIdBelowOne() {
        // when / then : la base attribue les identifiants à partir de 1
        assertThrows(IllegalArgumentException.class, () -> new ShopId(0));
    }

    @Test
    void constructor_throwsForAChestWithoutWorld() {
        // when / then
        assertThrows(IllegalArgumentException.class, () -> new ShopLocation(" ", 0, 64, 0));
        assertThrows(NullPointerException.class, () -> new ShopLocation(null, 0, 64, 0));
    }

    @Test
    void constructor_throwsForAnOwnerWithoutIdentifier() {
        // when / then
        assertThrows(NullPointerException.class, () -> new PlayerShopOwner(null));
        assertThrows(NullPointerException.class, () -> new GuildShopOwner(null));
        assertThrows(NullPointerException.class, () -> new GuildId(null));
    }

    @Test
    void constructor_throwsForATradeWithoutAnyItem() {
        // given
        ShopId shopId = new ShopId(1);
        MaterialName materialName = new MaterialName("STONE");
        MoneyValue amount = MoneyValue.of(10);
        ItemQuantity noItem = new ItemQuantity(0);

        // when / then
        assertThrows(InvalidTradeQuantityException.class, () -> new ShopTrade(shopId, materialName, noItem, amount));
    }
}
