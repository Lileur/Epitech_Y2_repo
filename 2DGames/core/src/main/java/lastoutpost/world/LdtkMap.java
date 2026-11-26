package lastoutpost.world;

import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.Disposable;
import com.badlogic.gdx.utils.JsonReader;
import com.badlogic.gdx.utils.JsonValue;
import com.badlogic.gdx.utils.ObjectMap;
import lastoutpost.game.TextureLoader;

import java.util.ArrayList;
import java.util.List;

/** Charge la carte LDtk comme décor fixe. */
public final class LdtkMap implements Disposable {

    private final Array<MapTile> tiles = new Array<>();
    private final ObjectMap<String, Texture> textures = new ObjectMap<>();
    private final List<WorldObjectData> worldObjects = new ArrayList<>();
    private final List<WorldEntityDefinition> entityDefinitions = new ArrayList<>();
    private final FileHandle mapFile;
    private final int width;
    private final int height;

    public LdtkMap(FileHandle mapFile) {
        this.mapFile = mapFile;

        JsonValue root = new JsonReader().parse(mapFile);
        JsonValue definitions = root.get("defs");
        loadDefinitions(definitions);
        JsonValue level = root.get("levels").get(0);
        width = level.getInt("pxWid");
        height = level.getInt("pxHei");
        loadEntities(level.get("layerInstances"), definitions.get("tilesets"));
        loadLayers(level.get("layerInstances"));
    }

    private void loadDefinitions(JsonValue defs) {
        JsonValue entities = defs.get("entities");
        JsonValue tilesets = defs.get("tilesets");

        for (JsonValue entity = entities.child; entity != null; entity = entity.next) {
            String name = entity.getString("identifier");
            int width = entity.getInt("width");
            int height = entity.getInt("height");
            int health = readDefaultInt(entity, "Health", 1);
            int resource = readDefaultInt(entity, "WoodAmount", 0);

            if (resource == 0) {
                resource = readDefaultInt(entity, "ResourceAmount", 0);
            }

            int woodCost = readDefaultInt(entity, "WoodCost", defaultWoodCost(name));
            int metalCost = readDefaultInt(entity, "MetalCost", defaultMetalCost(name));
            boolean solid = readDefaultBoolean(entity, "Solid", false);
            JsonValue tile = entity.get("tileRect");
            FileHandle textureFile = null;
            int sourceX = 0;
            int sourceY = 0;
            int sourceWidth = width;
            int sourceHeight = height;

            if (tile != null && !tile.isNull()) {
                int tilesetUid = tile.getInt("tilesetUid");
                String texturePath = findTilesetPath(tilesets, tilesetUid);

                if (texturePath != null) {
                    textureFile = mapFile.parent().child(texturePath);
                }

                sourceX = tile.getInt("x");
                sourceY = tile.getInt("y");
                sourceWidth = tile.getInt("w");
                sourceHeight = tile.getInt("h");
            }

            entityDefinitions.add(new WorldEntityDefinition(
                    name, width, height, health, resource, woodCost, metalCost,
                    solid, textureFile, sourceX, sourceY, sourceWidth, sourceHeight
            ));
        }
    }

    private String findTilesetPath(JsonValue tilesets, int uid) {
        for (JsonValue tileset = tilesets.child; tileset != null; tileset = tileset.next) {
            if (tileset.getInt("uid") == uid) {
                return tileset.getString("relPath", null);
            }
        }

        return null;
    }

    private int readDefaultInt(JsonValue entity, String name, int defaultValue) {
        JsonValue field = findFieldDefinition(entity, name);

        if (field == null || field.get("defaultOverride") == null
                || field.get("defaultOverride").isNull()) {
            return defaultValue;
        }

        return field.get("defaultOverride").get("params").getInt(0);
    }

    private boolean readDefaultBoolean(JsonValue entity, String name, boolean defaultValue) {
        JsonValue field = findFieldDefinition(entity, name);

        if (field == null || field.get("defaultOverride") == null
                || field.get("defaultOverride").isNull()) {
            return defaultValue;
        }

        return field.get("defaultOverride").get("params").getBoolean(0);
    }

    private JsonValue findFieldDefinition(JsonValue entity, String name) {
        JsonValue fields = entity.get("fieldDefs");

        for (JsonValue field = fields.child; field != null; field = field.next) {
            if (name.equals(field.getString("identifier"))) {
                return field;
            }
        }

        return null;
    }

    private int defaultWoodCost(String name) {
        if ("Buildings".equals(name)) {
            return 20;
        }
        if ("Trees".equals(name) || "Tree".equals(name)) {
            return 5;
        }
        return 2;
    }

    private int defaultMetalCost(String name) {
        return "Buildings".equals(name) ? 10 : 0;
    }

    private void loadEntities(JsonValue layers, JsonValue tilesets) {
        for (JsonValue layer = layers.child; layer != null; layer = layer.next) {
            JsonValue entities = layer.get("entityInstances");

            if (entities == null) {
                continue;
            }

            for (JsonValue entity = entities.child; entity != null; entity = entity.next) {
                String type = entity.getString("__identifier");
                JsonValue position = entity.get("px");
                JsonValue pivot = entity.get("__pivot");
                WorldEntityDefinition definition = findDefinition(type);
                JsonValue tile = entity.get("__tile");
                int visualWidth = entity.getInt("width");
                int visualHeight = entity.getInt("height");

                if (tile != null && !tile.isNull()) {
                    visualWidth = tile.getInt("w");
                    visualHeight = tile.getInt("h");
                    String texturePath = findTilesetPath(tilesets, tile.getInt("tilesetUid"));
                    FileHandle textureFile = mapFile.parent().child(texturePath);
                    definition = definition.withTile(
                            visualWidth,
                            visualHeight,
                            textureFile,
                            tile.getInt("x"),
                            tile.getInt("y"),
                            visualWidth,
                            visualHeight
                    );
                }

                float x = position.getFloat(0) - visualWidth * pivot.getFloat(0);
                float y = height - position.getFloat(1)
                        - visualHeight * (1f - pivot.getFloat(1));
                int health = readIntField(entity, "Health", 1);
                int amount = readIntField(entity, "WoodAmount", 0);

                if (amount == 0) {
                    amount = readIntField(entity, "ResourceAmount", 0);
                }

                boolean gate = readBooleanField(entity, "IsGate", false);
                String buildingType = readStringField(entity, "BuildingType", "");
                worldObjects.add(new WorldObjectData(
                        definition, x, y, health, amount, gate, buildingType
                ));
            }
        }
    }

    private int readIntField(JsonValue entity, String fieldName, int defaultValue) {
        JsonValue fields = entity.get("fieldInstances");

        for (JsonValue field = fields.child; field != null; field = field.next) {
            if (fieldName.equals(field.getString("__identifier"))) {
                return field.get("__value").asInt();
            }
        }

        return defaultValue;
    }

    private boolean readBooleanField(
            JsonValue entity,
            String fieldName,
            boolean defaultValue
    ) {
        JsonValue fields = entity.get("fieldInstances");

        for (JsonValue field = fields.child; field != null; field = field.next) {
            if (fieldName.equals(field.getString("__identifier"))) {
                return field.get("__value").asBoolean();
            }
        }

        return defaultValue;
    }

    private String readStringField(
            JsonValue entity,
            String fieldName,
            String defaultValue
    ) {
        JsonValue fields = entity.get("fieldInstances");

        for (JsonValue field = fields.child; field != null; field = field.next) {
            if (fieldName.equals(field.getString("__identifier"))) {
                return field.getString("__value", defaultValue);
            }
        }

        return defaultValue;
    }

    private void loadLayers(JsonValue layers) {
        // LDtk range les couches du premier plan vers l'arrière-plan.
        for (int index = layers.size - 1; index >= 0; index--) {
            JsonValue layer = layers.get(index);
            String layerName = layer.getString("__identifier");
            int tileSize = layer.getInt("__gridSize");
            String texturePath = layer.getString("__tilesetRelPath", null);

            if ("Trees".equals(layerName) && hasTreeEntities()) {
                continue;
            }

            if (texturePath == null) {
                continue;
            }

            Texture texture = loadTexture(texturePath);
            loadTiles(layer.get("gridTiles"), texture, tileSize);
            loadTiles(layer.get("autoLayerTiles"), texture, tileSize);
        }
    }

    private Texture loadTexture(String relativePath) {
        Texture texture = textures.get(relativePath);

        if (texture == null) {
            FileHandle textureFile = mapFile.parent().child(relativePath);
            texture = TextureLoader.load(textureFile);
            textures.put(relativePath, texture);
        }

        return texture;
    }

    private void loadTiles(JsonValue tileValues, Texture texture, int tileSize) {
        if (tileValues == null) {
            return;
        }

        for (JsonValue tileValue = tileValues.child; tileValue != null; tileValue = tileValue.next) {
            JsonValue position = tileValue.get("px");
            JsonValue source = tileValue.get("src");
            int flip = tileValue.getInt("f", 0);

            TextureRegion region = new TextureRegion(
                    texture,
                    source.getInt(0),
                    source.getInt(1),
                    tileSize,
                    tileSize
            );
            region.flip((flip & 1) != 0, (flip & 2) != 0);

            float x = position.getInt(0);
            float y = height - position.getInt(1) - tileSize;
            tiles.add(new MapTile(region, x, y, tileSize));
        }
    }

    public void render(SpriteBatch batch, OrthographicCamera camera) {
        float halfWidth = camera.viewportWidth * camera.zoom / 2f;
        float halfHeight = camera.viewportHeight * camera.zoom / 2f;
        float left = camera.position.x - halfWidth;
        float right = camera.position.x + halfWidth;
        float bottom = camera.position.y - halfHeight;
        float top = camera.position.y + halfHeight;

        for (MapTile tile : tiles) {
            if (tile.x + tile.size < left || tile.x > right
                    || tile.y + tile.size < bottom || tile.y > top) {
                continue;
            }

            batch.draw(tile.region, tile.x, tile.y, tile.size, tile.size);
        }
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }

    public List<WorldObjectData> getWorldObjects() {
        return worldObjects;
    }

    public WorldEntityDefinition findDefinition(String name) {
        for (WorldEntityDefinition definition : entityDefinitions) {
            if (name.equals(definition.getName())) {
                return definition;
            }
        }

        return null;
    }

    public boolean hasTreeEntities() {
        for (WorldObjectData object : worldObjects) {
            if ("Tree".equals(object.getType()) || "Trees".equals(object.getType())) {
                return true;
            }
        }

        return false;
    }

    @Override
    public void dispose() {
        for (Texture texture : textures.values()) {
            texture.dispose();
        }
    }

    private static final class MapTile {

        private final TextureRegion region;
        private final float x;
        private final float y;
        private final float size;

        private MapTile(TextureRegion region, float x, float y, float size) {
            this.region = region;
            this.x = x;
            this.y = y;
            this.size = size;
        }
    }
}
