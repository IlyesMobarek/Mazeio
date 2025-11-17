package labyrinthe.controlleur;

import javafx.scene.input.KeyEvent;
import labyrinthe.vue.WorldSelectView;

/**
 * Contrôleur léger pour {@link WorldSelectView}.
 */
public class WorldSelectController implements KeyControlleur{
    private final WorldSelectView view;

    /** @param view vue gérant la logique de navigation */
    public WorldSelectController(WorldSelectView view) {
        this.view = view;
    }

    /** Garantit que le focus clavier reste sur la vue. */
    public void onMouseClicked() { view.requestFocus(); }

    /** Transmet les touches fléchées/Entrée à la vue. */
    public void onKeyPressed(KeyEvent e) { view.handleKey(e); }

    /** Sélectionne directement un monde lorsqu'une tuile est cliquée. */
    public void onSelectWorld(int idx) { view.setSelectedWorld(idx); }

    /** Se déplace dans la rangée. */
    public void onMove(int dir) { view.move(dir); }

    /** Valide le choix courant. */
    public void onConfirm() { view.confirm(); }

    /** Retourne à l'écran des slots de sauvegarde. */
    public void onBack() { view.backToSaves(); }
}
