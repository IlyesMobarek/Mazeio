package labyrinthe.controlleur;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import labyrinthe.modele.EndlessSelectModel;
import labyrinthe.modele.PlayConfig;
import labyrinthe.modele.PlayConfig.MazeType;
import labyrinthe.modele.SaveSession;
import labyrinthe.modele.SceneUtils;
import labyrinthe.vue.EndlessSelectView;
import labyrinthe.vue.GameScreen;
import labyrinthe.vue.Menu;

public class EndlessSelectController implements KeyControlleur {
    private final EndlessSelectView view;
    private final EndlessSelectModel model;

    public EndlessSelectController(EndlessSelectView view, EndlessSelectModel model) {
        this.view = view;
        this.model = model;
    }

    public void initialize() {
        updateHint();
        updateScore();
        updateRerollLabel();
        renderOptions();
    }

    public void onMouseClicked() {
        view.requestFocus();
    }

    @Override
    public void onKeyPressed(KeyEvent e) {
        if (e.getCode() == KeyCode.ESCAPE) {
            backToMenu();
            e.consume();
            return;
        }
        if (e.getCode() == KeyCode.LEFT) {
            move(-1);
            e.consume();
            return;
        }
        if (e.getCode() == KeyCode.RIGHT) {
            move(1);
            e.consume();
            return;
        }
        if (e.getCode() == KeyCode.ENTER) {
            startGame();
            e.consume();
            return;
        }
        if (e.getCode() == KeyCode.R) {
            regenerate();
            e.consume();
        }
    }

    private void move(int dir) {
        model.moveSelection(dir);
        renderOptions();
    }

    private void regenerate() {
        if (!SaveSession.isEndlessRerollAvailable()) {
            view.rerollLabel.setText("Reroll déjà utilisé");
            return;
        }
        SaveSession.consumeEndlessReroll();
        model.regenerateOptions();
        updateHint();
        updateScore();
        updateRerollLabel();
        renderOptions();
    }

    private void renderOptions() {
        view.optionRow.getChildren().clear();
        PlayConfig[] opts = model.getOptions();
        for (int i = 0; i < opts.length; i++) {
            view.optionRow.getChildren().add(createOptionNode(opts[i], model.getSelectedIndex() == i));
        }
    }

    private VBox createOptionNode(PlayConfig cfg, boolean isSelected) {
        VBox node = new VBox(8);
        node.setAlignment(Pos.CENTER);
        node.getStyleClass().add("difficulty-slot");
        node.setPadding(new Insets(18));
        node.setMaxWidth(300);
        node.setPrefHeight(750);

        Label cursor = new Label(isSelected ? "▼" : " ");
        cursor.setStyle("-fx-font-size: 26px;");

        String modeLabel;
        if ("memory".equals(cfg.difficulty)) {
            modeLabel = "Memory Game";
        } else if (cfg.stageStep == 6) {
            modeLabel = "Vue gérérale avec brouillard";
        } else if (cfg.stageStep == 5) {
            modeLabel = "Vue local";
        } else if (cfg.stageStep == 4) {
            modeLabel = "Vue global";
        } else {
            modeLabel = "Vue générale";
        }

        StringBuilder sb = new StringBuilder();
        sb.append(modeLabel).append("\n");
        if ("memory".equals(cfg.difficulty)) {
            sb.append("Mode Mémoire\n");
            sb.append("Taille: ").append(cfg.width).append("x").append(cfg.height).append("\n");
            sb.append("Mémorisez puis trouvez!");
        } else {
            sb.append("Type: ").append(cfg.mazeType == MazeType.PERFECT ? "Parfait" : "Aléatoire").append("\n");
            sb.append("Taille: ").append(cfg.width).append("x").append(cfg.height).append("\n");
            if (cfg.mazeType == MazeType.PERFECT) {
                sb.append("Distance: ").append(cfg.minDistance == null ? "?" : cfg.minDistance).append("\n");
            } else {
                sb.append("Murs: ").append(cfg.wallPercent).append("%").append("\n");
            }
            if ((cfg.stageStep == 5 || cfg.stageStep == 6) && cfg.visionRadius != null) {
                sb.append("Vision: ").append(cfg.visionRadius).append("\n");
            }
        }
        String title = sb.toString().trim();

        Label titleLbl = new Label(title);
        titleLbl.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");
        titleLbl.setWrapText(true);
        titleLbl.setMaxWidth(280);
        node.getChildren().addAll(cursor, titleLbl);
        return node;
    }

    private void startGame() {
        PlayConfig selected = model.getSelectedConfig();
        SaveSession.setConfig(selected);
        
        // Si c'est le mode memory, configurer SaveSession pour le mode memory
        if ("memory".equals(selected.difficulty)) {
            SaveSession.set(null, -1, new labyrinthe.modele.SaveManager(), labyrinthe.modele.GameProgressMode.MEMORY);
        }
        
        Stage s = (Stage) view.getScene().getWindow();
        GameScreen screen = new GameScreen(false);
        SceneUtils.replaceRoot(s, screen, view.getWidth(), view.getHeight());
    }

    private void backToMenu() {
        Stage s = (Stage) view.getScene().getWindow();
        Menu menu = new Menu(s, false);
        SceneUtils.replaceRoot(s, menu, view.getWidth(), view.getHeight());
    }

    private void updateHint() {
        view.hintLabel.setText("←/→ pour sélectionner, Entrée pour lancer, Échap pour menu");
    }

    private void updateScore() {
        view.scoreLabel.setText("Terminés: " + model.getFinishedCount());
    }

    private void updateRerollLabel() {
        view.rerollLabel.setText(
                SaveSession.isEndlessRerollAvailable() ? "R: recharger (1 fois)" : "Plus de reroll disponible"
        );
    }
}