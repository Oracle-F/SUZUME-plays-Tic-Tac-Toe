/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package player;

/**
 *
 * @author 15095
 */
import java.util.Scanner;
import model.Game;
import model.Move;
import model.Player;

public class HumanPlayer implements Player {
    private Scanner sc;
    private String name;

    public HumanPlayer(Scanner sc, String name) {
        this.sc = sc;
        this.name = name;
    }

    @Override
    public Move getMove(Game game) {
        System.out.println(name + ", it's your turn.");
        System.out.println("Enter row:");
        int r = sc.nextInt() - 1;
        System.out.println("Enter column:");
        int c = sc.nextInt() - 1;
        return new Move(r, c);
    }
}