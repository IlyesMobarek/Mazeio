package labyrinthe.controlleur;

import labyrinthe.modele.Game;

/**
 * Point d'entrée utilisé par la couche UI pour piloter une instance de {@link Game}.
 * Les implémentations transmettent les entrées joueur au modèle puis notifient les {@link GameObserver}.
 */
public interface GameController {
    /**
     * Remplace la partie courante par une nouvelle instance.
     * @param game {@link Game} à activer
     */
    void setGame(Game game);

    /**
     * @return le {@link Game} actuellement piloté
     */
    Game getGame();

    /**
     * Tente de déplacer le joueur vers le haut.
     * @return {@code true} si le modèle accepte le mouvement
     */
    boolean moveUp();

    /**
     * Tente de déplacer le joueur vers le bas.
     * @return {@code true} si le mouvement est accepté
     */
    boolean moveDown();

    /**
     * Tente de déplacer le joueur vers la gauche.
     * @return {@code true} si le mouvement est accepté
     */
    boolean moveLeft();

    /**
     * Tente de déplacer le joueur vers la droite.
     * @return {@code true} si le mouvement est accepté
     */
    boolean moveRight();

    /**
     * Ajoute un observateur écoutant le cycle de vie du jeu.
     * @param observer listener à enregistrer
     */
    void addObserver(GameObserver observer);

    /**
     * Retire un observateur préalablement enregistré.
     * @param observer listener à retirer
     */
    void removeObserver(GameObserver observer);

    /**
     * Définit si les parties générées suivent le mode libre ou la progression sauvegardée.
     * @param estLibre {@code true} pour le mode libre
     */
    void setModeLibre(boolean estLibre);

    /**
     * Génère une partie standard avec les paramètres fournis.
     */
    void generateGame(int width, int height, int wallPercent);

    /**
     * Libère les ressources détenues par le contrôleur (timer, threads…).
     */
    void shutdown();
}
