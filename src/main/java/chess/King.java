package chess;

import board.Board;
import board.Position;

public class King extends ChessPiece {

    public King(Board board, Color color, ChessMatch chessMatch) {
        super(board, color, chessMatch);
    }

    @Override
    protected char getSymbol() {
        return 'K';
    }

    @Override
    public boolean[][] possibleMoves() {
        boolean[][] moves = new boolean[getBoard().getRows()][getBoard().getColumns()];
        Position position = new Position(0, 0);

        int[][] directions = {
                {-1, 0},
                {-1, 1},
                {0, 1},
                {1, 1},
                {1, 0},
                {1, -1},
                {0, -1},
                {-1, -1}
        };

        for (int[] direction : directions) {
            position.setRow(getPosition().getRow() + direction[0]);
            position.setColumn(getPosition().getColumn() + direction[1]);
            if (getBoard().positionExists(position) && !isThereOwnPiece(position)) {
                moves[position.getRow()][position.getColumn()] = true;
            }
        }

        if (getMoveCount() == 0 && !getChessMatch().getCheck()) {
            Position rookPosition = new Position(getPosition().getRow(), getPosition().getColumn() + 3);
            if (testRookForCastling(rookPosition)) {
                Position p1 = new Position(getPosition().getRow(), getPosition().getColumn() + 1);
                Position p2 = new Position(getPosition().getRow(), getPosition().getColumn() + 2);
                if (!getBoard().thereIsAPiece(p1) && !getBoard().thereIsAPiece(p2)
                        && !getChessMatch().squareUnderAttack(p1, getColor())
                        && !getChessMatch().squareUnderAttack(p2, getColor())) {
                    moves[p2.getRow()][p2.getColumn()] = true;
                }
            }

            rookPosition = new Position(getPosition().getRow(), getPosition().getColumn() - 4);
            if (testRookForCastling(rookPosition)) {
                Position p1 = new Position(getPosition().getRow(), getPosition().getColumn() - 1);
                Position p2 = new Position(getPosition().getRow(), getPosition().getColumn() - 2);
                Position p3 = new Position(getPosition().getRow(), getPosition().getColumn() - 3);
                if (!getBoard().thereIsAPiece(p1) && !getBoard().thereIsAPiece(p2) && !getBoard().thereIsAPiece(p3)
                        && !getChessMatch().squareUnderAttack(p1, getColor())
                        && !getChessMatch().squareUnderAttack(p2, getColor())) {
                    moves[p2.getRow()][p2.getColumn()] = true;
                }
            }
        }

        return moves;
    }

    private boolean testRookForCastling(Position position) {
        if (!getBoard().positionExists(position) || !getBoard().thereIsAPiece(position)) {
            return false;
        }
        ChessPiece piece = (ChessPiece) getBoard().piece(position);
        return piece instanceof Rook && piece.getColor() == getColor() && piece.getMoveCount() == 0;
    }
}