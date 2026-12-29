package onl.tesseract.srp.market.adapter.userside.controller.menu.auction;

import onl.tesseract.srp.common.domain.model.item.MaterialName;
import onl.tesseract.srp.contract.domain.port.userside.ContractScrollService;
import onl.tesseract.srp.customitem.domain.model.CustomMaterial;
import onl.tesseract.srp.customitem.domain.port.userside.CustomItemService;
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
        auctionItemIcons = new AuctionItemIcons(customItemService, mock(ContractScrollService.class));
    }

    @Test
    void getDisplayName_isTheNameOfTheConfiguration() {
        // given
        CustomMaterial sweetPulp = mock(CustomMaterial.class);
        when(sweetPulp.displayName()).thenReturn(new MaterialName("Pulpe Sucrée"));
        when(customItemService.getCustomMaterial(SWEET_PULP)).thenReturn(sweetPulp);

        // when / then
        assertEquals("Pulpe Sucrée", auctionItemIcons.getDisplayName(SWEET_PULP));
    }

    @Test
    void getDisplayName_isTheIdentifierOfAMaterialRemovedFromTheConfiguration() {
        // when / then
        assertEquals("PULPE_SUCREE", auctionItemIcons.getDisplayName(SWEET_PULP));
    }
}
