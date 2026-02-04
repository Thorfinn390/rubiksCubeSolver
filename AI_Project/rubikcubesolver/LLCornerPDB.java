package rubikcubesolver;
import java.util.*;

public class LLCornerPDB {

    private static final Move[] MOVES = Move.allMoves();

    private static final int PERM_COUNT = 1680; // 8P4
    private static final int ORI_COUNT = 81; // 3^4

    private static final int SIZE = PERM_COUNT * ORI_COUNT;

    private final int[] dist = new int[SIZE];

    private static final LLCornerPDB INSTANCE = new LLCornerPDB();

    private LLCornerPDB() {
        Arrays.fill(dist, -1);
        build();
    }

    public static LLCornerPDB getInstance() {
        return INSTANCE;
    }

    public static int heuristic(Cube c) {
        return INSTANCE.h(c);
    }

    private int h(Cube c) {
        int idx = encode(c);
        int d = dist[idx];
        return (d < 0) ? 0 : d;
    }

    private void build() {
        Queue<Cube> q = new ArrayDeque<>();
        Queue<Integer> depth = new ArrayDeque<>();

        Cube solved = new Cube();
        int idx = encode(solved);
        dist[idx] = 0;

        q.add(solved);
        depth.add(0);

        int count = 0;

        while (!q.isEmpty()) {
            Cube cur = q.poll();
            int d = depth.poll();
            count++;

            for (Move m : MOVES) {
                Cube nxt = cur.clone();
                nxt.applyMove(m);

                int id = encode(nxt);
                if (dist[id] == -1) {
                    dist[id] = d + 1;
                    q.add(nxt);
                    depth.add(d + 1);
                }
            }
        }

        System.out.println("LLCornerPDB built (" + count + " states)");
    }

    private static int encode(Cube cube) {
        int[] pos = new int[4];
        int[] ori = new int[4];

        for (int slot = 0; slot < 8; slot++) {
            int id = cube.cp[slot];
            if (id < 4) {
                pos[id] = slot;
                ori[id] = cube.co[slot];
            }
        }

        int permIndex = rankPermutation4(pos);
        int oriIndex = 0;
        for (int i = 0; i < 4; i++)
            oriIndex = oriIndex * 3 + ori[i];

        return permIndex * ORI_COUNT + oriIndex;
    }

    private static int rankPermutation4(int[] pos) {
        boolean[] used = new boolean[8];
        int rank = 0;

        int[] fact = { 7 * 6 * 5, 6 * 5, 5, 1 };

        for (int i = 0; i < 4; i++) {
            int p = pos[i];
            int count = 0;

            for (int j = 0; j < p; j++) {
                if (!used[j])
                    count++;
            }

            rank += count * fact[i];
            used[p] = true;
        }
        return rank;
    }
}
