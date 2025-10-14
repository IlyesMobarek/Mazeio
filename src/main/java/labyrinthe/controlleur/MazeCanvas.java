package labyrinthe.controlleur;

import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import labyrinthe.modele.Maze;
import labyrinthe.modele.Player;
import labyrinthe.modele.Position;

public class MazeCanvas extends Canvas {

    public MazeCanvas() {
        widthProperty().addListener((obs, o, n) -> redrawIfPossible());
        heightProperty().addListener((obs, o, n) -> redrawIfPossible());
        setWidth(800);
        setHeight(600);
    }

    private Maze lastMaze;
    private Player lastPlayer;

    public void draw(Maze maze, Player player) {
        lastMaze = maze;
        lastPlayer = player;

        GraphicsContext g = getGraphicsContext2D();
        double w = getWidth();
        double h = getHeight();

        int cols = maze.getWidth();
        int rows = maze.getHeight();
        double cell = Math.floor(Math.min(w / cols, h / rows));
        double xOffset = (w - cols * cell) / 2.0;
        double yOffset = (h - rows * cell) / 2.0;

        g.setFill(Color.web("#202225"));
        g.fillRect(0, 0, w, h);

        for (int y = 0; y < rows; y++) {
            for (int x = 0; x < cols; x++) {
                boolean free = maze.isFree(x, y);
                g.setFill(free ? Color.web("#2f3136") : Color.web("#1b1d20"));
                g.fillRect(xOffset + x * cell, yOffset + y * cell, cell, cell);
            }
        }

        Position entry = maze.getEntry();
        Position exit = maze.getExit();

        g.setFill(Color.web("#3ba55d"));
        g.fillRect(xOffset + entry.getX() * cell, yOffset + entry.getY() * cell, cell, cell);

        g.setFill(Color.web("#ed4245"));
        g.fillRect(xOffset + exit.getX() * cell, yOffset + exit.getY() * cell, cell, cell);

        Position p = player.getPosition();
        g.setFill(Color.web("#7289da"));
        double padding = cell * 0.15;
        g.fillRoundRect(xOffset + p.getX() * cell + padding,
                yOffset + p.getY() * cell + padding,
                cell - 2 * padding, cell - 2 * padding,
                cell * 0.2, cell * 0.2);
    }

    private void redrawIfPossible() {
        if (lastMaze != null && lastPlayer != null) draw(lastMaze, lastPlayer);
    }
}
