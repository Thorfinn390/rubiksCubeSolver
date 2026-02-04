package rubikcubesolver;
import java.util.*;


public class Cube implements Cloneable {

    public int[] cp = new int[8];
    public int[] co = new int[8];

    public int[] ep = new int[12];
    public int[] eo = new int[12];

    public Cube() {
        setSolved();
    }

    public final void setSolved() {
        for (int i = 0; i < 8; i++) {
            cp[i] = i;
            co[i] = 0;
        }
        for (int i = 0; i < 12; i++) {
            ep[i] = i;
            eo[i] = 0;
        }
    }

    @Override
    public Cube clone() {
        Cube c = new Cube();
        System.arraycopy(this.cp, 0, c.cp, 0, 8);
        System.arraycopy(this.co, 0, c.co, 0, 8);
        System.arraycopy(this.ep, 0, c.ep, 0, 12);
        System.arraycopy(this.eo, 0, c.eo, 0, 12);
        return c;
    }

    public boolean isSolved() {
        for (int i = 0; i < 8; i++) {
            if (cp[i] != i || co[i] != 0) return false;
        }
        for (int i = 0; i < 12; i++) {
            if (ep[i] != i || eo[i] != 0) return false;
        }
        return true;
    }

    public boolean isFirstLayerSolved() {
        for (int i = 4; i <= 7; i++) {
            if (cp[i] != i || co[i] != 0) return false;
        }
        for (int i = 4; i <= 7; i++) {
            if (ep[i] != i || eo[i] != 0) return false;
        }
        return true;
    }

    public void applyMove(Move m) {
        int face = m.getFaceIndex();
        int turns = m.getTurns();
        for (int i = 0; i < turns; i++) {
            quarterTurn(face);
        }
    }

    public void applyMoves(List<Move> moves) {
        if (moves == null) return;
        for (Move m : moves) {
            applyMove(m);
        }
    }

    public static Cube fromScramble(List<Move> scramble) {
        Cube c = new Cube();
        c.applyMoves(scramble);
        return c;
    }

    public static List<Move> randomScramble(int length, Random rng) {
        List<Move> moves = new ArrayList<>();
        Move[] all = Move.allMoves();
        int lastFace = -1;

        for (int i = 0; i < length; i++) {
            Move m;
            while (true) {
                m = all[rng.nextInt(all.length)];
                if (m.getFaceIndex() != lastFace) break;
            }
            moves.add(m);
            lastFace = m.getFaceIndex();
        }
        return moves;
    }

    private void quarterTurn(int face) {
        switch (face) {
            case 0: turnU(); break;
            case 1: turnR(); break;
            case 2: turnF(); break;
            case 3: turnD(); break;
            case 4: turnL(); break;
            case 5: turnB(); break;
            default:
                throw new IllegalArgumentException("Unknown face index: " + face);
        }
    }

    private void cycle4(int[] arr, int a, int b, int c, int d) {
        int t = arr[a];
        arr[a] = arr[d];
        arr[d] = arr[c];
        arr[c] = arr[b];
        arr[b] = t;
    }

    private void turnU() {
        cycle4(cp, 0, 1, 2, 3);
        cycle4(ep, 0, 1, 2, 3);
    }

    private void turnD() {
        cycle4(cp, 4, 5, 6, 7);
        cycle4(ep, 4, 5, 6, 7);
    }

    private void turnR() {
        cycle4(cp, 0, 3, 7, 4);

        int[] oldCo = co.clone();
        co[0] = (oldCo[4] + 2) % 3;
        co[3] = (oldCo[0] + 1) % 3;
        co[7] = (oldCo[3] + 2) % 3;
        co[4] = (oldCo[7] + 1) % 3;

        cycle4(ep, 0, 11, 4, 8);
    }

    private void turnL() {
        cycle4(cp, 1, 5, 6, 2);

        int[] oldCo = co.clone();
        co[1] = (oldCo[2] + 1) % 3;
        co[5] = (oldCo[1] + 2) % 3;
        co[6] = (oldCo[5] + 1) % 3;
        co[2] = (oldCo[6] + 2) % 3;

        cycle4(ep, 2, 9, 6, 10);
    }

    private void turnF() {
        cycle4(cp, 0, 4, 5, 1);

        int[] oldCo = co.clone();
        co[0] = (oldCo[1] + 2) % 3;
        co[4] = (oldCo[0] + 1) % 3;
        co[5] = (oldCo[4] + 2) % 3;
        co[1] = (oldCo[5] + 1) % 3;

        cycle4(ep, 1, 8, 5, 9);

        int[] oldEo = eo.clone();
        eo[1]  = oldEo[9] ^ 1;
        eo[8]  = oldEo[1] ^ 1;
        eo[5]  = oldEo[8] ^ 1;
        eo[9]  = oldEo[5] ^ 1;
    }

    private void turnB() {
        cycle4(cp, 2, 6, 7, 3);

        int[] oldCo = co.clone();
        co[2] = (oldCo[3] + 2) % 3;
        co[6] = (oldCo[2] + 1) % 3;
        co[7] = (oldCo[6] + 2) % 3;
        co[3] = (oldCo[7] + 1) % 3;

        cycle4(ep, 3, 10, 7, 11);

        int[] oldEo = eo.clone();
        eo[3]  = oldEo[11] ^ 1;
        eo[10] = oldEo[3]  ^ 1;
        eo[7]  = oldEo[10] ^ 1;
        eo[11] = oldEo[7]  ^ 1;
    }

    public String shortString() {
        return "cp=" + Arrays.toString(cp) +
                " co=" + Arrays.toString(co) +
                " ep=" + Arrays.toString(ep) +
                " eo=" + Arrays.toString(eo);
    }
}