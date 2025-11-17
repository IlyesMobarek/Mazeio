package labyrinthe.controlleur;
import labyrinthe.modele.Game;

/**
 * Point d'accroche permettant aux vues de réagir aux événements déclenchés par un {@link GameController}.
 * Les implémentations rafraîchissent généralement l'interface dès que le modèle émet une notification.
 */
public interface GameObserver {

    /**
     * Appelé juste après la création d'un nouveau {@link Game} prêt à être affiché.
     * @param game instance concrète ou objet de contexte fourni par le contrôleur
     */
    default void onGameCreated(Object game) {}

    /**
     * Déclenché après chaque tentative de mouvement du joueur (même si le déplacement échoue) pour garder la vue synchronisée.
     * @param game instance contenant l'état le plus récent
     */
    default void onPlayerMoved(Object game) {}

    /**
     * Notifie les observateurs que la partie est terminée avec succès.
     * @param game instance décrivant l'état final
     */
    default void onGameWon(Object game) {}
}


