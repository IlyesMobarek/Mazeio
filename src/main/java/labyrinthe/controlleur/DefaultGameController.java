
package labyrinthe.controlleur;

import labyrinthe.modele.*;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Implémentation par défaut partagée par les modes libre, progression et parent.
 * Elle détient le {@link Game} actif, applique les commandes de déplacement et notifie les observateurs.
 */
public class DefaultGameController implements GameController {

    private Game game;
    private final List<GameObserver> observers = new CopyOnWriteArrayList<>();
    private boolean estLibre = true;
    private final MazeBuilder mazeBuilder;
    private final GameSessionContext sessionContext;
    /**
     * Crée un contrôleur utilisant les implémentations par défaut.
     */
    public DefaultGameController() {
        this(new DefaultMazeBuilder(), new StaticGameSessionContext());
    }

    /**
     * @param builder stratégie de construction des labyrinthes
     */
    public DefaultGameController(MazeBuilder builder) {
        this(builder, new StaticGameSessionContext());
    }

    /**
     * @param builder stratégie de construction des labyrinthes
     * @param context contexte de session (sauvegardes/config)
     */
    public DefaultGameController(MazeBuilder builder, GameSessionContext context) {
        this.mazeBuilder = builder == null ? new DefaultMazeBuilder() : builder;
        this.sessionContext = context == null ? new StaticGameSessionContext() : context;
    }

    /** {@inheritDoc} */
    @Override
    public void setGame(Game game) {
        this.game = game;
    }

    /** {@inheritDoc} */
    @Override
    public Game getGame() {
        return game;
    }

    /** {@inheritDoc} */
    @Override
    public boolean moveUp()  { return move(0, -1); }
    /** {@inheritDoc} */
    @Override
    public boolean moveDown(){ return move(0,  1); }
    /** {@inheritDoc} */
    @Override
    public boolean moveLeft(){ return move(-1, 0); }
    /** {@inheritDoc} */
    @Override
    public boolean moveRight(){return move(1,  0); }

    private boolean move(int dx, int dy) {
        if (game == null) return false;
        if (game instanceof MemoryGame mg) {
            // Forcer la mise à jour de l'état mémoire (évite la dépendance aux seuls rafraîchissements UI)
            try { mg.getFormattedTime(); } catch (Exception ignored) {}
            if (mg.isLost()) return false; // On ne bouge plus si perdu
            if (mg.isMemorizing()) return false; // On ne bouge pas pendant la mémorisation
        }
        Player p = game.getPlayer();
        Maze maze = game.getMaze();

        boolean moved = p.move(dx, dy, maze);

        // Récupérer ParentGame si présent
        ParentGame gp = (game instanceof ParentGame) ? (ParentGame) game : null;
        boolean hasReachedChild = gp != null && p.getPosition().equals(gp.getEnfantPosition());

        // MODE PARENT : déplacer l'enfant uniquement si le parent s'est VRAIMENT déplacé
        // (ne pas bouger le bébé si le parent a tenté de traverser un mur sans bouger)
        if (moved && game.isModeParent() && gp != null && !hasReachedChild) {
            gp.moveEnfant();
        }

        // Toujours notifier les vues (pour mise à jour de l'enfant / tentative de déplacement)
        notifyPlayerMoved();

        // Vérifications de victoire
        if (moved) {
            // Victoire mode standard 
            if (game.isModeStandard() && p.getPosition().equals(maze.getExit())) {
                if (game instanceof MemoryGame mg) {
                    if (!mg.isMemorizing() && !mg.isLost()) {
                        handleGameWon();
                    }
                } else {
                    handleGameWon();
                }
            }

            // Victoire mode parent : le joueur atteint l'enfant
            if (hasReachedChild || (game.isModeParent() && gp != null && p.getPosition().equals(gp.getEnfantPosition()))) {
                handleGameWon();
            }
        }

        return moved;
    }


    /**
     * {@inheritDoc}
     */
    @Override
    public void addObserver(GameObserver observer) {
        if (observer != null && !observers.contains(observer))
            observers.add(observer);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void removeObserver(GameObserver observer) {
        observers.remove(observer);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void setModeLibre(boolean estLibre) {
        this.estLibre = estLibre;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void generateGame(int width, int height, int wallPercent) {

        PlayConfig cfg = sessionContext.getConfig();
        int w = width, h = height, pct = wallPercent;

        if (!estLibre && cfg != null) {
            w = cfg.width;
            h = cfg.height;
            pct = cfg.wallPercent;
        }

        PlayConfig effective = (cfg != null
                ? cfg
                : new PlayConfig(0, "free", w, h, pct, 3));

        Maze maze = mazeBuilder.build(effective);

        Player player = new Player("Player1", maze.getEntry());

        Game newGame = new StandardGame(player, maze);

        this.game = newGame;

        game.setStep(effective.stageStep);

        notifyGameCreated(game);
        game.startTimer();
    }
    /**
     * Génère une partie parent avec quelques paramètres simples.
     * @param width largeur souhaitée
     * @param height hauteur souhaitée
     * @param wallPercent pourcentage de murs (legacy, conservé pour compatibilité)
     */
    public void generateParentGame(int width, int height, int wallPercent) {
        PlayConfig cfg = new PlayConfig(
                0,
                "parent",
                width,
                height,
                PlayConfig.MazeType.PERFECT,
                wallPercent,
                null,
                3,
                null
        );
        generateParentGame(cfg);
    }
    /**
     * Génère une partie parent à partir d'une configuration complète (mode père/mère).
     * @param cfg configuration de jeu (taille, difficulté, etc.)
     */
    public void generateParentGame(PlayConfig cfg) {
        PlayConfig effective;
        if (cfg == null) {
            effective = new PlayConfig(0, "parent", 15, 15, PlayConfig.MazeType.PERFECT, 30, null, 3, null);
        } else if (cfg.mazeType != PlayConfig.MazeType.PERFECT) {
            effective = new PlayConfig(
                    cfg.worldIndex,
                    cfg.difficulty,
                    cfg.width,
                    cfg.height,
                    PlayConfig.MazeType.PERFECT,
                    cfg.wallPercent,
                    cfg.minDistance,
                    cfg.stageStep,
                    cfg.visionRadius
            );
        } else {
            effective = cfg;
        }

        Maze baseMaze = mazeBuilder.build(effective);

        MazeParent maze = new MazeParent(baseMaze);
        Player parent = new Player("Parent", maze.getEntry());
        ParentGame parentGame = new ParentGame(maze, parent, sessionContext.isParentMotherMode());

        // L'enfant commence à la sortie
        parentGame.setEnfantPosition(maze.getExit());

        this.game = parentGame;
        game.setStep(effective.stageStep);

        notifyGameCreated(game);
        game.startTimer();
    }

    public void generateMemoryGame() {
        PlayConfig cfg = new PlayConfig(
                0, "memory", 21, 21,
                PlayConfig.MazeType.PERFECT, 0, 15,
                3, // Etape 3 (Vue locale par défaut)
                2  // Rayon de vision réduit pour augmenter la difficulté
        );

        Maze maze = mazeBuilder.build(cfg);
        Player player = new Player("MemoryPlayer", maze.getEntry());

        this.game = new MemoryGame(player, maze);
        this.game.setStep(cfg.stageStep); // Important pour l'affichage initial

        notifyGameCreated(game);
        game.startTimer();
    }


    /** {@inheritDoc} */
    @Override
    public void shutdown() {
    }

    private void handleGameWon() {

        game.stopTimer();

        if (!estLibre) {
            PlayConfig cfgDone = sessionContext.getConfig();
            Save active = sessionContext.getActiveSave();

            if (cfgDone != null && active != null) {
                if (game != null && game.isModeParent()) {
                    if (game.isMotherMode()) {
                        active.incrementMotherRescue(cfgDone.worldIndex);
                    } else {
                        active.recordParentCompletion(
                                cfgDone.worldIndex,
                                cfgDone.difficulty,
                                game.getElapsedSeconds()
                        );
                    }
                } else {
                    active.recordCompletion(
                            cfgDone.worldIndex,
                            cfgDone.difficulty,
                            game.getElapsedSeconds(),
                            null
                    );
                }
                try {
                    SaveManager manager = sessionContext.getSaveManager();
                    manager.saveSlot(
                            sessionContext.getSlotIndex(),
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
