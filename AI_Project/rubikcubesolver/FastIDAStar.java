package rubikcubesolver;
import java.util.*;

public class FastIDAStar {

    private static final Move[] MOVES = Move.allMoves();

    private final Move[] path = new Move[30];
    private boolean solved;

    public FastIDAStar() {
    }

    public List<Move> solve(Cube cube) {
        int bound = heuristic(cube);
        while (true) {
            solved = false;
            int t = search(cube, 0, -1, bound);
            if (solved) {
                List<Move> sol = new ArrayList<>();
                for (int i = 0; i < t; i++)
                    sol.add(path[i]);
                return sol;
            }
            if (t == Integer.MAX_VALUE)
                return null;
            bound = t;
        }
    }

    private int heuristic(Cube cube) {
        int hc = LLCornerPDB.heuristic(cube);
        int he = LLEdgePDB.heuristic(cube);
        return Math.max(hc, he);
    }

    private int search(Cube cube, int depth, int lastFace, int bound) {

        int h = heuristic(cube);
        int f = depth + h;
        if (f > bound)
            return f;

        if (cube.isSolved()) {
            solved = true;
            return depth;
        }

        int min = Integer.MAX_VALUE;

        for (Move m : MOVES) {
            int face = m.getFaceIndex();

            if (face == lastFace)
                continue;
            if (isOpp(face, lastFace))
                continue;

            cube.applyMove(m);
            path[depth] = m;

            int t = search(cube, depth + 1, face, bound);
            undo(cube, m);

            if (solved)
                return t;
            if (t < min)
                min = t;
        }
        return min;
    }

    private boolean isOpp(int f1, int f2) {
        if (f1 < 0 || f2 < 0)
            return false;
        return (f1 % 3) == (f2 % 3);
    }

    private void undo(Cube cube, Move m) {
        switch (m) {
            case U:
                cube.applyMove(Move.U_PRIME);
                return;
            case U_PRIME:
                cube.applyMove(Move.U);
                return;
            case U2:
                cube.applyMove(Move.U2);
                return;

            case R:
                cube.applyMove(Move.R_PRIME);
                return;
            case R_PRIME:
                cube.applyMove(Move.R);
                return;
            case R2:
                cube.applyMove(Move.R2);
                return;

            case F:
                cube.applyMove(Move.F_PRIME);
                return;
            case F_PRIME:
                cube.applyMove(Move.F);
                return;
            case F2:
                cube.applyMove(Move.F2);
                return;

            case D:
                cube.applyMove(Move.D_PRIME);
                return;
            case D_PRIME:
                cube.applyMove(Move.D);
                return;
            case D2:
                cube.applyMove(Move.D2);
                return;

            case L:
                cube.applyMove(Move.L_PRIME);
                return;
            case L_PRIME:
                cube.applyMove(Move.L);
                return;
            case L2:
                cube.applyMove(Move.L2);
                return;

            case B:
                cube.applyMove(Move.B_PRIME);
                return;
            case B_PRIME:
                cube.applyMove(Move.B);
                return;
            case B2:
                cube.applyMove(Move.B2);
                return;
        }
    }
}
