package lastoutpost.ui;

import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import lastoutpost.entity.Player;
import lastoutpost.inventory.ResourceInventory;
import lastoutpost.item.ItemType;

/** Fenêtre d'inventaire alignée automatiquement par Scene2D. */
public final class InventoryView extends Table {
    private final ResourceInventory inventory;
    private final Player player;
    private final TextButton resourcesTab;
    private final TextButton equipmentTab;
    private final TextButton firstItem;
    private final TextButton secondItem;
    private final Label description;
    private final Label heldItem;
    private int page;
    private int selected;

    public InventoryView(Skin skin, ResourceInventory inventory, Player player) {
        this.inventory = inventory;
        this.player = player;
        setFillParent(true);
        setTouchable(Touchable.childrenOnly);
        Table panel = new Table();
        panel.setBackground(SimpleUi.panel(skin));
        panel.pad(24f);

        Label title = new Label("INVENTAIRE", skin);
        title.setFontScale(1.25f);
        panel.add(title).colspan(2).padBottom(20f);
        panel.row();

        resourcesTab = new TextButton("RESSOURCES", skin);
        equipmentTab = new TextButton("EQUIPEMENT", skin);
        Table tabs = new Table();
        tabs.defaults().width(210f).height(46f).pad(5f);
        tabs.add(resourcesTab);
        tabs.add(equipmentTab);
        panel.add(tabs).colspan(2).padBottom(12f);
        panel.row();

        firstItem = new TextButton("", skin);
        secondItem = new TextButton("", skin);
        Table items = new Table();
        items.defaults().width(250f).height(66f).pad(6f);
        items.add(firstItem).row();
        items.add(secondItem).row();

        description = new Label("", skin);
        description.setWrap(true);
        heldItem = new Label("", skin);
        Table details = new Table();
        details.left().top();
        details.add(new Label("DETAILS", skin)).left().padBottom(16f).row();
        details.add(description).width(330f).left().top().expandY().fillY().row();
        details.add(heldItem).left().padTop(10f);

        panel.add(items).width(280f).expandY().fillY().top();
        panel.add(details).width(360f).expand().fill().padLeft(25f);
        panel.row();
        panel.add(new Label(
                "TAB: CATEGORIE   FLECHES: CHOISIR   ENTREE: EQUIPER   I/ECHAP: FERMER",
                skin
        )).colspan(2).padTop(16f);

        add(panel).width(760f).height(430f).pad(20f);
        addListeners();
        refresh();
    }

    private void addListeners() {
        resourcesTab.addListener(SimpleUi.click(() -> setPage(0)));
        equipmentTab.addListener(SimpleUi.click(() -> setPage(1)));
        firstItem.addListener(SimpleUi.click(() -> select(0)));
        secondItem.addListener(SimpleUi.click(() -> select(1)));
    }

    private void select(int index) {
        selected = index;
                equip();
    }

    public void refresh() {
        resourcesTab.setChecked(page == 0);
        equipmentTab.setChecked(page == 1);
        firstItem.setChecked(selected == 0);
        secondItem.setChecked(selected == 1);

        if (page == 0) {
            firstItem.setText("BOIS   " + inventory.getWood());
            secondItem.setText("METAL   " + inventory.getMetal());
            description.setText(selected == 0
                    ? "Ressource utilisée pour les clôtures et les bâtiments."
                    : "Ressource utilisée pour les bâtiments solides.");
        } else {
            firstItem.setText("HACHE   DEGATS: " + ItemType.AXE.getDamage());
            secondItem.setText("MARTEAU   DEGATS: " + ItemType.HAMMER.getDamage());
            description.setText(selected == 0
                    ? "Rapide, bonne portée et utile pour couper les arbres."
                    : "Plus puissant, mais avec une portée plus courte.");
        }
        heldItem.setText("EN MAIN: " + player.getHeldItem().getName());
    }

    public void changePage() {
        setPage(page == 0 ? 1 : 0);
    }

    private void setPage(int newPage) {
        page = newPage;
        selected = 0;
        refresh();
    }

    public void moveSelection() {
        selected = selected == 0 ? 1 : 0;
        refresh();
    }

    public void equip() {
        if (page == 1) {
            player.setHeldItem(selected == 0 ? ItemType.AXE : ItemType.HAMMER);
        }
        refresh();
    }
}
