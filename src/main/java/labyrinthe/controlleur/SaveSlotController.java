package labyrinthe.controlleur;

import javafx.scene.input.KeyEvent;
import labyrinthe.vue.SaveSlotView;

/**
 * Thin controller that receives UI events from SaveSlotView and delegates
 * handling. This keeps the event wiring in the controller while the view
 * retains the rendering/layout code.
 */
public class SaveSlotController implements KeyControlleur{

    private final SaveSlotView view;

    public SaveSlotController(SaveSlotView view) {
        this.view = view;
    }

    public void onMouseClicked() {
        // keep view behaviour (request focus)
        view.requestFocus();
    }

    @Override
    public void onKeyPressed(KeyEvent e) {
        view.handleKey(e);
    }
}
