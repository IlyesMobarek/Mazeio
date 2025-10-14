package labyrinthe.modele;

import java.util.*;

public class MazeGenerator {

    private final Random rnd = new Random();

    public Maze generate(int width, int height, int wallPercent) {
        wallPercent = Math.max(0, Math.min(100, wallPercent));

        boolean[][] free = new boolean[height][width];
        Position entry;
        Position exit;
        if(rnd.nextInt(2) == 0){
            entry = new Position(0, rnd.nextInt(height));
            exit  = new Position(width-1, rnd.nextInt(height));
        }else {
            entry = new Position(rnd.nextInt(width), 0);
            exit = new Position(rnd.nextInt(width), height-1);
        }
        List<Position> path = buildPathDFS(width, height, entry, exit);

        Set<Position> pathSet = new HashSet<>(path);
        for (Position p : path) {
            free[p.getY()][p.getX()] = true;
        }

        double wallProb = wallPercent / 100.0;
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                Position p = new Position(x, y);
                if (pathSet.contains(p)) continue;
                boolean blocked = rnd.nextDouble() < wallProb;
                free[y][x] = !blocked;
            }
        }

        free[entry.getY()][entry.getX()] = true;
        free[exit.getY()][exit.getX()]   = true;

        return new Maze(width, height, free, entry, exit);
    }

    private List<Position> buildPathDFS(int w, int h, Position start, Position goal) {
        boolean[][] visited = new boolean[h][w];
        Deque<Position> stack = new ArrayDeque<>();
        Map<Position, Position> parent = new HashMap<>();

        stack.push(start);
        visited[start.getY()][start.getX()] = true;

        int[][] dirs = new int[][] {{1,0},{-1,0},{0,1},{0,-1}};

        while (!stack.isEmpty()) {
            Position cur = stack.peek();
            if (cur.equals(goal)) {
                return reconstructPath(parent, start, goal);
            }
            List<Position> neighbors = new ArrayList<>();
            for (int[] d : dirs) {
                int nx = cur.getX() + d[0], ny = cur.getY() + d[1];
                if (nx >= 0 && ny >= 0 && nx < w && ny < h && !visited[ny][nx]) {
                    neighbors.add(new Position(nx, ny));
                }
            }
            if (neighbors.isEmpty()) {
                stack.pop();
            } else {
                neighbors.sort(Comparator.comparingInt(p ->
                        Math.abs(goal.getX() - p.getX()) + Math.abs(goal.getY() - p.getY())));
                int pick = rnd.nextInt(Math.min(2, neighbors.size()));
                Position next = neighbors.get(pick);
                visited[next.getY()][next.getX()] = true;
                parent.put(next, cur);
                stack.push(next);
            }
        }
        return fallbackStraightLine(start, goal);
    }

    private List<Position> reconstructPath(Map<Position, Position> parent, Position start, Position goal) {
        List<Position> path = new ArrayList<>();
        Position cur = goal;
        while (!cur.equals(start)) {
            path.add(cur);
            cur = parent.get(cur);
            if (cur == null) break;
        }
        path.add(start);
        Collections.reverse(path);
        return path;
    }

    private List<Position> fallbackStraightLine(Position start, Position goal) {
        List<Position> path = new ArrayList<>();
        int x = start.getX(), y = start.getY();
        path.add(new Position(x, y));
        while (x != goal.getX()) { x += (goal.getX() > x ? 1 : -1); path.add(new Position(x, y)); }
        while (y != goal.getY()) { y += (goal.getY() > y ? 1 : -1); path.add(new Position(x, y)); }
        return path;
    }
}
