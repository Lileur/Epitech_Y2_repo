package lastoutpost.world;

/** Base commune des objets placés dans le monde. */
public abstract class WorldEntity {
    private final float x;
    private final float y;
    private final float width;
    private final float height;

    protected WorldEntity(float x, float y, float width, float height) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
    }

    public float getX() { return x; }
    public float getY() { return y; }
    public float getWidth() { return width; }
    public float getHeight() { return height; }

    public boolean contains(float pointX, float pointY) {
        return pointX >= x && pointX <= x + width
                && pointY >= y && pointY <= y + height;
    }

    public boolean overlaps(float otherX, float otherY, float otherWidth, float otherHeight) {
        return overlaps(otherX, otherY, otherWidth, otherHeight, 0f);
    }

    public boolean overlaps(
            float otherX,
            float otherY,
            float otherWidth,
            float otherHeight,
            float tolerance
    ) {
        float overlapX = Math.min(x + width, otherX + otherWidth) - Math.max(x, otherX);
        float overlapY = Math.min(y + height, otherY + otherHeight) - Math.max(y, otherY);
        return overlapX > tolerance && overlapY > tolerance;
    }

    public boolean hasSamePosition(float otherX, float otherY) {
        return x == otherX && y == otherY;
    }
}
