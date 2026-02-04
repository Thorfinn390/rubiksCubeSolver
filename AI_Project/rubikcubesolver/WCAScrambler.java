package rubikcubesolver;

import java.util.*;

public class WCAScrambler {

    private static final String[] MOVES = {
            "U", "U'", "U2",
            "D", "D'", "D2",
            "L", "L'", "L2",
            "R", "R'", "R2",
            "F", "F'", "F2",
            "B", "B'", "B2"
    };

    private static int faceGroup(String move) {
        char f = move.charAt(0);
        return switch (f) {
            case 'U', 'D' -> 0;
            case 'L', 'R' -> 1;
            default -> 2;
        };
    }

    public static List<String> generateScramble(int length, Random rng) {
        List<String> scramble = new ArrayList<>();
        String last = "";

        while (scramble.size() < length) {
            String move = MOVES[rng.nextInt(MOVES.length)];

            if (!last.isEmpty()) {
                if (faceGroup(move) == faceGroup(last))
                    continue;
            }

            scramble.add(move);
            last = move;
        }
        return scramble;
    }
}
