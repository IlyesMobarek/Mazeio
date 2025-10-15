package labyrinthe.controlleur;

import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import labyrinthe.modele.Maze;
import labyrinthe.modele.Player;
import labyrinthe.modele.Position;

public class MazeCanvas extends Canvas {

    private Maze lastMaze;
    private Player lastPlayer;
    private Image playerSprite;
    private Image exitSprite;
    private Image wallSprite;
    private Image groundSprite;
    private Image backgroundTile;

    public MazeCanvas() {
        widthProperty().addListener((obs, o, n) -> redraw());
        heightProperty().addListener((obs, o, n) -> redraw());
        setWidth(800);
        setHeight(600);
    }

    public void setSprites(Image player, Image exit) {
        this.playerSprite = player;
        this.exitSprite = exit;
        redraw();
    }

    public void setTextures(Image wall, Image ground) {
        this.wallSprite = wall;
        this.groundSprite = ground;
        redraw();
    }

    public void setBackgroundTile(Image tile) {
        this.backgroundTile = tile;
        redraw();
    }

    public void redraw() {
        if (lastMaze != null && lastPlayer != null) draw(lastMaze, lastPlayer);
        else {
            GraphicsContext g = getGraphicsContext2D();
            double w = getWidth();
            double h = getHeight();
            if (backgroundTile != null && backgroundTile.getWidth() > 0 && backgroundTile.getHeight() > 0) {
                double tw = backgroundTile.getWidth();
                double th = backgroundTile.getHeight();
                for (double yy = 0; yy < h; yy += th) {
                    for (double xx = 0; xx < w; xx += tw) {
                        g.drawImage(backgroundTile, xx, yy, tw, th);
                    }
                }
            } else {
                g.setFill(Color.web("#202225"));
                g.fillRect(0, 0, w, h);
            }
        }
    }

    public void draw(Maze maze, Player player) {
        lastMaze = maze;
        lastPlayer = player;

        GraphicsContext g = getGraphicsContext2D();
        double w = getWidth();
        double h = getHeight();

        if (backgroundTile != null && backgroundTile.getWidth() > 0 && backgroundTile.getHeight() > 0) {
            double tw = backgroundTile.getWidth();
            double th = backgroundTile.getHeight();
            for (double yy = 0; yy < h; yy += th) {
                for (double xx = 0; xx < w; xx += tw) {
                    g.drawImage(backgroundTile, xx, yy, tw, th);
                }
            }
        } else {
            g.setFill(Color.web("#202225"));
            g.fillRect(0, 0, w, h);
        }

        int cols = maze.getWidth();
        int rows = maze.getHeight();
        double cell = Math.floor(Math.min(w / cols, h / rows));
        double xOffset = (w - cols * cell) / 2.0;
        double yOffset = (h - rows * cell) / 2.0;

        for (int y = 0; y < rows; y++) {
            for (int x = 0; x < cols; x++) {
                boolean free = maze.isFree(x, y);
                double cx = xOffset + x * cell;
                double cy = yOffset + y * cell;
                if (free) {
                    if (groundSprite != null) g.drawImage(groundSprite, cx, cy, cell, cell);
                    else {
                        g.setFill(Color.web("#2f3136"));
                        g.fillRect(cx, cy, cell, cell);
                    }
                } else {
                    if (wallSprite != null) g.drawImage(wallSprite, cx, cy, cell, cell);
                    else {
                        g.setFill(Color.web("#1b1d20"));
                        g.fillRect(cx, cy, cell, cell);
                    }
                }
            }
        }

        Position entry = maze.getEntry();
        g.setFill(Color.web("#3ba55d"));
        g.fillRect(xOffset + entry.getX() * cell, yOffset + entry.getY() * cell, cell, cell);

        Position exit = maze.getExit();
        if (exitSprite != null) g.drawImage(exitSprite, xOffset + exit.getX() * cell, yOffset + exit.getY() * cell, cell, cell);
        else {
            g.setFill(Color.web("#ed4245"));
            g.fillRect(xOffset + exit.getX() * cell, yOffset + exit.getY() * cell, cell, cell);
        }

        Position p = player.getPosition();
        if (playerSprite != null) g.drawImage(playerSprite, xOffset + p.getX() * cell, yOffset + p.getY() * cell, cell, cell);
        else {
            g.setFill(Color.web("#7289da"));
            double padding = cell * 0.15;
            g.fillRoundRect(xOffset + p.getX() * cell + padding,
                    yOffset + p.getY() * cell + padding,
                    cell - 2 * padding, cell - 2 * padding,
                    cell * 0.2, cell * 0.2);
        }

        g.setStroke(Color.web("#ffd400", 0.8));
        g.setLineWidth(2);
        g.strokeRect(xOffset, yOffset, cols * cell, rows * cell);
    }
}
