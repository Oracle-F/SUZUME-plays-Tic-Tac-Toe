    /*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

/**
 *
 * @author 15095
 */
public abstract class Game {
    // Shared meta board for the current game mode.
    protected Board board;
    // Current player number: 1 or 2.
    protected int player = 1;

    public Game(int size) {
        this.board = new Board(size);
    }

    public int getCurrentPlayer() {
        return player;
    }

    public int getSize() {
        return board.size;
    }

    public int getCell(int r, int c) {
    return board.get(r, c);
    
    }
    public boolean isValidMove(Move move) {

        return move.r >= 0 && move.r < board.size && move.c >= 0 && move.c < board.size
                && board.isEmpty(move.r, move.c);
    }

    public boolean makeMove(Move move) {
        if (!isValidMove(move))
            return false; 

        board.set(move.r, move.c, player);
        player = 3 - player; 
        return true;
    }
    
    public int[][] copyBoard() {
    int size = board.size;
    int[][] copy = new int[size][size];
    for (int i = 0; i < size; i++) {
        for (int j = 0; j < size; j++) {
            copy[i][j] = board.get(i, j);
        }
    }
    return copy;
}

    public void printBoard() {
        for (int i = 0; i < board.size; i++) {
            for (int j = 0; j < board.size; j++) {
                int cell = board.get(i, j);
                System.out.print(cell == 0 ? "." : (cell == 1 ? "X" : "O"));
                System.out.print(" ");
            }
            System.out.println();
        }
    }

    public abstract int checkWin();

    private boolean isDraw(int winner) {

        if (winner != 0)
            return false; 
        for (int i = 0; i < board.size; i++) {
            for (int j = 0; j < board.size; j++) {
                if (board.isEmpty(i, j))
                    return false;
            }
        }
        return true; 
    }

    public int isOver() {

        int winner = checkWin();
        return winner != 0 ? winner : (isDraw(winner) ? -1 : 0); 
    }
}


