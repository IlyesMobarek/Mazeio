package labyrinthe.vue;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.*;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import labyrinthe.modele.Save;

import java.net.URL;

/**
 * Écran où tu choisis le monde à jouer.<br>
 * On voit des cartes de mondes, on bouge avec ← et →, on valide avec Entrée.
 */
public class WorldSelectView extends BorderPane {

    /** la sauvegarde active (on sait quels mondes sont ouverts) */
    private final Save save;
    /** index du monde sélectionné (commence à 1) */
    private int selectedWorld = 1; // 1..N
    /** ligne qui contient les cartes de mondes */
    private final HBox row = new HBox(20);
    /** petit texte d'aide pour les touches */
    private final Label hint = new Label("←/→ pour sélectionner un monde, Entrée pour confirmer, Échap pour retour");

    /**
     * Construit l'écran de choix des mondes.<br>
     * Met le fond, le logo, la ligne des mondes et les raccourcis clavier.
     *
     * @param save la sauvegarde qui dit quels mondes sont débloqués
     */
    public WorldSelectView(Save save) {
        this.save = save;
        setPadding(new Insets(10));

        Image bg = new Image(must("/images/fullground.png").toExternalForm(), false);
        ImageView bgView = new ImageView(bg);
        bgView.setPreserveRatio(false);
        bgView.setSmooth(true);
        bgView.fitWidthProperty().bind(widthProperty());
        bgView.fitHeightProperty().bind(heightProperty());
        getChildren().add(0, bgView);

        Image logoImg = new Image(must("/images/logo.png").toExternalForm(), 300, 120, true, true);
        ImageView logoTop = new ImageView(logoImg);
        logoTop.setPreserveRatio(true);
        HBox logoBar = new HBox(logoTop);
        logoBar.setAlignment(Pos.TOP_CENTER);
        logoBar.setPadding(new Insets(20, 20, 0, 20));

        row.setAlignment(Pos.CENTER);
        BorderPane.setMargin(row, new Insets(20));

        hint.setStyle("-fx-opacity: 0.85;");
        VBox top = new VBox(10, logoBar, hint);
        top.setPadding(new Insets(10, 10, 0, 10));
        setTop(top);

        setCenter(row);
        getStylesheets().add(must("/styles/game.css").toExternalForm());

        refresh();

        setFocusTraversable(true);
        setOnMouseClicked(e -> requestFocus());
        setOnKeyPressed(this::handleKey);
        sceneProperty().addListener((obs, o, n) -> {
            if (n != null) {
                n.addEventFilter(KeyEvent.KEY_PRESSED, this::handleKey);
                javafx.application.Platform.runLater(this::requestFocus);
            }
        });
    }

    /**
     * Gère les touches clavier pour cet écran.<br>
     * Échap = retour • Gauche/Droite = changer de monde • Entrée = confirmer.
     *
     * @param e l'événement clavier
     */
    private void handleKey(KeyEvent e) {
        if (e.getCode() == KeyCode.ESCAPE) { backToSaves(); e.consume(); return; }
        if (e.getCode() == KeyCode.LEFT) { move(-1); e.consume(); return; }
        if (e.getCode() == KeyCode.RIGHT) { move(1); e.consume(); return; }
        if (e.getCode() == KeyCode.ENTER) { confirm(); e.consume(); return; }
    }

    /**
     * Reconstruit la ligne d'affichage des mondes en fonction de la sauvegarde.
     */
    private void refresh() {
        row.getChildren().clear();
        int maxWorld = save.getProgress().size();
        for (int i = 1; i <= maxWorld; i++) {
            final int idx = i;
            Save.WorldProgress wp = save.getProgress().get(i);
            boolean unlocked = wp != null && wp.unlocked;

            VBox node = new VBox(10);
            node.setAlignment(Pos.CENTER);
            node.getStyleClass().add("world-slot");
            node.setPadding(new Insets(18));
            node.setMaxWidth(360);
            node.setPrefHeight(220);

            Label cursor = new Label(selectedWorld == i ? "▼" : " ");
            cursor.setStyle("-fx-font-size: 26px;");

            Label title = new Label(("Monde " + i).toUpperCase());
            title.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");

            ImageView icon = new ImageView(new Image(must("/images/fulllogo.png").toExternalForm(), 80, 80, true, true));
            icon.setPreserveRatio(true);

            HBox badges = new HBox(6,
                    styledBadge("EASY", wp != null && wp.difficulties.get("easy").completed),
                    styledBadge("MEDIUM", wp != null && wp.difficulties.get("medium").completed),
                    styledBadge("HARD", wp != null && wp.difficulties.get("hard").completed)
            );
            badges.setAlignment(Pos.CENTER);

            if (!unlocked) {
                node.setOpacity(0.4);
                title.setText(title.getText() + " 🔒");
            }

            node.getChildren().addAll(cursor, title, icon, badges);
            node.setOnMouseClicked(ev -> { selectedWorld = idx; refresh(); });
            row.getChildren().add(node);
        }
    }

    /**
     * Crée un petit badge texte pour montrer si une difficulté est finie.
     *
     * @param name nom du badge (ex: EASY)
     * @param completed vrai si cette difficulté est finie
     * @return un label stylé pour l'affichage
     */
    private Label styledBadge(String name, boolean completed) {
        Label l = new Label(name);
        l.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;" +
                (completed ? "-fx-text-fill: #3ba55d;" : "-fx-text-fill: white;"));
        return l;
    }

    /**
     * Déplace la sélection d'un pas vers la gauche ou la droite.
     *
     * @param dir -1 pour gauche, +1 pour droite
     */
    private void move(int dir) {
        int maxWorld = save.getProgress().size();
        selectedWorld = Math.max(1, Math.min(maxWorld, selectedWorld + dir));
        refresh();
    }

    /**
     * Valide le monde sélectionné et passe à l'écran de choix de difficulté.<br>
     * Si le monde est verrouillé, on affiche un message d'info.
     */
    private void confirm() {
        Save.WorldProgress wp = save.getProgress().get(selectedWorld);
        if (wp == null || !wp.unlocked) {
            Alert a = new Alert(Alert.AlertType.INFORMATION,
                    "Terminez un niveau du monde précédent pour débloquer.");
            a.setHeaderText("Monde verrouillé");
            a.showAndWait();
            return;
        }
        Stage s = (Stage) getScene().getWindow();
        DifficultySelectView d = new DifficultySelectView(save, selectedWorld);
        Scene sc = new Scene(d, getWidth(), getHeight());
        s.setScene(sc);
        s.setFullScreen(true);
        s.setFullScreenExitHint("");
    }

    /**
     * Retourne à l'écran de sélection des sauvegardes.
     */
    private void backToSaves() {
        Stage s = (Stage) getScene().getWindow();
        SaveSlotView v = new SaveSlotView();
        Scene sc = new Scene(v, getWidth(), getHeight());
        s.setScene(sc);
        s.setFullScreen(true);
        s.setFullScreenExitHint("");
    }

    /**
     * Charge une ressource intégrée et dit si elle manque.
     *
     * @param path chemin vers la ressource (ex: "/images/logo.png")
     * @return l'URL trouvée
     * @throws IllegalStateException si la ressource n'existe pas
     */
    private URL must(String path) {
        URL url = getClass().getResource(path);
        if (url == null) throw new IllegalStateException("Ressource introuvable: " + path);
        return url;
    }
}
