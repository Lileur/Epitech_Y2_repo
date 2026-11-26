package lastoutpost.entity;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.MathUtils;
import lastoutpost.building.ConstructionManager;
import lastoutpost.game.TextureLoader;

/** Ennemi qui détecte le joueur, le poursuit et l'attaque au corps à corps. */
public final class Zombie {

    private static final int FRAME_WIDTH = 32;
    private static final int FRAME_HEIGHT = 48;
    private static final float SPEED = 55f;
    private static final float WALK_FRAME_TIME = 1f / 8f;
    private static final float COLLISION_OFFSET_X = 8f;
    private static final float COLLISION_WIDTH = 16f;
    private static final float COLLISION_HEIGHT = 16f;

    // Détection : le zombie repère le joueur à 150 px, et ne le perd qu'au-delà de 220 px.
    // (deux valeurs différentes évitent qu'il "clignote" entre poursuite et repos à la limite)
    private static final float DETECTION_RANGE = 150f;
    private static final float LOSE_RANGE = 220f;

    private static final float ATTACK_RANGE = 22f;
    private static final float ATTACK_COOLDOWN = 1f;
    private static final int ATTACK_DAMAGE = 1;
    private static final int MAX_HEALTH = 3;

    // Barre de vie
    private static final float BAR_WIDTH = 24f;
    private static final float BAR_HEIGHT = 3f;

    private static Texture sharedTexture;
    private static TextureRegion[][] sharedFrames;

    private float x;
    private float y;
    private float animationTime;
    private float attackTimer;
    private int health = MAX_HEALTH;
    private boolean moving;
    private boolean chasing;
    private int row = 0; // 0=bas, 1=gauche, 2=droite, 3=haut
    private int row;

    public Zombie(float x, float y) {
        this.x = x;
        this.y = y;

        if (sharedTexture == null) {
            sharedTexture = TextureLoader.load("survivor/zombie/zombie_walk.png");
            sharedFrames = TextureRegion.split(sharedTexture, FRAME_WIDTH, FRAME_HEIGHT);
        }
    }

    public void update(float delta, Player player, int mapWidth, int mapHeight, ConstructionManager buildings) {
        float safeDelta = Math.min(delta, 0.05f);
        attackTimer = Math.max(0f, attackTimer - safeDelta);
        animationTime += delta;

        float dx = player.getCenterX() - getCenterX();
        float dy = player.getCenterY() - getCenterY();
        float distance = (float) Math.sqrt(dx * dx + dy * dy);

        // 1. Détection
        if (!chasing && distance <= DETECTION_RANGE) {
            chasing = true;
        } else if (chasing && distance > LOSE_RANGE) {
            chasing = false;
        }

        // 2. Comportement
        if (!chasing) {
            moving = false; // il reste sur place tant qu'il n'a rien repéré
        } else if (distance > ATTACK_RANGE) {
        if (distance > ATTACK_RANGE) {
            moving = true;
            moveX(dx / distance * SPEED * safeDelta, buildings);
            moveY(dy / distance * SPEED * safeDelta, buildings);
            updateFacing(dx, dy);
        } else {
            moving = false;
            if (attackTimer <= 0f) {
                player.takeDamage(ATTACK_DAMAGE);
                attackTimer = ATTACK_COOLDOWN;
            }
        }

        x = MathUtils.clamp(x, 0f, mapWidth - FRAME_WIDTH);
        y = MathUtils.clamp(y, 0f, mapHeight - FRAME_HEIGHT);
    }

    private void moveX(float distance, ConstructionManager buildings) {
        float nextX = x + distance;
        if (!buildings.isBlocked(nextX + COLLISION_OFFSET_X, y, COLLISION_WIDTH, COLLISION_HEIGHT)) {
            x = nextX;
        }
    }

    private void moveY(float distance, ConstructionManager buildings) {
        float nextY = y + distance;
        if (!buildings.isBlocked(x + COLLISION_OFFSET_X, nextY, COLLISION_WIDTH, COLLISION_HEIGHT)) {
            y = nextY;
        }
    }

    private void updateFacing(float dx, float dy) {
        if (Math.abs(dx) > Math.abs(dy)) {
            row = dx < 0f ? 1 : 2;
        } else {
            row = dy < 0f ? 0 : 3;
        }
    }

    public void render(SpriteBatch batch) {
        TextureRegion[] currentRow = sharedFrames[row];
        int frameIndex = moving ? (int) (animationTime / WALK_FRAME_TIME) % currentRow.length : 0;
        batch.draw(currentRow[frameIndex], x, y, FRAME_WIDTH, FRAME_HEIGHT);

        // Barre de vie au-dessus de la tête, visible seulement s'il a été blessé
        if (health < MAX_HEALTH) {
            HealthBar.draw(batch, x + (FRAME_WIDTH - BAR_WIDTH) / 2f, y + FRAME_HEIGHT + 2f,
                    BAR_WIDTH, BAR_HEIGHT, (float) health / MAX_HEALTH);
        }
        HealthBar.draw(
                batch,
                x,
                y + FRAME_HEIGHT + 4f,
                FRAME_WIDTH,
                3f,
                (float) health / MAX_HEALTH
        );
    }

    public void takeDamage(int amount) {
        health -= amount;
        chasing = true; // s'il est frappé, il te repère immédiatement
    }

    public boolean isDead() {
        return health <= 0;
    }

    public boolean isNear(float px, float py, float radius) {
        float dx = px - getCenterX();
        float dy = py - getCenterY();
        return dx * dx + dy * dy <= radius * radius;
    }

    public float getCenterX() {
        return x + FRAME_WIDTH / 2f;
    }

    public float getCenterY() {
        return y + FRAME_HEIGHT / 2f;
    }

    public static void disposeAssets() {
        if (sharedTexture != null) {
            sharedTexture.dispose();
            sharedTexture = null;
            sharedFrames = null;
        }
        HealthBar.dispose();
    }
}
