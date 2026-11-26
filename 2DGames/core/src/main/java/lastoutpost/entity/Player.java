package lastoutpost.entity;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Disposable;
import lastoutpost.building.ConstructionManager;
import lastoutpost.game.TextureLoader;
import lastoutpost.item.ItemType;
import lastoutpost.item.ResourceType;

import java.util.EnumMap;
import java.util.Map;

/** Personnage contrôlé par le joueur. */
public final class Player implements Disposable {

    private static final int FRAME_WIDTH = 32;
    private static final int FRAME_HEIGHT = 48;
    private static final float SPEED = 120f;
    private static final float SPRINT_MULTIPLIER = 1.7f;
    private static final float IDLE_FRAME_TIME = 1f / 7f;
    private static final float WALK_FRAME_TIME = 1f / 10f;
    private static final float COLLISION_OFFSET_X = 8f;
    private static final float COLLISION_WIDTH = 16f;
    private static final float COLLISION_HEIGHT = 16f;
    private static final int MAX_HEALTH = 10;

    private final Texture idleTexture;
    private final Texture walkTexture;
    private final Map<ItemType, Texture> itemTextures = new EnumMap<>(ItemType.class);
    private final Map<ResourceType, Integer> resources = new EnumMap<>(ResourceType.class);
    private final TextureRegion[][] idleFrames;
    private final TextureRegion[][] walkFrames;
    private final Vector2 direction = new Vector2();
    private final Stamina stamina = new Stamina();

    private float x;
    private float y;
    private float animationTime;
    private Direction facing = Direction.DOWN;
    private ItemType heldItem = ItemType.AXE;
    private boolean moving;
    private int health = MAX_HEALTH;

    public Player(float x, float y) {
        this.x = x;
        this.y = y;

        idleTexture = TextureLoader.load("survivor/player/player_idle.png");
        walkTexture = TextureLoader.load("survivor/player/player_walk.png");
        itemTextures.put(ItemType.AXE, TextureLoader.load("survivor/weapons/melee/wood_axe.png"));
        itemTextures.put(ItemType.HAMMER, TextureLoader.load("survivor/weapons/melee/claw_hammer.png"));
        idleFrames = TextureRegion.split(idleTexture, FRAME_WIDTH, FRAME_HEIGHT);
        walkFrames = TextureRegion.split(walkTexture, FRAME_WIDTH, FRAME_HEIGHT);
    }

    public void update(float delta, int mapWidth, int mapHeight, ConstructionManager buildings) {
        readDirection();
        moving = !direction.isZero();
        boolean sprinting = moving
                && isPressed(Input.Keys.SHIFT_LEFT, Input.Keys.SHIFT_RIGHT)
                && stamina.canSprint();
        stamina.update(delta, sprinting);

        if (moving) {
            direction.nor();
            float safeDelta = Math.min(delta, 0.05f);
            float currentSpeed = sprinting ? SPEED * SPRINT_MULTIPLIER : SPEED;
            moveX(direction.x * currentSpeed * safeDelta, buildings);
            moveY(direction.y * currentSpeed * safeDelta, buildings);
            updateFacing();
        }

        x = MathUtils.clamp(x, 0f, mapWidth - FRAME_WIDTH);
        y = MathUtils.clamp(y, 0f, mapHeight - FRAME_HEIGHT);
        animationTime += delta;
    }

    private void moveX(float distance, ConstructionManager buildings) {
        float nextX = x + distance;

        if (!buildings.isBlocked(
                nextX + COLLISION_OFFSET_X,
                y,
                COLLISION_WIDTH,
                COLLISION_HEIGHT
        )) {
            x = nextX;
        }
    }

    private void moveY(float distance, ConstructionManager buildings) {
        float nextY = y + distance;

        if (!buildings.isBlocked(
                x + COLLISION_OFFSET_X,
                nextY,
                COLLISION_WIDTH,
                COLLISION_HEIGHT
        )) {
            y = nextY;
        }
    }

    private void readDirection() {
        direction.setZero();

        if (isPressed(Input.Keys.LEFT, Input.Keys.A, Input.Keys.Q)) {
            direction.x -= 1f;
        }
        if (isPressed(Input.Keys.RIGHT, Input.Keys.D)) {
            direction.x += 1f;
        }
        if (isPressed(Input.Keys.UP, Input.Keys.W, Input.Keys.Z)) {
            direction.y += 1f;
        }
        if (isPressed(Input.Keys.DOWN, Input.Keys.S)) {
            direction.y -= 1f;
        }
    }

    private boolean isPressed(int... keys) {
        for (int key : keys) {
            if (Gdx.input.isKeyPressed(key)) return true;
        }
        return false;
    }

    private void updateFacing() {
        if (Math.abs(direction.x) > Math.abs(direction.y)) {
            facing = direction.x < 0f ? Direction.LEFT : Direction.RIGHT;
        } else {
            facing = direction.y < 0f ? Direction.DOWN : Direction.UP;
        }
    }

    public void render(SpriteBatch batch) {
        TextureRegion[][] frames = moving ? walkFrames : idleFrames;
        float frameTime = moving ? WALK_FRAME_TIME : IDLE_FRAME_TIME;
        TextureRegion[] currentRow = frames[facing.row];
        int frameIndex = (int) (animationTime / frameTime) % currentRow.length;

        batch.draw(currentRow[frameIndex], x, y, FRAME_WIDTH, FRAME_HEIGHT);
        renderHeldItem(batch);
        HealthBar.draw(
                batch,
                x + 2f,
                y + FRAME_HEIGHT + 4f,
                28f,
                4f,
                (float) health / MAX_HEALTH
        );
    }

    private void renderHeldItem(SpriteBatch batch) {
        Texture itemTexture = itemTextures.get(heldItem);

        if (itemTexture == null) {
            return;
        }

        float itemX = facing == Direction.LEFT ? x - 8f : x + 16f;
        batch.draw(itemTexture, itemX, y + 10f, 24f, 16f);
    }

    // ---------- Vie ----------

    public void takeDamage(int amount) {
        health = Math.max(0, health - amount);
    }

    public void heal(int amount) {
        health = Math.min(MAX_HEALTH, health + amount);
    }

    public boolean isDead() {
        return health <= 0;
    }

    public int getHealth() {
        return health;
    }

    public int getMaxHealth() {
        return MAX_HEALTH;
    }

    // ---------- Endurance ----------

    public int getStamina() {
        return stamina.getValue();
    }

    public int getMaxStamina() {
        return stamina.getMaxValue();
    }

    // ---------- Ressources ----------

    public void addResource(ResourceType type, int amount) {
        resources.merge(type, amount, Integer::sum);
    }

    public int getResource(ResourceType type) {
        return resources.getOrDefault(type, 0);
    }

    // ---------- Position et objet tenu ----------

    public float getCenterX() {
        return x + FRAME_WIDTH / 2f;
    }

    public float getCenterY() {
        return y + FRAME_HEIGHT / 2f;
    }

    public ItemType getHeldItem() {
        return heldItem;
    }

    public void changeHeldItem() {
        heldItem = heldItem.next();
    }

    public void setHeldItem(ItemType item) {
        heldItem = item;
    }

    @Override
    public void dispose() {
        idleTexture.dispose();
        walkTexture.dispose();
        for (Texture texture : itemTextures.values()) {
            texture.dispose();
        }
        HealthBar.dispose();
    }

    private enum Direction {
        DOWN(0),
        LEFT(1),
        RIGHT(2),
        UP(3);

        private final int row;

        Direction(int row) {
            this.row = row;
        }
    }
}