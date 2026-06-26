/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package game;


import model.Game;

public class Order5 extends Game {
    public Order5() {
        super(5);
    }

    @Override
    public int checkWin() {

        for (int i = 0; i < 5; i++) {
            for (int j = 0; j < 3; j++) {
                int win = checkLine(i, j, 0, 1);
                if (win != 0)
                    return win; 
                win = checkLine(j, i, 1, 0);
                if (win != 0)
                    return win; 

                if (i < 3) {
                    win = checkLine(i, j, 1, 1);
                    if (win != 0)
                        return win; 
                    win = checkLine(i, 4 - j, 1, -1);
                    if (win != 0)
                        return win; 
                }
            }
        }
        return 0; 
    }

    private int checkLine(int r, int c, int dr, int dc) {

        int first = board.get(r, c);
        if (first == 0)
            return 0; 

        for (int i = 1; i < 3; i++) {
            int cell = board.get(r + dr * i, c + dc * i);
            if (cell != first)
                return 0; 
        }
        return first; 
    }
}
