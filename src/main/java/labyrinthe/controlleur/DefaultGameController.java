package labyrinthe.controlleur;

import labyrinthe.modele.*;
import javafx.scene.control.Alert;
import javafx.stage.Stage;

import java.util.Random;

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
            // Si mode 'père cherche enfant', considérer la position de l'enfant comme condition de victoire
            if (game != null && game.isModeChercheEnfant()) {
                Position enfant = game.getMaze().getEnfantPosition();
                if (enfant != null && p.getPosition().equals(enfant)) {
                    handleGameWon();
                }
            } else {
                if (p.getPosition().equals(game.getMaze().getExit())) {
                    handleGameWon();
                }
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
        MazeGenerator gen = new MazeGenerator();
        Maze maze = gen.generate(w, h, pct);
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

    public void initModeChercheEnfant() {
        if (game == null) return;
        Maze maze = game.getMaze();
        Player player = game.getPlayer();
        // Placer l'enfant sur la sortie du labyrinthe
        Position pos = maze.getExit();
        maze.setEnfantPosition(pos);
        // Notifier pour que les vues affichent immédiatement le bébé
        notifyPlayerMoved();
        // Activer le mode
        game.setModeChercheEnfant(true);
        // Si le joueur est déjà sur la case (ex : joueur spawn sur la sortie), déclencher la victoire immédiatement
        if (player.getPosition() != null && player.getPosition().equals(pos)) {
            handleGameWon();
            return;
        }
        // Démarre le timer de déplacement automatique de l'enfant
        game.startEnfantTimer(() -> {
            notifyPlayerMoved();
            // Vérifie la victoire après le déplacement de l'enfant
            if (game.getMaze().getEnfantPosition() != null &&
                player.getPosition().equals(game.getMaze().getEnfantPosition())) {
                handleGameWon();
            }
        });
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
            e.printStackTrace();
        }
    }

    private void notifyPlayerMoved() { for (GameObserver o : observers) o.onPlayerMoved(game); }
    private void notifyGameCreated(Game g) { for (GameObserver o : observers) o.onGameCreated(g); }
    private void notifyGameWon(Game g) { for (GameObserver o : observers) o.onGameWon(g); }
}
