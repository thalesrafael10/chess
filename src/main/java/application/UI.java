package application;

import chess.ChessMatch;
import chess.ChessPiece;
import chess.Color;

import java.util.List;
import java.util.Locale;
import java.util.Scanner;

public class UI {

    public static void printBoard(ChessPiece[][] pieces) {
        for (int i = 0; i < pieces.length; i++) {
            System.out.print((8 - i) + " ");
            for (int j = 0; j < pieces[i].length; j++) {
                printPiece(pieces[i][j]);
            }
            System.out.println();
        }
        System.out.print("  ");
        for (char column = 'a'; column <= 'h'; column++) {
            System.out.print(" " + column + " ");
        }
        System.out.println();
    }

    public static void printBoard(ChessPiece[][] pieces, boolean[][] possibleMoves) {
        for (int i = 0; i < pieces.length; i++) {
            System.out.print((8 - i) + " ");
            for (int j = 0; j < pieces[i].length; j++) {
                if (possibleMoves[i][j]) {
                    System.out.print("[");
                    System.out.print(pieces[i][j] == null ? "-" : pieces[i][j]);
                    System.out.print("]");
                } else {
                    printPiece(pieces[i][j]);
                }
            }
            System.out.println();
        }
        System.out.print("  ");
        for (char column = 'a'; column <= 'h'; column++) {
            System.out.print(" " + column + " ");
        }
        System.out.println();
    }

    public static void printMatch(ChessMatch match) {
        printBoard(match.getPieces());
        System.out.println();
        System.out.println("Turn: " + match.getTurn());
        System.out.println("Waiting player: " + match.getCurrentPlayer());
        System.out.println("Check: " + match.getCheck());
        System.out.println("Checkmate: " + match.getCheckmate());
        System.out.println("Captured pieces:");
        printCapturedPieces(match.getCapturedPieces());
    }

    public static chess.ChessPosition readChessPosition(Scanner sc) {
        String text = sc.nextLine().trim().toLowerCase(Locale.ROOT);
        if (text.length() != 2) {
            throw new java.util.InputMismatchException("Invalid chess position.");
        }
        char column = text.charAt(0);
        int row = Integer.parseInt(String.valueOf(text.charAt(1)));
        return new chess.ChessPosition(column, row);
    }

    public static void clearScreen() {
        for (int i = 0; i < 30; i++) {
            System.out.println();
        }
    }

    private static void printCapturedPieces(List<ChessPiece> capturedPieces) {
        System.out.print("White: ");
        printColorSet(capturedPieces, Color.WHITE);
        System.out.print("Black: ");
        printColorSet(capturedPieces, Color.BLACK);
    }

    private static void printColorSet(List<ChessPiece> capturedPieces, Color color) {
        System.out.print("[");
        boolean first = true;
        for (ChessPiece piece : capturedPieces) {
            if (piece.getColor() == color) {
                if (!first) {
                    System.out.print(", ");
                }
                System.out.print(piece);
                first = false;
            }
        }
        System.out.println("]");
    }

    private static void printPiece(ChessPiece piece) {
        System.out.print(" ");
        System.out.print(piece == null ? "-" : piece);
        System.out.print(" ");
    }
}