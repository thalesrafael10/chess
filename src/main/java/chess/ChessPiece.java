package chess;

import board.Board;
import board.Piece;
import board.Position;

public abstract class ChessPiece extends Piece {

    private final Color color;
    private final ChessMatch chessMatch;

    protected ChessPiece(Board board, Color color, ChessMatch chessMatch) {
        super(board);
        this.color = color;
        this.chessMatch = chessMatch;
    }

    public Color getColor() {
        return color;
    }

    public ChessMatch getChessMatch() {
        return chessMatch;
    }

    public ChessPosition getChessPosition() {
        return ChessPosition.fromPosition(position);
    }

    protected boolean isThereOpponentPiece(Position position) {
        ChessPiece piece = (ChessPiece) getBoard().piece(position);
        return piece != null && piece.getColor() != color;
    }

    protected boolean isThereOwnPiece(Position position) {
        ChessPiece piece = (ChessPiece) getBoard().piece(position);
        return piece != null && piece.getColor() == color;
    }

    protected abstract char getSymbol();

    @Override
    public String toString() {
        char symbol = getSymbol();
        return color == Color.WHITE ? String.valueOf(symbol) : String.valueOf(Character.toLowerCase(symbol));
    }
}