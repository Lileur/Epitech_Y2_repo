package lastoutpost.world;

import com.badlogic.gdx.files.FileHandle;

/** Paramètres d'un type d'Entity défini dans LDtk. */
public final class WorldEntityDefinition {

    private final String name;
    private final int width;
    private final int height;
    private final int health;
    private final int resourceAmount;
    private final int woodCost;
    private final int metalCost;
    private final boolean solid;
    private final FileHandle textureFile;
    private final int sourceX;
    private final int sourceY;
    private final int sourceWidth;
    private final int sourceHeight;

    public WorldEntityDefinition(
            String name,
            int width,
            int height,
            int health,
            int resourceAmount,
            int woodCost,
            int metalCost,
            boolean solid,
            FileHandle textureFile,
            int sourceX,
            int sourceY,
            int sourceWidth,
            int sourceHeight
    ) {
        this.name = name;
        this.width = width;
        this.height = height;
        this.health = health;
        this.resourceAmount = resourceAmount;
        this.woodCost = woodCost;
        this.metalCost = metalCost;
        this.solid = solid;
        this.textureFile = textureFile;
        this.sourceX = sourceX;
        this.sourceY = sourceY;
        this.sourceWidth = sourceWidth;
        this.sourceHeight = sourceHeight;
    }

    public String getName() { return name; }
    public int getWidth() { return width; }
    public int getHeight() { return height; }
    public int getHealth() { return health; }
    public int getResourceAmount() { return resourceAmount; }
    public int getWoodCost() { return woodCost; }
    public int getMetalCost() { return metalCost; }
    public boolean isSolid() { return solid; }
    public FileHandle getTextureFile() { return textureFile; }
    public int getSourceX() { return sourceX; }
    public int getSourceY() { return sourceY; }
    public int getSourceWidth() { return sourceWidth; }
    public int getSourceHeight() { return sourceHeight; }

    public WorldEntityDefinition withTile(
            int width,
            int height,
            FileHandle textureFile,
            int sourceX,
            int sourceY,
            int sourceWidth,
            int sourceHeight
    ) {
        return new WorldEntityDefinition(
                name, width, height, health, resourceAmount, woodCost, metalCost,
                solid, textureFile, sourceX, sourceY, sourceWidth, sourceHeight
        );
    }

    public boolean isFence() {
        return name.startsWith("Fence");
    }

    public boolean isGate() {
        return textureFile != null
                && textureFile.name().toLowerCase().contains("gate");
    }

    public boolean startsOpen() {
        return textureFile != null
                && textureFile.name().toLowerCase().contains("gate_open");
    }

    public boolean isBuilding() {
        return name.startsWith("Building");
    }

    public boolean isTree() {
        return "Trees".equals(name) || "Tree".equals(name);
    }

    public boolean isBuildable() {
        return isFence() || isBuilding();
    }
}
