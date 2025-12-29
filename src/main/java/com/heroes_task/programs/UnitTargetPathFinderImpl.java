package com.heroes_task.programs;

import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.Edge;
import com.battle.heroes.army.programs.UnitTargetPathFinder;

import java.util.*;

public class UnitTargetPathFinderImpl implements UnitTargetPathFinder {
    private static final int WIDTH = 27;
    private static final int HEIGHT = 21;

    private static final int[] DX = {-1, -1, -1, 0, 0, 1, 1, 1};
    private static final int[] DY = {-1, 0, 1, -1, 1, -1, 0, 1};

    public List<Edge> getTargetPath(Unit attackUnit,
                                    Unit targetUnit,
                                    List<Unit> existingUnitList) {

        boolean[][] blocked = new boolean[WIDTH][HEIGHT];

        for (Unit unit : existingUnitList) {
            if (!unit.equals(targetUnit)) {
                blocked[unit.getxCoordinate()][unit.getyCoordinate()] = true;
            }
        }

        int startX = attackUnit.getxCoordinate();
        int startY = attackUnit.getyCoordinate();
        int targetX = targetUnit.getxCoordinate();
        int targetY = targetUnit.getyCoordinate();

        PriorityQueue<Node> openSet =
                new PriorityQueue<>(Comparator.comparingInt(n -> n.f));

        boolean[][] closed = new boolean[WIDTH][HEIGHT];
        int[][] gScore = new int[WIDTH][HEIGHT];
        Edge[][] parent = new Edge[WIDTH][HEIGHT];

        for (int[] row : gScore) {
            Arrays.fill(row, Integer.MAX_VALUE);
        }

        int hStart = heuristic(startX, startY, targetX, targetY);
        gScore[startX][startY] = 0;
        openSet.add(new Node(startX, startY, 0, hStart));

        while (!openSet.isEmpty()) {
            Node current = openSet.poll();

            if (current.x == targetX && current.y == targetY) {
                return buildPath(parent, current.x, current.y);
            }

            if (closed[current.x][current.y]) {
                continue;
            }
            closed[current.x][current.y] = true;

            for (int i = 0; i < 8; i++) {
                int nx = current.x + DX[i];
                int ny = current.y + DY[i];

                if (!isValid(nx, ny, blocked, closed)) {
                    continue;
                }

                int tentativeG = gScore[current.x][current.y] + 1;

                if (tentativeG < gScore[nx][ny]) {
                    gScore[nx][ny] = tentativeG;
                    parent[nx][ny] = new Edge(current.x, current.y);

                    int f = tentativeG + heuristic(nx, ny, targetX, targetY);
                    openSet.add(new Node(nx, ny, tentativeG, f));
                }
            }
        }

        return Collections.emptyList();
    }

    private boolean isValid(int x, int y,
                            boolean[][] blocked,
                            boolean[][] closed) {

        return x >= 0 && x < WIDTH &&
                y >= 0 && y < HEIGHT &&
                !blocked[x][y] &&
                !closed[x][y];
    }

    private int heuristic(int x, int y, int tx, int ty) {
        return Math.max(Math.abs(x - tx), Math.abs(y - ty));
    }

    private List<Edge> buildPath(Edge[][] parent, int x, int y) {
        List<Edge> path = new ArrayList<>();
        Edge current = new Edge(x, y);

        while (current != null) {
            path.add(current);
            current = parent[current.getX()][current.getY()];
        }

        Collections.reverse(path);
        return path;
    }
}