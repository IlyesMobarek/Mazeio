package labyrinthe.modele;

/**
 * Garde en mémoire la sauvegarde et la configuration “actives” pendant que le jeu tourne.<br>
 * C’est comme un petit casier partagé où les écrans vont lire/écrire la sauvegarde choisie,
 * le slot utilisé, et la config de la partie (taille, difficulté, etc.).
 */
public class SaveSession {

    /** la sauvegarde actuellement choisie dans les menus (peut être {@code null}) */
    private static Save activeSave;
    /** la configuration de jeu courante (monde, difficulté, taille, etc.) (peut être {@code null}) */
    private static PlayConfig activeConfig;
    /** le numéro du slot actif (de {@code 1} à {@code 5}), ou {@code -1} si aucun choisi */
    private static int activeSlotIndex = -1; // 1..5

    /**
     * Définit la sauvegarde et le slot actifs.<br>
     * Appelé après que le joueur a choisi un slot.
     *
     * @param save la sauvegarde sélectionnée (peut être {@code null} pour vider)
     * @param slotIndex numéro du slot utilisé (ex: {@code 1}), ou {@code -1} pour “aucun”
     */
    public static void set(Save save, int slotIndex) { activeSave = save; activeSlotIndex = slotIndex; }

    /**
     * Donne la sauvegarde active.
     *
     * @return la {@link Save} active, ou {@code null} si rien n’a été choisi
     */
    public static Save get() { return activeSave; }

    /**
     * Donne le numéro du slot actif.
     *
     * @return index du slot entre {@code 1} et {@code 5}, ou {@code -1} si aucun
     */
    public static int getSlotIndex() { return activeSlotIndex; }

    /**
     * Définit la configuration de jeu active (monde, difficulté, taille, pourcentage de murs, étape d’affichage).<br>
     * Appelé quand on lance une partie depuis les écrans de sélection.
     *
     * @param cfg la configuration à utiliser (peut être {@code null} pour vider)
     */
    public static void setConfig(PlayConfig cfg) { activeConfig = cfg; }

    /**
     * Donne la configuration de jeu active.
     *
     * @return la {@link PlayConfig} actuelle, ou {@code null} si aucune
     */
    public static PlayConfig getConfig() { return activeConfig; }
}
