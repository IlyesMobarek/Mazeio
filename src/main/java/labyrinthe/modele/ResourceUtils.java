package labyrinthe.modele;

import java.net.URL;

/**
 * utilitaire pour charger les ressources
 */
public final class ResourceUtils {

    private ResourceUtils() {}
    public static URL must(String path) {
        URL url = ResourceUtils.class.getResource(path);
        if (url == null) throw new IllegalStateException("Ressource introuvable: " + path);
        return url;
    }
}


