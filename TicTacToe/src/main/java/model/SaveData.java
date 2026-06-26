package model;

import java.io.Serializable;
import game.Ultimate;

public class SaveData implements Serializable {
    public String saveName;
    public String username;
    public String gameMode;      // "Classical", "Reverse", "Order5", "Ultimate"
    public int difficulty;       // 0=Easy, 1=Medium, 2=Hard
    public int[][] board;
    public int currentPlayer;
    public int boardSize;
    public int[][][] subBoards; // 用于 Ultimate：3x3 个子棋盘，每个 3x3=9 个格子

    public SaveData(String saveName, String username, model.Game game, int difficulty) {
        this.saveName = saveName;
        this.username = username;
        this.gameMode = game.getClass().getSimpleName();
        this.difficulty = difficulty;
        this.boardSize = game.getSize();
        this.board = new int[boardSize][boardSize];
        for (int i = 0; i < boardSize; i++) {
            for (int j = 0; j < boardSize; j++) {
                this.board[i][j] = game.board.get(i, j);
            }
        }
        this.currentPlayer = game.getCurrentPlayer();
                // 如果是 Ultimate 模式，额外备份所有子棋盘
        if (game instanceof Ultimate) {
            Ultimate u = (Ultimate) game;
            subBoards = new int[3][3][9];   // 9 个子棋盘，每个 9 个格子
            for (int sr = 0; sr < 3; sr++) {
                for (int sc = 0; sc < 3; sc++) {
                    Board b = u.getSubBoard(sr, sc);
                    int idx = 0;
                    for (int i = 0; i < 3; i++) {
                        for (int j = 0; j < 3; j++) {
                            subBoards[sr][sc][idx++] = b.get(i, j);
                        }
                    }
                }
            }
        } else {
            subBoards = null;
        }
    }
}