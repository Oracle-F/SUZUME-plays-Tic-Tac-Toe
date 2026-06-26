/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package game;


import model.Move;
import model.Game;
import model.Board;

public class Ultimate extends Game {

    private Board[][] boards;
    private int nextR = -1;
    private int nextC = -1;
    private Move lastMove = null;

    public Ultimate() {
        super(3);

        boards = new Board[3][3];
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                boards[i][j] = new Board(3);
            }
        }
    }

    private static final String RESET = "\u001B[0m";
    private static final String RED = "\u001B[31m";
    private static final String BLUE = "\u001B[34m";

    @Override
    public void printBoard() {

        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                System.out.print(" ");
                for (int k = 0; k < 3; k++) {
                    int winner = board.get(i, k);
                    String color = (winner == 1) ? RED : (winner == 2) ? BLUE : RESET;

                    for (int l = 0; l < 3; l++) {
                        int cell = boards[i][k].get(j, l);
                        String symbol = (cell == 1) ? "X" : (cell == 2) ? "O" : ".";
                        if (winner != 0) {
                            System.out.print(color + symbol + RESET);
                        } else {
                            System.out.print(symbol);
                        }
                        System.out.print(" ");
                    }
                    if (k < 2)
                        System.out.print("| ");
                }
                System.out.println();
            }
            if (i < 2)
                System.out.println("-------+-------+-------");
        }
    }

    private boolean isBoardEnd(Board board) {
        if (scanWin(board) != 0)
            return true;
        if (isFull(board))
            return true;
        return false;
    }

    @Override
    public boolean isValidMove(Move move) {

        if (move.r < 0 || move.r > 8 || move.c < 0 || move.c > 8)
            return false;

        int br = move.r / 3;
        int bc = move.c / 3;
        int lr = move.r % 3;
        int lc = move.c % 3;

        if (nextR != -1 && nextC != -1) {
            if (br != nextR || bc != nextC)
                return false;
        }
        if (isBoardEnd(boards[br][bc]))
            return false;
        if (boards[br][bc].get(lr, lc) != 0)
            return false;
        return true;
    }

    @Override
    public boolean makeMove(Move move) {

        if (!isValidMove(move))
            return false;

        int br = move.r / 3;
        int bc = move.c / 3;
        int lr = move.r % 3;
        int lc = move.c % 3;

        boards[br][bc].set(lr, lc, player);

        int winner = scanWin(boards[br][bc]);
        if (winner != 0) {
            board.set(br, bc, winner);
        } else if (isFull(boards[br][bc])) {
            board.set(br, bc, 3);
        }

        if (isBoardEnd(boards[lr][lc])) {
            nextR = -1;
            nextC = -1;
        } else {
            nextR = lr;
            nextC = lc;
        }

        player = 3 - player;
        return true;
    }

    public boolean isFreeMove() {
        return false;
    }

    private static final int[][][] WINS = {

            { { 0, 0 }, { 0, 1 }, { 0, 2 } },
            { { 1, 0 }, { 1, 1 }, { 1, 2 } },
            { { 2, 0 }, { 2, 1 }, { 2, 2 } },

            { { 0, 0 }, { 1, 0 }, { 2, 0 } },
            { { 0, 1 }, { 1, 1 }, { 2, 1 } },
            { { 0, 2 }, { 1, 2 }, { 2, 2 } },

            { { 0, 0 }, { 1, 1 }, { 2, 2 } },
            { { 0, 2 }, { 1, 1 }, { 2, 0 } }
    };

    public int scanWin(Board board) {

        for (int[][] line : WINS) {
            int first = board.get(line[0][0], line[0][1]);
            if (first != 0
                    && board.get(line[1][0], line[1][1]) == first
                    && board.get(line[2][0], line[2][1]) == first) {
                return first;
            }
        }
        return 0;
    }

    public boolean isFull(Board board) {

        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                if (board.get(i, j) == 0)
                    return false;
            }
        }
        return true;
    }

    @Override
    public int checkWin() {

        return scanWin(board);
    }

    @Override
    public int isOver() {

        int winner = checkWin();
        if (winner != 0) {
            return winner;
        }
        if (isFull(board)) {
            return -1;
        }
        return 0;
    }

    public int getSubCell(int subRow, int subCol, int localRow, int localCol) {
        return boards[subRow][subCol].get(localRow, localCol);
    }

    public int getMetaCell(int row, int col) {
        return board.get(row, col);
    }

    public Board getSubBoard(int subRow, int subCol) {
        return boards[subRow][subCol];
    }
        public void setNextR(int r) {
        this.nextR = r;
    }

    public void setNextC(int c) {
        this.nextC = c;
    }   
    public int getNextR() {
    return nextR;
}

    public int getNextC() {
        return nextC;
    }

    public void restoreSubBoards(int[][][] subBoardsData) {
        for (int sr = 0; sr < 3; sr++) {
            for (int sc = 0; sc < 3; sc++) {
                Board b = boards[sr][sc];
                int idx = 0;
                for (int i = 0; i < 3; i++) {
                    for (int j = 0; j < 3; j++) {
                        b.set(i, j, subBoardsData[sr][sc][idx++]);
                    }
                }
            }
        }
    }
}
