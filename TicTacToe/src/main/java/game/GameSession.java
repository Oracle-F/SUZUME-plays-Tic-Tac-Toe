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
import model.Move;
import model.Player;

public class GameSession {
    Game game;
    Player p1;
    Player p2;

    public GameSession(Game game, Player p1, Player p2) {
        this.game = game;
        this.p1 = p1;
        this.p2 = p2;
    }

    public void start() {
        while (true) {
            game.printBoard();

            int result = game.isOver();
            if (result == -1) {
                System.out.println("Draw!");
                break;
            }
            if (result != 0) {
                System.out.println("Player " + result + " wins!");
                break;
            }

            int currentPlayer = game.getCurrentPlayer();
            Player current = (currentPlayer == 1) ? p1 : p2;

            while (true) {
                Move move = current.getMove(game);
                if (game.makeMove(move)) {
                    break;
                }
                game.printBoard();
                System.out.println("Invalid move, try again.");
            }
        }
    }
}