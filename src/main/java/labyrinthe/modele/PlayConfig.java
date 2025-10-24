package labyrinthe.modele;

/**
 * Rassemble les réglages d'une partie.
 * La vue s'en sert pour savoir quelle carte créer et comment l'afficher.
 * Exemple: quel monde, quelle difficulté, quelle taille, combien de murs.
 */
public class PlayConfig {

    /** numéro du monde choisi (1, 2, 3, ...) */
    public final int worldIndex;

    /** difficulté: "easy", "medium" ou "hard" */
    public final String difficulty;

    /** largeur du labyrinthe en cases */
    public final int width;

    /** hauteur du labyrinthe en cases */
    public final int height;

    /** pourcentage de murs dans le labyrinthe (0 à 100) */
    public final int wallPercent;

    /** étape d'affichage/jeu, par exemple 1 à 3 */
    public final int stageStep;

    /**
     * Crée une configuration de partie.
     *
     * @param worldIndex numéro du monde
     * @param difficulty difficulté ("easy", "medium", "hard")
     * @param width largeur du labyrinthe en cases
     * @param height hauteur du labyrinthe en cases
     * @param wallPercent pourcentage de murs (0 à 100)
     * @param stageStep étape d'affichage/jeu (par exemple 1, 2 ou 3)
     */
    public PlayConfig(int worldIndex, String difficulty, int width, int height, int wallPercent, int stageStep) {
        this.worldIndex = worldIndex;
        this.difficulty = difficulty;
        this.width = width;
        this.height = height;
        this.wallPercent = wallPercent;
        this.stageStep = stageStep;
    }
}
