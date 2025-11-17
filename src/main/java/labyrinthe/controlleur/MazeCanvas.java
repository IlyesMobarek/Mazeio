package labyrinthe.controlleur;

import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import labyrinthe.modele.Maze;
import labyrinthe.modele.Player;
import labyrinthe.modele.Position;

/**
 * {@link Canvas} spécialisé dans le rendu des labyrinthes.
 * Gère les modes global/local, le brouillard de guerre et les sprites, ce qui permet de le réutiliser partout.
 */
public class MazeCanvas extends Canvas {

    public enum ViewMode { GLOBAL, LOCAL }
    public enum VisibilityMode { RADIUS, LOS }

    private Maze lastMaze;
    private Player lastPlayer;
    private Image playerSprite;
    private Image exitSprite;
    private Image wallSprite;
    private Image groundSprite;
    private Image backgroundTile;
    private Image cloudSprite;
    private boolean backgroundStretch = false; // if true, draw the background image once stretched to the canvas

    // Local view settings/state
    private ViewMode viewMode = ViewMode.GLOBAL;
    private VisibilityMode visibilityMode = VisibilityMode.RADIUS;
    private boolean fogOfWarEnabled = true;
    private int visionRadius = 4; // in tiles (default; LocalMazeView overrides)
    private boolean[][] seenMemory; // [y][x]
    private double localZoom = 1.0; // (fixe)
    private int stageStep = 1; // game step (stage); when >=3 hide player in GLOBAL view
    private boolean globalMapMode = false; // stage 6: global acts as progressive map

    /** Initialise le canvas avec des écouteurs de redimensionnement déclenchant un redraw. */
    public MazeCanvas() {
        widthProperty().addListener((obs, o, n) -> {
            if (!n.equals(o)) redraw();
        });
        heightProperty().addListener((obs, o, n) -> {if (!n.equals(o)) redraw();});
        setWidth(800);
        setHeight(600);
    }
    /** Définit un sprite facultatif pour les nuages masquant les zones inexploitées. */
    public void setCloudSprite(Image cloud) {
        this.cloudSprite = cloud;
        redraw();
    }

    /** Configure les sprites du joueur et de la sortie. */
    public void setSprites(Image player, Image exit) {
        this.playerSprite = player;
        this.exitSprite = exit;
        redraw();
    }

    /** Fournit les textures pour les murs et le sol. */
    public void setTextures(Image wall, Image ground) {
        this.wallSprite = wall;
        this.groundSprite = ground;
        redraw();
    }

    /** Définit l'image de fond (carrelée ou étirée suivant {@link #setBackgroundStretch(boolean)}). */
    public void setBackgroundTile(Image tile) {
        this.backgroundTile = tile;
        redraw();
    }

    /**
     * When true, the background image (if set) is drawn once stretched to the canvas size
     * instead of being tiled. Default is false (tiling).
     */
    public void setBackgroundStretch(boolean stretch) {
        this.backgroundStretch = stretch;
        redraw();
    }

    /** Change le mode de rendu (vue globale ou locale). */
    public void setViewMode(ViewMode mode) {
        this.viewMode = mode == null ? ViewMode.GLOBAL : mode;
        redraw();
    }

    /** @return mode de vue actuel */
    public ViewMode getViewMode() { return viewMode; }

    /** Choisit le mode de visibilité employé en vue locale. */
    public void setVisibilityMode(VisibilityMode mode) {
        this.visibilityMode = mode == null ? VisibilityMode.RADIUS : mode;
        redraw();
    }

    /** Active ou désactive le brouillard de guerre. */
    public void setFogOfWarEnabled(boolean enabled) {
        this.fogOfWarEnabled = enabled;
        redraw();
    }

    /** Fixe le rayon de vision (en cases) pour les calculs de visibilité. */
   public void setVisionRadius(int radius) {
        this.visionRadius = Math.max(1, radius);
        redraw();
    }

    // Zoom désactivé pour stabilité Linux
    public void setLocalZoom(double zoom) { /* no-op */ }
    public void adjustLocalZoom(double delta) { /* no-op */ }

    /** Informe le canvas de l'étape de progression pour ajuster l'affichage. */
    public void setStageStep(int step) {
        this.stageStep = step;
        redraw();
    }
    /** Active le mode carte globale progressive (étape 6). */
    public void setGlobalMapMode(boolean enabled) {
        this.globalMapMode = enabled;
        redraw();
    }

    /** Réinitialise la mémoire du brouillard lors d'un nouveau labyrinthe. */
    public void resetMemory(Maze maze) {
        if (maze == null) { this.seenMemory = null; return; }
        this.seenMemory = new boolean[maze.getHeight()][maze.getWidth()];
    }

    // Mark visibility (radius) around a position; used for stage 6 global-map progressive reveal
    /** Marque un rayon comme révélé autour d'une case donnée. */
    public void markVisibleRadius(Maze maze, int px, int py, int radius) {
        if (maze == null) return;
        if (seenMemory == null || seenMemory.length != maze.getHeight() || seenMemory[0].length != maze.getWidth()) {
            resetMemory(maze);
        }
        int r = Math.max(0, radius);
        int xStart = px - r;
        int yStart = py - r;
        int window = r * 2 + 1;
        for (int wy = 0; wy < window; wy++) {
            for (int wx = 0; wx < window; wx++) {
                int mx = xStart + wx;
                int my = yStart + wy;
                if (mx >= 0 && mx < maze.getWidth() && my >= 0 && my < maze.getHeight()) {
                    seenMemory[my][mx] = true;
                }
            }
        }
        redraw();
    }

    /** Redessine le canvas avec le dernier état connu ou simplement le fond par défaut. */
    public void redraw() {
        if (lastMaze != null && lastPlayer != null) {
            draw(lastMaze, lastPlayer);
        } else {
            GraphicsContext g = getGraphicsContext2D();
            double w = getLayoutBounds().getWidth();
            double h = getLayoutBounds().getHeight();
            if (!Double.isFinite(w) || !Double.isFinite(h) || w <= 0 || h <= 0) return;
            if (backgroundTile != null && backgroundTile.getWidth() > 0 && backgroundTile.getHeight() > 0) {
                if (backgroundStretch) {
                    g.drawImage(backgroundTile, 0, 0, w, h);
                } else {
                    double tw = backgroundTile.getWidth();
                    double th = backgroundTile.getHeight();
                    for (double yy = 0; yy < h; yy += th) {
                        for (double xx = 0; xx < w; xx += tw) {
                            g.drawImage(backgroundTile, xx, yy, tw, th);
                        }
                    }
                }
            } else {
                g.setFill(Color.web("#202225"));
                g.fillRect(0, 0, w, h);
            }
        }
    }

    /** Rend le snapshot fourni (maze + player) selon la configuration actuelle. */
    public void draw(Maze maze, Player player) {
        lastMaze = maze;
        lastPlayer = player;

        if (viewMode == ViewMode.LOCAL) {
            drawLocal(maze, player);
            return;
        }

        // GLOBAL VIEW (full map)
        GraphicsContext g = getGraphicsContext2D();
        double w = getWidth();
        double h = getHeight();

        if (backgroundTile != null && backgroundTile.getWidth() > 0 && backgroundTile.getHeight() > 0) {
            if (backgroundStretch) {
                g.drawImage(backgroundTile, 0, 0, w, h);
            } else {
                double tw = backgroundTile.getWidth();
                double th = backgroundTile.getHeight();
                for (double yy = 0; yy < h; yy += th) {
                    for (double xx = 0; xx < w; xx += tw) {
                        g.drawImage(backgroundTile, xx, yy, tw, th);
                    }
                }
            }
        } else {
            g.setFill(Color.web("#202225"));
            g.fillRect(0, 0, w, h);
        }

        int cols = maze.getWidth();
        int rows = maze.getHeight();
        if (cols <= 0 || rows <= 0 || !Double.isFinite(w) || !Double.isFinite(h)) {
            // sécurité: tailles invalides → fond seulement
            return;
        }
        double denomW = Math.max(1.0, cols);
        double denomH = Math.max(1.0, rows);
        double cellCandidate = Math.min(w / denomW, h / denomH);
        if (!Double.isFinite(cellCandidate) || cellCandidate <= 0) cellCandidate = 32;
        double cell = Math.floor(cellCandidate);
        double xOffset = (w - cols * cell) / 2.0;
        double yOffset = (h - rows * cell) / 2.0;

        for (int y = 0; y < rows; y++) {
            for (int x = 0; x < cols; x++) {
                double cx = xOffset + x * cell;
                double cy = yOffset + y * cell;
                if (globalMapMode) {
                    boolean seen = seenMemory != null && y >= 0 && y < seenMemory.length && x >= 0 && x < seenMemory[0].length && seenMemory[y][x];
                    if (!seen) {
                        if (cloudSprite != null) {
                            g.drawImage(cloudSprite, cx, cy, cell, cell);
                        } else {
                            g.setFill(Color.web("#0b0d10")); // Noir par défaut si pas d'image
                            g.fillRect(cx, cy, cell, cell);
                        }
                        continue;
                    }
                    // Cellule explorée: utiliser les mêmes assets que les autres vues
                    if (maze.isFree(x, y)) {
                        if (groundSprite != null) g.drawImage(groundSprite, cx, cy, cell, cell);
                        else { g.setFill(Color.web("#2f3136")); g.fillRect(cx, cy, cell, cell); }
                    } else {
                        if (wallSprite != null) g.drawImage(wallSprite, cx, cy, cell, cell);
                        else { g.setFill(Color.web("#1b1d20")); g.fillRect(cx, cy, cell, cell); }
                    }
                } else {
                    boolean free = maze.isFree(x, y);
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
        }

        Position entry = maze.getEntry();
        if (!globalMapMode) {
            g.setFill(Color.web("#3ba55d"));
            g.fillRect(xOffset + entry.getX() * cell, yOffset + entry.getY() * cell, cell, cell);
        }

        Position exit = maze.getExit();
        if (!globalMapMode) {
            if (exitSprite != null) g.drawImage(exitSprite, xOffset + exit.getX() * cell, yOffset + exit.getY() * cell, cell, cell);
            else {
                g.setFill(Color.web("#ed4245"));
                g.fillRect(xOffset + exit.getX() * cell, yOffset + exit.getY() * cell, cell, cell);
            }
        }

        // Player in global view: visible for stages 1,2,4,5; hidden in 3; visible in map mode (6)
        if ((stageStep != 3 || globalMapMode) && player != null) {
            int px = player.getPosition().getX();
            int py = player.getPosition().getY();
            double pcx = xOffset + px * cell;
            double pcy = yOffset + py * cell;
            if (playerSprite != null) {
                g.drawImage(playerSprite, pcx, pcy, cell, cell);
            } else {
                g.setFill(Color.web("#7289da"));
                double padding = cell * 0.15;
                g.fillRoundRect(pcx + padding, pcy + padding, cell - 2 * padding, cell - 2 * padding, cell * 0.2, cell * 0.2);
            }
        }

        g.setStroke(Color.web("#ffd400", 0.8));
        g.setLineWidth(2);
        g.strokeRect(xOffset, yOffset, cols * cell, rows * cell);
    }

    private void drawLocal(Maze maze, Player player) {
        GraphicsContext g = getGraphicsContext2D();
        double w = getWidth();
        double h = getHeight();

        // Background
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

        int windowTiles = Math.max(1, visionRadius * 2 + 1);
        double perTileW = (windowTiles > 0 ? w / windowTiles : w);
        double perTileH = (windowTiles > 0 ? h / windowTiles : h);
        double baseCell = Math.floor(Math.min(perTileW, perTileH));
        if (!Double.isFinite(baseCell) || baseCell <= 0) baseCell = 24;
        double maxCell = Math.max(8, Math.min(perTileW, perTileH));
        double cell = Math.floor(Math.max(8, Math.min(baseCell, maxCell))); // zoom fixe
        if (!Double.isFinite(cell) || cell <= 0) cell = 16;
        double totalWidth = cell * windowTiles;
        double totalHeight = cell * windowTiles;
        double xOffset = (w - totalWidth) / 2.0;
        double yOffset = (h - totalHeight) / 2.0;

        // Ensure memory allocated for this maze
        if (seenMemory == null || seenMemory.length != maze.getHeight() || seenMemory[0].length != maze.getWidth()) {
            resetMemory(maze);
        }

        int px = player.getPosition().getX();
        int py = player.getPosition().getY();

        // Compute visibility within window
        boolean[][] visibleNow = new boolean[maze.getHeight()][maze.getWidth()];
        int xStart = px - visionRadius;
        int yStart = py - visionRadius;
        for (int wy = 0; wy < windowTiles; wy++) {
            for (int wx = 0; wx < windowTiles; wx++) {
                int mx = xStart + wx;
                int my = yStart + wy;
                if (!maze.isInside(mx, my)) continue;
                boolean vis = false;
                if (visibilityMode == VisibilityMode.RADIUS) {
                    int dx = Math.abs(mx - px);
                    int dy = Math.abs(my - py);
                    // Chebyshev distance: include diagonals within the radius
                    vis = Math.max(dx, dy) <= visionRadius;
                } else {
                    vis = hasLineOfSight(maze, px, py, mx, my);
                }
                if (vis) {
                    visibleNow[my][mx] = true;
                    if (fogOfWarEnabled) seenMemory[my][mx] = true;
                }
            }
        }

        // Draw local window tiles
        for (int wy = 0; wy < windowTiles; wy++) {
            for (int wx = 0; wx < windowTiles; wx++) {
                double cx = xOffset + wx * cell;
                double cy = yOffset + wy * cell;
                int mx = xStart + wx;
                int my = yStart + wy;

                if (!maze.isInside(mx, my)) {
                    // off-bounds = dark
                    g.setFill(Color.web("#0f1114"));
                    g.fillRect(cx, cy, cell, cell);
                    continue;
                }

                boolean isVisible = visibleNow[my][mx];
                boolean wasSeen = fogOfWarEnabled && seenMemory != null && seenMemory[my][mx];

                if (isVisible) {
                    boolean free = maze.isFree(mx, my);
                    if (free) {
                        if (groundSprite != null) g.drawImage(groundSprite, cx, cy, cell, cell);
                        else { g.setFill(Color.web("#2f3136")); g.fillRect(cx, cy, cell, cell); }
                    } else {
                        if (wallSprite != null) g.drawImage(wallSprite, cx, cy, cell, cell);
                        else { g.setFill(Color.web("#1b1d20")); g.fillRect(cx, cy, cell, cell); }
                    }
                } else if (wasSeen) {
                    // dim memory tile
                    boolean free = maze.isFree(mx, my);
                    if (free) {
                        if (groundSprite != null) {
                            g.setGlobalAlpha(0.35);
                            g.drawImage(groundSprite, cx, cy, cell, cell);
                            g.setGlobalAlpha(1.0);
                        } else { g.setFill(Color.web("#222428")); g.fillRect(cx, cy, cell, cell); }
                    } else {
                        if (wallSprite != null) {
                            g.setGlobalAlpha(0.35);
                            g.drawImage(wallSprite, cx, cy, cell, cell);
                            g.setGlobalAlpha(1.0);
                        } else { g.setFill(Color.web("#121419")); g.fillRect(cx, cy, cell, cell); }
                    }
                } else {
                    // never seen (zone non explorée)
                    // --- MODIFICATION ICI ---
                    if (cloudSprite != null) {
                        g.drawImage(cloudSprite, cx, cy, cell, cell);
                    } else {
                        g.setFill(Color.web("#0b0d10"));
                        g.fillRect(cx, cy, cell, cell);
                    }
                }

                // Exit highlight if visible
                if (isVisible) {
                    Position exit = maze.getExit();
                    if (exit.getX() == mx && exit.getY() == my) {
                        if (exitSprite != null) g.drawImage(exitSprite, cx, cy, cell, cell);
                        else { g.setFill(Color.web("#ed4245")); g.fillRect(cx, cy, cell, cell); }
                        g.setStroke(Color.web("#ff6161", 0.85));
                        g.setLineWidth(Math.max(1, cell * 0.06));
                        g.strokeRect(cx + cell * 0.08, cy + cell * 0.08, cell * 0.84, cell * 0.84);
                    }
                }
            }
        }

        // Player marker at center of local window
        double pcx = xOffset + visionRadius * cell;
        double pcy = yOffset + visionRadius * cell;
        if (playerSprite != null) g.drawImage(playerSprite, pcx, pcy, cell, cell);
        else {
            g.setFill(Color.web("#7289da"));
            double padding = cell * 0.15;
            g.fillRoundRect(pcx + padding, pcy + padding, cell - 2 * padding, cell - 2 * padding, cell * 0.2, cell * 0.2);
        }

        // Border of the local window
        g.setStroke(Color.web("#ffd400", 0.8));
        g.setLineWidth(2);
        g.strokeRect(xOffset, yOffset, totalWidth, totalHeight);
    }

    private boolean hasLineOfSight(Maze maze, int x0, int y0, int x1, int y1) {
        // Bresenham's line algorithm; walls block sight. The target wall is visible, but walls before will block.
        int dx = Math.abs(x1 - x0);
        int dy = Math.abs(y1 - y0);
        int sx = x0 < x1 ? 1 : -1;
        int sy = y0 < y1 ? 1 : -1;
        int err = dx - dy;

        int x = x0;
        int y = y0;
        boolean first = true;
        while (true) {
            if (!first) {
                if (!maze.isInside(x, y)) return false;
                if (!maze.isFree(x, y)) {
                    // current cell is a wall; visible only if it's the target
                    return (x == x1 && y == y1);
                }
            }
            if (x == x1 && y == y1) return true;
            int e2 = 2 * err;
            if (e2 > -dy) { err -= dy; x += sx; }
            if (e2 < dx) { err += dx; y += sy; }
            first = false;
        }
    }
}
