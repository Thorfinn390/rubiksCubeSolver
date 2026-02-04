package rubikcubesolver;
import java.util.*;

public class FirstLayerSolver {

    private static final int MAX_DEPTH = 10;

    public static List<Move> solveFirstLayer(Cube start) {
        if (start.isFirstLayerSolved()) {
            return new ArrayList<>();
        }
        Move[] allMoves = Move.allMoves();

        for (int bound = 0; bound <= MAX_DEPTH; bound++) {
            List<Move> path = new ArrayList<>();
            if (dfs(start.clone(), bound, -1, path, allMoves)) {
                return path;
            }
        }
        return new ArrayList<>();
    }

    private static int firstLayerHeuristic(Cube cube) {
        int miss = 0;
        for (int i = 4; i <= 7; i++) {
            if (cube.cp[i] != i || cube.co[i] != 0)
                miss++;
        }
        for (int i = 4; i <= 7; i++) {
            if (cube.ep[i] != i || cube.eo[i] != 0)
                miss++;
        }
        return (miss + 1) / 2;
    }

    private static boolean dfs(Cube cube, int remainingDepth, int lastFace,
                               List<Move> path, Move[] allMoves) {
        if (cube.isFirstLayerSolved())
            return true;

        int h = firstLayerHeuristic(cube);
        if (h > remainingDepth)
            return false;

        if (remainingDepth == 0)
            return false;

        for (Move m : allMoves) {
            int face = m.getFaceIndex();
            if (face == lastFace)
                continue;

            Cube next = cube.clone();
            next.applyMove(m);
            path.add(m);
            if (dfs(next, remainingDepth - 1, face, path, allMoves)) {
                return true;
            }
            path.remove(path.size() - 1);
        }
        return false;
    }

}
