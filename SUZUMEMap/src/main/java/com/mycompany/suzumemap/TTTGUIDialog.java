package com.mycompany.suzumemap;

import game.Classical;
import game.Order5;
import game.Reverse;
import game.Ultimate;
import model.Game;
import model.Move;
import model.Board;
import player.AIPlayer;

import javax.swing.*;
import java.awt.*;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * TTT GUI 弹窗 - 在窗口中玩 Tic Tac Toe
 * 支持 Classical / Reverse / Order5 / Ultimate
 */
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

    // ===== 悔棋功能：新增字段 =====
    private JButton undoButton;                                                 // 悔棋按钮
    private java.util.List<Move> moveHistory = new ArrayList<>();              // 下棋历史
    // ==============================

    // ===== AI 玩家 =====
    private AIPlayer aiPlayer;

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
        
        // ===== 悔棋功能：清空历史 =====
        moveHistory.clear();
        
        // ===== 初始化 AI 玩家 =====
        // AI 总是玩家 2 (O)，玩家是 1 (X)
        // difficulty: 0=Easy, 1=Medium, 2=Hard
        aiPlayer = new AIPlayer(2, difficulty);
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

    /**
     * 通过反射获取棋盘格子的值
     */
    private int getCellValue(int r, int c) {
        if (game instanceof Ultimate) {
            Ultimate u = (Ultimate) game;
            int subRow = r / 3;
            int subCol = c / 3;
            int localRow = r % 3;
            int localCol = c % 3;
            return u.getSubCell(subRow, subCol, localRow, localCol);
        } else {
            try {
                Field boardField = Game.class.getDeclaredField("board");
                boardField.setAccessible(true);
                Board board = (Board) boardField.get(game);
                return board.get(r, c);
            } catch (Exception e) {
                return 0;
            }
        }
    }

    /**
     * 获取元棋盘的值（Ultimate 专用）
     */
    private int getMetaCell(int r, int c) {
        if (game instanceof Ultimate) {
            return ((Ultimate) game).getMetaCell(r, c);
        }
        return 0;
    }

    /**
     * 通过反射设置棋盘格子的值（用于悔棋）
     */
    private void setCellValue(int r, int c, int value) {
        if (game instanceof Ultimate) {
            Ultimate u = (Ultimate) game;
            int subRow = r / 3;
            int subCol = c / 3;
            int localRow = r % 3;
            int localCol = c % 3;
            u.getSubBoard(subRow, subCol).set(localRow, localCol, value);
            
            // ===== 修复：使用反射更新元棋盘 =====
            Board metaBoard = getBoard(game);
            if (metaBoard != null) {
                for (int sr = 0; sr < 3; sr++) {
                    for (int sc = 0; sc < 3; sc++) {
                        int winner = u.scanWin(u.getSubBoard(sr, sc));
                        if (winner != 0) {
                            metaBoard.set(sr, sc, winner);
                        } else if (u.isFull(u.getSubBoard(sr, sc))) {
                            metaBoard.set(sr, sc, 3);
                        } else {
                            metaBoard.set(sr, sc, 0);
                        }
                    }
                }
            }
        } else {
            Board board = getBoard(game);
            if (board != null) {
                board.set(r, c, value);
            }
        }
    }

    /**
     * 通过反射获取 Board 对象
     */
    private Board getBoard(Game game) {
        try {
            Field boardField = Game.class.getDeclaredField("board");
            boardField.setAccessible(true);
            return (Board) boardField.get(game);
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * 通过反射设置当前玩家
     */
    private void setCurrentPlayer(int player) {
        try {
            Field playerField = Game.class.getDeclaredField("player");
            playerField.setAccessible(true);
            playerField.set(game, player);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void initUI() {
        setLayout(new BorderLayout());

        // ========== 顶部 ==========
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

        // ========== 棋盘 ==========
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

        // ========== 底部 ==========
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        bottomPanel.setBackground(new Color(240, 240, 240));

        // ===== 悔棋功能：新增悔棋按钮 =====
        undoButton = new JButton("↩️ 悔棋");
        undoButton.setFont(new Font("微软雅黑", Font.BOLD, 12));
        undoButton.setBackground(new Color(200, 150, 100));
        undoButton.setForeground(Color.WHITE);
        undoButton.addActionListener(e -> undoMove());
        undoButton.setEnabled(false);                                           // 初始禁用
        bottomPanel.add(undoButton);
        // ==============================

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

        // ===== 悔棋功能：记录历史 =====
        moveHistory.add(new Move(row, col));
        
        // 执行走棋
        game.makeMove(move);
        updateBoard();

        if (checkGameOver()) return;

        statusLabel.setText("AI 思考中...");
        undoButton.setEnabled(false);                                            // AI 思考时禁用悔棋

        Timer timer = new Timer(300, e -> {
            if (gameFinished) return;
            Move aiMove = getAIMove();
            if (aiMove != null) {
                // ===== 悔棋功能：记录AI走棋 =====
                moveHistory.add(new Move(aiMove.r, aiMove.c));
                
                game.makeMove(aiMove);
                updateBoard();
                
                // ===== 悔棋功能：AI走完后启用悔棋 =====
                if (!gameFinished && game.getCurrentPlayer() == 1) {
                    undoButton.setEnabled(moveHistory.size() >= 2);
                }
                
                checkGameOver();
            }
        });
        timer.setRepeats(false);
        timer.start();
    }

    // ===== AI 走棋：使用 AIPlayer =====
    private Move getAIMove() {
        return aiPlayer.getMove(game);
    }

    // ===== 悔棋功能 =====
    private void undoMove() {
        if (gameFinished) {
            statusLabel.setText("⚠️ 游戏已结束，无法悔棋");
            return;
        }
        
        if (moveHistory.size() < 2) {
            statusLabel.setText("⚠️ 没有可以撤销的步骤！");
            return;
        }
        
        Move lastAIMove = moveHistory.remove(moveHistory.size() - 1);             // 取出并移除最后一条（AI走棋）
        setCellValue(lastAIMove.r, lastAIMove.c, 0);                            // 将该位置重置为0（空）
        
        Move lastPlayerMove = moveHistory.remove(moveHistory.size() - 1);         // 取出并移除最后一条（玩家走棋）
        setCellValue(lastPlayerMove.r, lastPlayerMove.c, 0);                    // 将该位置重置为0（空）
        
        setCurrentPlayer(1);                                                    // 恢复玩家回合
        
        updateBoard();                                                          // 更新棋盘
        
        undoButton.setEnabled(moveHistory.size() >= 2);
        statusLabel.setText("↩️ 已撤回一步，继续下棋");
    }

    // ===== 获取合法走棋（备用） =====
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

                // Ultimate: 高亮子棋盘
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

        // 更新状态栏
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
            undoButton.setEnabled(false);
            statusLabel.setText("🎉 You Win!");
            JOptionPane.showMessageDialog(this, "🎉 You Win!", "Victory", JOptionPane.INFORMATION_MESSAGE);
            return true;
        } else if (result == 2) {
            gameFinished = true;
            playerWon = false;
            undoButton.setEnabled(false);
            statusLabel.setText("💀 AI Wins!");
            JOptionPane.showMessageDialog(this, "💀 AI Wins!", "Defeat", JOptionPane.WARNING_MESSAGE);
            return true;
        } else if (result == -1) {
            gameFinished = true;
            playerWon = false;
            undoButton.setEnabled(false);
            statusLabel.setText("🤝 Draw!");
            JOptionPane.showMessageDialog(this, "🤝 Draw!", "Draw", JOptionPane.INFORMATION_MESSAGE);
            return true;
        }
        
        // ===== 悔棋功能：轮到玩家时启用悔棋 =====
        if (!gameFinished && game.getCurrentPlayer() == 1 && moveHistory.size() >= 2) {
            undoButton.setEnabled(true);
        } else {
            undoButton.setEnabled(false);
        }
        
        return false;
    }

    private void restartGame() {
        game = createGame(gameMode);
        if (game == null) return;
        gameFinished = false;
        playerWon = false;
        // ===== 悔棋功能：清空历史 =====
        moveHistory.clear();
        undoButton.setEnabled(false);
        // ===== 重新初始化 AI =====
        aiPlayer = new AIPlayer(2, difficulty);
        updateBoard();
        statusLabel.setText("Your turn (X)");
    }

    public boolean getResult() {
        return playerWon;
    }
}