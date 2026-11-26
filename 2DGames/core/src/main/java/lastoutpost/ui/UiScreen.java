package lastoutpost.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.InputProcessor;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.utils.viewport.ExtendViewport;

/** Base commune des écrans avec une interface Scene2D. */
public abstract class UiScreen extends ScreenAdapter {
    protected final Skin skin = SimpleUi.createSkin();
    protected final Stage uiStage = new Stage(new ExtendViewport(960f, 540f));

    protected InputProcessor inputProcessor() {
        return uiStage;
    }

    protected void renderUi(float delta) {
        uiStage.act(delta);
        uiStage.draw();
    }

    @Override
    public void show() {
        Gdx.input.setInputProcessor(inputProcessor());
    }

    @Override
    public void resize(int width, int height) {
        uiStage.getViewport().update(width, height, true);
    }

    @Override
    public void hide() {
        if (Gdx.input.getInputProcessor() == inputProcessor()) {
            Gdx.input.setInputProcessor(null);
        }
    }

    @Override
    public void dispose() {
        uiStage.dispose();
        skin.dispose();
    }
}
