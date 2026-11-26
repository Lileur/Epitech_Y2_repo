package lastoutpost.building;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.Disposable;
import lastoutpost.inventory.ResourceInventory;
import lastoutpost.world.EntityTextures;
import lastoutpost.world.LdtkMap;
import lastoutpost.world.TreeManager;
import lastoutpost.world.WorldEntityDefinition;
import lastoutpost.world.WorldObjectData;

import java.util.ArrayList;
import java.util.List;

/** Construit les Entities définies dans LDtk. */
public final class ConstructionManager implements Disposable {

    public static final int GRID_SIZE = 16;
    private static final int FENCE_OVERLAP = 16;
    private static final float GATE_DISTANCE = 90f;
    private static final float BUILDING_DISTANCE = 90f;

    private final List<WorldEntityDefinition> definitions;
    private final List<PlacedEntity> entities = new ArrayList<>();
    private final EntityTextures textures = new EntityTextures();
    private final ResourceInventory inventory;
    private final TreeManager trees;
    private final int mapWidth;
    private final int mapHeight;

    public ConstructionManager(LdtkMap map, ResourceInventory inventory, TreeManager trees) {
        this.definitions = ConstructionCatalog.create();
        this.inventory = inventory;
        this.trees = trees;
        this.mapWidth = map.getWidth();
        this.mapHeight = map.getHeight();

        for (WorldEntityDefinition definition : definitions) {
            textures.load(definition);
        }

        for (WorldObjectData object : map.getWorldObjects()) {
            WorldEntityDefinition definition = object.getDefinition();

            if (definition != null && definition.isBuildable() && !definition.isTree()) {
                textures.load(definition);
                entities.add(new PlacedEntity(
                        definition,
                        object.getX(),
                        object.getY(),
                        object.isGate(),
                        object.getBuildingType()
                ));
            }
        }
    }

    public List<WorldEntityDefinition> getDefinitions() {
        return definitions;
    }

    public boolean canBuild(WorldEntityDefinition definition, float x, float y) {
        if (x < 0 || y < 0 || x + definition.getWidth() > mapWidth
                || y + definition.getHeight() > mapHeight
                || !inventory.canBuy(definition.getWoodCost(), definition.getMetalCost())) {
            return false;
        }

        for (PlacedEntity entity : entities) {
            if (entity.hasSamePosition(x, y)) {
                return false;
            }

            int tolerance = definition.isFence() && entity.getDefinition().isFence()
                    ? FENCE_OVERLAP
                    : 0;

            if (entity.overlaps(
                    x,
                    y,
                    definition.getWidth(),
                    definition.getHeight(),
                    tolerance
            )) {
                return false;
            }
        }

        return true;
    }

    public void build(WorldEntityDefinition definition, float x, float y) {
        if (!canBuild(definition, x, y)) {
            return;
        }

        inventory.buy(definition.getWoodCost(), definition.getMetalCost());

        if (definition.isTree()) {
            trees.addTree(x, y, definition.getHealth(), definition.getResourceAmount());
        } else {
            entities.add(new PlacedEntity(definition, x, y));
        }
    }

    public void remove(float x, float y) {
        for (int index = entities.size() - 1; index >= 0; index--) {
            PlacedEntity entity = entities.get(index);

            if (entity.contains(x, y)) {
                entities.remove(index);
                inventory.refund(
                        entity.getDefinition().getWoodCost(),
                        entity.getDefinition().getMetalCost()
                );
                return;
            }
        }

        trees.removeAt(x, y);
    }

    public boolean isBlocked(float x, float y, float width, float height) {
        for (PlacedEntity entity : entities) {
            if (entity.isBlocking() && entity.overlaps(x, y, width, height)) {
                return true;
            }
        }

        return false;
    }

    public void render(SpriteBatch batch) {
        for (PlacedEntity entity : entities) {
            if (entity.isGate() && entity.isOpen()) {
                batch.setColor(1f, 1f, 1f, 0.45f);
            }
            draw(batch, entity.getDefinition(), entity.getX(), entity.getY());
            batch.setColor(1f, 1f, 1f, 1f);
        }
    }

    public PlacedEntity findNearGate(float x, float y) {
        return findNear(x, y, true);
    }

    public PlacedEntity findNearBuilding(float x, float y) {
        return findNear(x, y, false);
    }

    private PlacedEntity findNear(float x, float y, boolean gate) {
        PlacedEntity nearest = null;
        float nearestDistance = gate ? GATE_DISTANCE : BUILDING_DISTANCE;

        for (PlacedEntity entity : entities) {
            boolean correctType = gate
                    ? entity.isGate()
                    : entity.isStorage();
            float distance = entity.distanceTo(x, y);

            if (correctType && distance <= nearestDistance) {
                nearest = entity;
                nearestDistance = distance;
            }
        }

        return nearest;
    }

    public void renderPreview(
            SpriteBatch batch,
            WorldEntityDefinition definition,
            float x,
            float y
    ) {
        boolean valid = canBuild(definition, x, y);
        batch.setColor(valid ? 0.5f : 1f, valid ? 1f : 0.3f, valid ? 0.5f : 0.3f, 0.7f);
        draw(batch, definition, x, y);
        batch.setColor(1f, 1f, 1f, 1f);
    }

    private void draw(SpriteBatch batch, WorldEntityDefinition definition, float x, float y) {
        textures.draw(batch, definition, x, y);
    }

    @Override
    public void dispose() {
        textures.dispose();
    }
}
