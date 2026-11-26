package lastoutpost.entity;

/** Gere l'energie utilisee pour courir. */
public final class Stamina {

    private static final float MAX_VALUE = 100f;
    private static final float DRAIN_PER_SECOND = 25f;
    private static final float RECOVERY_PER_SECOND = 20f;
    private static final float RECOVERY_LIMIT = 20f;

    private float value = MAX_VALUE;
    private boolean exhausted;

    public void update(float delta, boolean sprinting) {
        if (sprinting && canSprint()) {
            value = Math.max(0f, value - DRAIN_PER_SECOND * delta);

            if (value == 0f) {
                exhausted = true;
            }
            return;
        }

        value = Math.min(MAX_VALUE, value + RECOVERY_PER_SECOND * delta);

        if (value >= RECOVERY_LIMIT) {
            exhausted = false;
        }
    }

    public boolean canSprint() {
        return !exhausted && value > 0f;
    }

    public int getValue() {
        return Math.round(value);
    }

    public int getMaxValue() {
        return (int) MAX_VALUE;
    }
}
