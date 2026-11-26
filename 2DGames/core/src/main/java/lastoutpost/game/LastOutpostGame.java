package lastoutpost.game;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Screen;
import lastoutpost.ui.GameScreen;
import lastoutpost.ui.MainMenuScreen;

/** Point d'entrée commun du jeu Last Outpost. */
public final class LastOutpostGame extends Game {

    @Override
    public void create() {
        showMainMenu();
    }

    /** Affiche le menu principal. */
    public void showMainMenu() {
        changeScreen(new MainMenuScreen(this));
    }

    /** Démarre l'écran de jeu temporaire. */
    public void showGame() {
        changeScreen(new GameScreen(this));
    }

    private void changeScreen(Screen nextScreen) {
        Screen previousScreen = getScreen();
        setScreen(nextScreen);

        if (previousScreen != null) {
            previousScreen.dispose();
        }
    }

    @Override
    public void dispose() {
        Screen currentScreen = getScreen();
        super.dispose();

        if (currentScreen != null) {
            currentScreen.dispose();
        }
    }
    
}
