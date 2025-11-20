package labyrinthe.vue;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import labyrinthe.modele.ResourceUtils;

/**
 * petit utilitaire pour éviter de dupliquer le code des views
 */
public final class ViewUtils {
    private ViewUtils() {}

    public static ImageView makeBackground(Region container, String imagePath) {
        Image bg = new Image(ResourceUtils.must(imagePath).toExternalForm(), false);
        ImageView bgView = new ImageView(bg);
        bgView.setPreserveRatio(false);
        bgView.setSmooth(true);
        bgView.fitWidthProperty().bind(container.widthProperty());
        bgView.fitHeightProperty().bind(container.heightProperty());
        return bgView;
    }

    public static HBox createLogoBar(String imagePath) {
        Image logoImg = new Image(ResourceUtils.must(imagePath).toExternalForm(), 300, 120, true, true);
        ImageView logoTop = new ImageView(logoImg);
        logoTop.setPreserveRatio(true);
        HBox logoBar = new HBox(logoTop);
        logoBar.setAlignment(Pos.TOP_CENTER);
        logoBar.setPadding(new Insets(20, 20, 0, 20));
        return logoBar;
    }

    public static void addStylesheets(Parent root, String... cssPaths) {
        if (root == null || cssPaths == null) return;
        for (String p : cssPaths) {
            try {
                root.getStylesheets().add(ResourceUtils.must(p).toExternalForm());
            } catch (Exception ignored) {
            }
        }
    }
}


