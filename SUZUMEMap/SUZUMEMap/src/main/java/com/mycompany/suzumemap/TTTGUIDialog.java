package com.mycompany.suzumemap;

import game.Classical;
import game.Order5;
import game.Reverse;
import game.Ultimate;
import model.Game;
import model.Move;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;


public class TTTGUIDialog extends JDialog {

    private Game game;
    private String gameMode;
    private int difficulty;
    private boolean playerWon = false;
    private boolean gameFinished = false;

    private JButton[][] cellButtons;
    private JLabel statusLabel;
    private JPanel boardPanel;
    private int boardSize;
    private int maxCoord;

    public TTTGUIDialog(JFrame parent, String mode, int diff) {
        super(parent, "Tic Tac Toe - " + mode, true);
        this.gameMode = mode;
        this.difficulty = diff;

        setDefaultCloseOperation(JDialog.DO_NOTHING_ON_CLOSE);
        setSize(600, 650);
        setLocationRelativeTo(parent);

        initGame();
        initUI();
        setVisible(true);
    }

    private void initGame() {
        game = createGame(gameMode);
        if (game == null) {
            JOptionPane.showMessageDialog(this, "Unknown game mode!");
            dispose();
            return;
        }
        boardSize = game.getSize();
        maxCoord = (game instanceof Ultimate) ? 8 : boardSize - 1;
    }

    private Game createGame(String mode) {
        switch (mode) {
            case "Classical": return new Classical();
            case "Reverse": return new Reverse();
            case "Order5": return new Order5();
            case "Ultimate": return new Ultimate();
            default: return null;
        }
    }

    private int getCellValue(int r, int c) {
        if (game instanceof Ultimate) {
            Ultimate u = (Ultimate) game;
            int subRow = r / 3;
            int subCol = c / 3;
            int localRow = r % 3;
            int localCol = c % 3;
            return u.getSubCell(subRow, subCol, localRow, localCol);
        } else {
            return game.getCell(r, c);
        }
    }


    private int getMetaCell(int r, int c) {
        if (game instanceof Ultimate) {
            return ((Ultimate) game).getMetaCell(r, c);
        }
        return 0;
    }


    private boolean isSubBoardEnd(int subRow, int subCol) {
        if (game instanceof Ultimate) {
            return ((Ultimate) game).getMetaCell(subRow, subCol) != 0;
        }
        return false;
    }

    private void initUI() {
        setLayout(new BorderLayout());

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(new Color(50, 50, 70));
        topPanel.setPreferredSize(new Dimension(600, 50));

        statusLabel = new JLabel("Your turn (X)", SwingConstants.CENTER);
        statusLabel.setForeground(Color.WHITE);
        statusLabel.setFont(new Font("微软雅黑", Font.BOLD, 14));
        topPanel.add(statusLabel, BorderLayout.CENTER);

        JButton closeBtn = new JButton("✕");
        closeBtn.setFont(new Font("Arial", Font.BOLD, 16));
        closeBtn.setPreferredSize(new Dimension(50, 50));
        closeBtn.setBackground(new Color(200, 50, 50));
        closeBtn.setForeground(Color.WHITE);
        closeBtn.addActionListener(e -> {
            if (!gameFinished) {
                int confirm = JOptionPane.showConfirmDialog(this,
                    "游戏还未结束，确定要退出吗？",
                    "确认退出", JOptionPane.YES_NO_OPTION);
                if (confirm != JOptionPane.YES_OPTION) return;
            }
            dispose();
        });
        topPanel.add(closeBtn, BorderLayout.EAST);

        add(topPanel, BorderLayout.NORTH);

        int totalCells = (game instanceof Ultimate) ? 9 : boardSize;
        boardPanel = new JPanel(new GridLayout(totalCells, totalCells, 2, 2));
        boardPanel.setBackground(new Color(200, 200, 200));
        boardPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        cellButtons = new JButton[totalCells][totalCells];

        for (int r = 0; r < totalCells; r++) {
            for (int c = 0; c < totalCells; c++) {
                JButton btn = new JButton("");
                btn.setFont(new Font("Arial", Font.BOLD, 
                    (game instanceof Ultimate) ? 14 : 24));
                btn.setBackground(Color.WHITE);
                btn.setFocusPainted(false);
                btn.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY, 1));
                int row = r, col = c;
                btn.addActionListener(e -> onCellClick(row, col));
                cellButtons[r][c] = btn;
                boardPanel.add(btn);
            }
        }

        JScrollPane scrollPane = new JScrollPane(boardPanel);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        add(scrollPane, BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        bottomPanel.setBackground(new Color(240, 240, 240));

        JButton restartBtn = new JButton("🔄 Restart");
        restartBtn.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        restartBtn.addActionListener(e -> restartGame());
        bottomPanel.add(restartBtn);

        add(bottomPanel, BorderLayout.SOUTH);

        updateBoard();
    }

    private void onCellClick(int row, int col) {
        if (gameFinished) return;
        if (game.getCurrentPlayer() != 1) {
            statusLabel.setText("请等待 AI 思考...");
            return;
        }

        Move move = new Move(row, col);
        if (!game.isValidMove(move)) {
            statusLabel.setText("❌ 无效位置！");
            return;
        }

        game.makeMove(move);
        updateBoard();

        if (checkGameOver()) return;

        statusLabel.setText("AI 思考中...");

        Timer timer = new Timer(300, e -> {
            if (gameFinished) return;
            Move aiMove = getAIMove();
            if (aiMove != null) {
                game.makeMove(aiMove);
                updateBoard();
                checkGameOver();
            }
        });
        timer.setRepeats(false);
        timer.start();
    }

    private Move getAIMove() {
        List<Move> legalMoves = getLegalMoves();
        if (legalMoves.isEmpty()) return null;

        Random random = new Random();
        int diff = this.difficulty;

        if (diff == 0) {
            return legalMoves.get(random.nextInt(legalMoves.size()));
        } else if (diff == 1) {
            if (random.nextDouble() < 0.2) {
                return legalMoves.get(random.nextInt(legalMoves.size()));
            }
            return getBestMove(legalMoves);
        } else {
            if (random.nextDouble() < 0.05) {
                return legalMoves.get(random.nextInt(legalMoves.size()));
            }
            return getBestMove(legalMoves);
        }
    }

    private List<Move> getLegalMoves() {
        List<Move> moves = new ArrayList<>();
        for (int r = 0; r <= maxCoord; r++) {
            for (int c = 0; c <= maxCoord; c++) {
                Move move = new Move(r, c);
                if (game.isValidMove(move)) moves.add(move);
            }
        }
        return moves;
    }

    private Move getBestMove(List<Move> legalMoves) {
        Move best = legalMoves.get(0);
        int bestScore = Integer.MIN_VALUE;
        int center = (game instanceof Ultimate) ? 4 : boardSize / 2;

        for (Move move : legalMoves) {
            int score = 0;
            int dist = Math.abs(move.r - center) + Math.abs(move.c - center);
            score += (boardSize - dist) * 3;
            score += new Random().nextInt(3);
            if (score > bestScore) {
                bestScore = score;
                best = move;
            }
        }
        return best;
    }

    private void updateBoard() {
        int totalCells = (game instanceof Ultimate) ? 9 : boardSize;

        for (int r = 0; r < totalCells; r++) {
            for (int c = 0; c < totalCells; c++) {
                int val = getCellValue(r, c);
                JButton btn = cellButtons[r][c];
                
                if (val == 1) {
                    btn.setText("X");
                    btn.setForeground(new Color(0, 100, 200));
                    btn.setBackground(new Color(200, 230, 255));
                } else if (val == 2) {
                    btn.setText("O");
                    btn.setForeground(new Color(200, 50, 50));
                    btn.setBackground(new Color(255, 200, 200));
                } else {
                    btn.setText("");
                    btn.setBackground(Color.WHITE);
                }
                btn.setEnabled(!gameFinished);

                if (game instanceof Ultimate) {
                    int subRow = r / 3;
                    int subCol = c / 3;
                    int metaVal = getMetaCell(subRow, subCol);
                    
                    if (metaVal != 0) {
                        if (metaVal == 1) {
                            btn.setBackground(new Color(100, 150, 255, 80));
                        } else if (metaVal == 2) {
                            btn.setBackground(new Color(255, 100, 100, 80));
                        } else if (metaVal == 3) {
                            btn.setBackground(new Color(200, 200, 200, 80));
                        }
                    } else {

                        Ultimate u = (Ultimate) game;
                        int nextR = u.getNextR();
                        int nextC = u.getNextC();
                        if (!gameFinished && game.getCurrentPlayer() == 1) {
                            boolean highlight = false;
                            if (nextR == -1 && nextC == -1) {
                                highlight = true;
                            } else if (subRow == nextR && subCol == nextC) {
                                highlight = true;
                            }
                            if (highlight) {
                                btn.setBorder(BorderFactory.createLineBorder(new Color(0, 200, 0), 2));
                            } else {
                                btn.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY, 1));
                            }
                        } else {
                            btn.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY, 1));
                        }
                    }
                }
            }
        }

        if (!gameFinished) {
            int current = game.getCurrentPlayer();
            String playerName = (current == 1) ? "Your" : "AI's";
            String symbol = (current == 1) ? "X" : "O";
            
            if (game instanceof Ultimate) {
                Ultimate u = (Ultimate) game;
                int nextR = u.getNextR();
                int nextC = u.getNextC();
                String subInfo = "";
                if (nextR == -1 && nextC == -1) {
                    subInfo = " (Free)";
                } else {
                    int subNum = nextR * 3 + nextC + 1;
                    subInfo = " (Board " + subNum + ")";
                }
                statusLabel.setText(playerName + " turn (" + symbol + ")" + subInfo);
            } else {
                statusLabel.setText(playerName + " turn (" + symbol + ")");
            }
        }
        boardPanel.repaint();
    }

    private boolean checkGameOver() {
        int result = game.isOver();
        if (result == 1) {
            gameFinished = true;
            playerWon = true;
            statusLabel.setText("🎉 You Win!");
            JOptionPane.showMessageDialog(this, "🎉 You Win!", "Victory", JOptionPane.INFORMATION_MESSAGE);
            return true;
        } else if (result == 2) {
            gameFinished = true;
            playerWon = false;
            statusLabel.setText("💀 AI Wins!");
            JOptionPane.showMessageDialog(this, "💀 AI Wins!", "Defeat", JOptionPane.WARNING_MESSAGE);
            return true;
        } else if (result == -1) {
            gameFinished = true;
            playerWon = false;
            statusLabel.setText("🤝 Draw!");
            JOptionPane.showMessageDialog(this, "🤝 Draw!", "Draw", JOptionPane.INFORMATION_MESSAGE);
            return true;
        }
        return false;
    }

    private void restartGame() {
        game = createGame(gameMode);
        if (game == null) return;
        gameFinished = false;
        playerWon = false;
        updateBoard();
        statusLabel.setText("Your turn (X)");
    }

    public boolean getResult() {
        return playerWon;
    }
}   