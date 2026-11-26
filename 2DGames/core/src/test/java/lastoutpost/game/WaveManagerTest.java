package lastoutpost.game;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class WaveManagerTest {

    @Test
    void startsThreeWavesAfterPreparation() {
        WaveManager waves = new WaveManager();

        assertEquals(0, waves.update(14f, 0, 10));
        assertEquals(3, waves.update(1f, 0, 10));
        assertTrue(waves.isWaveActive());

        waves.update(0f, 0, 10);
        assertEquals(5, waves.update(15f, 0, 10));

        waves.update(0f, 0, 10);
        assertEquals(8, waves.update(15f, 0, 10));

        waves.update(0f, 0, 10);
        assertTrue(waves.isVictory());
    }

    @Test
    void gameEndsWhenPlayerDies() {
        WaveManager waves = new WaveManager();

        waves.update(1f, 0, 0);

        assertTrue(waves.isFinished());
        assertFalse(waves.isVictory());
    }
}
