package onl.tesseract.srp.market.domain.model.auction;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ListingQuotaTest {

    @Test
    void isReached_falseWhileListingsRemain() {
        // given
        ListingQuota quota = new ListingQuota(2, 3);

        // when / then
        assertFalse(quota.isReached());
    }

    @Test
    void isReached_trueAtTheLimit() {
        // given
        ListingQuota quota = new ListingQuota(3, 3);

        // when / then
        assertTrue(quota.isReached());
    }

    @Test
    void isReached_trueWhenTheGradeAllowsNoListing() {
        // given
        ListingQuota quota = new ListingQuota(0, 0);

        // when / then
        assertTrue(quota.isReached());
    }

    @Test
    void constructor_throwsForANegativeCount() {
        // when / then
        assertThrows(IllegalArgumentException.class, () -> new ListingQuota(-1, 3));
    }
}
