package chess;

import board.Board;
import board.Position;

public class Queen extends ChessPiece {

    public Queen(Board board, Color color, ChessMatch chessMatch) {
        super(board, color, chessMatch);
    }

    @Override
    protected char getSymbol() {
        return 'Q';
    }

    @Override
    public boolean[][] possibleMoves() {
        boolean[][] moves = new boolean[getBoard().getRows()][getBoard().getColumns()];
        Position position = new Position(0, 0);

        int[][] directions = {
                {-1, 0},
                {1, 0},
                {0, -1},
                {0, 1},
                {-1, -1},
                {-1, 1},
                {1, 1},
                {1, -1}
        };

        for (int[] direction : directions) {
            position.setRow(getPosition().getRow() + direction[0]);
            position.setColumn(getPosition().getColumn() + direction[1]);
            while (getBoard().positionExists(position) && !isThereOwnPiece(position)) {
                moves[position.getRow()][position.getColumn()] = true;
                if (getBoard().thereIsAPiece(position)) {
                    break;
                }
                position.setRow(position.getRow() + direction[0]);
                position.setColumn(position.getColumn() + direction[1]);
            }
        }

        return moves;
    }
}