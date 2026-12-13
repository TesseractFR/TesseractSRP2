package onl.tesseract.srp.market.domain.model.auction;

import onl.tesseract.srp.common.domain.model.MoneyValue;
import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.common.domain.model.enums.Quality;
import onl.tesseract.srp.common.domain.model.item.ItemQuantity;
import onl.tesseract.srp.common.domain.model.item.MaterialName;
import onl.tesseract.srp.market.domain.model.exception.InvalidListingPriceException;
import onl.tesseract.srp.market.domain.model.exception.InvalidLotQuantityException;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AuctionModelTest {

    private static final Instant EXPIRES_AT = Instant.parse("2026-11-29T12:00:00Z");
    private static final PlayerId SELLER = new PlayerId(UUID.fromString("00000000-0000-0000-0000-000000000001"));
    private static final CustomItemLot TITANIUM_LOT = new CustomItemLot(new MaterialName("TITANE"), Quality.GOOD, new ItemQuantity(16));
    private static final AuctionListing LISTING = new AuctionListing(new ListingId(1), SELLER, TITANIUM_LOT, MoneyValue.of(100), EXPIRES_AT);

    @Test
    void constructor_throwsForAnIdentifierBelowOne() {
        // when / then : la base attribue les identifiants à partir de 1
        assertThrows(IllegalArgumentException.class, () -> new ListingId(0));
        assertThrows(IllegalArgumentException.class, () -> new RetrievalItemId(0));
        assertThrows(IllegalArgumentException.class, () -> new ContractId(0));
    }

    @Test
    void constructor_throwsForAnEmptyCustomItemLot() {
        // given
        MaterialName materialName = new MaterialName("TITANE");
        ItemQuantity noItem = new ItemQuantity(0);

        // when / then
        assertThrows(InvalidLotQuantityException.class, () -> new CustomItemLot(materialName, Quality.GOOD, noItem));
    }

    @Test
    void constructor_throwsForAScrollWithoutContract() {
        // when / then
        assertThrows(NullPointerException.class, () -> new ContractScroll(null));
    }

    @Test
    void constructor_throwsForAFreeListing() {
        // given
        ListingId listingId = new ListingId(1);
        MoneyValue free = MoneyValue.of(0);

        // when / then
        assertThrows(InvalidListingPriceException.class, () -> new AuctionListing(listingId, SELLER, TITANIUM_LOT, free, EXPIRES_AT));
        assertThrows(InvalidListingPriceException.class, () -> new AuctionListingDraft(SELLER, TITANIUM_LOT, free, EXPIRES_AT));
    }

    @Test
    void isExpiredAt_trueFromTheExpirationInstant() {
        // when / then
        assertFalse(LISTING.isExpiredAt(EXPIRES_AT.minusSeconds(1)));
        assertTrue(LISTING.isExpiredAt(EXPIRES_AT));
    }

    @Test
    void constructor_throwsWhenTheTaxExceedsThePrice() {
        // given
        MoneyValue price = MoneyValue.of(100);
        MoneyValue tax = MoneyValue.of(101);

        // when / then
        assertThrows(IllegalArgumentException.class, () -> new TaxedSale(price, tax));
    }

    @Test
    void constructor_throwsForAFreeSale() {
        // given
        MoneyValue amount = MoneyValue.of(0);

        // when / then
        assertThrows(InvalidListingPriceException.class, () -> new TaxedSale(amount, amount));
    }

    @Test
    void getSellerEarnings_isThePriceMinusTheTax() {
        // when / then
        assertEquals(MoneyValue.of(90), new TaxedSale(MoneyValue.of(100), MoneyValue.of(10)).getSellerEarnings());
    }

    @Test
    void constructor_throwsWhenThePurchaseIsNotAtThePriceOfTheListing() {
        // given
        TaxedSale taxedSale = new TaxedSale(MoneyValue.of(50), MoneyValue.of(5));

        // when / then
        assertThrows(IllegalArgumentException.class, () -> new AuctionPurchase(LISTING, taxedSale, false));
    }

    @Test
    void countStacks_roundsUpToTheLastIncompleteStack() {
        // given
        CustomItemLot lot = new CustomItemLot(new MaterialName("TITANE"), Quality.GOOD, new ItemQuantity(65));

        // when / then
        assertEquals(2, lot.countStacks(64));
    }

    @Test
    void countStacks_countsOneStackPerItemForAnUnstackableItem() {
        // given
        CustomItemLot lot = new CustomItemLot(new MaterialName("EPEE"), Quality.GOOD, new ItemQuantity(3));

        // when / then
        assertEquals(3, lot.countStacks(1));
    }

    @Test
    void computeFor_paysThePriceOfEachStack() {
        // given
        AuctionDeposit deposit = new AuctionDeposit(MoneyValue.of(10));

        // when / then
        assertEquals(MoneyValue.of(30), deposit.computeFor(3));
    }
}
