package lastoutpost.ui;

import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import lastoutpost.inventory.ResourceInventory;
import lastoutpost.world.WorldEntityDefinition;

import java.util.ArrayList;
import java.util.List;

/** Sélecteur circulaire de clôtures et de bâtiments. */
public final class BuildMenuView extends Table {
    private final ResourceInventory inventory;
    private final List<WorldEntityDefinition> fences;
    private final List<WorldEntityDefinition> buildings;
    private final TextButton fencesTab;
    private final TextButton buildingsTab;
    private final Label counter;
    private final Label details;
    private int category;
    private int fenceIndex;
    private int buildingIndex;

    public BuildMenuView(
            Skin skin,
            List<WorldEntityDefinition> definitions,
            ResourceInventory inventory
    ) {
        this.inventory = inventory;
        List<WorldEntityDefinition> fenceList = filter(definitions, true);
        List<WorldEntityDefinition> buildingList = filter(definitions, false);
        fences = fenceList;
        buildings = buildingList;
        setFillParent(true);
        setTouchable(Touchable.childrenOnly);
        bottom();

        Table panel = new Table();
        panel.setBackground(SimpleUi.panel(skin));
        panel.pad(12f);

        fencesTab = new TextButton("CLOTURES", skin);
        buildingsTab = new TextButton("BATIMENTS", skin);
        Table tabs = new Table();
        tabs.add(fencesTab).width(170f).height(40f).padRight(8f);
        tabs.add(buildingsTab).width(170f).height(40f);

        TextButton previous = SimpleUi.button(skin, "<", this::previous);
        TextButton next = SimpleUi.button(skin, ">", this::next);
        counter = new Label("", skin);
        Table selector = new Table();
        selector.add(previous).width(70f).height(62f);
        selector.add(counter).width(170f);
        selector.add(next).width(70f).height(62f);

        Table left = new Table();
        left.add(tabs).padBottom(10f).row();
        left.add(selector);

        details = new Label("", skin);
        details.setWrap(true);
        panel.add(left).width(430f).left();
        panel.add(details).width(410f).left().padLeft(25f);
        add(panel).growX().height(190f).pad(10f);

        fencesTab.addListener(SimpleUi.click(() -> setCategory(0)));
        buildingsTab.addListener(SimpleUi.click(() -> setCategory(1)));
        refresh();
    }

    private List<WorldEntityDefinition> filter(
            List<WorldEntityDefinition> definitions,
            boolean fences
    ) {
        List<WorldEntityDefinition> result = new ArrayList<>();
        for (WorldEntityDefinition definition : definitions) {
            if (fences == definition.isFence()) {
                result.add(definition);
            }
        }
        return result;
    }

    private void setCategory(int newCategory) {
        category = newCategory;
        refresh();
    }

    public void changeCategory() {
        setCategory(category == 0 ? 1 : 0);
    }

    public void previous() {
        moveSelection(-1);
    }

    public void next() {
        moveSelection(1);
    }

    private void moveSelection(int direction) {
        List<WorldEntityDefinition> values = currentValues();
        int index = (currentIndex() + direction + values.size()) % values.size();
        setCurrentIndex(index);
        refresh();
    }

    public WorldEntityDefinition getSelected() {
        List<WorldEntityDefinition> values = currentValues();
        return values.isEmpty() ? null : values.get(currentIndex());
    }

    public float getPanelHeight() {
        return 210f;
    }

    public void refresh() {
        fencesTab.setChecked(category == 0);
        buildingsTab.setChecked(category == 1);

        List<WorldEntityDefinition> values = currentValues();
        counter.setText((currentIndex() + 1) + " / " + values.size());

        WorldEntityDefinition definition = getSelected();
        if (definition != null) {
            details.setText(
                    "VIE: " + definition.getHealth()
                            + "   COUT: " + definition.getWoodCost() + " BOIS / "
                            + definition.getMetalCost() + " METAL"
                            + "\nSTOCK: " + inventory.getWood() + " BOIS / "
                            + inventory.getMetal() + " METAL"
                            + "\nTAB: CATEGORIE   FLECHES: OBJET"
                            + "\nCLIC GAUCHE: CONSTRUIRE   DROIT: DEMOLIR"
            );
        }
    }

    private List<WorldEntityDefinition> currentValues() {
        return category == 0 ? fences : buildings;
    }

    private int currentIndex() {
        return category == 0 ? fenceIndex : buildingIndex;
    }

    private void setCurrentIndex(int index) {
        if (category == 0) fenceIndex = index;
        else buildingIndex = index;
    }
}
