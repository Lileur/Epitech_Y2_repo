package lastoutpost.world;

/** Un arbre que le joueur peut couper. */
public final class Tree extends WorldEntity {

    private final WorldEntityDefinition definition;
    private final int woodAmount;
    private int life;

    public Tree(
            WorldEntityDefinition definition,
            float x,
            float y,
            int life,
            int woodAmount
    ) {
        super(x, y, definition.getWidth(), definition.getHeight());
        this.definition = definition;
        this.life = life;
        this.woodAmount = woodAmount;
    }

    public WorldEntityDefinition getDefinition() {
        return definition;
    }

    public void hit() {
        life -= 34;
    }

    public boolean isCut() {
        return life <= 0;
    }

    public int getLife() {
        return Math.max(life, 0);
    }

    public int getWoodAmount() {
        return woodAmount;
    }

    public float getBaseX() {
        return getX() + getWidth() / 2f;
    }

    public float getBaseY() {
        return getY() + 8f;
    }

    public float distanceTo(float pointX, float pointY) {
        float distanceX = pointX - getBaseX();
        float distanceY = pointY - getBaseY();
        return (float) Math.sqrt(distanceX * distanceX + distanceY * distanceY);
    }
}
