package onl.tesseract.srp.market.domain.port.userside.auction;

import onl.tesseract.srp.common.domain.model.enums.Quality;
import onl.tesseract.srp.common.domain.model.item.ItemQuantity;
import onl.tesseract.srp.common.domain.model.item.MaterialName;
import onl.tesseract.srp.market.domain.model.auction.ContractId;
import onl.tesseract.srp.market.domain.model.auction.ContractScroll;
import onl.tesseract.srp.market.domain.model.auction.CustomItemLot;
import onl.tesseract.srp.market.domain.port.serverside.auction.ContractScrollPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ContractScrollValidityServiceTest {

    private static final ContractId CONTRACT_ID = new ContractId(42);
    private static final ContractScroll SCROLL = new ContractScroll(CONTRACT_ID);

    private ContractScrollPort contractScrollPort;
    private ContractScrollValidityService contractScrollValidityService;

    @BeforeEach
    void setUp() {
        contractScrollPort = mock(ContractScrollPort.class);
        contractScrollValidityService = new ContractScrollValidityService(contractScrollPort);
    }

    @Test
    void findInvalidContract_returnsTheContractOfAnInvalidScroll() {
        // given
        when(contractScrollPort.isValid(CONTRACT_ID)).thenReturn(false);

        // when / then
        assertEquals(Optional.of(CONTRACT_ID), contractScrollValidityService.findInvalidContract(SCROLL));
    }

    @Test
    void findInvalidContract_isEmptyForAValidScroll() {
        // given
        when(contractScrollPort.isValid(CONTRACT_ID)).thenReturn(true);

        // when / then
        assertEquals(Optional.empty(), contractScrollValidityService.findInvalidContract(SCROLL));
    }

    @Test
    void findInvalidContract_isEmptyForACustomItemLot() {
        // given
        CustomItemLot lot = new CustomItemLot(new MaterialName("TITANE"), Quality.GOOD, new ItemQuantity(16));

        // when / then
        assertEquals(Optional.empty(), contractScrollValidityService.findInvalidContract(lot));
    }
}
