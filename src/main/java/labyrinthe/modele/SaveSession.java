package labyrinthe.modele;

public class SaveSession {

    private static Save activeSave;
    private static PlayConfig activeConfig;
    private static int activeSlotIndex = -1; // 1..5
    private static SaveManager activeManager = new SaveManager();
    private static GameProgressMode progressMode = GameProgressMode.PROGRESSION;
    private static boolean parentMotherMode = false;
    // endless
    private static int labyrinthFinished = 0;
    private static boolean endlessRerollAvailable = true;


    public static void set(Save save, int slotIndex) {
        set(save, slotIndex, new SaveManager(), GameProgressMode.PROGRESSION);
    }
    public static void set(Save save, int slotIndex, SaveManager manager, GameProgressMode mode) {
        activeSave = save;
        activeSlotIndex = slotIndex;
        activeManager = manager;
        progressMode = mode;
        if (mode != GameProgressMode.PARENT) {
            parentMotherMode = false;
        }
    }
    public static Save get() { return activeSave; }
    public static int getSlotIndex() { return activeSlotIndex; }
    public static SaveManager getManager() { return activeManager; }
    public static GameProgressMode getProgressMode() { return progressMode; }
    public static void setParentMotherMode(boolean motherMode) { parentMotherMode = motherMode; }
    public static boolean isParentMotherMode() { return parentMotherMode; }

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
