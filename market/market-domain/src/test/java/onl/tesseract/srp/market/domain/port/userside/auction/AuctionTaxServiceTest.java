package onl.tesseract.srp.market.domain.port.userside.auction;

import onl.tesseract.srp.common.domain.model.MoneyValue;
import onl.tesseract.srp.market.domain.model.auction.AuctionTax;
import onl.tesseract.srp.market.domain.model.auction.AuctionTaxBracket;
import onl.tesseract.srp.market.domain.model.auction.TaxedSale;
import onl.tesseract.srp.market.domain.port.serverside.auction.AuctionConfigRepository;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class AuctionTaxServiceTest {

    @Test
    void computeTaxedSale_appliesTheConfiguredBrackets() {
        // given
        AuctionConfigRepository auctionConfigRepository = mock(AuctionConfigRepository.class);
        when(auctionConfigRepository.getTax()).thenReturn(new AuctionTax(List.of(
                new AuctionTaxBracket(MoneyValue.of(0), 5), new AuctionTaxBracket(MoneyValue.of(1000), 10))));
        AuctionTaxService auctionTaxService = new AuctionTaxService(auctionConfigRepository);

        // when
        TaxedSale sale = auctionTaxService.computeTaxedSale(MoneyValue.of(2000));

        // then
        assertEquals(MoneyValue.of(150), sale.tax());
        assertEquals(MoneyValue.of(1850), sale.getSellerEarnings());
    }
}
