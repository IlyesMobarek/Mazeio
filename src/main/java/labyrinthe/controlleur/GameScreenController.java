package labyrinthe.controlleur;

import javafx.scene.input.KeyEvent;
import labyrinthe.vue.GameScreen;

public class GameScreenController implements KeyControlleur{
    private final GameScreen view;
    private final GameController gameController; // model controller

    public GameScreenController(GameScreen view, GameController gameController) {
        this.view = view;
        this.gameController = gameController;
    }

    public void onGenerate() { view.generateMaze(); }

    public void onKeyPressed(KeyEvent e) { view.onKey(e); }
}
