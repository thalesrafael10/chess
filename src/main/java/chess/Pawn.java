package chess;

import board.Board;
import board.Position;

public class Pawn extends ChessPiece {

    public Pawn(Board board, Color color, ChessMatch chessMatch) {
        super(board, color, chessMatch);
    }

    @Override
    protected char getSymbol() {
        return 'P';
    }

    @Override
    public boolean[][] possibleMoves() {
        boolean[][] moves = new boolean[getBoard().getRows()][getBoard().getColumns()];
        Position position = new Position(0, 0);

        if (getColor() == Color.WHITE) {
            position.setRow(getPosition().getRow() - 1);
            position.setColumn(getPosition().getColumn());
            if (getBoard().positionExists(position) && !getBoard().thereIsAPiece(position)) {
                moves[position.getRow()][position.getColumn()] = true;
            }

            position.setRow(getPosition().getRow() - 2);
            if (getPosition().getRow() == 6) {
                Position intermediate = new Position(getPosition().getRow() - 1, getPosition().getColumn());
                if (getBoard().positionExists(position) && !getBoard().thereIsAPiece(position) && !getBoard().thereIsAPiece(intermediate)) {
                    moves[position.getRow()][position.getColumn()] = true;
                }
            }

            position.setRow(getPosition().getRow() - 1);
            position.setColumn(getPosition().getColumn() - 1);
            if (getBoard().positionExists(position) && isThereOpponentPiece(position)) {
                moves[position.getRow()][position.getColumn()] = true;
            }
            position.setRow(getPosition().getRow() - 1);
            position.setColumn(getPosition().getColumn() + 1);
            if (getBoard().positionExists(position) && isThereOpponentPiece(position)) {
                moves[position.getRow()][position.getColumn()] = true;
            }

            if (getPosition().getRow() == 3) {
                Position left = new Position(getPosition().getRow(), getPosition().getColumn() - 1);
                if (getBoard().positionExists(left) && isThereOpponentPiece(left)
                        && getBoard().piece(left) == getChessMatch().getEnPassantVulnerable()) {
                    moves[left.getRow() - 1][left.getColumn()] = true;
                }
                Position right = new Position(getPosition().getRow(), getPosition().getColumn() + 1);
                if (getBoard().positionExists(right) && isThereOpponentPiece(right)
                        && getBoard().piece(right) == getChessMatch().getEnPassantVulnerable()) {
                    moves[right.getRow() - 1][right.getColumn()] = true;
                }
            }
        } else {
            position.setRow(getPosition().getRow() + 1);
            position.setColumn(getPosition().getColumn());
            if (getBoard().positionExists(position) && !getBoard().thereIsAPiece(position)) {
                moves[position.getRow()][position.getColumn()] = true;
            }

            position.setRow(getPosition().getRow() + 2);
            if (getPosition().getRow() == 1) {
                Position intermediate = new Position(getPosition().getRow() + 1, getPosition().getColumn());
                if (getBoard().positionExists(position) && !getBoard().thereIsAPiece(position) && !getBoard().thereIsAPiece(intermediate)) {
                    moves[position.getRow()][position.getColumn()] = true;
                }
            }

            position.setRow(getPosition().getRow() + 1);
            position.setColumn(getPosition().getColumn() - 1);
            if (getBoard().positionExists(position) && isThereOpponentPiece(position)) {
                moves[position.getRow()][position.getColumn()] = true;
            }
            position.setRow(getPosition().getRow() + 1);
            position.setColumn(getPosition().getColumn() + 1);
            if (getBoard().positionExists(position) && isThereOpponentPiece(position)) {
                moves[position.getRow()][position.getColumn()] = true;
            }

            if (getPosition().getRow() == 4) {
                Position left = new Position(getPosition().getRow(), getPosition().getColumn() - 1);
                if (getBoard().positionExists(left) && isThereOpponentPiece(left)
                        && getBoard().piece(left) == getChessMatch().getEnPassantVulnerable()) {
                    moves[left.getRow() + 1][left.getColumn()] = true;
                }
                Position right = new Position(getPosition().getRow(), getPosition().getColumn() + 1);
                if (getBoard().positionExists(right) && isThereOpponentPiece(right)
                        && getBoard().piece(right) == getChessMatch().getEnPassantVulnerable()) {
                    moves[right.getRow() + 1][right.getColumn()] = true;
                }
            }
        }

        return moves;
    }
}