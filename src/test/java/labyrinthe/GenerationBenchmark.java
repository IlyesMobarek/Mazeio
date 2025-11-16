package labyrinthe;

import labyrinthe.modele.MazeGeneratorFactory;
import labyrinthe.modele.MazeGeneratorStrategy;
import labyrinthe.modele.PlayConfig;

/**
 * Classe de benchmark pour mesurer les temps de génération des labyrinthes.
 * Lancez la méthode main() et copiez-collez les résultats de la console
 * dans votre rapport (Section 4: Efficacité).
 */
public class GenerationBenchmark {

    public static void main(String[] args) {
        System.out.println("Début du benchmark de génération de labyrinthes...");

        System.out.println("Phase de chauffe (warm-up) en cours...");
        try {
            PlayConfig warmupCfg = new PlayConfig(0, "warmup", 10, 10, PlayConfig.MazeType.PERFECT, 0, 5, 0, null);
            MazeGeneratorStrategy warmupStrategy = MazeGeneratorFactory.forConfig(warmupCfg);
            for (int i = 0; i < 20; i++) {
                warmupStrategy.generate(warmupCfg);
            }
        } catch (Exception e) {
            System.out.println("Erreur durant le warm-up: " + e.getMessage());
        }
        System.out.println("Phase de chauffe terminée.");

        benchmarkRandomMazes();
        benchmarkPerfectMazes();

        System.out.println("\nBenchmark terminé.");
    }

    /**
     * Benchmark pour les labyrinthes aléatoires (Section 4, partie 1).
     */
    public static void benchmarkRandomMazes() {
        System.out.println("\n--- Benchmark: Labyrinthes Aléatoires (% Murs) ---");
        // n, n*2 avec 20%, 30%, 50%
        int[] sizes = {10, 50, 100, 200};
        int[] pcts = {20, 30, 50};

        System.out.printf("| %-18s | %-12s | %-12s | %-12s |%n", "Taille (n x 2n)", "20% Murs (ms)", "30% Murs (ms)", "50% Murs (ms)");
        System.out.println(String.format("+%s+%s+%s+%s+", "-".repeat(20), "-".repeat(14), "-".repeat(14), "-".repeat(14)));

        for (int n : sizes) {
            int width = n;
            int height = n * 2;
            System.out.printf("| %-18s ", String.format("(%d x %d)", width, height));

            for (int pct : pcts) {
                try {
                    PlayConfig cfg = new PlayConfig(0, "benchmark", width, height, pct, 0);
                    MazeGeneratorStrategy strategy = MazeGeneratorFactory.forConfig(cfg);

                    long startTime = System.nanoTime();
                    strategy.generate(cfg);
                    long endTime = System.nanoTime();
                    long durationMs = (endTime - startTime) / 1_000_000;

                    System.out.printf("| %-12d ", durationMs);
                } catch (Exception e) {
                    System.out.printf("| %-12s ", "ERREUR");
                }
            }
            System.out.printf("|%n");
        }
    }

    /**
     * Benchmark pour les labyrinthes parfaits (Section 4, partie 2).
     */
    public static void benchmarkPerfectMazes() {
        System.out.println("\n--- Benchmark: Labyrinthes Parfaits (Distance Min) ---");
        // n, n*2 avec distance n
        int[] sizes = {10, 50, 100, 200};

        // En-tête du tableau
        System.out.printf("| %-18s | %-15s | %-12s |%n", "Taille (n x 2n)", "Distance (n)", "Temps (ms)");
        System.out.println(String.format("+%s+%s+%s+", "-".repeat(20), "-".repeat(17), "-".repeat(14)));

        for (int n : sizes) {
            int width = n;
            int height = n * 2;
            int distance = n;

            try {
                PlayConfig cfg = new PlayConfig(0, "benchmark", width, height, PlayConfig.MazeType.PERFECT, 0, distance, 0, null);
                MazeGeneratorStrategy strategy = MazeGeneratorFactory.forConfig(cfg);

                long startTime = System.nanoTime();
                strategy.generate(cfg);
                long endTime = System.nanoTime();
                long durationMs = (endTime - startTime) / 1_000_000;

                System.out.printf("| %-18s | %-15d | %-12d |%n", String.format("(%d x %d)", width, height), distance, durationMs);
            } catch (Exception e) {
                System.out.printf("| %-18s | %-15d | %-12s |%n", String.format("(%d x %d)", width, height), distance, "ERREUR");
            }
        }
    }
}


