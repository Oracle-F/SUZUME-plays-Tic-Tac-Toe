package com.mycompany.tictactoe;

import java.util.Scanner;

import game.Classical;
import game.GameSession;
import game.Order5;
import game.Reverse;
import game.Ultimate;
import model.Game;
import model.Player;
import player.AIPlayer;
import player.HumanPlayer;

public class TicTacToe {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        while (true) {
            Game game;

            System.out.println("Welcome to Tic Tac Toe!");
            System.out.println("Please choose a game mode:");
            System.out.println("1. Classical Tic Tac Toe");
            System.out.println("2. Reverse Tic Tac Toe");
            System.out.println("3. 5x5 Tic Tac Toe");
            System.out.println("4. Ultimate Tic Tac Toe");
            System.out.println("5. Help");
            System.out.print("Enter your choice: ");
            int choice = sc.nextInt();

            if (choice == 5) {
                System.out.println("Help:");
                System.out.println("1. Classical: standard 3x3 tic tac toe.");
                System.out.println("2. Reverse: the first player to make three in a row loses.");
                System.out.println("3. 5x5: win by getting three in a row on a 5x5 board.");
                System.out.println("4. Ultimate: play on nine 3x3 boards with forced next-board rules.");
                System.out.println("Choose a mode number to start a game, or choose 5 to view this help again.");
                continue;
            }

            if (choice == 1) {
                game = new Classical();
            } else if (choice == 2) {
                game = new Reverse();
            } else if (choice == 3) {
                game = new Order5();
            } else if (choice == 4) {
                game = new Ultimate();
            } else {
                System.out.println("Invalid choice. Please try again.");
                continue;
            }

            System.out.println("Choose opponent:");
            System.out.println("1. Human");
            System.out.println("2. AI");
            System.out.print("Enter your choice: ");
            int opponentChoice = sc.nextInt();

            Player p1 = new HumanPlayer(sc, "Player 1");
            Player p2 = (opponentChoice == 2) ? new AIPlayer(2, 10) : new HumanPlayer(sc, "Player 2");
            if (opponentChoice == 2) {
                System.out.println("Player 2 is AI.");
            }

            GameSession session = new GameSession(game, p1, p2);
            session.start();
            break;
        }

        sc.close();
    }
}