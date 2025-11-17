package labyrinthe.controlleur;

import javafx.scene.input.KeyEvent;
import labyrinthe.vue.SaveSlotView;

/**
 * Contrôleur léger recevant les événements UI de {@link SaveSlotView} pour déléguer la gestion.
 * On garde ainsi le câblage des entrées côté contrôleur tandis que la vue conserve le rendu.
 */
public class SaveSlotController implements KeyControlleur{

    private final SaveSlotView view;

    /** @param view vue des slots déclenchant les événements */
    public SaveSlotController(SaveSlotView view) {
        this.view = view;
    }

    /** Maintient le focus sur la vue lorsqu'on clique. */
    public void onMouseClicked() {
        // keep view behaviour (request focus)
        view.requestFocus();
    }

    @Override
    public void onKeyPressed(KeyEvent e) {
        view.handleKey(e);
    }
}
