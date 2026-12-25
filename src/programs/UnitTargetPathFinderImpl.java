package programs;

import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.Edge;
import com.battle.heroes.army.programs.UnitTargetPathFinder;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Queue;

public class UnitTargetPathFinderImpl implements UnitTargetPathFinder {
    private static final int WIDTH = 27;
    private static final int HEIGHT = 21;

    @Override
    public List<Edge> getTargetPath(Unit attackUnit, Unit targetUnit, List<Unit> existingUnitList) {
        boolean[][] blocked = new boolean[WIDTH][HEIGHT];
        for (Unit unit : existingUnitList) {
            if (unit.isAlive()) {
                blocked[unit.getxCoordinate()][unit.getyCoordinate()] = true;
            }
        }
        int targetX = targetUnit.getxCoordinate();
        int targetY = targetUnit.getyCoordinate();
        blocked[targetX][targetY] = false;

        Edge[][] previous = new Edge[WIDTH][HEIGHT];
        Queue<Edge> queue = new ArrayDeque<>();
        queue.add(new Edge(attackUnit.getxCoordinate(), attackUnit.getyCoordinate()));
        blocked[attackUnit.getxCoordinate()][attackUnit.getyCoordinate()] = true;

        while (!queue.isEmpty()) {
            Edge current = queue.remove();
            if (current.getX() == targetX && current.getY() == targetY) {
                List<Edge> path = new ArrayList<>();
                for (Edge step = current; step != null; step = previous[step.getX()][step.getY()]) {
                    path.add(step);
                }
                Collections.reverse(path);
                return path;
            }

            for (int x = current.getX() - 1; x <= current.getX() + 1; x++) {
                for (int y = current.getY() - 1; y <= current.getY() + 1; y++) {
                    if (x < 0 || x >= WIDTH || y < 0 || y >= HEIGHT || blocked[x][y]) {
                        continue;
                    }
                    blocked[x][y] = true;
                    previous[x][y] = current;
                    queue.add(new Edge(x, y));
                }
            }
        }
        return Collections.emptyList();
    }
}
