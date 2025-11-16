package labyrinthe.modele;

public class SaveSession {

    private static Save activeSave;
    private static PlayConfig activeConfig;
    private static int activeSlotIndex = -1; // 1..5
    private static SaveManager activeManager = new SaveManager();
    private static GameProgressMode progressMode = GameProgressMode.PROGRESSION;


    public static void set(Save save, int slotIndex) {
        set(save, slotIndex, new SaveManager(), GameProgressMode.PROGRESSION);
    }
    public static void set(Save save, int slotIndex, SaveManager manager, GameProgressMode mode) {
        activeSave = save;
        activeSlotIndex = slotIndex;
        activeManager = manager;
        progressMode = mode;
    }
    public static Save get() { return activeSave; }
    public static int getSlotIndex() { return activeSlotIndex; }
    public static SaveManager getManager() { return activeManager; }
    public static GameProgressMode getProgressMode() { return progressMode; }

    //methode pour modifier la disposition du labyrinthe
    public static void setConfig(PlayConfig cfg) { activeConfig = cfg; }
    public static PlayConfig getConfig() { return activeConfig; }
}

