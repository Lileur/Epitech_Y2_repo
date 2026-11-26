package lastoutpost.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.InputMultiplexer;
import com.badlogic.gdx.InputProcessor;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;
import lastoutpost.building.ConstructionManager;
import lastoutpost.entity.Player;
import lastoutpost.entity.ZombieManager;
import lastoutpost.game.LastOutpostGame;
import lastoutpost.game.WaveManager;
import lastoutpost.interaction.InteractionManager;
import lastoutpost.inventory.ResourceInventory;
import lastoutpost.world.LdtkMap;
import lastoutpost.world.TreeManager;
import lastoutpost.world.WorldEntityDefinition;

/** Écran de jeu avec un monde et une interface séparés. */
public final class GameScreen extends UiScreen {
    private static final float VIEW_WIDTH = 480f;
    private static final float VIEW_HEIGHT = 270f;

    private final LastOutpostGame game;
    private final OrthographicCamera camera = new OrthographicCamera();
    private final FitViewport viewport = new FitViewport(VIEW_WIDTH, VIEW_HEIGHT, camera);
    private final SpriteBatch batch = new SpriteBatch();
    private final Vector2 mouseWorld = new Vector2();
    private final Vector2 mouseUi = new Vector2();
    private final LdtkMap map = new LdtkMap(Gdx.files.internal("maps/TESTMAPPRELAST.ldtk"));
    private final ResourceInventory inventory = new ResourceInventory(100, 50);
    private final Player player = new Player(map.getWidth() / 2f, map.getHeight() / 2f);
    private final TreeManager trees = new TreeManager(map);
    private final ConstructionManager construction = new ConstructionManager(map, inventory, trees);
    private final ZombieManager zombies = new ZombieManager(map);
    private final WaveManager waves = new WaveManager();
    private final InteractionManager interactions = new InteractionManager(
            trees, inventory, construction, zombies
    );

    private final Label healthLabel = new Label("", skin);
    private final Label resourcesLabel = new Label("", skin);
    private final Label heldItemLabel = new Label("", skin);
    private final Label waveLabel = new Label("", skin);
    private final Label gameStateLabel = new Label("", skin);
    private final Label helpLabel = new Label("", skin);
    private final Table hud = createHud();
    private final InventoryView inventoryView = new InventoryView(skin, inventory, player);
    private final BuildMenuView buildMenu = new BuildMenuView(
            skin,
            construction.getDefinitions(),
            inventory
    );
    private final PauseMenuView pauseMenu;
    private final InputMultiplexer input;

    private Mode mode = Mode.GAME;

    private final InputAdapter zoomInput = new InputAdapter() {
        @Override
        public boolean scrolled(float amountX, float amountY) {
            if (mode == Mode.GAME || mode == Mode.BUILD) {
                camera.zoom = MathUtils.clamp(camera.zoom + amountY * 0.1f, 0.5f, 2f);
            }
            return true;
        }
    };

    public GameScreen(LastOutpostGame game) {
        this.game = game;
        pauseMenu = new PauseMenuView(
                skin,
                () -> mode = Mode.GAME,
                () -> mode = Mode.INVENTORY,
                () -> mode = Mode.BUILD,
                () -> Gdx.app.postRunnable(game::showMainMenu)
        );

        uiStage.addActor(hud);
        uiStage.addActor(buildMenu);
        uiStage.addActor(inventoryView);
        uiStage.addActor(pauseMenu);
        input = new InputMultiplexer(uiStage, zoomInput);

        camera.position.set(player.getCenterX(), player.getCenterY(), 0f);
        camera.update();
        updateInterface();
    }

    private Table createHud() {
        Table hud = new Table();
        hud.setFillParent(true);

        Table top = new Table();
        healthLabel.setFontScale(1.25f);
        healthLabel.setAlignment(Align.left);
        resourcesLabel.setAlignment(Align.left);
        heldItemLabel.setAlignment(Align.right);
        waveLabel.setAlignment(Align.right);
        gameStateLabel.setAlignment(Align.center);
        gameStateLabel.setFontScale(1.5f);
        helpLabel.setWrap(true);
        helpLabel.setAlignment(Align.left, Align.left);

        top.add(healthLabel).left();
        top.add(heldItemLabel).expandX().right().row();
        top.add(resourcesLabel).expandX().left().padTop(4f);
        top.add(waveLabel).right().padTop(4f);

        hud.top().left();
        hud.add(top).growX().top().pad(12f).row();
        hud.add(gameStateLabel).expand().center().row();
        hud.add(helpLabel).growX().minWidth(0f).left().bottom().pad(12f);
        return hud;
    }

    @Override
    public void render(float delta) {
        handleZoomKeys();
        boolean escapePressed = handleEscape();

        if (!escapePressed) {
            switch (mode) {
                case GAME -> {
                    handleGameMode(delta);
                }
                case BUILD -> handleBuildingInput();
                case INVENTORY -> handleInventoryKeys();
                case PAUSE -> handlePauseKeys();
            }
        }

        updateCamera();
        renderWorld();
        updateInterface();
        renderUi(delta);
    }

    private void handleGameMode(float delta) {
        if (waves.isFinished()) {
            if (justPressed(Input.Keys.R)) {
                Gdx.app.postRunnable(game::showGame);
            }
            return;
        }

        if (player.getHealth() > 0) {
            handleGameInput(delta);
        }

        int zombieCount = waves.update(delta, zombies.size(), player.getHealth());
        if (zombieCount > 0) {
            zombies.spawnWave(zombieCount);
        }

        if (waves.isWaveActive() && player.getHealth() > 0) {
            zombies.update(
                    delta,
                    player,
                    map.getWidth(),
                    map.getHeight(),
                    construction
            );
            waves.update(0f, zombies.size(), player.getHealth());
        }
    }

    private boolean handleEscape() {
        if (!justPressed(Input.Keys.ESCAPE)) {
            return false;
        }

        mode = mode == Mode.GAME ? Mode.PAUSE : Mode.GAME;
        return true;
    }

    private void handleGameInput(float delta) {
        if (justPressed(Input.Keys.I)) {
            mode = Mode.INVENTORY;
        } else if (justPressed(Input.Keys.B)) {
            mode = Mode.BUILD;
        } else {
            if (justPressed(Input.Keys.X)) {
                player.changeHeldItem();
            }
            if (justPressed(Input.Keys.E)) {
                interactions.interact(player);
            }
            if (Gdx.input.isButtonJustPressed(Input.Buttons.LEFT)) {
                interactions.primaryInteraction(player);
            }
            player.update(delta, map.getWidth(), map.getHeight(), construction);
        }
    }

    private void handleInventoryKeys() {
        if (justPressed(Input.Keys.I)) {
            mode = Mode.GAME;
        } else if (justPressed(Input.Keys.TAB)) {
            inventoryView.changePage();
        } else if (justPressed(
                Input.Keys.UP, Input.Keys.DOWN, Input.Keys.LEFT, Input.Keys.RIGHT
        )) {
            inventoryView.moveSelection();
        } else if (justPressed(Input.Keys.ENTER)) {
            inventoryView.equip();
        }
    }

    private void handlePauseKeys() {
        if (justPressed(Input.Keys.UP)) {
            pauseMenu.previous();
        } else if (justPressed(Input.Keys.DOWN)) {
            pauseMenu.next();
        } else if (justPressed(Input.Keys.ENTER)) {
            pauseMenu.activate();
        }
    }

    private void handleBuildingInput() {
        if (justPressed(Input.Keys.TAB)) {
            buildMenu.changeCategory();
        }
        if (justPressed(Input.Keys.LEFT)) {
            buildMenu.previous();
        }
        if (justPressed(Input.Keys.RIGHT)) {
            buildMenu.next();
        }

        if (isMouseOverBuildMenu()) {
            return;
        }

        updateMouseWorld();
        WorldEntityDefinition selected = buildMenu.getSelected();
        if (Gdx.input.isButtonJustPressed(Input.Buttons.LEFT) && selected != null) {
            construction.build(selected, gridX(), gridY());
        } else if (Gdx.input.isButtonJustPressed(Input.Buttons.RIGHT)) {
            construction.remove(mouseWorld.x, mouseWorld.y);
        }
    }

    private boolean isMouseOverBuildMenu() {
        mouseUi.set(Gdx.input.getX(), Gdx.input.getY());
        uiStage.getViewport().unproject(mouseUi);
        return mouseUi.y <= buildMenu.getPanelHeight();
    }

    private void handleZoomKeys() {
        if (mode == Mode.PAUSE || mode == Mode.INVENTORY) {
            return;
        }
        if (justPressed(Input.Keys.EQUALS)) {
            camera.zoom = MathUtils.clamp(camera.zoom - 0.1f, 0.5f, 2f);
        }
        if (justPressed(Input.Keys.MINUS)) {
            camera.zoom = MathUtils.clamp(camera.zoom + 0.1f, 0.5f, 2f);
        }
    }

    private void updateMouseWorld() {
        mouseWorld.set(Gdx.input.getX(), Gdx.input.getY());
        viewport.unproject(mouseWorld);
    }

    private float gridX() {
        return (float) Math.floor(mouseWorld.x / ConstructionManager.GRID_SIZE)
                * ConstructionManager.GRID_SIZE;
    }

    private float gridY() {
        return (float) Math.floor(mouseWorld.y / ConstructionManager.GRID_SIZE)
                * ConstructionManager.GRID_SIZE;
    }

    private void renderWorld() {
        ScreenUtils.clear(0.18f, 0.22f, 0.18f, 1f);
        batch.setProjectionMatrix(camera.combined);
        batch.begin();
        map.render(batch, camera);
        trees.render(batch);
        construction.render(batch);
        zombies.render(batch);
        player.render(batch);

        if (mode == Mode.BUILD && !isMouseOverBuildMenu()) {
            updateMouseWorld();
            WorldEntityDefinition selected = buildMenu.getSelected();
            if (selected != null) {
                construction.renderPreview(batch, selected, gridX(), gridY());
            }
        }
        batch.end();
    }

    private void updateInterface() {
        healthLabel.setText(
                "VIE: " + Math.max(0, player.getHealth()) + " / 10"
                        + "   ENERGIE: " + player.getStamina()
                        + " / " + player.getMaxStamina()
        );
        resourcesLabel.setText(
                "BOIS: " + inventory.getWood()
                        + "   METAL: " + inventory.getMetal()
        );
        waveLabel.setText(
                "VAGUE: " + waves.getWaveNumber() + " / " + waves.getWaveCount()
                        + "   ZOMBIES: " + zombies.size()
        );
        heldItemLabel.setText("EN MAIN: " + player.getHeldItem().getName());
        updateGameStateText();
        helpLabel.setText(!waves.isFinished()
                ? "CLIC GAUCHE: ATTAQUER / COUPER   E: INTERAGIR\n"
                        + "SHIFT: COURIR   B: CONSTRUIRE   I: INVENTAIRE\n"
                        + "+/-: ZOOM   ECHAP: MENU\n"
                        + "CIBLE: " + interactions.getNearestTarget(player)
                        + "   " + interactions.getMessage()
                : "R: RECOMMENCER   ECHAP: MENU");
        hud.setVisible(mode == Mode.GAME);
        buildMenu.setVisible(mode == Mode.BUILD);
        inventoryView.setVisible(mode == Mode.INVENTORY);
        pauseMenu.setVisible(mode == Mode.PAUSE);
        inventoryView.refresh();
        buildMenu.refresh();
    }

    private void updateGameStateText() {
        if (waves.isVictory()) {
            gameStateLabel.setText("VICTOIRE\nLA BASE A SURVECU");
        } else if (waves.isFinished()) {
            gameStateLabel.setText("VOUS ETES MORT\nLA BASE EST PERDUE");
        } else if (waves.isPreparing()) {
            gameStateLabel.setText(
                    "PREPARATION\nVAGUE " + waves.getWaveNumber()
                            + " DANS " + waves.getSecondsLeft() + " S"
            );
        } else {
            gameStateLabel.setText("");
        }
    }

    private void updateCamera() {
        float halfWidth = camera.viewportWidth * camera.zoom / 2f;
        float halfHeight = camera.viewportHeight * camera.zoom / 2f;
        float cameraX = map.getWidth() <= halfWidth * 2f
                ? map.getWidth() / 2f
                : MathUtils.clamp(player.getCenterX(), halfWidth, map.getWidth() - halfWidth);
        float cameraY = map.getHeight() <= halfHeight * 2f
                ? map.getHeight() / 2f
                : MathUtils.clamp(player.getCenterY(), halfHeight, map.getHeight() - halfHeight);
        camera.position.set(cameraX, cameraY, 0f);
        camera.update();
    }

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height, false);
        super.resize(width, height);
    }

    @Override
    protected InputProcessor inputProcessor() {
        return input;
    }

    private boolean justPressed(int... keys) {
        for (int key : keys) {
            if (Gdx.input.isKeyJustPressed(key)) return true;
        }
        return false;
    }

    @Override
    public void dispose() {
        construction.dispose();
        zombies.dispose();
        trees.dispose();
        player.dispose();
        map.dispose();
        batch.dispose();
        super.dispose();
    }

    private enum Mode {
        GAME,
        BUILD,
        INVENTORY,
        PAUSE
    }
}
