package labyrinthe.modele;

import java.net.URL;

/**
 * Utilities for loading classpath resources with strict existence checks.
 */
public final class ResourceUtils {

    private ResourceUtils() {}

    /**
     * Load a resource from the classpath and fail fast if it does not exist.
     *
     * @param path absolute classpath path, e.g. "/images/logo.png"
     * @return non-null URL
     * @throws IllegalStateException if the resource cannot be found
     */
    public static URL must(String path) {
        URL url = ResourceUtils.class.getResource(path);
        if (url == null) throw new IllegalStateException("Ressource introuvable: " + path);
        return url;
    }
}


