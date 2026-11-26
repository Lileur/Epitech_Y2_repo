package lastoutpost.ui;

import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;

/** Menu de pause centré par Scene2D. */
public final class PauseMenuView extends Table {
    private static final String[] NAMES = {
            "CONTINUER", "INVENTAIRE", "CONSTRUCTION", "MENU PRINCIPAL"
    };

    private final TextButton[] buttons = new TextButton[NAMES.length];
    private final Runnable[] actions;
    private int selected;

    public PauseMenuView(Skin skin, Runnable... actions) {
        this.actions = actions;
        setFillParent(true);
        setTouchable(Touchable.childrenOnly);
        Table panel = new Table();
        panel.setBackground(SimpleUi.panel(skin));
        panel.pad(28f);
        Label title = new Label("PAUSE", skin);
        title.setFontScale(1.3f);
        panel.add(title).width(320f).padBottom(22f).row();

        for (int index = 0; index < NAMES.length; index++) {
            final int choice = index;
            buttons[index] = SimpleUi.button(skin, NAMES[index], () -> select(choice));
            panel.add(buttons[index]).width(320f).height(48f).pad(5f).row();
        }

        panel.add(new Label("FLECHES + ENTREE", skin)).padTop(16f);
        add(panel).width(410f).height(390f);
        refresh();
    }

    public void previous() {
        selected = (selected - 1 + buttons.length) % buttons.length;
        refresh();
    }

    public void next() {
        selected = (selected + 1) % buttons.length;
        refresh();
    }

    public void activate() {
        actions[selected].run();
    }

    private void select(int index) {
        selected = index;
        refresh();
        activate();
    }

    private void refresh() {
        for (int index = 0; index < buttons.length; index++) {
            buttons[index].setChecked(index == selected);
        }
    }
}
