package lastoutpost.world;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.utils.Disposable;
import lastoutpost.game.TextureLoader;

import java.util.HashMap;
import java.util.Map;

/** Charge et dessine les textures des Entities. */
public final class EntityTextures implements Disposable {

    private final Map<String, Texture> textures = new HashMap<>();
    private final Map<WorldEntityDefinition, TextureRegion> regions = new HashMap<>();

    public void load(WorldEntityDefinition definition) {
        if (definition.getTextureFile() == null) {
            return;
        }

        String path = definition.getTextureFile().path();
        Texture texture = textures.get(path);

        if (texture == null) {
            texture = TextureLoader.load(definition.getTextureFile());
            textures.put(path, texture);
        }

        regions.put(definition, new TextureRegion(
                texture,
                definition.getSourceX(),
                definition.getSourceY(),
                definition.getSourceWidth(),
                definition.getSourceHeight()
        ));
    }

    public void draw(
            SpriteBatch batch,
            WorldEntityDefinition definition,
            float x,
            float y
    ) {
        TextureRegion region = regions.get(definition);

        if (region != null) {
            batch.draw(region, x, y, definition.getWidth(), definition.getHeight());
        }
    }

    @Override
    public void dispose() {
        for (Texture texture : textures.values()) {
            texture.dispose();
        }
    }
}
