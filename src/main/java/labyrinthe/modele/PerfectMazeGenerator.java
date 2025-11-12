package labyrinthe.modele;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public class PerfectMazeGenerator {
    private final Random rnd = new Random();

    public Maze generate(int width, int height, int minDistance) {
        int w = Math.max(3, width);
        int h = Math.max(3, height);
        int target = Math.max(1, minDistance);

        boolean[][] free = new boolean[h][w];
        for (int y = 0; y < h; y++) java.util.Arrays.fill(free[y], false);

        // Point de départ sur coord. impaires pour couloirs fins
        int sx = ensureOdd(rnd.nextInt(Math.max(1, w)));
        int sy = ensureOdd(rnd.nextInt(Math.max(1, h)));
        if (sx >= w) sx = Math.max(1, w - 2);
        if (sy >= h) sy = Math.max(1, h - 2);
        if (sx < 1) sx = 1;
        if (sy < 1) sy = 1;

        carvePerfect(free, w, h, sx, sy);

        // Déterminer entrée/sortie en bordure avec contrainte de distance
        Position entry = pickBorderEntrance(free, w, h);
        int[][] dist = bfsDistances(free, w, h, entry);
        Position exit = chooseFarthestBorder(dist, w, h, target);
        if (exit == null) exit = farthestCell(dist, w, h);

        free[entry.getY()][entry.getX()] = true;
        free[exit.getY()][exit.getX()] = true;
        return new Maze(w, h, free, entry, exit);
    }

    private void carvePerfect(boolean[][] free, int w, int h, int sx, int sy) {
        java.util.Deque<int[]> stack = new java.util.ArrayDeque<>();
        stack.push(new int[]{sx, sy});
        free[sy][sx] = true;
        int[][] dirs = {{2,0},{-2,0},{0,2},{0,-2}};
        while (!stack.isEmpty()) {
            int[] cur = stack.peek();
            int x = cur[0], y = cur[1];
            java.util.List<int[]> neighbors = new java.util.ArrayList<>();
            for (int[] d : dirs) {
                int nx = x + d[0], ny = y + d[1];
                if (inside(nx, ny, w, h) && !free[ny][nx]) neighbors.add(new int[]{nx, ny});
            }
            if (neighbors.isEmpty()) { stack.pop(); continue; }
            java.util.Collections.shuffle(neighbors, rnd);
            int[] nxt = neighbors.get(0);
            int nx = nxt[0], ny = nxt[1];
            // Ouvrir le mur entre (x,y) et (nx,ny) pas à pas
            int mx = x + Integer.signum(nx - x);
            int my = y + Integer.signum(ny - y);
            while (mx != nx || my != ny) {
                if (inside(mx, my, w, h)) free[my][mx] = true;
                mx += Integer.signum(nx - x);
                my += Integer.signum(ny - y);
            }
            free[ny][nx] = true;
            stack.push(new int[]{nx, ny});
        }
    }

    private Position pickBorderEntrance(boolean[][] free, int w, int h) {
        java.util.List<Position> options = new java.util.ArrayList<>();
        for (int x = 0; x < w; x++) {
            if (h > 1 && free[Math.min(1, h - 1)][x]) options.add(new Position(x, 0));
            if (h > 1 && free[Math.max(h - 2, 0)][x]) options.add(new Position(x, h - 1));
        }
        for (int y = 0; y < h; y++) {
            if (w > 1 && free[y][Math.min(1, w - 1)]) options.add(new Position(0, y));
            if (w > 1 && free[y][Math.max(w - 2, 0)]) options.add(new Position(w - 1, y));
        }
        if (options.isEmpty()) {
            for (int y = 0; y < h; y++) for (int x = 0; x < w; x++) if (free[y][x]) { options.add(new Position(x, y)); break; }
        }
        return options.get(rnd.nextInt(Math.max(1, options.size())));
    }

    private int[][] bfsDistances(boolean[][] free, int w, int h, Position start) {
        int[][] dist = new int[h][w];
        for (int y = 0; y < h; y++) java.util.Arrays.fill(dist[y], -1);
        if (!inside(start.getX(), start.getY(), w, h)) return dist;
        java.util.ArrayDeque<Position> q = new java.util.ArrayDeque<>();
        q.add(start);
        dist[start.getY()][start.getX()] = 0;
        int[][] d4 = {{1,0},{-1,0},{0,1},{0,-1}};
        while (!q.isEmpty()) {
            Position p = q.poll();
            for (int[] d : d4) {
                int nx = p.getX() + d[0], ny = p.getY() + d[1];
                if (inside(nx, ny, w, h) && free[ny][nx] && dist[ny][nx] == -1) {
                    dist[ny][nx] = dist[p.getY()][p.getX()] + 1;
                    q.add(new Position(nx, ny));
                }
            }
        }
        return dist;
    }

    private Position chooseFarthestBorder(int[][] dist, int w, int h, int minDist) {
        Position best = null;
        int bestD = -1;
        for (int x = 0; x < w; x++) {
            int dTop = dist[0][x];
            int dBot = dist[h - 1][x];
            if (dTop >= minDist && dTop > bestD) { bestD = dTop; best = new Position(x, 0); }
            if (dBot >= minDist && dBot > bestD) { bestD = dBot; best = new Position(x, h - 1); }
        }
        for (int y = 0; y < h; y++) {
            int dL = dist[y][0];
            int dR = dist[y][w - 1];
            if (dL >= minDist && dL > bestD) { bestD = dL; best = new Position(0, y); }
            if (dR >= minDist && dR > bestD) { bestD = dR; best = new Position(w - 1, y); }
        }
        return best;
    }

    private Position farthestCell(int[][] dist, int w, int h) {
        Position best = new Position(0, 0);
        int bestD = -1;
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                if (dist[y][x] > bestD) { bestD = dist[y][x]; best = new Position(x, y); }
            }
        }
        return best;
    }

    private int ensureOdd(int v) { return (v % 2 == 0 ? v + 1 : v); }

    private List<Position> buildLongPath(int w, int h, Position start, int targetLen) {
        boolean[][] used = new boolean[h][w];
        List<Position> best = new ArrayList<>();
        dfs(start.getX(), start.getY(), w, h, used, new ArrayList<>(), targetLen, best);
        return best;
    }

    private void dfs(int x, int y, int w, int h, boolean[][] used, List<Position> cur, int targetLen, List<Position> best) {
        if (!inside(x, y, w, h) || used[y][x]) return;
        used[y][x] = true;
        cur.add(new Position(x, y));
        if (cur.size() > best.size()) {
            best.clear();
            best.addAll(cur);
            if (best.size() >= targetLen) {
                // good enough; continue a bit to randomize
            }
        }
        List<int[]> dirs = new ArrayList<>();
        dirs.add(new int[]{1, 0});
        dirs.add(new int[]{-1, 0});
        dirs.add(new int[]{0, 1});
        dirs.add(new int[]{0, -1});
        Collections.shuffle(dirs, rnd);
        for (int[] d : dirs) {
            int nx = x + d[0], ny = y + d[1];
            // avoid dead ends by preferring moves that don't immediately trap
            if (inside(nx, ny, w, h) && !used[ny][nx]) {
                dfs(nx, ny, w, h, used, cur, targetLen, best);
            }
        }
        cur.remove(cur.size() - 1);
        used[y][x] = false;
    }

    private boolean inside(int x, int y, int w, int h) { return x >= 0 && y >= 0 && x < w && y < h; }

    private Position pickBorderNear(int w, int h, Position p) {
        // Try projecting to nearest border while staying inside bounds
        List<Position> candidates = new ArrayList<>();
        candidates.add(new Position(p.getX(), 0));
        candidates.add(new Position(p.getX(), h - 1));
        candidates.add(new Position(0, p.getY()));
        candidates.add(new Position(w - 1, p.getY()));
        // pick the farthest candidate from start to increase path length visually
        return candidates.stream().min((a, b) -> Integer.compare(dist(a, p), dist(b, p))).orElse(null);
    }

    private int dist(Position a, Position b) { return Math.abs(a.getX() - b.getX()) + Math.abs(a.getY() - b.getY()); }
}


