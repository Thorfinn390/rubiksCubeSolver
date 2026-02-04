package rubikcubesolver;

import java.util.*;

public class Main {

    public static void main(String[] args) {

        Scanner in = new Scanner(System.in);

        System.out.println("=== Rubik Cube Solver ===");
        System.out.println("1) Solve random WCA scramble");
        System.out.println("2) Scan real cube with camera");
        System.out.print("Choose option (1/2): ");

        int choice;
        try {
            choice = Integer.parseInt(in.nextLine().trim());
        } catch (Exception e) {
            choice = 1;
        }

        Cube cube;

        if (choice == 2) {
            System.out.println("Starting camera scanner...");
            char[] facelets = CubeScanner.scanCubeInteractive();
            if (facelets == null) {
                System.out.println("Scan cancelled or failed. Exiting.");
                return;
            }

            try {
                cube = cubeFromScannedFacelets(facelets);
            } catch (IllegalArgumentException ex) {
                System.out.println("Error interpreting scanned colors: " + ex.getMessage());
                System.out.println("Check the face order (U,R,F,D,L,B) and orientation, then try again.");
                return;
            }

            System.out.println("Cube state loaded from scanner.");

        } else {
            Random rng = new Random();

            int scrambleLength = 20;
            List<String> scrambleStrings = WCAScrambler.generateScramble(scrambleLength, rng);
            List<Move> scramble = convertToMoves(scrambleStrings);

            System.out.println("SCRAMBLE:");
            System.out.println(String.join(" ", scrambleStrings));
            System.out.println();

            cube = new Cube(); // solved
            for (Move m : scramble) {
                cube.applyMove(m);
            }
            System.out.println("Scramble applied to cube.");
        }

        long tStart = System.nanoTime();
        List<Move> firstLayer = FirstLayerSolver.solveFirstLayer(cube);
        for (Move m : firstLayer) {
            cube.applyMove(m);
        }
        long t1 = System.nanoTime();

        System.out.println("\nFirst layer solution (" + firstLayer.size() + " moves):");
        printMoves(firstLayer);

        List<Move> secondLayer = SecondLayerSolver.solveSecondLayer(cube);
        for (Move m : secondLayer) {
            cube.applyMove(m);
        }
        long t2 = System.nanoTime();

        System.out.println("\nSecond layer solution (" + secondLayer.size() + " moves):");
        printMoves(secondLayer);

        FastIDAStar ida = new FastIDAStar();
        List<Move> lastLayer = ida.solve(cube);
        for (Move m : lastLayer) {
            cube.applyMove(m);
        }
        long t3 = System.nanoTime();

        System.out.println("\nLast layer solution (" + lastLayer.size() + " moves):");
        printMoves(lastLayer);

        System.out.println("\nTOTAL solution length: "
                + (firstLayer.size() + secondLayer.size() + lastLayer.size()) + " moves");

        double msFirst  = (t1 - tStart) / 1_000_000.0;
        double msSecond = (t2 - t1) / 1_000_000.0;
        double msLast   = (t3 - t2) / 1_000_000.0;
        double msTotal  = (t3 - tStart) / 1_000_000.0;

        System.out.printf("Time: F1 = %.2f ms, F2 = %.2f ms, LL = %.2f ms, total = %.2f ms%n",
                msFirst, msSecond, msLast, msTotal);

        System.out.println("\nIs cube solved? " + cube.isSolved());
    }

    private static Cube cubeFromScannedFacelets(char[] facelets) {
        if (facelets == null || facelets.length != 54) {
            throw new IllegalArgumentException("Expected 54 facelets, got " +
                    (facelets == null ? 0 : facelets.length));
        }

        char[] faceColor = new char[6];
        faceColor[0] = facelets[4];
        faceColor[1] = facelets[13];
        faceColor[2] = facelets[22];
        faceColor[3] = facelets[31];
        faceColor[4] = facelets[40];
        faceColor[5] = facelets[49];

        int[][] CF = {
                { 8,  9, 20 },
                { 6, 18, 38 },
                { 0, 36, 47 },
                { 2, 45, 11 },
                { 29, 26, 15 },
                { 27, 44, 24 },
                { 33, 53, 42 },
                { 35, 17, 51 }
        };

        int[][] CCI = {
                { 0, 1, 2 }, // URF
                { 0, 2, 4 }, // UFL
                { 0, 4, 5 }, // ULB
                { 0, 5, 1 }, // UBR
                { 3, 2, 1 }, // DFR
                { 3, 4, 2 }, // DLF
                { 3, 5, 4 }, // DBL
                { 3, 1, 5 }  // DRB
        };

        int[][] EF = {
                {  5, 10 },
                {  7, 19 },
                {  3, 37 },
                {  1, 46 },
                { 32, 16 },
                { 28, 25 },
                { 30, 43 },
                { 34, 52 },
                { 23, 12 },
                { 21, 41 },
                { 50, 39 },
                { 47, 14 }
        };

        int[][] ECI = {
                { 0, 1 }, { 0, 2 }, { 0, 4 }, { 0, 5 },
                { 3, 1 }, { 3, 2 }, { 3, 4 }, { 3, 5 },
                { 2, 1 }, { 2, 4 }, { 5, 4 }, { 5, 1 }
        };

        int[][] ECIAlt = {
                { 1, 0 }, { 0, 2 }, { 4, 0 }, { 0, 5 },
                { 1, 3 }, { 3, 2 }, { 4, 3 }, { 3, 5 },
                { 2, 1 }, { 2, 4 }, { 5, 4 }, { 5, 1 }
        };

        int[] cp = new int[8];
        int[] co = new int[8];
        int[] ep = new int[12];
        int[] eo = new int[12];

        char uCol = faceColor[0];
        char dCol = faceColor[3];

        for (int i = 0; i < 8; i++) {
            char c0 = facelets[CF[i][0]];
            char c1 = facelets[CF[i][1]];
            char c2 = facelets[CF[i][2]];
            char[] cols = { c0, c1, c2 };

            boolean found = false;
            for (int j = 0; j < 8 && !found; j++) {
                char[] base = {
                        faceColor[CCI[j][0]],
                        faceColor[CCI[j][1]],
                        faceColor[CCI[j][2]]
                };

                if (sameMultiset(cols, base)) {
                    cp[i] = j;

                    for (int ori = 0; ori < 3; ori++) {
                        if (cols[ori] == uCol || cols[ori] == dCol) {
                            co[i] = ori % 3;
                            break;
                        }
                    }

                    found = true;
                }
            }

            if (!found) {
                System.out.println("\nDEBUG — Corner " + i + " facelet colors = "
                        + cols[0] + ", " + cols[1] + ", " + cols[2]);

                System.out.println("Expected sets:");
                for (int j = 0; j < 8; j++) {
                    System.out.println("Corner " + j + " uses center colors: "
                            + faceColor[CCI[j][0]] + ", "
                            + faceColor[CCI[j][1]] + ", "
                            + faceColor[CCI[j][2]]);
                }

                throw new IllegalArgumentException(
                        "Could not identify corner at position " + i +
                                " → Impossible color combination");
            }


        }

        for (int i = 0; i < 12; i++) {
            char col0 = facelets[EF[i][0]];
            char col1 = facelets[EF[i][1]];
            boolean found = false;

            for (int j = 0; j < 12 && !found; j++) {
                char e0 = faceColor[ECI[j][0]];
                char e1 = faceColor[ECI[j][1]];
                char e0Alt = faceColor[ECIAlt[j][0]];
                char e1Alt = faceColor[ECIAlt[j][1]];

                if (col0 == e0 && col1 == e1) {
                    ep[i] = j;
                    eo[i] = 0;
                    found = true;
                } else if (col0 == e0Alt && col1 == e1Alt) {
                    ep[i] = j;
                    eo[i] = 1;
                    found = true;
                }
            }

            if (!found) {
                throw new IllegalArgumentException(
                        "Could not identify edge at position " + i);
            }
        }

        Cube cube = new Cube();
        System.arraycopy(cp, 0, cube.cp, 0, 8);
        System.arraycopy(co, 0, cube.co, 0, 8);
        System.arraycopy(ep, 0, cube.ep, 0, 12);
        System.arraycopy(eo, 0, cube.eo, 0, 12);

        return cube;
    }

    private static boolean sameMultiset(char[] a, char[] b) {
        char[] aa = a.clone();
        char[] bb = b.clone();
        Arrays.sort(aa);
        Arrays.sort(bb);
        return Arrays.equals(aa, bb);
    }

    private static List<Move> convertToMoves(List<String> scrambleStrings) {
        List<Move> moves = new ArrayList<>();
        for (String s : scrambleStrings) {
            switch (s) {
                case "U": moves.add(Move.U); break;
                case "U2": moves.add(Move.U2); break;
                case "U'": moves.add(Move.U_PRIME); break;

                case "R": moves.add(Move.R); break;
                case "R2": moves.add(Move.R2); break;
                case "R'": moves.add(Move.R_PRIME); break;

                case "F": moves.add(Move.F); break;
                case "F2": moves.add(Move.F2); break;
                case "F'": moves.add(Move.F_PRIME); break;

                case "D": moves.add(Move.D); break;
                case "D2": moves.add(Move.D2); break;
                case "D'": moves.add(Move.D_PRIME); break;

                case "L": moves.add(Move.L); break;
                case "L2": moves.add(Move.L2); break;
                case "L'": moves.add(Move.L_PRIME); break;

                case "B": moves.add(Move.B); break;
                case "B2": moves.add(Move.B2); break;
                case "B'": moves.add(Move.B_PRIME); break;

                default:
                    System.out.println("Unknown move in scramble: " + s);
            }
        }
        return moves;
    }

    private static void printMoves(List<Move> moves) {
        if (moves == null || moves.isEmpty()) {
            System.out.println("(none)");
            return;
        }
        StringBuilder sb = new StringBuilder();
        for (Move m : moves) {
            sb.append(m.toString()).append(" ");
        }
        System.out.println(sb.toString().trim());
    }
}
