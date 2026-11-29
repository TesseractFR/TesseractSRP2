package onl.tesseract.srp.commission.domain.model.commission;

import onl.tesseract.srp.commission.domain.model.board.CommissionBoardId;
import onl.tesseract.srp.commission.domain.model.board.CommissionBoardPart;
import onl.tesseract.srp.common.domain.model.MoneyValue;
import onl.tesseract.srp.common.domain.model.enums.Quality;
import onl.tesseract.srp.common.domain.model.item.MaterialName;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CommissionModelTest {

    private static final CommissionId COMMISSION_ID = new CommissionId(100);
    private static final CommissionBoardId BOARD_ID = new CommissionBoardId(1);
    private static final MaterialName WOOD = new MaterialName("BOIS");

    private static Commission commission(int quantity, int deliveredQuantity, int reward) {
        return new Commission(COMMISSION_ID, BOARD_ID, CommissionBoardPart.PUBLIC, CommissionType.HARVEST, WOOD, quantity, deliveredQuantity,
                Quality.NORMAL, MoneyValue.of(reward));
    }

    @Test
    void computeRewardShareFor_paysHalfOfTheRewardForHalfOfTheQuantity() {
        // given
        Commission commission = commission(10, 0, 100);

        // when
        int share = commission.computeRewardShareFor(5);

        // then
        assertEquals(50, share);
    }

    @Test
    void computeRewardShareFor_addsUpToTheRewardWhateverTheSplit() {
        // given : 7 items pour 10 lys, livrés un par un, ce qui donne des parts non entières
        int totalPaid = 0;

        // when
        for (int deliveredQuantity = 0; deliveredQuantity < 7; deliveredQuantity++) {
            totalPaid += commission(7, deliveredQuantity, 10).computeRewardShareFor(1);
        }

        // then
        assertEquals(10, totalPaid);
    }

    @Test
    void isCompleted_isTrueOnlyOnceTheWholeQuantityIsDelivered() {
        // when / then
        assertTrue(commission(10, 10, 100).isCompleted());
        assertFalse(commission(10, 9, 100).isCompleted());
    }

    @Test
    void getItemsValue_addsTheTaxBackToTheEarnings() {
        // given
        CommissionDelivery delivery = new CommissionDelivery(COMMISSION_ID, BOARD_ID, 10, 75, 25, 0, false, true);

        // when
        int itemsValue = delivery.getItemsValue();

        // then
        assertEquals(100, itemsValue);
    }

    @Test
    void constructor_throwsWhenTheQuantityIsNotPositive() {
        // when / then
        assertThrows(IllegalArgumentException.class, () -> commission(0, 0, 100));
    }

    @Test
    void constructor_throwsWhenTheDeliveredQuantityLeavesItsRange() {
        // when / then
        assertThrows(IllegalArgumentException.class, () -> commission(10, -1, 100));
        assertThrows(IllegalArgumentException.class, () -> commission(10, 11, 100));
    }

    @Test
    void constructor_throwsWhenAFieldIsNull() {
        // when / then
        assertThrows(NullPointerException.class, () -> new Commission(COMMISSION_ID, BOARD_ID, CommissionBoardPart.PUBLIC,
                CommissionType.HARVEST, null, 10, 0, Quality.NORMAL, MoneyValue.of(100)));
    }

    @Test
    void computeRewardShareFor_throwsWhenTheItemCountExceedsTheRemainingQuantity() {
        // given
        Commission commission = commission(10, 8, 100);

        // when / then
        assertThrows(IllegalArgumentException.class, () -> commission.computeRewardShareFor(3));
        assertThrows(IllegalArgumentException.class, () -> commission.computeRewardShareFor(-1));
    }

    @Test
    void draftConstructor_throwsWhenTheQuantityIsNotPositive() {
        // when / then
        assertThrows(IllegalArgumentException.class, () -> new CommissionDraft(BOARD_ID, CommissionBoardPart.PUBLIC,
                CommissionType.HARVEST, WOOD, 0, Quality.NORMAL, MoneyValue.of(100)));
    }

    @Test
    void catalogItemConstructor_throwsOnAnInvalidValue() {
        // when / then
        assertThrows(IllegalArgumentException.class, () -> new CommissionCatalogItem(WOOD, 0, 1, 10, 0));
        assertThrows(IllegalArgumentException.class, () -> new CommissionCatalogItem(WOOD, 1, -1, 10, 0));
        assertThrows(IllegalArgumentException.class, () -> new CommissionCatalogItem(WOOD, 1, 1, 0, 0));
        assertThrows(IllegalArgumentException.class, () -> new CommissionCatalogItem(WOOD, 1, 1, 10, -1));
    }

    @Test
    void deliveryConstructor_throwsOnANegativeValue() {
        // when / then
        assertThrows(IllegalArgumentException.class, () -> new CommissionDelivery(COMMISSION_ID, BOARD_ID, -1, 0, 0, 0, false, false));
        assertThrows(IllegalArgumentException.class, () -> new CommissionDelivery(COMMISSION_ID, BOARD_ID, 1, -1, 0, 0, false, false));
        assertThrows(IllegalArgumentException.class, () -> new CommissionDelivery(COMMISSION_ID, BOARD_ID, 1, 0, -1, 0, false, false));
        assertThrows(IllegalArgumentException.class, () -> new CommissionDelivery(COMMISSION_ID, BOARD_ID, 1, 0, 0, -1, false, false));
    }

    @Test
    void commissionIdConstructor_throwsWhenTheValueIsNotPositive() {
        // when / then
        assertThrows(IllegalArgumentException.class, () -> new CommissionId(0));
    }

    @Test
    void findGuildTax_givesTheTaxAsAMoneyValue() {
        // given
        CommissionDelivery delivery = new CommissionDelivery(COMMISSION_ID, BOARD_ID, 10, 75, 25, 0, false, true);

        // when / then
        assertEquals(Optional.of(MoneyValue.of(25)), delivery.findGuildTax());
        assertEquals(Optional.of(MoneyValue.of(75)), delivery.findPlayerEarnings());
    }

    @Test
    void findGuildTax_isEmptyWhenTheAmountIsZero() {
        // given : un membre ne paie pas de taxe, et une part trop petite ne rapporte rien
        CommissionDelivery delivery = new CommissionDelivery(COMMISSION_ID, BOARD_ID, 1, 0, 0, 0, true, false);

        // when / then
        assertTrue(delivery.findGuildTax().isEmpty());
        assertTrue(delivery.findPlayerEarnings().isEmpty());
    }
}
