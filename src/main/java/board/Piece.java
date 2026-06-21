package board;

public abstract class Piece {

    protected Position position;
    private final Board board;
    private int moveCount;

    protected Piece(Board board) {
        this.board = board;
    }

    public Position getPosition() {
        return position;
    }

    public Board getBoard() {
        return board;
    }

    public int getMoveCount() {
        return moveCount;
    }

    public void increaseMoveCount() {
        moveCount++;
    }

    public void decreaseMoveCount() {
        moveCount--;
    }

    public boolean possibleMove(Position position) {
        return possibleMoves()[position.getRow()][position.getColumn()];
    }

    public boolean hasAnyPossibleMove() {
        boolean[][] possibleMoves = possibleMoves();
        for (boolean[] possibleMove : possibleMoves) {
            for (boolean value : possibleMove) {
                if (value) {
                    return true;
                }
            }
        }
        return false;
    }

    public abstract boolean[][] possibleMoves();
}