package onl.tesseract.srp.market.adapter.userside.controller.menu.auction;

import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import onl.tesseract.srp.common.domain.model.enums.Quality;
import onl.tesseract.srp.common.domain.model.item.ItemQuantity;
import onl.tesseract.srp.common.domain.model.item.MaterialName;
import onl.tesseract.srp.customitem.domain.model.CustomMaterial;
import onl.tesseract.srp.customitem.domain.port.userside.CustomItemService;
import onl.tesseract.srp.market.domain.model.auction.CustomItemLot;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class AuctionItemIconsTest {

    private static final MaterialName SWEET_PULP = new MaterialName("PULPE_SUCREE");

    private CustomItemService customItemService;
    private AuctionItemIcons auctionItemIcons;

    @BeforeEach
    void setUp() {
        customItemService = mock(CustomItemService.class);
        auctionItemIcons = new AuctionItemIcons(customItemService);
    }

    @Test
    void formatLot_showsTheQuantityTheDisplayNameAndTheQuality() {
        // given
        CustomMaterial sweetPulp = mock(CustomMaterial.class);
        when(sweetPulp.displayName()).thenReturn(new MaterialName("Pulpe Sucrée"));
        when(customItemService.getCustomMaterial(SWEET_PULP)).thenReturn(sweetPulp);
        CustomItemLot lot = new CustomItemLot(SWEET_PULP, Quality.GOOD, new ItemQuantity(16));

        // when
        String text = PlainTextComponentSerializer.plainText().serialize(auctionItemIcons.formatLot(lot));

        // then
        assertEquals("16 × Pulpe Sucrée (Bonne)", text);
    }

    @Test
    void getDisplayName_isTheIdentifierOfAMaterialRemovedFromTheConfiguration() {
        // when / then
        assertEquals("PULPE_SUCREE", auctionItemIcons.getDisplayName(SWEET_PULP));
    }
}
