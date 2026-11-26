<<<<<<< HEAD
package lastoutpost.entity;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.MathUtils;

/** Dessine une barre de vie avec le SpriteBatch (pas besoin de ShapeRenderer). */
public final class HealthBar {

    private static Texture pixel; // texture blanche de 1x1, teintée avec batch.setColor

    private HealthBar() {
    }

    /**
     * @param ratio vie actuelle / vie max (entre 0 et 1)
     */
    public static void draw(SpriteBatch batch, float x, float y, float width, float height, float ratio) {
        if (pixel == null) {
            Pixmap pixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
            pixmap.setColor(Color.WHITE);
            pixmap.fill();
            pixel = new Texture(pixmap);
            pixmap.dispose();
        }

        ratio = MathUtils.clamp(ratio, 0f, 1f);
        Color previous = batch.getColor().cpy();

        // Contour + fond
        batch.setColor(0f, 0f, 0f, 0.8f);
        batch.draw(pixel, x - 1f, y - 1f, width + 2f, height + 2f);
        batch.setColor(0.25f, 0.05f, 0.05f, 1f);
        batch.draw(pixel, x, y, width, height);

        // Vie restante : vert -> jaune -> rouge selon le ratio
        if (ratio > 0.5f) {
            batch.setColor(0.2f, 0.8f, 0.2f, 1f);
        } else if (ratio > 0.25f) {
            batch.setColor(0.95f, 0.75f, 0.1f, 1f);
        } else {
            batch.setColor(0.85f, 0.15f, 0.15f, 1f);
        }
        batch.draw(pixel, x, y, width * ratio, height);

        batch.setColor(previous);
    }

    /** À appeler une seule fois, à la fermeture du jeu. */
    public static void dispose() {
        if (pixel != null) {
            pixel.dispose();
            pixel = null;
        }
    }
}
=======
package lastoutpost.entity;

import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;

/** Dessine une barre de vie simple au-dessus d'une entite. */
public final class HealthBar {

    private static Texture pixel;

    private HealthBar() {
    }

    public static void draw(
            SpriteBatch batch,
            float x,
            float y,
            float width,
            float height,
            float healthPercent
    ) {
        if (pixel == null) {
            pixel = createPixel();
        }

        float percent = Math.max(0f, Math.min(1f, healthPercent));

        batch.setColor(0.12f, 0.12f, 0.12f, 1f);
        batch.draw(pixel, x - 1f, y - 1f, width + 2f, height + 2f);
        batch.setColor(0.45f, 0.08f, 0.08f, 1f);
        batch.draw(pixel, x, y, width, height);
        batch.setColor(0.2f, 0.85f, 0.25f, 1f);
        batch.draw(pixel, x, y, width * percent, height);
        batch.setColor(1f, 1f, 1f, 1f);
    }

    private static Texture createPixel() {
        Pixmap pixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pixmap.setColor(1f, 1f, 1f, 1f);
        pixmap.fill();
        Texture texture = new Texture(pixmap);
        pixmap.dispose();
        return texture;
    }

    public static void dispose() {
        if (pixel != null) {
            pixel.dispose();
            pixel = null;
        }
    }
}
>>>>>>> refs/remotes/origin/main
