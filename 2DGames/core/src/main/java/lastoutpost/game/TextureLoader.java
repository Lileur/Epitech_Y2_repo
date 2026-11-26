package lastoutpost.game;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.Texture;

/** Charge toutes les textures pixel art avec le même filtre. */
public final class TextureLoader {
    private TextureLoader() {
    }

    public static Texture load(String path) {
        return load(Gdx.files.internal(path));
    }

    public static Texture load(FileHandle file) {
        Texture texture = new Texture(file);
        texture.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        return texture;
    }
}
