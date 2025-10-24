package labyrinthe.modele;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.util.Duration;

/**
 * Représente une partie.
 * Garde le joueur, le labyrinthe et le temps qui passe.
 * La vue lit ici les infos pour afficher le jeu et le chrono.
 */
public class Game {
    /** Le joueur de la partie. */
    private final Player player;
    /** Le labyrinthe de la partie. */
    private final Maze maze;
    /** Étape de jeu. 1 au début. Peut servir à la vue pour changer l'affichage. */
    private int step = 1;

    /** Temps écoulé en secondes depuis le début. */
    private int elapsedSeconds = 0;
    /** Chronomètre JavaFX qui ajoute 1 seconde à chaque tic. */
    private Timeline timer;
    /** Vrai si la partie est finie. */
    private boolean finished = false;

    /**
     * Crée une nouvelle partie avec un joueur et un labyrinthe.
     *
     * @param player le joueur à utiliser pour cette partie
     * @param maze le labyrinthe à parcourir
     */
    public Game(Player player, Maze maze) {
        this.player = player;
        this.maze = maze;
    }

    /**
     * Donne le joueur de la partie.
     *
     * @return le joueur
     */
    public Player getPlayer() { return player; }

    /**
     * Donne le labyrinthe de la partie.
     *
     * @return le labyrinthe
     */
    public Maze getMaze() { return maze; }

    /**
     * Donne l'étape de jeu courante.
     *
     * @return le numéro d'étape
     */
    public int getStep() { return step; }

    /**
     * Change l'étape de jeu.
     * La vue peut s'en servir pour changer l'affichage.
     *
     * @param step nouvelle étape (par exemple 1, 2, 3)
     */
    public void setStep(int step) { this.step = step; }

    /**
     * Donne le nombre de secondes écoulées depuis le début.
     *
     * @return secondes écoulées
     */
    public int getElapsedSeconds() { return elapsedSeconds; }

    /**
     * Démarre le chronomètre.
     * Le temps repart à zéro. Chaque seconde, on ajoute 1.
     * La vue peut lire getFormattedTime pour l'afficher.
     */
    public void startTimer() {
        elapsedSeconds = 0;
        finished = false;
        if (timer != null) timer.stop();

        timer = new Timeline(
                new KeyFrame(Duration.seconds(1), e -> elapsedSeconds++)
        );
        timer.setCycleCount(Timeline.INDEFINITE);
        timer.play();
    }

    /**
     * Arrête le chronomètre et marque la partie comme finie.
     * Utile quand le joueur atteint la sortie.
     */
    public void stopTimer() {
        finished = true;
        if (timer != null) timer.stop();
    }

    /**
     * Indique si la partie est finie.
     *
     * @return true si la partie est finie, false sinon
     */
    public boolean isFinished() { return finished; }

    /**
     * Donne le temps sous la forme mm:ss.
     * Par exemple 01:05 pour 1 minute et 5 secondes.
     *
     * @return le temps formaté mm:ss
     */
    public String getFormattedTime() {
        int minutes = elapsedSeconds / 60;
        int seconds = elapsedSeconds % 60;
        return String.format("%02d:%02d", minutes, seconds);
    }
}
