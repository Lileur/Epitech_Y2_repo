package lastoutpost.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.utils.ScreenUtils;
import lastoutpost.game.LastOutpostGame;

/** Menu principal redimensionné automatiquement par Scene2D. */
public final class MainMenuScreen extends UiScreen {
    private final LastOutpostGame game;

    public MainMenuScreen(LastOutpostGame game) {
        this.game = game;
        createInterface();
    }

    private void createInterface() {
        Table root = new Table();
        root.setFillParent(true);

        Table panel = new Table();
        panel.setBackground(SimpleUi.panel(skin));
        panel.pad(35f);

        Label title = new Label("LAST OUTPOST", skin);
        title.setFontScale(1.7f);
        panel.add(title).width(350f).padBottom(15f).row();
        panel.add(new Label("SURVIVRE. CONSTRUIRE. DEFENDRE.", skin))
                .padBottom(35f).row();

        TextButton play = SimpleUi.button(
                skin,
                "JOUER",
                () -> Gdx.app.postRunnable(game::showGame)
        );
        TextButton exit = SimpleUi.button(skin, "QUITTER", Gdx.app::exit);
        panel.add(play).width(300f).height(56f).pad(7f).row();
        panel.add(exit).width(300f).height(56f).pad(7f).row();

        root.add(panel).width(430f).height(360f);
        uiStage.addActor(root);
    }

    @Override
    public void render(float delta) {
        ScreenUtils.clear(new Color(0.04f, 0.05f, 0.06f, 1f));
        renderUi(delta);
    }
}
