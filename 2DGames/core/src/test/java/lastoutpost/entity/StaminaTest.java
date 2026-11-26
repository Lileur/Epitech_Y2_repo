package lastoutpost.entity;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StaminaTest {

    @Test
    void sprintUsesEnergyAndRestRestoresIt() {
        Stamina stamina = new Stamina();

        stamina.update(2f, true);
        assertEquals(50, stamina.getValue());

        stamina.update(1f, false);
        assertEquals(70, stamina.getValue());
    }

    @Test
    void exhaustedPlayerWaitsBeforeRunningAgain() {
        Stamina stamina = new Stamina();

        stamina.update(4f, true);
        assertFalse(stamina.canSprint());

        stamina.update(0.5f, false);
        assertFalse(stamina.canSprint());

        stamina.update(0.5f, false);
        assertTrue(stamina.canSprint());
    }
}
