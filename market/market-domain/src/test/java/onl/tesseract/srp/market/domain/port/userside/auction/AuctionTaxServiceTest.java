package onl.tesseract.srp.market.domain.port.userside.auction;

import onl.tesseract.srp.common.domain.model.MoneyValue;
import onl.tesseract.srp.market.domain.model.auction.AuctionTax;
import onl.tesseract.srp.market.domain.model.auction.TaxedSale;
import onl.tesseract.srp.market.domain.port.serverside.auction.AuctionConfigRepository;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class AuctionTaxServiceTest {

    @Test
    void computeTaxedSale_appliesTheConfiguredRate() {
        // given
        AuctionConfigRepository auctionConfigRepository = mock(AuctionConfigRepository.class);
        when(auctionConfigRepository.getTax()).thenReturn(new AuctionTax(5));
        AuctionTaxService auctionTaxService = new AuctionTaxService(auctionConfigRepository);

        // when
        TaxedSale sale = auctionTaxService.computeTaxedSale(MoneyValue.of(2000));

        // then
        assertEquals(MoneyValue.of(100), sale.tax());
        assertEquals(MoneyValue.of(1900), sale.getSellerEarnings());
    }
}
