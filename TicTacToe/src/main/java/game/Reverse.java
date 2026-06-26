/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package game;

/**
 *
 * @author 15095
 */
import model.Game;

public class Reverse extends Game {
    public Reverse() {
        super(3);
    }

    private static final int[][][] WINS = {
            // 行
            {{0, 0}, {0, 1}, {0, 2}},
            {{1, 0}, {1, 1}, {1, 2}},
            {{2, 0}, {2, 1}, {2, 2}},
            // 列
            {{0, 0}, {1, 0}, {2, 0}},
            {{0, 1}, {1, 1}, {2, 1}},
            {{0, 2}, {1, 2}, {2, 2}},
            // 对角线
            {{0, 0}, {1, 1}, {2, 2}},
            {{0, 2}, {1, 1}, {2, 0}}
    };

    @Override
    public int checkWin() {
        for (int[][] line : WINS) {
            int first = board.get(line[0][0], line[0][1]);
            if (first != 0
                    && board.get(line[1][0], line[1][1]) == first
                    && board.get(line[2][0], line[2][1]) == first) {
                return first == 1 ? 2 : 1;
            }
        }
        return 0;
    }
}