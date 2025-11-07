package labyrinthe.controlleur;

import javafx.scene.input.KeyEvent;
import labyrinthe.vue.WorldSelectView;

/** Thin controller for WorldSelectView. */
public class WorldSelectController implements KeyControlleur{
    private final WorldSelectView view;

    public WorldSelectController(WorldSelectView view) {
        this.view = view;
    }

    public void onMouseClicked() { view.requestFocus(); }

    public void onKeyPressed(KeyEvent e) { view.handleKey(e); }

    public void onSelectWorld(int idx) { view.setSelectedWorld(idx); }

    public void onMove(int dir) { view.move(dir); }

    public void onConfirm() { view.confirm(); }

    public void onBack() { view.backToSaves(); }
}
