/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author 15095
 */
package com.mycompany.suzumemap;

import game.Classical;
import game.Order5;
import game.Reverse;
import game.Ultimate;
import model.Game;
import model.Move;
import model.Player;

import java.util.Scanner;


public class TTTIntegration {

    private String gameMode;
    private int difficulty;
    private Game game;

    public static final int RESULT_PLAYER_WIN = 1;
    public static final int RESULT_AI_WIN = 2;
    public static final int RESULT_DRAW = 3;

    public TTTIntegration() {
    }

    public void setGameMode(String mode) {
        this.gameMode = mode;
    }

    public void setDifficulty(int diff) {
        this.difficulty = diff;
    }


    public boolean playGame() {
        game = createGame(gameMode);
        if (game == null) {
            System.out.println("Unknown game mode: " + gameMode);
            return false;
        }

        Scanner scanner = new Scanner(System.in);
        Player human = new HumanConsolePlayer(scanner);
        

        Player ai = new DummyAIPlayer(game, difficulty);

        System.out.println("\n========================================");
        System.out.println("  " + gameMode);
        System.out.println("  Difficulty: " + getDifficultyName(difficulty));
        System.out.println("  You (X)  vs  AI (O)");
        System.out.println("========================================\n");

        int result = playGameLoop(game, human, ai);

        String resultMsg;
        boolean playerWon;
        switch (result) {
            case RESULT_PLAYER_WIN:
                resultMsg = "🎉 You Win!";
                playerWon = true;
                break;
            case RESULT_AI_WIN:
                resultMsg = "💀 AI Wins!";
                playerWon = false;
                break;
            case RESULT_DRAW:
                resultMsg = "🤝 Draw!";
                playerWon = false;
                break;
            default:
                resultMsg = "Game Error.";
                playerWon = false;
        }
        System.out.println("\n" + resultMsg);
        System.out.println("========================================\n");

        return playerWon;
    }

    private int playGameLoop(Game game, Player human, Player ai) {
        while (true) {
            game.printBoard();

            int result = game.isOver();
            if (result == -1) return RESULT_DRAW;
            else if (result == 1) return RESULT_PLAYER_WIN;
            else if (result == 2) return RESULT_AI_WIN;

            int currentPlayer = game.getCurrentPlayer();
            Player current = (currentPlayer == 1) ? human : ai;

            System.out.println("\n" + (currentPlayer == 1 ? "Your" : "AI's") + " turn (" + (currentPlayer == 1 ? "X" : "O") + ")");

            while (true) {
                Move move = current.getMove(game);
                if (game.makeMove(move)) break;
                else System.out.println("Invalid move, try again!");
            }
        }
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

    private String getDifficultyName(int diff) {
        switch (diff) {
            case 0: return "Easy";
            case 1: return "Medium";
            case 2: return "Hard";
            default: return "Unknown";
        }
    }

    // ==================== 人类玩家 ====================

    private static class HumanConsolePlayer implements Player {
        private Scanner scanner;

        public HumanConsolePlayer(Scanner scanner) {
            this.scanner = scanner;
        }

        @Override
        public Move getMove(Game game) {
            int boardSize = game.getSize();
            int maxCoord = (game instanceof Ultimate) ? 8 : boardSize - 1;

            while (true) {
                System.out.print("Enter row col (0-" + maxCoord + "): ");
                try {
                    String line = scanner.nextLine().trim();
                    if (line.isEmpty()) continue;
                    String[] parts = line.split("\\s+");
                    if (parts.length < 2) {
                        System.out.println("Need two numbers!");
                        continue;
                    }
                    int r = Integer.parseInt(parts[0]);
                    int c = Integer.parseInt(parts[1]);

                    if (r < 0 || r > maxCoord || c < 0 || c > maxCoord) {
                        System.out.println("Range: 0-" + maxCoord);
                        continue;
                    }
                    return new Move(r, c);
                } catch (NumberFormatException e) {
                    System.out.println("Enter numbers!");
                }
            }
        }
    }
    
    private static class DummyAIPlayer implements Player {
        private Game game;
        private int difficulty;
        private java.util.Random random = new java.util.Random();

        public DummyAIPlayer(Game game, int difficulty) {
            this.game = game;
            this.difficulty = difficulty;
        }

        @Override
        public Move getMove(Game game) {
            this.game = game;
            System.out.println("AI thinking... (Dummy - random)");

            java.util.List<Move> legalMoves = getLegalMoves(game);
            if (legalMoves.isEmpty()) return new Move(0, 0);
            return legalMoves.get(random.nextInt(legalMoves.size()));
        }

        private java.util.List<Move> getLegalMoves(Game game) {
            java.util.List<Move> moves = new java.util.ArrayList<>();
            int maxCoord = (game instanceof Ultimate) ? 8 : game.getSize() - 1;
            for (int r = 0; r <= maxCoord; r++) {
                for (int c = 0; c <= maxCoord; c++) {
                    Move move = new Move(r, c);
                    if (game.isValidMove(move)) moves.add(move);
                }
            }
            return moves;
        }
    }

    // ==================== 主函数（独立测试用） ====================

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        String[] modes = {"Classical", "Reverse", "Order5", "Ultimate"};
        String[] diffNames = {"Easy", "Medium", "Hard"};

        System.out.println("========================================");
        System.out.println("  Tic Tac Toe");
        System.out.println("========================================");

        System.out.println("\nGame Mode:");
        for (int i = 0; i < modes.length; i++) {
            System.out.println("  " + (i + 1) + ". " + modes[i]);
        }
        System.out.print("Choose (1-4): ");
        int modeChoice = sc.nextInt() - 1;
        sc.nextLine();
        if (modeChoice < 0 || modeChoice >= 4) modeChoice = 0;

        System.out.println("\nDifficulty:");
        for (int i = 0; i < diffNames.length; i++) {
            System.out.println("  " + (i + 1) + ". " + diffNames[i]);
        }
        System.out.print("Choose (1-3): ");
        int diffChoice = sc.nextInt() - 1;
        sc.nextLine();
        if (diffChoice < 0 || diffChoice >= 3) diffChoice = 0;

        TTTIntegration ttt = new TTTIntegration();
        ttt.setGameMode(modes[modeChoice]);
        ttt.setDifficulty(diffChoice);

        boolean result = ttt.playGame();
        System.out.println("Result: " + (result ? "Player Wins!" : "Player Loses or Draw"));
        sc.close();
    }
}