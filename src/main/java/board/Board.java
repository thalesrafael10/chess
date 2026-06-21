package board;

import chess.exceptions.BoardException;

public class Board {

    private final int rows;
    private final int columns;
    private final Piece[][] pieces;

    public Board(int rows, int columns) {
        this.rows = rows;
        this.columns = columns;
        pieces = new Piece[rows][columns];
    }

    public int getRows() {
        return rows;
    }

    public int getColumns() {
        return columns;
    }

    public Piece piece(int row, int column) {
        return pieces[row][column];
    }

    public Piece piece(Position position) {
        validatePosition(position);
        return pieces[position.getRow()][position.getColumn()];
    }

    public boolean positionExists(Position position) {
        return position.getRow() >= 0 && position.getRow() < rows
                && position.getColumn() >= 0 && position.getColumn() < columns;
    }

    public boolean thereIsAPiece(Position position) {
        validatePosition(position);
        return piece(position) != null;
    }

    public void placePiece(Piece piece, Position position) {
        if (thereIsAPiece(position)) {
            throw new BoardException("There is already a piece on position " + position);
        }
        pieces[position.getRow()][position.getColumn()] = piece;
        piece.position = position;
    }

    public Piece removePiece(Position position) {
        if (!thereIsAPiece(position)) {
            throw new BoardException("There is no piece on position " + position);
        }
        Piece piece = pieces[position.getRow()][position.getColumn()];
        piece.position = null;
        pieces[position.getRow()][position.getColumn()] = null;
        return piece;
    }

    private void validatePosition(Position position) {
        if (!positionExists(position)) {
            throw new BoardException("Invalid position " + position);
        }
    }
}