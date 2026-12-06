package onl.tesseract.srp.commission.domain.model.commission;

import onl.tesseract.srp.commission.domain.model.board.CommissionBoardId;
import onl.tesseract.srp.commission.domain.model.board.CommissionBoardPart;
import onl.tesseract.srp.common.domain.model.MoneyValue;
import onl.tesseract.srp.common.domain.model.enums.Quality;
import onl.tesseract.srp.common.domain.model.item.ItemQuantity;
import onl.tesseract.srp.common.domain.model.item.MaterialName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CommissionModelTest {

    private static final CommissionId COMMISSION_ID = new CommissionId(100);
    private static final CommissionBoardId BOARD_ID = new CommissionBoardId(1);
    private static final MaterialName WOOD = new MaterialName("BOIS");
    private static final ItemQuantity NO_ITEM = new ItemQuantity(0);
    private static final ItemQuantity TEN_ITEMS = new ItemQuantity(10);

    private static Commission commission(int quantity, int deliveredQuantity, int reward) {
        return new Commission(COMMISSION_ID, BOARD_ID, CommissionBoardPart.PUBLIC, CommissionType.HARVEST, new CommissionItem(WOOD, Quality.NORMAL), new ItemQuantity(quantity),
                new ItemQuantity(deliveredQuantity), MoneyValue.of(reward));
    }

    @Test
    void computeRewardShareFor_paysHalfOfTheRewardForHalfOfTheQuantity() {
        // given
        Commission commission = commission(10, 0, 100);

        // when
        MoneyValue share = commission.computeRewardShareFor(new ItemQuantity(5));

        // then
        assertEquals(MoneyValue.of(50), share);
    }

    @Test
    void computeRewardShareFor_addsUpToTheRewardWhateverTheSplit() {
        // given : 7 items pour 10 lys, livrés un par un, ce qui donne des parts non entières
        int totalPaid = 0;

        // when
        for (int deliveredQuantity = 0; deliveredQuantity < 7; deliveredQuantity++) {
            totalPaid += commission(7, deliveredQuantity, 10).computeRewardShareFor(new ItemQuantity(1)).value().intValueExact();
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
        CommissionDelivery delivery = delivery(10, 75, 25, 0);

        // when
        MoneyValue itemsValue = delivery.getItemsValue();

        // then
        assertEquals(MoneyValue.of(100), itemsValue);
    }

    @Test
    void constructor_throwsWhenTheQuantityIsNotPositive() {
        // when / then
        assertThrows(IllegalArgumentException.class, () -> commission(0, 0, 100));
    }

    @Test
    void constructor_throwsWhenTheDeliveredQuantityExceedsTheQuantity() {
        // when / then
        assertThrows(IllegalArgumentException.class, () -> commission(10, 11, 100));
    }

    @Test
    // Le null est voulu : le test vérifie que le constructeur le refuse.
    @SuppressWarnings("DataFlowIssue")
    void constructor_throwsWhenAFieldIsNull() {
        // given
        MoneyValue reward = MoneyValue.of(100);

        // when / then
        assertThrows(NullPointerException.class, () -> new Commission(COMMISSION_ID, BOARD_ID, CommissionBoardPart.PUBLIC,
                CommissionType.HARVEST, null, TEN_ITEMS, NO_ITEM, reward));
    }

    @Test
    void computeRewardShareFor_throwsWhenTheItemCountExceedsTheRemainingQuantity() {
        // given
        Commission commission = commission(10, 8, 100);
        ItemQuantity tooManyItems = new ItemQuantity(3);

        // when / then
        assertThrows(IllegalArgumentException.class, () -> commission.computeRewardShareFor(tooManyItems));
    }

    @Test
    void draftConstructor_throwsWhenTheQuantityIsNotPositive() {
        // given
        MoneyValue reward = MoneyValue.of(100);

        // when / then
        assertThrows(IllegalArgumentException.class, () -> new CommissionDraft(BOARD_ID, CommissionBoardPart.PUBLIC,
                CommissionType.HARVEST, WOOD, NO_ITEM, Quality.NORMAL, reward));
    }

    @Test
    void catalogItemConstructor_throwsOnAnInvalidValue() {
        // when / then
        assertThrows(IllegalArgumentException.class, () -> new CommissionCatalogItem(WOOD, 0, 1, TEN_ITEMS, 0));
        assertThrows(IllegalArgumentException.class, () -> new CommissionCatalogItem(WOOD, 1, -1, TEN_ITEMS, 0));
        assertThrows(IllegalArgumentException.class, () -> new CommissionCatalogItem(WOOD, 1, 1, NO_ITEM, 0));
        assertThrows(IllegalArgumentException.class, () -> new CommissionCatalogItem(WOOD, 1, 1, TEN_ITEMS, -1));
    }

    @Test
    void deliveryConstructor_throwsWhenTheGuildXpIsNegative() {
        // when / then
        assertThrows(IllegalArgumentException.class, () -> delivery(1, 0, 0, -1));
    }

    @Test
    void commissionIdConstructor_throwsWhenTheValueIsNotPositive() {
        // when / then
        assertThrows(IllegalArgumentException.class, () -> new CommissionId(0));
    }

    @Test
    void hasGuildTax_isTrueWhenTheAmountsArePositive() {
        // given
        CommissionDelivery delivery = delivery(10, 75, 25, 0);

        // when / then
        assertTrue(delivery.hasGuildTax());
        assertTrue(delivery.hasPlayerEarnings());
    }

    @Test
    void hasGuildTax_isFalseWhenTheAmountIsZero() {
        // given : un membre ne paie pas de taxe, et une part trop petite ne rapporte rien
        CommissionDelivery delivery = delivery(1, 0, 0, 0);

        // when / then
        assertFalse(delivery.hasGuildTax());
        assertFalse(delivery.hasPlayerEarnings());
    }

    @Test
    void isEmpty_isTrueOnlyWithoutItems() {
        // when / then
        assertTrue(delivery(0, 0, 0, 0).isEmpty());
        assertFalse(delivery(1, 0, 0, 0).isEmpty());
    }

    @Test
    void computeProgressShareOf_givesNothingWhenTheTotalIsZero() {
        // given : au spawn, une commission ne donne pas d'XP de guilde
        Commission commission = commission(10, 0, 100);

        // when / then
        assertEquals(0, commission.computeProgressShareOf(0, new ItemQuantity(5)));
    }

    private static CommissionDelivery delivery(int itemCount, int playerEarnings, int guildTax, int guildXp) {
        return new CommissionDelivery(COMMISSION_ID, BOARD_ID, new ItemQuantity(itemCount), MoneyValue.of(playerEarnings), MoneyValue.of(guildTax),
                guildXp, false, false);
    }
}
