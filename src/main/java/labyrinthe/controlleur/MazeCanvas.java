package labyrinthe.controlleur;

import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import labyrinthe.modele.Maze;
import labyrinthe.modele.Player;
import labyrinthe.modele.Position;

/**
 * Dessine le labyrinthe à l'écran.
 * Deux modes: GLOBAL montre toute la carte. LOCAL montre juste autour du joueur.
 * La mémoire peut garder en sombre les cases déjà vues.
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

    // Réglages pour la vue locale
    private ViewMode viewMode = ViewMode.GLOBAL;
    private VisibilityMode visibilityMode = VisibilityMode.RADIUS;
    private boolean fogOfWarEnabled = true;
    private int visionRadius = 4;          // en cases
    private boolean[][] seenMemory;        // [y][x]
    private double localZoom = 1.0;        // figé
    private int stageStep = 1;             // si >= 3, on cache le joueur en GLOBAL

    /**
     * Prépare le canvas. Si la taille change, on redessine.
     * Taille de départ pour éviter un écran vide.
     */
    public MazeCanvas() {
        widthProperty().addListener((obs, o, n) -> {
            if (!n.equals(o)) redraw();
        });
        heightProperty().addListener((obs, o, n) -> {
            if (!n.equals(o)) redraw();
        });
        setWidth(800);
        setHeight(600);
    }

    /**
     * Choisit l'image du joueur et l'image de la sortie.
     * Redessine pour les voir tout de suite.
     *
     * @param player image pour le joueur, ou null pour un carré bleu
     * @param exit image pour la sortie, ou null pour un carré rouge
     */
    public void setSprites(Image player, Image exit) {
        this.playerSprite = player;
        this.exitSprite = exit;
        redraw();
    }

    /**
     * Choisit les textures du sol et des murs.
     * Redessine pour mettre à jour l'affichage.
     *
     * @param wall image des murs, ou null pour une couleur sombre
     * @param ground image du sol, ou null pour une couleur grise
     */
    public void setTextures(Image wall, Image ground) {
        this.wallSprite = wall;
        this.groundSprite = ground;
        redraw();
    }

    /**
     * Met une image de fond répétée.
     * Redessine pour l'afficher.
     *
     * @param tile image de fond, ou null pour un fond uni
     */
    public void setBackgroundTile(Image tile) {
        this.backgroundTile = tile;
        redraw();
    }

    /**
     * Change le mode d'affichage.
     * GLOBAL: toute la carte. LOCAL: autour du joueur.
     * Redessine après.
     *
     * @param mode mode souhaité, ou null pour GLOBAL
     */
    public void setViewMode(ViewMode mode) {
        this.viewMode = mode == null ? ViewMode.GLOBAL : mode;
        redraw();
    }

    /**
     * Donne le mode actuel.
     *
     * @return GLOBAL ou LOCAL
     */
    public ViewMode getViewMode() { return viewMode; }

    /**
     * Change la manière de voir en LOCAL.
     * RADIUS: carré autour du joueur. LOS: ligne de vue, les murs cachent.
     * Redessine après.
     *
     * @param mode mode de visibilité, ou null pour RADIUS
     */
    public void setVisibilityMode(VisibilityMode mode) {
        this.visibilityMode = mode == null ? VisibilityMode.RADIUS : mode;
        redraw();
    }

    /**
     * Active ou désactive la mémoire en LOCAL.
     * Si activé, les cases déjà vues restent visibles en sombre.
     * Redessine après.
     *
     * @param enabled true pour activer, false pour désactiver
     */
    public void setFogOfWarEnabled(boolean enabled) {
        this.fogOfWarEnabled = enabled;
        redraw();
    }

    /**
     * Change la distance de vision autour du joueur en LOCAL.
     * Redessine après.
     *
     * @param radius nombre de cases visibles autour, minimum 1
     */
    public void setVisionRadius(int radius) {
        this.visionRadius = Math.max(1, radius);
        redraw();
    }

    /**
     * Ne fait rien. Le zoom local est figé pour stabilité.
     *
     * @param zoom valeur ignorée
     */
    public void setLocalZoom(double zoom) { /* no-op */ }

    /**
     * Ne fait rien. Le zoom local est figé pour stabilité.
     *
     * @param delta valeur ignorée
     */
    public void adjustLocalZoom(double delta) { /* no-op */ }

    /**
     * Fixe l'étape de jeu. Si l'étape est grande (3 ou plus), on cache le joueur en GLOBAL.
     * Redessine après.
     *
     * @param step étape de jeu
     */
    public void setStageStep(int step) {
        this.stageStep = step;
        redraw();
    }

    /**
     * Réinitialise la mémoire des cases déjà vues pour ce labyrinthe.
     *
     * @param maze labyrinthe courant, ou null pour effacer la mémoire
     */
    public void resetMemory(Maze maze) {
        if (maze == null) { this.seenMemory = null; return; }
        this.seenMemory = new boolean[maze.getHeight()][maze.getWidth()];
    }

    /**
     * Redessine le canvas.
     * Si on a déjà un maze et un joueur, on dessine la vue courante.
     * Sinon, on dessine juste le fond.
     */
    public void redraw() {
        if (lastMaze != null && lastPlayer != null) {
            draw(lastMaze, lastPlayer);
        } else {
            GraphicsContext g = getGraphicsContext2D();
            double w = getLayoutBounds().getWidth();
            double h = getLayoutBounds().getHeight();
            if (!Double.isFinite(w) || !Double.isFinite(h) || w <= 0 || h <= 0) return;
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

    /**
     * Dessine selon le mode choisi.
     * GLOBAL: toute la carte et la sortie. Le joueur n'est pas dessiné.
     * LOCAL: dessin spécial autour du joueur.
     *
     * @param maze labyrinthe à dessiner
     * @param player joueur lié au labyrinthe
     */
    public void draw(Maze maze, Player player) {
        lastMaze = maze;
        lastPlayer = player;

        if (viewMode == ViewMode.LOCAL) {
            drawLocal(maze, player);
            return;
        }

        // Vue GLOBAL
        GraphicsContext g = getGraphicsContext2D();
        double w = getWidth();
        double h = getHeight();

        // Fond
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
        if (cols <= 0 || rows <= 0 || !Double.isFinite(w) || !Double.isFinite(h)) {
            return;
        }

        // Taille d'une case pour faire tenir la carte
        double denomW = Math.max(1.0, cols);
        double denomH = Math.max(1.0, rows);
        double cellCandidate = Math.min(w / denomW, h / denomH);
        if (!Double.isFinite(cellCandidate) || cellCandidate <= 0) cellCandidate = 32;
        double cell = Math.floor(cellCandidate);
        double xOffset = (w - cols * cell) / 2.0;
        double yOffset = (h - rows * cell) / 2.0;

        // Murs et sol
        for (int y = 0; y < rows; y++) {
            for (int x = 0; x < cols; x++) {
                boolean free = maze.isFree(x, y);
                double cx = xOffset + x * cell;
                double cy = yOffset + y * cell;
                if (free) {
                    if (groundSprite != null) g.drawImage(groundSprite, cx, cy, cell, cell);
                    else { g.setFill(Color.web("#2f3136")); g.fillRect(cx, cy, cell, cell); }
                } else {
                    if (wallSprite != null) g.drawImage(wallSprite, cx, cy, cell, cell);
                    else { g.setFill(Color.web("#1b1d20")); g.fillRect(cx, cy, cell, cell); }
                }
            }
        }

        // Entrée en vert
        Position entry = maze.getEntry();
        g.setFill(Color.web("#3ba55d"));
        g.fillRect(xOffset + entry.getX() * cell, yOffset + entry.getY() * cell, cell, cell);

        // Sortie (sprite si présent, sinon rouge)
        Position exit = maze.getExit();
        if (exitSprite != null) {
            g.drawImage(exitSprite, xOffset + exit.getX() * cell, yOffset + exit.getY() * cell, cell, cell);
        } else {
            g.setFill(Color.web("#ed4245"));
            g.fillRect(xOffset + exit.getX() * cell, yOffset + exit.getY() * cell, cell, cell);
        }

        // Bordure
        g.setStroke(Color.web("#ffd400", 0.8));
        g.setLineWidth(2);
        g.strokeRect(xOffset, yOffset, cols * cell, rows * cell);
    }

    /**
     * Dessine la vue locale centrée sur le joueur.
     * Montre ce qu'il voit maintenant. Si la mémoire est activée, les cases déjà vues restent sombres.
     *
     * @param maze labyrinthe à afficher
     * @param player joueur au centre de la fenêtre locale
     */
    private void drawLocal(Maze maze, Player player) {
        GraphicsContext g = getGraphicsContext2D();
        double w = getWidth();
        double h = getHeight();

        // Fond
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

        // Taille de la fenêtre locale (par exemple rayon 1 -> 3x3)
        int windowTiles = Math.max(1, visionRadius * 2 + 1);
        double perTileW = (windowTiles > 0 ? w / windowTiles : w);
        double perTileH = (windowTiles > 0 ? h / windowTiles : h);
        double baseCell = Math.floor(Math.min(perTileW, perTileH));
        if (!Double.isFinite(baseCell) || baseCell <= 0) baseCell = 24;
        double maxCell = Math.max(8, Math.min(perTileW, perTileH));
        double cell = Math.floor(Math.max(8, Math.min(baseCell, maxCell)));
        if (!Double.isFinite(cell) || cell <= 0) cell = 16;
        double totalWidth = cell * windowTiles;
        double totalHeight = cell * windowTiles;
        double xOffset = (w - totalWidth) / 2.0;
        double yOffset = (h - totalHeight) / 2.0;

        // Préparer la mémoire si besoin
        if (seenMemory == null || seenMemory.length != maze.getHeight() || seenMemory[0].length != maze.getWidth()) {
            resetMemory(maze);
        }

        int px = player.getPosition().getX();
        int py = player.getPosition().getY();

        // Calcul de ce qui est visible maintenant
        boolean[][] visibleNow = new boolean[maze.getHeight()][maze.getWidth()];
        int xStart = px - visionRadius;
        int yStart = py - visionRadius;
        for (int wy = 0; wy < windowTiles; wy++) {
            for (int wx = 0; wx < windowTiles; wx++) {
                int mx = xStart + wx;
                int my = yStart + wy;
                if (!maze.isInside(mx, my)) continue;

                boolean vis;
                if (visibilityMode == VisibilityMode.RADIUS) {
                    int dx = Math.abs(mx - px);
                    int dy = Math.abs(my - py);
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

        // Dessin des cases de la fenêtre
        for (int wy = 0; wy < windowTiles; wy++) {
            for (int wx = 0; wx < windowTiles; wx++) {
                double cx = xOffset + wx * cell;
                double cy = yOffset + wy * cell;
                int mx = xStart + wx;
                int my = yStart + wy;

                if (!maze.isInside(mx, my)) {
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
                    g.setFill(Color.web("#0b0d10"));
                    g.fillRect(cx, cy, cell, cell);
                }

                // Marquage de la sortie si visible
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

        // Joueur au centre
        double pcx = xOffset + visionRadius * cell;
        double pcy = yOffset + visionRadius * cell;
        if (playerSprite != null) {
            g.drawImage(playerSprite, pcx, pcy, cell, cell);
        } else {
            g.setFill(Color.web("#7289da"));
            double padding = cell * 0.15;
            g.fillRoundRect(pcx + padding, pcy + padding,
                    cell - 2 * padding, cell - 2 * padding, cell * 0.2, cell * 0.2);
        }

        // Cadre de la fenêtre locale
        g.setStroke(Color.web("#ffd400", 0.8));
        g.setLineWidth(2);
        g.strokeRect(xOffset, yOffset, totalWidth, totalHeight);
    }

    /**
     * Vérifie si une case est visible depuis une autre avec une ligne de vue.
     * On trace une ligne. Si un mur bloque avant la fin, ce n'est pas visible.
     * La case mur cible est visible seulement si c'est la case finale.
     *
     * @param maze labyrinthe
     * @param x0 position x de départ
     * @param y0 position y de départ
     * @param x1 position x d'arrivée
     * @param y1 position y d'arrivée
     * @return true si la case d'arrivée est visible, false sinon
     */
    private boolean hasLineOfSight(Maze maze, int x0, int y0, int x1, int y1) {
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
