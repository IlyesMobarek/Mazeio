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
import javafx.stage.Stage;
import labyrinthe.modele.Save;

import java.net.URL;

/**
 * Écran qui laisse choisir la difficulté pour un monde.<br>
 * La vue affiche trois cases: {@code EASY}, {@code MEDIUM}, {@code HARD}.<br>
 * On utilise les flèches gauche/droite et Entrée pour lancer la partie.
 */
public class DifficultySelectView extends BorderPane {

    /** sauvegarde du joueur pour lire les mondes/états */
    private final Save save;
    /** numéro du monde choisi */
    private final int worldIndex;
    /** 0 = easy, 1 = medium, 2 = hard */
    private int selected = 0; // 0 E, 1 M, 2 H
    /** ligne qui contient les trois cases de difficulté */
    private final HBox row = new HBox(30);
    /** petit texte d’aide pour les touches */
    private final Label hint = new Label("←/→ pour sélectionner, Entrée pour lancer, Échap pour retour");

    /**
     * Crée l'écran de choix de difficulté pour un monde donné.<br>
     * Charge le fond, le logo, la zone avec les difficultés, et branche le clavier.
     *
     * @param save sauvegarde du joueur
     * @param worldIndex numéro du monde sélectionné (ex: {@code 1})
     */
    public DifficultySelectView(Save save, int worldIndex) {
        this.save = save;
        this.worldIndex = worldIndex;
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
     * Gère les touches du clavier pour cet écran.<br>
     * Échap = retour aux mondes, Gauche/Droite = changer la case, Entrée = lancer.
     *
     * @param e événement clavier reçu
     */
    private void handleKey(KeyEvent e) {
        if (e.getCode() == KeyCode.ESCAPE) { backToWorlds(); e.consume(); return; }
        if (e.getCode() == KeyCode.LEFT) { move(-1); e.consume(); return; }
        if (e.getCode() == KeyCode.RIGHT) { move(1); e.consume(); return; }
        if (e.getCode() == KeyCode.ENTER) { startGame(); e.consume(); return; }
    }

    /**
     * Re-dessine la ligne des difficultés selon la sélection et la progression.<br>
     * Ajoute un petit badge si la difficulté est déjà finie.
     */
    private void refresh() {
        row.getChildren().clear();
        String[] names = {"EASY", "MEDIUM", "HARD"};
        int[] pct = {20, 30, 50};
        for (int i = 0; i < 3; i++) {
            VBox node = new VBox(8);
            node.setAlignment(Pos.CENTER);
            node.getStyleClass().add("difficulty-slot");
            node.setPadding(new Insets(18));
            node.setMaxWidth(260);
            node.setPrefHeight(160);
            Label cursor = new Label(selected == i ? "▼" : " ");
            cursor.setStyle("-fx-font-size: 26px;");
            Label title = new Label(names[i] + " (" + pct[i] + "% MURS)");
            title.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");
            Save.WorldProgress wp = save.getProgress().get(worldIndex);
            boolean completed = false;
            if (wp != null) {
                String key = i == 0 ? "easy" : i == 1 ? "medium" : "hard";
                completed = wp.difficulties.get(key).completed;
            }
            Label badge = new Label(completed ? names[i] + " ✔" : names[i]);
            if (completed) badge.setStyle("-fx-text-fill: #3ba55d; -fx-font-weight: bold;");
            node.getChildren().addAll(cursor, title, badge);
            row.getChildren().add(node);
        }
    }

    /**
     * Change la sélection vers la gauche ou la droite et rafraîchit l’affichage.
     *
     * @param dir {@code -1} pour aller à gauche, {@code +1} pour aller à droite
     */
    private void move(int dir) {
        selected = Math.max(0, Math.min(2, selected + dir));
        refresh();
    }

    /**
     * Lance la partie avec la difficulté choisie.<br>
     * Règle la configuration de la partie puis ouvre l’écran de jeu.
     */
    private void startGame() {
        int[] pct = {20, 30, 50};
        String difficulty = selected == 0 ? "easy" : selected =
