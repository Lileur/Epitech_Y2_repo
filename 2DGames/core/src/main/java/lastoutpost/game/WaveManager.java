package lastoutpost.game;

/** Gere les vagues et les etats simples d'une partie. */
public final class WaveManager {

    private static final int[] WAVE_SIZES = {3, 5, 8};
    private static final float PREPARATION_TIME = 15f;

    private State state = State.PREPARATION;
    private float timer = PREPARATION_TIME;
    private int nextWave;

    /** Met a jour la partie et retourne le nombre de zombies a creer. */
    public int update(float delta, int zombiesLeft, int playerHealth) {
        if (state == State.VICTORY || state == State.GAME_OVER) {
            return 0;
        }

        if (playerHealth <= 0) {
            state = State.GAME_OVER;
            return 0;
        }

        if (state == State.WAVE) {
            if (zombiesLeft == 0) {
                if (nextWave == WAVE_SIZES.length) {
                    state = State.VICTORY;
                } else {
                    state = State.PREPARATION;
                    timer = PREPARATION_TIME;
                }
            }
            return 0;
        }

        timer -= delta;
        if (timer > 0f) {
            return 0;
        }

        int zombieCount = WAVE_SIZES[nextWave];
        nextWave++;
        state = State.WAVE;
        return zombieCount;
    }

    public boolean isWaveActive() {
        return state == State.WAVE;
    }

    public boolean isFinished() {
        return state == State.VICTORY || state == State.GAME_OVER;
    }

    public boolean isVictory() {
        return state == State.VICTORY;
    }

    public boolean isPreparing() {
        return state == State.PREPARATION;
    }

    public int getWaveNumber() {
        if (state == State.PREPARATION) {
            return Math.min(nextWave + 1, WAVE_SIZES.length);
        }
        return nextWave;
    }

    public int getWaveCount() {
        return WAVE_SIZES.length;
    }

    public int getSecondsLeft() {
        return Math.max(0, (int) Math.ceil(timer));
    }

    private enum State {
        PREPARATION,
        WAVE,
        VICTORY,
        GAME_OVER
    }
}
