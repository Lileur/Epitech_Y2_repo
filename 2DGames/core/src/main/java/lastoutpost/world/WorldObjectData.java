package lastoutpost.world;

/** Données simples d'une Entity chargée depuis LDtk. */
public final class WorldObjectData {

    private final WorldEntityDefinition definition;
    private final float x;
    private final float y;
    private final int health;
    private final int resourceAmount;
    private final boolean gate;
    private final String buildingType;

    public WorldObjectData(
            WorldEntityDefinition definition,
            float x,
            float y,
            int health,
            int resourceAmount,
            boolean gate,
            String buildingType
    ) {
        this.definition = definition;
        this.x = x;
        this.y = y;
        this.health = health;
        this.resourceAmount = resourceAmount;
        this.gate = gate;
        this.buildingType = buildingType;
    }

    public String getType() {
        return definition.getName();
    }

    public WorldEntityDefinition getDefinition() {
        return definition;
    }

    public float getX() {
        return x;
    }

    public float getY() {
        return y;
    }

    public int getHealth() {
        return health;
    }

    public int getResourceAmount() {
        return resourceAmount;
    }

    public boolean isGate() {
        return gate;
    }

    public String getBuildingType() {
        return buildingType;
    }
}
