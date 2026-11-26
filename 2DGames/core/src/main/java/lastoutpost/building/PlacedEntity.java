package lastoutpost.building;

import lastoutpost.world.WorldEntityDefinition;
import lastoutpost.world.WorldEntity;

/** Une Entity placée pendant la partie. */
public final class PlacedEntity extends WorldEntity {

    private final WorldEntityDefinition definition;
    private final boolean gate;
    private final String buildingType;
    private boolean open;

    public PlacedEntity(WorldEntityDefinition definition, float x, float y) {
        this(definition, x, y, definition.isGate(), definition.getName());
    }

    public PlacedEntity(
            WorldEntityDefinition definition,
            float x,
            float y,
            boolean gate
    ) {
        this(definition, x, y, gate, definition.getName());
    }

    public PlacedEntity(
            WorldEntityDefinition definition,
            float x,
            float y,
            boolean gate,
            String buildingType
    ) {
        super(x, y, definition.getWidth(), definition.getHeight());
        this.definition = definition;
        this.gate = gate;
        this.buildingType = buildingType;
        open = gate && definition.startsOpen();
    }

    public WorldEntityDefinition getDefinition() { return definition; }

    public boolean isGate() { return gate; }
    public boolean isOpen() { return open; }
    public boolean isStorage() { return buildingType.contains("Storage"); }

    public void toggle() {
        if (gate) open = !open;
    }

    public boolean isBlocking() {
        return definition.isSolid() && (!gate || !open);
    }

    public float distanceTo(float pointX, float pointY) {
        float closestX = Math.max(getX(), Math.min(pointX, getX() + getWidth()));
        float closestY = Math.max(getY(), Math.min(pointY, getY() + getHeight()));
        float distanceX = pointX - closestX;
        float distanceY = pointY - closestY;
        return (float) Math.sqrt(distanceX * distanceX + distanceY * distanceY);
    }
}
