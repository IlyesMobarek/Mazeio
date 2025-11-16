
package labyrinthe.controlleur;

import labyrinthe.modele.*;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class DefaultGameController implements GameController {

    private Game game;
    private final List<GameObserver> observers = new CopyOnWriteArrayList<>();
    private boolean estLibre = true;

    @Override
    public void setGame(Game game) {
        this.game = game;
    }

    @Override
    public Game getGame() {
        return game;
    }

    @Override
    public boolean moveUp()  { return move(0, -1); }
    @Override
    public boolean moveDown(){ return move(0,  1); }
    @Override
    public boolean moveLeft(){ return move(-1, 0); }
    @Override
    public boolean moveRight(){return move(1,  0); }

    private boolean move(int dx, int dy) {
        if (game == null) return false;

        Player p = game.getPlayer();
        Maze maze = game.getMaze();

        boolean moved = p.move(dx, dy, maze);

        // Récupérer GameParent si présent
        GameParent gp = (game instanceof GameParent) ? (GameParent) game : null;
        boolean hasReachedChild = gp != null && p.getPosition().equals(gp.getEnfantPosition());

        // MODE PARENT : déplacer l'enfant uniquement si le parent ne l'a pas rejoint
        if (game.isModeParent() && gp != null && !hasReachedChild) {
            gp.moveEnfant();
        }

        // Toujours notifier les vues (pour mise à jour de l'enfant / tentative de déplacement)
        notifyPlayerMoved();

        // Vérifications de victoire
        if (moved) {
            // Victoire mode standard
            if (game.isModeStandard() && p.getPosition().equals(maze.getExit())) {
                handleGameWon();
            }
        }

        // Victoire mode parent : le joueur atteint l'enfant
        if (hasReachedChild || (game.isModeParent() && gp != null && p.getPosition().equals(gp.getEnfantPosition()))) {
            handleGameWon();
        }

        return moved;
    }


    @Override
    public void addObserver(GameObserver observer) {
        if (observer != null && !observers.contains(observer))
            observers.add(observer);
    }

    @Override
    public void removeObserver(GameObserver observer) {
        observers.remove(observer);
    }

    @Override
    public void setModeLibre(boolean estLibre) {
        this.estLibre = estLibre;
    }

    @Override
    public void generateGame(int width, int height, int wallPercent) {

        PlayConfig cfg = SaveSession.getConfig();
        int w = width, h = height, pct = wallPercent;

        if (!estLibre && cfg != null) {
            w = cfg.width;
            h = cfg.height;
            pct = cfg.wallPercent;
        }

        PlayConfig effective = (cfg != null
                ? cfg
                : new PlayConfig(0, "free", w, h, pct, 3));

        MazeGeneratorStrategy strategy = MazeGeneratorFactory.forConfig(effective);
        Maze maze = strategy.generate(effective);

        Player player = new Player("Player1", maze.getEntry());

        Game newGame = new StandardGame(player, maze);

        this.game = newGame;

        if (cfg != null) game.setStep(cfg.stageStep);

        notifyGameCreated(game);
        game.startTimer();
    }
    public void generateParentGame(int width, int height, int wallPercent) {
        PlayConfig cfg = new PlayConfig(
                0,
                "parent",
                width,
                height,
                wallPercent,
                3
        );
        generateParentGame(cfg);
    }
    public void generateParentGame(PlayConfig cfg) {
        PlayConfig effective = cfg != null ? cfg : new PlayConfig(0, "parent", 15, 15, 30, 3);

        MazeGeneratorStrategy strategy = MazeGeneratorFactory.forConfig(effective);
        Maze baseMaze = strategy.generate(effective);

        MazeFather maze = new MazeFather(baseMaze);
        Player parent = new Player("Parent", maze.getEntry());
        GameParent parentGame = new GameParent(maze, parent);

        this.game = parentGame;
        game.setStep(effective.stageStep);

        notifyGameCreated(game);
        game.startTimer();
    }


    @Override
    public void shutdown() {
    }

    private void handleGameWon() {

        game.stopTimer();

        if (!estLibre) {
            PlayConfig cfgDone = SaveSession.getConfig();
            Save active = SaveSession.get();

            if (cfgDone != null && active != null) {
                active.recordCompletion(
                        cfgDone.worldIndex,
                        cfgDone.difficulty,
                        game.getElapsedSeconds(),
                        null
                );
                try {
                    SaveManager manager = SaveSession.getManager();
                    if (manager == null) manager = new SaveManager();
                    manager.saveSlot(
                            SaveSession.getSlotIndex(),
                            active
                    );
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }

        notifyGameWon(game);
    }

    private void notifyPlayerMoved(Game g) {
        for (GameObserver o : observers) o.onPlayerMoved(g);
    }
    private void notifyPlayerMoved() {
        notifyPlayerMoved(game);
    }

    private void notifyGameCreated(Game g) {
        for (GameObserver o : observers) o.onGameCreated(g);
    }

    private void notifyGameWon(Game g) {
        for (GameObserver o : observers) o.onGameWon(g);
    }
}
