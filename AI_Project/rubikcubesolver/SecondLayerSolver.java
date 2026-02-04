package rubikcubesolver;

import java.util.ArrayList;
import java.util.List;

public class SecondLayerSolver {

    private static final int MAX_DEPTH = 10;

    private static final Move[] MOVES = Move.allMoves();

    private static final Move[] path = new Move[30];
    private static boolean solved;

    public static List<Move> solveSecondLayer(Cube start) {
        if (isSecondLayerSolved(start)) {
            return new ArrayList<>();
        }

        Cube cube = start.clone();

        int bound = heuristic(cube);
        if (bound < 0) bound = 0;

        while (bound <= MAX_DEPTH) {
            solved = false;
            int t = search(cube, 0, -1, bound);
            if (solved) {
                List<Move> result = new ArrayList<>();
                for (int i = 0; i < t; i++) {
                    result.add(path[i]);
                }
                return result;
            }
            if (t == Integer.MAX_VALUE) {
                break;
            }
            bound = t; // increase IDA* bound
        }
        return new ArrayList<>();
    }

    private static int search(Cube cube, int depth, int lastFace, int bound) {
        int h = heuristic(cube);
        int f = depth + h;

        if (f > bound) {
            return f;
        }

        if (isSecondLayerSolved(cube)) {
            solved = true;
            return depth;
        }

        int min = Integer.MAX_VALUE;

        for (Move m : MOVES) {
            int face = m.getFaceIndex();

            if (face == lastFace) {
                continue;
            }

            if (lastFace != -1 && isOppositeFace(face, lastFace)) {
                continue;
            }

            cube.applyMove(m);
            path[depth] = m;

            int t = search(cube, depth + 1, face, bound);

            undo(cube, m);

            if (solved) {
                return t;
            }
            if (t < min) {
                min = t;
            }
        }

        return min;
    }

    private static int heuristic(Cube cube) {
        int mis = 0;

        for (int i = 4; i <= 7; i++) {
            if (cube.cp[i] != i || cube.co[i] != 0) {
                mis++;
            }
        }

        for (int i = 4; i <= 7; i++) {
            if (cube.ep[i] != i || cube.eo[i] != 0) {
                mis++;
            }
        }

        for (int i = 8; i <= 11; i++) {
            if (cube.ep[i] != i || cube.eo[i] != 0) {
                mis++;
            }
        }

        return (mis + 7) / 8;
    }

    private static boolean isSecondLayerSolved(Cube cube) {
        if (!cube.isFirstLayerSolved()) {
            return false;
        }
        for (int i = 8; i <= 11; i++) {
            if (cube.ep[i] != i || cube.eo[i] != 0) {
                return false;
            }
        }
        return true;
    }

    private static boolean isOppositeFace(int f1, int f2) {
        return (f1 == 0 && f2 == 3) || (f1 == 3 && f2 == 0) ||
                (f1 == 1 && f2 == 4) || (f1 == 4 && f2 == 1) ||
                (f1 == 2 && f2 == 5) || (f1 == 5 && f2 == 2);
    }

    private static void undo(Cube cube, Move m) {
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
