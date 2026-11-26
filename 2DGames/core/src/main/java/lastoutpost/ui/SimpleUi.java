package lastoutpost.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;

/** Crée le style commun de l'interface sans pack graphique. */
public final class SimpleUi {
    private static final Color DARK = new Color(0.06f, 0.07f, 0.08f, 0.97f);
    private static final Color BUTTON = new Color(0.15f, 0.17f, 0.18f, 1f);
    private static final Color HOVER = new Color(0.25f, 0.27f, 0.28f, 1f);
    private static final Color ORANGE = new Color(0.92f, 0.48f, 0.16f, 1f);

    private SimpleUi() {
    }

    public static Skin createSkin() {
        Skin skin = new Skin();
        BitmapFont font = new BitmapFont(Gdx.files.internal("survivor/ui/ui_font.fnt"));

        Pixmap pixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pixmap.setColor(Color.WHITE);
        pixmap.fill();
        Texture white = new Texture(pixmap);
        pixmap.dispose();

        skin.add("white", white);
        skin.add("default-font", font);
        skin.add("default", new Label.LabelStyle(font, Color.WHITE));

        TextButton.TextButtonStyle button = new TextButton.TextButtonStyle();
        button.up = skin.newDrawable("white", BUTTON);
        button.over = skin.newDrawable("white", HOVER);
        button.down = skin.newDrawable("white", ORANGE);
        button.checked = skin.newDrawable("white", ORANGE);
        button.checkedOver = skin.newDrawable("white", ORANGE);
        button.font = font;
        button.fontColor = Color.WHITE;
        skin.add("default", button);
        return skin;
    }

    public static Drawable panel(Skin skin) {
        return skin.newDrawable("white", DARK);
    }

    public static TextButton button(Skin skin, String text, Runnable action) {
        TextButton button = new TextButton(text, skin);
        button.addListener(click(action));
        return button;
    }

    public static ClickListener click(Runnable action) {
        return new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                action.run();
            }
        };
    }
}
