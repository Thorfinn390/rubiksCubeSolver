package rubikcubesolver;
import java.util.*;

public class LLEdgePDB {

    private static final Move[] MOVES = Move.allMoves();

    private static final int EDGE_COUNT   = 4;
    private static final int TOTAL_EDGES  = 12;

    private static final int PERM_COUNT   = 11880;
    private static final int ORI_COUNT    = 16;
    private static final int SIZE         = PERM_COUNT * ORI_COUNT;

    private final int[] dist = new int[SIZE];

    private static final LLEdgePDB INSTANCE = new LLEdgePDB();

    private LLEdgePDB() {
        Arrays.fill(dist, -1);
        build();
    }

    public static LLEdgePDB getInstance() {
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

        System.out.println("LLEdgePDB built (" + count + " states)");
    }

    private static int encode(Cube cube) {

        int[] pos = new int[EDGE_COUNT];
        int[] ori = new int[EDGE_COUNT];

        for (int slot = 0; slot < TOTAL_EDGES; slot++) {
            int id = cube.ep[slot];
            if (id >= 0 && id < EDGE_COUNT) {
                pos[id] = slot;
                ori[id] = cube.eo[slot] & 1;
            }
        }

        int permIndex = rankPermutation4(pos, TOTAL_EDGES);
        int oriIndex = (ori[0] << 3) | (ori[1] << 2) | (ori[2] << 1) | ori[3];

        return permIndex * ORI_COUNT + oriIndex;
    }

    private static int rankPermutation4(int[] pos, int total) {
        boolean[] used = new boolean[total];
        int rank = 0;

        for (int i = 0; i < 4; i++) {
            int p = pos[i];
            int smaller = 0;
            for (int v = 0; v < p; v++) {
                if (!used[v]) smaller++;
            }
            rank = rank * (total - i) + smaller;
            used[p] = true;
        }
        return rank;
    }
}
