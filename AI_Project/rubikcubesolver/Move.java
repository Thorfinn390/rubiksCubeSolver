package rubikcubesolver;

public enum Move {
    U(0, 1), U2(0, 2), U_PRIME(0, 3),
    R(1, 1), R2(1, 2), R_PRIME(1, 3),
    F(2, 1), F2(2, 2), F_PRIME(2, 3),
    D(3, 1), D2(3, 2), D_PRIME(3, 3),
    L(4, 1), L2(4, 2), L_PRIME(4, 3),
    B(5, 1), B2(5, 2), B_PRIME(5, 3);

    private final int faceIndex; // 0=U,1=R,2=F,3=D,4=L,5=B
    private final int turns; // 1=clockwise, 2=180, 3=counter-clockwise

    Move(int faceIndex, int turns) {
        this.faceIndex = faceIndex;
        this.turns = turns;
    }

    public int getFaceIndex() {
        return faceIndex;
    }

    public int getTurns() {
        return turns;
    }

    public static Move[] allMoves() {
        return values();
    }

    public static Move fromString(String s) {
        switch (s) {
            case "U":
                return U;
            case "U2":
                return U2;
            case "U'":
                return U_PRIME;

            case "R":
                return R;
            case "R2":
                return R2;
            case "R'":
                return R_PRIME;

            case "F":
                return F;
            case "F2":
                return F2;
            case "F'":
                return F_PRIME;

            case "D":
                return D;
            case "D2":
                return D2;
            case "D'":
                return D_PRIME;

            case "L":
                return L;
            case "L2":
                return L2;
            case "L'":
                return L_PRIME;

            case "B":
                return B;
            case "B2":
                return B2;
            case "B'":
                return B_PRIME;

            default:
                throw new IllegalArgumentException("Invalid move string: " + s);
        }
    }

    @Override
    public String toString() {
        switch (this) {
            case U:
                return "U";
            case U2:
                return "U2";
            case U_PRIME:
                return "U'";
            case R:
                return "R";
            case R2:
                return "R2";
            case R_PRIME:
                return "R'";
            case F:
                return "F";
            case F2:
                return "F2";
            case F_PRIME:
                return "F'";
            case D:
                return "D";
            case D2:
                return "D2";
            case D_PRIME:
                return "D'";
            case L:
                return "L";
            case L2:
                return "L2";
            case L_PRIME:
                return "L'";
            case B:
                return "B";
            case B2:
                return "B2";
            case B_PRIME:
                return "B'";
            default:
                return super.toString();
        }
    }
}
