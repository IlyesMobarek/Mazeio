package labyrinthe.controlleur;

import labyrinthe.modele.Game;
import labyrinthe.modele.Player;
import labyrinthe.modele.Maze;
import labyrinthe.modele.Save;
import labyrinthe.modele.SaveManager;
import labyrinthe.modele.SaveSession;
import labyrinthe.modele.PlayConfig;
import labyrinthe.modele.MazeGeneratorFactory;
import labyrinthe.modele.MazeGeneratorStrategy;
import javafx.scene.control.Alert;
import javafx.stage.Stage;

public class DefaultGameController implements GameController {
    private Game game;
    private final java.util.List<GameObserver> observers = new java.util.concurrent.CopyOnWriteArrayList<>();
    private boolean estLibre = true;

    @Override
    public void setGame(Game game) { this.game = game; }

    @Override
    public Game getGame() { return game; }

    @Override
    public boolean moveUp() { return move(0, -1); }

    @Override
    public boolean moveDown() { return move(0, 1); }

    @Override
    public boolean moveLeft() { return move(-1, 0); }

    @Override
    public boolean moveRight() { return move(1, 0); }

    private boolean move(int dx, int dy) {
        if (game == null) return false;
        Player p = game.getPlayer();
        boolean moved = p.move(dx, dy, game.getMaze());
        if (moved) {
            notifyPlayerMoved();
            if (p.getPosition().equals(game.getMaze().getExit())) {
                handleGameWon();
            }
        }
        return moved;
    }

    @Override
    public void addObserver(GameObserver observer) {
        if (observer == null) return;
        // Prevent duplicate observers: adding the same observer multiple times
        // (for example when views are recreated) would cause duplicate callbacks
        // and duplicate UI effects. Ensure observer list contains unique entries.
        if (!observers.contains(observer)) observers.add(observer);
    }

    @Override
    public void removeObserver(GameObserver observer) { observers.remove(observer); }

    @Override
    public void setModeLibre(boolean estLibre) { this.estLibre = estLibre; }

    @Override
    public void generateGame(int width, int height, int wallPercent) {
        PlayConfig cfg = SaveSession.getConfig();
        int w = width, h = height, pct = wallPercent;
        if (!estLibre && cfg != null) {
            w = cfg.width; h = cfg.height; pct = cfg.wallPercent;
        }
        // Construire une PlayConfig cohérente pour la génération
        PlayConfig effective = (cfg != null ? cfg : new PlayConfig(0, "free", w, h, pct, 3));
        // Sélectionner la stratégie via fabrique (DIP/OCP)
        MazeGeneratorStrategy strategy = MazeGeneratorFactory.forConfig(effective);
        Maze maze = strategy.generate(effective);
        Player player = new Player("Player1", maze.getEntry());
        this.game = new Game(player, maze);
        if (cfg != null) game.setStep(cfg.stageStep);
        notifyGameCreated(game);
        game.startTimer();
    }

    @Override
    public void shutdown() {
        // future cleanup
    }

    private void handleGameWon() {
        game.stopTimer();
        // First update model / save progress so that observer errors don't prevent saving
        if (!estLibre) {
            PlayConfig cfgDone = SaveSession.getConfig();
            Save active = SaveSession.get();
            if (cfgDone != null && active != null) {
                active.recordCompletion(cfgDone.worldIndex, cfgDone.difficulty, game.getElapsedSeconds(), null);
                try { new SaveManager().saveSlot(SaveSession.getSlotIndex(), active); } catch (Exception e) {
                    // Log exception to aid debugging
                    e.printStackTrace();
                }
            }
        }

        // Notify views after model updated
        try {
            notifyGameWon(game);
        } catch (Exception e) {
            // Ensure observer exceptions don't break the controller flow
            e.printStackTrace();
        }
    }

    private void notifyPlayerMoved() { for (GameObserver o : observers) o.onPlayerMoved(game); }
    private void notifyGameCreated(Game g) { for (GameObserver o : observers) o.onGameCreated(g); }
    private void notifyGameWon(Game g) { for (GameObserver o : observers) o.onGameWon(g); }
}


