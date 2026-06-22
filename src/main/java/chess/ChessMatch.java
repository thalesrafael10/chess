package chess;

import board.Board;
import board.Position;
import board.Piece;
import chess.exceptions.ChessException;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ChessMatch {

    private final Board board;
    private int turn;
    private Color currentPlayer;
    private boolean check;
    private boolean checkmate;
    private ChessPiece enPassantVulnerable;
    private ChessPiece promoted;
    private final List<ChessPiece> piecesOnTheBoard;
    private final List<ChessPiece> capturedPieces;

    public ChessMatch() {
        board = new Board(8, 8);
        turn = 1;
        currentPlayer = Color.WHITE;
        piecesOnTheBoard = new ArrayList<>();
        capturedPieces = new ArrayList<>();
        initialSetup();
    }

    public int getTurn() {
        return turn;
    }

    public Color getCurrentPlayer() {
        return currentPlayer;
    }

    public boolean getCheck() {
        return check;
    }

    public boolean getCheckmate() {
        return checkmate;
    }

    public ChessPiece getEnPassantVulnerable() {
        return enPassantVulnerable;
    }

    public ChessPiece getPromoted() {
        return promoted;
    }

    public List<ChessPiece> getCapturedPieces() {
        return Collections.unmodifiableList(capturedPieces);
    }

    public ChessPiece[][] getPieces() {
        ChessPiece[][] matrix = new ChessPiece[board.getRows()][board.getColumns()];
        for (int i = 0; i < board.getRows(); i++) {
            for (int j = 0; j < board.getColumns(); j++) {
                matrix[i][j] = (ChessPiece) board.piece(i, j);
            }
        }
        return matrix;
    }

    public boolean[][] possibleMoves(ChessPosition sourcePosition) {
        Position position = sourcePosition.toPosition();
        validateSourcePosition(position);
        return ((ChessPiece) board.piece(position)).possibleMoves();
    }

    public ChessPiece performChessMove(ChessPosition sourcePosition, ChessPosition targetPosition) {
        Position source = sourcePosition.toPosition();
        Position target = targetPosition.toPosition();
        validateSourcePosition(source);
        validateTargetPosition(source, target);

        Piece capturedPiece = makeMove(board.piece(source), target);

        if (testCheck(currentPlayer)) {
            undoMove(source, target, capturedPiece);
            throw new ChessException("You cannot put yourself in check.");
        }

        ChessPiece movedPiece = (ChessPiece) board.piece(target);
        promoted = null;
        if (movedPiece instanceof Pawn && (target.getRow() == 0 || target.getRow() == 7)) {
            promoted = movedPiece;
        }

        check = testCheck(opponent(currentPlayer));
        if (testCheckmate(opponent(currentPlayer))) {
            checkmate = true;
        } else {
            nextTurn();
        }

        if (movedPiece instanceof Pawn && Math.abs(target.getRow() - source.getRow()) == 2) {
            enPassantVulnerable = movedPiece;
        } else {
            enPassantVulnerable = null;
        }

        return (ChessPiece) capturedPiece;
    }

    public ChessPiece replacePromotedPiece(String type) {
        if (promoted == null) {
            throw new ChessException("There is no promoted piece to replace.");
        }

        String normalized = type == null ? "" : type.trim().toUpperCase();
        if (normalized.isEmpty()) {
            normalized = "Q";
        }

        ChessPiece newPiece = createPromotedPiece(normalized, promoted.getColor());
        Position position = promoted.getPosition();
        board.removePiece(position);
        piecesOnTheBoard.remove(promoted);
        board.placePiece(newPiece, position);
        piecesOnTheBoard.add(newPiece);
        promoted = newPiece;
        return newPiece;
    }

    private ChessPiece createPromotedPiece(String type, Color color) {
        return switch (type) {
            case "B" -> new Bishop(board, color, this);
            case "N" -> new Knight(board, color, this);
            case "R" -> new Rook(board, color, this);
            case "Q" -> new Queen(board, color, this);
            default -> throw new ChessException("Invalid promotion piece type: " + type);
        };
    }

    private void nextTurn() {
        turn++;
        currentPlayer = opponent(currentPlayer);
    }

    private Color opponent(Color color) {
        return color == Color.WHITE ? Color.BLACK : Color.WHITE;
    }

    private void validateSourcePosition(Position position) {
        if (!board.thereIsAPiece(position)) {
            throw new ChessException("There is no piece on source position.");
        }
        ChessPiece piece = (ChessPiece) board.piece(position);
        if (piece.getColor() != currentPlayer) {
            throw new ChessException("The chosen piece is not yours.");
        }
        if (!piece.hasAnyPossibleMove()) {
            throw new ChessException("The chosen piece has no possible moves.");
        }
    }

    private void validateTargetPosition(Position source, Position target) {
        if (!board.piece(source).possibleMove(target)) {
            throw new ChessException("The chosen piece cannot move to target position.");
        }
    }

    private ChessPiece makeMove(Piece piece, Position target) {
        Position source = piece.getPosition();
        ChessPiece movingPiece = (ChessPiece) piece;
        Piece capturedPiece = null;
        if (board.thereIsAPiece(target)) {
            capturedPiece = board.removePiece(target);
        }
        board.removePiece(source);
        board.placePiece(piece, target);
        piece.increaseMoveCount();

        if (capturedPiece != null) {
            capturedPieces.add((ChessPiece) capturedPiece);
            piecesOnTheBoard.remove(capturedPiece);
        }

        if (piece instanceof King && target.getColumn() == source.getColumn() + 2) {
            Position rookSource = new Position(source.getRow(), source.getColumn() + 3);
            Position rookTarget = new Position(source.getRow(), source.getColumn() + 1);
            Piece rook = board.removePiece(rookSource);
            board.placePiece(rook, rookTarget);
            rook.increaseMoveCount();
        }

        if (piece instanceof King && target.getColumn() == source.getColumn() - 2) {
            Position rookSource = new Position(source.getRow(), source.getColumn() - 4);
            Position rookTarget = new Position(source.getRow(), source.getColumn() - 1);
            Piece rook = board.removePiece(rookSource);
            board.placePiece(rook, rookTarget);
            rook.increaseMoveCount();
        }

        if (piece instanceof Pawn && source.getColumn() != target.getColumn() && capturedPiece == null) {
            Position pawnPosition;
            if (movingPiece.getColor() == Color.WHITE) {
                pawnPosition = new Position(target.getRow() + 1, target.getColumn());
            } else {
                pawnPosition = new Position(target.getRow() - 1, target.getColumn());
            }
            capturedPiece = board.removePiece(pawnPosition);
            capturedPieces.add((ChessPiece) capturedPiece);
            piecesOnTheBoard.remove(capturedPiece);
        }

        return (ChessPiece) capturedPiece;
    }

    private void undoMove(Position source, Position target, Piece capturedPiece) {
        Piece piece = board.removePiece(target);
        piece.decreaseMoveCount();
        board.placePiece(piece, source);

        if (capturedPiece != null) {
            board.placePiece(capturedPiece, target);
            capturedPieces.remove(capturedPiece);
            piecesOnTheBoard.add((ChessPiece) capturedPiece);
        }

        if (piece instanceof King && target.getColumn() == source.getColumn() + 2) {
            Position rookSource = new Position(source.getRow(), source.getColumn() + 3);
            Position rookTarget = new Position(source.getRow(), source.getColumn() + 1);
            Piece rook = board.removePiece(rookTarget);
            rook.decreaseMoveCount();
            board.placePiece(rook, rookSource);
        }

        if (piece instanceof King && target.getColumn() == source.getColumn() - 2) {
            Position rookSource = new Position(source.getRow(), source.getColumn() - 4);
            Position rookTarget = new Position(source.getRow(), source.getColumn() - 1);
            Piece rook = board.removePiece(rookTarget);
            rook.decreaseMoveCount();
            board.placePiece(rook, rookSource);
        }

        if (piece instanceof Pawn && source.getColumn() != target.getColumn() && capturedPiece == enPassantVulnerable) {
            Position pawnPosition;
            if (((ChessPiece) piece).getColor() == Color.WHITE) {
                pawnPosition = new Position(3, target.getColumn());
            } else {
                pawnPosition = new Position(4, target.getColumn());
            }
            board.placePiece(capturedPiece, pawnPosition);
        }
    }

    private boolean testCheck(Color color) {
        Position kingPosition = kingPosition(color);
        for (ChessPiece piece : piecesOnTheBoard) {
            if (piece.getColor() == opponent(color)) {
                boolean[][] moves = piece.possibleMoves();
                if (moves[kingPosition.getRow()][kingPosition.getColumn()]) {
                    return true;
                }
            }
        }
        return false;
    }

    private boolean testCheckmate(Color color) {
        if (!testCheck(color)) {
            return false;
        }

        for (ChessPiece piece : piecesOnTheBoard) {
            if (piece.getColor() == color) {
                boolean[][] moves = piece.possibleMoves();
                for (int i = 0; i < board.getRows(); i++) {
                    for (int j = 0; j < board.getColumns(); j++) {
                        if (moves[i][j]) {
                            Position source = piece.getPosition();
                            Position target = new Position(i, j);
                            Piece capturedPiece = makeMove(piece, target);
                            boolean stillInCheck = testCheck(color);
                            undoMove(source, target, capturedPiece);
                            if (!stillInCheck) {
                                return false;
                            }
                        }
                    }
                }
            }
        }
        return true;
    }

    private Position kingPosition(Color color) {
        for (ChessPiece piece : piecesOnTheBoard) {
            if (piece instanceof King && piece.getColor() == color) {
                return piece.getPosition();
            }
        }
        throw new ChessException("King not found on the board.");
    }

    boolean squareUnderAttack(Position position, Color color) {
        for (ChessPiece piece : piecesOnTheBoard) {
            if (piece.getColor() != color) {
                if (piece instanceof King) {
                    if (kingAttacksPosition(piece, position)) {
                        return true;
                    }
                } else if (piece instanceof Pawn) {
                    if (pawnAttacksPosition(piece, position)) {
                        return true;
                    }
                } else {
                    boolean[][] moves = piece.possibleMoves();
                    if (moves[position.getRow()][position.getColumn()]) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    private boolean kingAttacksPosition(ChessPiece king, Position position) {
        int rowDiff = Math.abs(king.getPosition().getRow() - position.getRow());
        int columnDiff = Math.abs(king.getPosition().getColumn() - position.getColumn());
        return rowDiff <= 1 && columnDiff <= 1;
    }

    private boolean pawnAttacksPosition(ChessPiece pawn, Position position) {
        int rowDiff = position.getRow() - pawn.getPosition().getRow();
        int columnDiff = Math.abs(position.getColumn() - pawn.getPosition().getColumn());
        if (pawn.getColor() == Color.WHITE) {
            return rowDiff == -1 && columnDiff == 1;
        }
        return rowDiff == 1 && columnDiff == 1;
    }

    private void placeNewPiece(char column, int row, ChessPiece piece) {
        board.placePiece(piece, new ChessPosition(column, row).toPosition());
        piecesOnTheBoard.add(piece);
    }

    private void initialSetup() {
        placeNewPiece('a', 1, new Rook(board, Color.WHITE, this));
        placeNewPiece('b', 1, new Knight(board, Color.WHITE, this));
        placeNewPiece('c', 1, new Bishop(board, Color.WHITE, this));
        placeNewPiece('d', 1, new Queen(board, Color.WHITE, this));
        placeNewPiece('e', 1, new King(board, Color.WHITE, this));
        placeNewPiece('f', 1, new Bishop(board, Color.WHITE, this));
        placeNewPiece('g', 1, new Knight(board, Color.WHITE, this));
        placeNewPiece('h', 1, new Rook(board, Color.WHITE, this));
        for (char column = 'a'; column <= 'h'; column++) {
            placeNewPiece(column, 2, new Pawn(board, Color.WHITE, this));
        }

        placeNewPiece('a', 8, new Rook(board, Color.BLACK, this));
        placeNewPiece('b', 8, new Knight(board, Color.BLACK, this));
        placeNewPiece('c', 8, new Bishop(board, Color.BLACK, this));
        placeNewPiece('d', 8, new Queen(board, Color.BLACK, this));
        placeNewPiece('e', 8, new King(board, Color.BLACK, this));
        placeNewPiece('f', 8, new Bishop(board, Color.BLACK, this));
        placeNewPiece('g', 8, new Knight(board, Color.BLACK, this));
        placeNewPiece('h', 8, new Rook(board, Color.BLACK, this));
        for (char column = 'a'; column <= 'h'; column++) {
            placeNewPiece(column, 7, new Pawn(board, Color.BLACK, this));
        }
    }
}