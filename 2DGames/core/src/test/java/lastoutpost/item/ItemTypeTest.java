package lastoutpost.item;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ItemTypeTest {

    @Test
    void weaponsHaveDifferentDamageAndRange() {
        assertEquals(1, ItemType.AXE.getDamage());
        assertEquals(2, ItemType.HAMMER.getDamage());
        assertTrue(ItemType.AXE.getRange() > ItemType.HAMMER.getRange());
    }

    @Test
    void emptyHandsCannotAttack() {
        assertFalse(ItemType.EMPTY.canAttack());
        assertTrue(ItemType.AXE.canAttack());
        assertTrue(ItemType.HAMMER.canAttack());
    }
}
