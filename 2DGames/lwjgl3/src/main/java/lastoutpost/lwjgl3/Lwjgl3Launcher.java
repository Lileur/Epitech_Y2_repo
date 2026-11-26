package lastoutpost.lwjgl3;

import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Application;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration;
import lastoutpost.game.LastOutpostGame;

/** Lance la version ordinateur de Last Outpost. */
public final class Lwjgl3Launcher {

    private Lwjgl3Launcher() {
        // Cette classe contient seulement le point d'entrée de l'application.
    }

    /** Démarre le jeu dans une fenêtre LWJGL3. */
    public static void main(String[] args) {
        Lwjgl3ApplicationConfiguration config = new Lwjgl3ApplicationConfiguration();
        config.setTitle("Last Outpost");
        config.setWindowedMode(960, 540);
        config.useVsync(true);
        config.setForegroundFPS(60);

        new Lwjgl3Application(new LastOutpostGame(), config);
    }
}
