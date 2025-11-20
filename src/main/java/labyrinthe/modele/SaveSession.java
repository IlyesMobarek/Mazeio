package labyrinthe.modele;

public class SaveSession {

    private static Save activeSave;
    private static PlayConfig activeConfig;
    private static int activeSlotIndex = -1; // 1..5
    //endless
    private static int labyrinthFinished = 0;
    private static boolean endlessRerollAvailable = true;


    public static void set(Save save, int slotIndex) { activeSave = save; activeSlotIndex = slotIndex; }
    public static Save get() { return activeSave; }
    public static int getSlotIndex() { return activeSlotIndex; }

    //methode pour modifier la disposition du labyrinthe
    public static void setConfig(PlayConfig cfg) { activeConfig = cfg; }
    public static PlayConfig getConfig() { return activeConfig; }

    // Endless stats
    public static void incrementLabyrinthFinished() {
        labyrinthFinished++;
        endlessRerollAvailable = true;
    }

    public static int getLabyrinthFinished() { return labyrinthFinished; }

    public static boolean isEndlessRerollAvailable() { return endlessRerollAvailable; }

    public static void consumeEndlessReroll() { endlessRerollAvailable = false; }
}


