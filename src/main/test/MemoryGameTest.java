package labyrinthe;

import labyrinthe.modele.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MemoryGameTest {

    /**
     * Sous-classe "Stub" pour manipuler le temps protégé sans casser l'encapsulation du code source.
     */
    private static class TestableMemoryGame extends MemoryGame {
        public TestableMemoryGame(Player player, Maze maze) {
            super(player, maze);
        }

        // Permet de simuler le passage du temps instantanément
        public void setTime(int seconds) {
            this.elapsedSeconds = seconds;
        }
    }

    private TestableMemoryGame game;

    @BeforeEach
    void setup() {
        // On génère un labyrinthe bidon juste pour initialiser le jeu
        MazeGenerator gen = new MazeGenerator();
        Maze maze = gen.generate(10, 10, 0);
        Player player = new Player("Test", maze.getEntry());

        game = new TestableMemoryGame(player, maze);
    }

    @Test
    @DisplayName("0s à 14s : Phase de Mémorisation")
    void should_be_memorizing_at_start() {
        game.setTime(0);
        String text = game.getFormattedTime();

        assertTrue(game.isMemorizing(), "Doit être en phase mémorisation au début");
        assertFalse(game.isLost(), "Ne doit pas être perdu");
        assertTrue(text.contains("MÉMORISEZ"), "Le texte doit indiquer la mémorisation");

        // Limite haute de la mémorisation
        game.setTime(14);
        assertTrue(game.isMemorizing(), "Doit encore mémoriser à 14s");
    }

    @Test
    @DisplayName("15s à 54s : Phase de Jeu (Recherche)")
    void should_switch_to_playing_phase() {
        // 15 secondes (MEMO_TIME)
        game.setTime(15);
        String text = game.getFormattedTime();

        assertFalse(game.isMemorizing(), "La mémorisation doit s'arrêter à 15s");
        assertFalse(game.isLost(), "La partie n'est pas encore perdue");
        assertTrue(text.contains("TEMPS RESTANT") || text.contains("TROUVEZ"), "Le texte doit changer");

        // Milieu de partie
        game.setTime(30);
        assertFalse(game.isMemorizing());
        assertFalse(game.isLost());
    }

    @Test
    @DisplayName("55s+ : Défaite (Temps écoulé)")
    void should_lose_after_time_limit() {
        // Limite : 15s (Memo) + 40s (Jeu) = 55s total

        // Juste avant la fin
        game.setTime(54);
        game.getFormattedTime(); // Met à jour l'état
        assertTrue(game.isLost(), "Pas encore perdu à 54s");

        // Pile à la fin ou après
        game.setTime(55);
        String text = game.getFormattedTime(); // C'est ici que lost passe à true

        assertTrue(game.isLost(), "Le jeu doit être marqué perdu à 55s");
        assertTrue(text.contains("ÉCOULÉ") || text.contains("PERDU"), "Message de défaite attendu");
        assertTrue(game.isFinished(), "Le jeu doit être stoppé");
    }
}