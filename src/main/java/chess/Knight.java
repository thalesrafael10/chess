package chess;

import board.Board;
import board.Position;

public class Knight extends ChessPiece {

    public Knight(Board board, Color color, ChessMatch chessMatch) {
        super(board, color, chessMatch);
    }

    @Override
    protected char getSymbol() {
        return 'N';
    }

    @Override
    public boolean[][] possibleMoves() {
        boolean[][] moves = new boolean[getBoard().getRows()][getBoard().getColumns()];
        Position position = new Position(0, 0);

        int[][] directions = {
                {-2, -1},
                {-2, 1},
                {-1, 2},
                {1, 2},
                {2, 1},
                {2, -1},
                {1, -2},
                {-1, -2}
        };

        for (int[] direction : directions) {
            position.setRow(getPosition().getRow() + direction[0]);
            position.setColumn(getPosition().getColumn() + direction[1]);
            if (getBoard().positionExists(position) && !isThereOwnPiece(position)) {
                moves[position.getRow()][position.getColumn()] = true;
            }
        }

        return moves;
    }
}