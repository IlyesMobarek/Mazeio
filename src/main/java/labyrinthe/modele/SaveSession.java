package labyrinthe.modele;

public class SaveSession {

    private static Save activeSave;
    private static PlayConfig activeConfig;
    private static int activeSlotIndex = -1; // 1..5
    private static int labyrinthFinished = 0;


    public static void set(Save save, int slotIndex) { activeSave = save; activeSlotIndex = slotIndex; }
    public static Save get() { return activeSave; }
    public static int getSlotIndex() { return activeSlotIndex; }

    //methode pour modifier la disposition du labyrinthe
    public static void setConfig(PlayConfig cfg) { activeConfig = cfg; }
    public static PlayConfig getConfig() { return activeConfig; }

    // Endless stats
    public static void incrementLabyrinthFinished() { labyrinthFinished++; }
    public static int getLabyrinthFinished() { return labyrinthFinished; }
}


