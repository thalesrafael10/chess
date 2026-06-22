package application;

import chess.ChessMatch;
import chess.ChessPiece;
import chess.ChessPosition;
import chess.Color;
import chess.exceptions.ChessException;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.WindowConstants;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;

public class ChessFrame extends JFrame {

    private final ChessMatch chessMatch;
    private final JButton[][] boardButtons;
    private final JLabel turnLabel;
    private final JLabel currentPlayerLabel;
    private final JLabel checkLabel;
    private final JLabel checkmateLabel;
    private final JTextArea capturedArea;
    private final JTextArea statusArea;
    private ChessPosition selectedSource;
    private boolean[][] highlightedMoves;

    public ChessFrame() {
        super("Xadres");
        chessMatch = new ChessMatch();
        boardButtons = new JButton[8][8];
        highlightedMoves = new boolean[8][8];
        turnLabel = new JLabel();
        currentPlayerLabel = new JLabel();
        checkLabel = new JLabel();
        checkmateLabel = new JLabel();
        capturedArea = new JTextArea(8, 22);
        capturedArea.setEditable(false);
        capturedArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        statusArea = new JTextArea(10, 22);
        statusArea.setEditable(false);
        statusArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));

        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(12, 12));
        getRootPane().setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel boardPanel = createBoardPanel();
        add(boardPanel, BorderLayout.CENTER);
        add(createSidePanel(), BorderLayout.EAST);
        add(createHeaderPanel(), BorderLayout.NORTH);

        pack();
        setMinimumSize(new Dimension(980, 720));
        setLocationRelativeTo(null);
        refreshView();
    }

    private JPanel createHeaderPanel() {
        JPanel headerPanel = new JPanel();
        headerPanel.setLayout(new BoxLayout(headerPanel, BoxLayout.Y_AXIS));
        JLabel title = new JLabel("Xadres", SwingConstants.CENTER);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        title.setFont(new Font("SansSerif", Font.BOLD, 24));
        JLabel subtitle = new JLabel("Clique na peça de origem e depois no destino.", SwingConstants.CENTER);
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        headerPanel.add(title);
        headerPanel.add(Box.createVerticalStrut(4));
        headerPanel.add(subtitle);
        headerPanel.add(Box.createVerticalStrut(8));
        return headerPanel;
    }

    private JPanel createBoardPanel() {
        JPanel boardPanel = new JPanel(new GridLayout(8, 8, 2, 2));
        boardPanel.setBorder(BorderFactory.createTitledBorder("Tabuleiro"));

        for (int row = 0; row < 8; row++) {
            for (int column = 0; column < 8; column++) {
                JButton button = new JButton();
                button.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 20));
                button.setFocusPainted(false);
                button.setOpaque(true);
                button.setBorderPainted(false);
                button.setPreferredSize(new Dimension(64, 64));
                final int buttonRow = row;
                final int buttonColumn = column;
                button.addActionListener((ActionEvent event) -> handleSquareClick(buttonRow, buttonColumn));
                boardButtons[row][column] = button;
                boardPanel.add(button);
            }
        }

        return boardPanel;
    }

    private JPanel createSidePanel() {
        JPanel sidePanel = new JPanel();
        sidePanel.setLayout(new BoxLayout(sidePanel, BoxLayout.Y_AXIS));
        sidePanel.setBorder(BorderFactory.createTitledBorder("Estado da partida"));

        turnLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        currentPlayerLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        checkLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        checkmateLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        capturedArea.setAlignmentX(Component.LEFT_ALIGNMENT);
        statusArea.setAlignmentX(Component.LEFT_ALIGNMENT);

        sidePanel.add(turnLabel);
        sidePanel.add(Box.createVerticalStrut(6));
        sidePanel.add(currentPlayerLabel);
        sidePanel.add(Box.createVerticalStrut(6));
        sidePanel.add(checkLabel);
        sidePanel.add(Box.createVerticalStrut(6));
        sidePanel.add(checkmateLabel);
        sidePanel.add(Box.createVerticalStrut(10));
        sidePanel.add(new JLabel("Peças capturadas:"));
        sidePanel.add(new JScrollPane(capturedArea));
        sidePanel.add(Box.createVerticalStrut(10));
        sidePanel.add(new JLabel("Mensagens:"));
        sidePanel.add(new JScrollPane(statusArea));
        return sidePanel;
    }

    private void handleSquareClick(int row, int column) {
        if (chessMatch.getCheckmate()) {
            appendStatus("A partida terminou.");
            return;
        }

        ChessPosition clickedPosition = ChessPosition.fromPosition(new board.Position(row, column));

        try {
            if (selectedSource == null) {
                selectedSource = clickedPosition;
                highlightedMoves = chessMatch.possibleMoves(selectedSource);
                appendStatus("Origem selecionada: " + selectedSource);
            } else {
                chessMatch.performChessMove(selectedSource, clickedPosition);
                if (chessMatch.getPromoted() != null) {
                    String type = askPromotionType();
                    if (type == null) {
                        type = "Q";
                    }
                    chessMatch.replacePromotedPiece(type);
                }
                selectedSource = null;
                highlightedMoves = new boolean[8][8];
                appendStatus("Movimento executado: " + clickedPosition);
            }
            refreshView();
        } catch (ChessException exception) {
            appendStatus(exception.getMessage());
            selectedSource = null;
            highlightedMoves = new boolean[8][8];
            refreshView();
        }
    }

    private String askPromotionType() {
        Object result = JOptionPane.showInputDialog(
                this,
                "Escolha a peça da promoção (Q, R, B, N):",
                "Promoção",
                JOptionPane.QUESTION_MESSAGE,
                null,
                new Object[]{"Q", "R", "B", "N"},
                "Q"
        );
        return result == null ? null : result.toString();
    }

    private void refreshView() {
        ChessPiece[][] pieces = chessMatch.getPieces();

        for (int row = 0; row < 8; row++) {
            for (int column = 0; column < 8; column++) {
                JButton button = boardButtons[row][column];
                ChessPiece piece = pieces[row][column];
                button.setText(piece == null ? "" : piece.toString());
                button.setForeground(piece != null && piece.getColor() == Color.WHITE ? java.awt.Color.WHITE : java.awt.Color.BLACK);

                if (highlightedMoves[row][column]) {
                    button.setBackground(new java.awt.Color(255, 215, 120));
                } else if ((row + column) % 2 == 0) {
                    button.setBackground(new java.awt.Color(240, 217, 181));
                } else {
                    button.setBackground(new java.awt.Color(181, 136, 99));
                }

                if (selectedSource != null) {
                    board.Position sourcePosition = selectedSource.toPosition();
                    if (sourcePosition.getRow() == row && sourcePosition.getColumn() == column) {
                        button.setBackground(new java.awt.Color(120, 190, 255));
                    }
                }
            }
        }

        turnLabel.setText("Turno: " + chessMatch.getTurn());
        currentPlayerLabel.setText("Jogador atual: " + chessMatch.getCurrentPlayer());
        checkLabel.setText("Xeque: " + (chessMatch.getCheck() ? "sim" : "nao"));
        checkmateLabel.setText("Xeque-mate: " + (chessMatch.getCheckmate() ? "sim" : "nao"));
        capturedArea.setText(buildCapturedPiecesText());
        if (chessMatch.getCheckmate()) {
            appendStatus("Xeque-mate. Fim de jogo.");
        }
    }

    private String buildCapturedPiecesText() {
        StringBuilder builder = new StringBuilder();
        builder.append("Brancas: ");
        for (ChessPiece piece : chessMatch.getCapturedPieces()) {
            if (piece.getColor() == Color.WHITE) {
                builder.append(piece).append(' ');
            }
        }
        builder.append('\n').append("Pretas: ");
        for (ChessPiece piece : chessMatch.getCapturedPieces()) {
            if (piece.getColor() == Color.BLACK) {
                builder.append(piece).append(' ');
            }
        }
        return builder.toString();
    }

    private void appendStatus(String message) {
        statusArea.append(message + System.lineSeparator());
    }

    public static void launch() {
        SwingUtilities.invokeLater(() -> new ChessFrame().setVisible(true));
    }
}