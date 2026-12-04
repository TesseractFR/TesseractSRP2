package onl.tesseract.srp.common.domain.model.item;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ItemQuantityTest {

    private static final ItemQuantity NO_ITEM = new ItemQuantity(0);
    private static final ItemQuantity THREE_ITEMS = new ItemQuantity(3);
    private static final ItemQuantity FIVE_ITEMS = new ItemQuantity(5);

    @Test
    void constructor_throwsForANegativeQuantity() {
        // when / then
        assertThrows(IllegalArgumentException.class, () -> new ItemQuantity(-1));
    }

    @Test
    void isZero_trueOnlyWithoutAnyItem() {
        // when / then
        assertTrue(NO_ITEM.isZero());
        assertFalse(THREE_ITEMS.isZero());
    }

    @Test
    void isLessThan_falseForTheSameQuantity() {
        // when / then
        assertTrue(THREE_ITEMS.isLessThan(FIVE_ITEMS));
        assertFalse(FIVE_ITEMS.isLessThan(THREE_ITEMS));
        assertFalse(THREE_ITEMS.isLessThan(THREE_ITEMS));
    }

    @Test
    void min_isTheSmallestQuantity() {
        // when / then
        assertEquals(THREE_ITEMS, THREE_ITEMS.min(FIVE_ITEMS));
        assertEquals(THREE_ITEMS, FIVE_ITEMS.min(THREE_ITEMS));
    }
}
