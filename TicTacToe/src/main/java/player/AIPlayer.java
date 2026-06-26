package player;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

import game.Reverse;
import game.Ultimate;
import model.Board;
import model.Game;
import model.Move;
import model.Player;

public class AIPlayer implements Player {
    private static final int BOARD_SIZE = 3;
    private static final int WIN_LENGTH = 3;
    private static final int DRAW_CELL = 3;

    private final int me;
    private final int depth;

    private static class SearchState {
        int[][] board;
        int[][][][] subBoards;
        int size;
        int currentPlayer;
        int nextR = -1;
        int nextC = -1;
        boolean isReverse;
        boolean isUltimate;
        boolean support;
    }

    public static class MoveReview {
        public final double chosenRate;
        public final double bestRate;

        public MoveReview(double chosenRate, double bestRate) {
            this.chosenRate = chosenRate;
            this.bestRate = bestRate;
        }

        public double getFitRate() {
            if (bestRate <= 0.0001) {
                return 100.0;
            }
            double fit = chosenRate * 100.0 / bestRate;
            return Math.max(0.0, Math.min(100.0, fit));
        }
    }

    public AIPlayer(int me, int depth) {
        this.me = me;
        this.depth = depth;
    }

    private SearchState state(Game game) {
        SearchState s = new SearchState();
        s.board = game.copyBoard();
        s.size = game.getSize();
        s.currentPlayer = game.getCurrentPlayer();
        s.isReverse = game instanceof Reverse;
        s.isUltimate = game instanceof Ultimate;
        s.support = true;

        if (s.isUltimate) {
            copyUltimateState(s, (Ultimate) game);
        }

        return s;
    }

    private void copyUltimateState(SearchState s, Ultimate game) {
        s.subBoards = new int[BOARD_SIZE][BOARD_SIZE][BOARD_SIZE][BOARD_SIZE];
        for (int sr = 0; sr < BOARD_SIZE; sr++) {
            for (int sc = 0; sc < BOARD_SIZE; sc++) {
                Board subBoard = game.getSubBoard(sr, sc);
                for (int r = 0; r < BOARD_SIZE; r++) {
                    for (int c = 0; c < BOARD_SIZE; c++) {
                        s.subBoards[sr][sc][r][c] = subBoard.get(r, c);
                    }
                }
            }
        }
        s.nextR = game.getNextR();
        s.nextC = game.getNextC();
    }

    public int getMe() {
        return me;
    }

    public int getDepth() {
        return depth;
    }

    @Override
    public Move getMove(Game game) {
        return searchMove(game);
    }

    public double estimateAiWinRate(Game game) {
        return estimateAiRate(state(game));
    }

    public MoveReview reviewMove(Game game, Move move) {
        SearchState s = state(game);
        List<Move> moves = generateMove(s);
        if (move == null || moves.isEmpty()) {
            return new MoveReview(50.0, 50.0);
        }

        double bestRate = 0.0;
        double chosenRate = 0.0;
        boolean found = false;
        int mover = s.currentPlayer;

        for (Move option : moves) {
            SearchState next = applyMove(s, option);
            double rate = estimateRateForPlayer(next, mover);
            if (rate > bestRate) {
                bestRate = rate;
            }
            if (sameMove(option, move)) {
                chosenRate = rate;
                found = true;
            }
        }

        if (!found) {
            return new MoveReview(0.0, bestRate);
        }
        return new MoveReview(chosenRate, bestRate);
    }

    private boolean sameMove(Move a, Move b) {
        return a.r == b.r && a.c == b.c;
    }

    private double estimateRateForPlayer(SearchState s, int player) {
        double aiRate = estimateAiRate(s);
        return player == me ? aiRate : 100.0 - aiRate;
    }

    private double estimateAiRate(SearchState s) {
        int winner = scanWin(s);
        if (winner == me) {
            return 100.0;
        }
        if (winner != 0) {
            return 0.0;
        }
        if (isFull(s)) {
            return 50.0;
        }

        Double forcedRate = estimateForcedRate(s);
        if (forcedRate != null) {
            return forcedRate;
        }

        int score;
        if (s.isUltimate) {
            score = scoreUltimate(s);
        } else if (s.isReverse) {
            score = scoreReverseBoard(s.board, s.size);
        } else {
            score = scoreBoard(s.board, s.size);
        }

        double estimate = 50.0 + Math.tanh(score / 45.0) * 45.0;
        return Math.max(0.0, Math.min(100.0, estimate));
    }

    private Double estimateForcedRate(SearchState s) {
        List<Move> moves = generateMove(s);
        if (moves.isEmpty()) {
            return 50.0;
        }

        if (s.currentPlayer == me) {
            boolean allLose = true;
            for (Move move : moves) {
                SearchState next = applyMove(s, move);
                int winner = scanWin(next);
                if (winner == me) {
                    return 100.0;
                }
                if (winner == 0) {
                    allLose = false;
                }
            }
            return allLose ? 0.0 : null;
        }

        boolean allGiveAiWin = true;
        for (Move move : moves) {
            SearchState next = applyMove(s, move);
            int winner = scanWin(next);
            if (winner != 0 && winner != me) {
                return 0.0;
            }
            if (winner != me) {
                allGiveAiWin = false;
            }
        }
        return allGiveAiWin ? 100.0 : null;
    }

    private Move searchMove(Game game) {
        SearchState s = state(game);
        if (!s.support) {
            return null;
        }

        List<Move> moves = generateMove(s);
        if (moves.isEmpty()) {
            return null;
        }

        int bestScore = Integer.MIN_VALUE;
        List<Move> bestMoves = new ArrayList<>();

        for (Move move : moves) {
            SearchState next = applyMove(s, move);
            int score = minimax(next, depth - 1, Integer.MIN_VALUE, Integer.MAX_VALUE);
            if (score > bestScore) {
                bestScore = score;
                bestMoves.clear();
                bestMoves.add(move);
            } else if (score == bestScore) {
                bestMoves.add(move);
            }
        }

        return bestMoves.get(ThreadLocalRandom.current().nextInt(bestMoves.size()));
    }

    private int checkLine(int[][] board, int size, int r, int c, int dr, int dc, boolean ignoreDrawCell) {
        int endR = r + dr * 2;
        int endC = c + dc * 2;
        if (endR < 0 || endR >= size || endC < 0 || endC >= size) {
            return 0;
        }

        int first = board[r][c];
        if (first == 0 || (ignoreDrawCell && first == DRAW_CELL)) {
            return 0;
        }

        for (int i = 1; i < WIN_LENGTH; i++) {
            int cell = board[r + dr * i][c + dc * i];
            if (cell != first) {
                return 0;
            }
        }
        return first;
    }

    private int scanBoardWin(int[][] board, int size, boolean ignoreDrawCell) {
        for (int r = 0; r < size; r++) {
            for (int c = 0; c < size; c++) {
                int win = checkLine(board, size, r, c, 0, 1, ignoreDrawCell);
                if (win != 0) {
                    return win;
                }

                win = checkLine(board, size, r, c, 1, 0, ignoreDrawCell);
                if (win != 0) {
                    return win;
                }

                win = checkLine(board, size, r, c, 1, 1, ignoreDrawCell);
                if (win != 0) {
                    return win;
                }

                win = checkLine(board, size, r, c, 1, -1, ignoreDrawCell);
                if (win != 0) {
                    return win;
                }
            }
        }
        return 0;
    }

    private int scanWin(SearchState s) {
        int win = scanBoardWin(s.board, s.size, s.isUltimate);
        return s.isReverse && win != 0 ? 3 - win : win;
    }

    private boolean isBoardFull(int[][] board, int size) {
        for (int r = 0; r < size; r++) {
            for (int c = 0; c < size; c++) {
                if (board[r][c] == 0) {
                    return false;
                }
            }
        }
        return true;
    }

    private boolean isFull(SearchState s) {
        return isBoardFull(s.board, s.size);
    }

    private boolean isSubBoardFull(SearchState s, int sr, int sc) {
        for (int r = 0; r < BOARD_SIZE; r++) {
            for (int c = 0; c < BOARD_SIZE; c++) {
                if (s.subBoards[sr][sc][r][c] == 0) {
                    return false;
                }
            }
        }
        return true;
    }

    private int scanSubBoardWin(SearchState s, int sr, int sc) {
        return scanBoardWin(s.subBoards[sr][sc], BOARD_SIZE, false);
    }

    private boolean isSubBoardClosed(SearchState s, int sr, int sc) {
        if (s.board[sr][sc] != 0) {
            return true;
        }
        return scanSubBoardWin(s, sr, sc) != 0 || isSubBoardFull(s, sr, sc);
    }

    private List<Move> generateMove(SearchState s) {
        if (s.isUltimate) {
            return generateUltimateMoves(s);
        }

        List<Move> moves = new ArrayList<>();
        for (int r = 0; r < s.size; r++) {
            for (int c = 0; c < s.size; c++) {
                if (s.board[r][c] == 0) {
                    moves.add(new Move(r, c));
                }
            }
        }
        return moves;
    }

    private List<Move> generateUltimateMoves(SearchState s) {
        List<Move> moves = new ArrayList<>();

        if (s.nextR >= 0 && s.nextC >= 0 && !isSubBoardClosed(s, s.nextR, s.nextC)) {
            addMovesFromSubBoard(moves, s, s.nextR, s.nextC);
            return moves;
        }

        for (int sr = 0; sr < BOARD_SIZE; sr++) {
            for (int sc = 0; sc < BOARD_SIZE; sc++) {
                if (isSubBoardClosed(s, sr, sc)) {
                    continue;
                }
                addMovesFromSubBoard(moves, s, sr, sc);
            }
        }
        return moves;
    }

    private void addMovesFromSubBoard(List<Move> moves, SearchState s, int sr, int sc) {
        int rowBase = sr * BOARD_SIZE;
        int colBase = sc * BOARD_SIZE;

        for (int r = 0; r < BOARD_SIZE; r++) {
            for (int c = 0; c < BOARD_SIZE; c++) {
                if (s.subBoards[sr][sc][r][c] == 0) {
                    moves.add(new Move(rowBase + r, colBase + c));
                }
            }
        }
    }

    private int[][] copyBoard(int[][] board) {
        int[][] copy = new int[board.length][board[0].length];
        for (int r = 0; r < board.length; r++) {
            for (int c = 0; c < board[r].length; c++) {
                copy[r][c] = board[r][c];
            }
        }
        return copy;
    }

    private SearchState copyState(SearchState s) {
        SearchState newState = new SearchState();
        newState.board = copyBoard(s.board);
        newState.size = s.size;
        newState.currentPlayer = s.currentPlayer;
        newState.nextR = s.nextR;
        newState.nextC = s.nextC;
        newState.isReverse = s.isReverse;
        newState.isUltimate = s.isUltimate;
        newState.support = s.support;

        if (s.isUltimate) {
            newState.subBoards = new int[BOARD_SIZE][BOARD_SIZE][BOARD_SIZE][BOARD_SIZE];
            for (int sr = 0; sr < BOARD_SIZE; sr++) {
                for (int sc = 0; sc < BOARD_SIZE; sc++) {
                    for (int r = 0; r < BOARD_SIZE; r++) {
                        for (int c = 0; c < BOARD_SIZE; c++) {
                            newState.subBoards[sr][sc][r][c] = s.subBoards[sr][sc][r][c];
                        }
                    }
                }
            }
        }
        return newState;
    }

    private SearchState applyMove(SearchState s, Move move) {
        SearchState newState = copyState(s);

        if (s.isUltimate) {
            int sr = move.r / BOARD_SIZE;
            int sc = move.c / BOARD_SIZE;
            int lr = move.r % BOARD_SIZE;
            int lc = move.c % BOARD_SIZE;

            newState.subBoards[sr][sc][lr][lc] = s.currentPlayer;

            int winner = scanSubBoardWin(newState, sr, sc);
            if (winner != 0) {
                newState.board[sr][sc] = winner;
            } else if (isSubBoardFull(newState, sr, sc)) {
                newState.board[sr][sc] = DRAW_CELL;
            }

            if (isSubBoardClosed(newState, lr, lc)) {
                newState.nextR = -1;
                newState.nextC = -1;
            } else {
                newState.nextR = lr;
                newState.nextC = lc;
            }
        } else {
            newState.board[move.r][move.c] = s.currentPlayer;
        }

        newState.currentPlayer = 3 - s.currentPlayer;
        return newState;
    }

    private int evaluate(SearchState s, int depth) {
        int winner = scanWin(s);
        if (winner == me) {
            return 10000 + depth;
        }
        if (winner != 0) {
            return -10000 - depth;
        }

        if (s.isUltimate) {
            return scoreUltimate(s);
        }
        if (s.size == 5) {
            return scoreBoard(s.board, s.size);
        }
        return 0;
    }

    private int scoreUltimate(SearchState s) {
        int score = scoreBoard(s.board, s.size) * 8;

        for (int sr = 0; sr < BOARD_SIZE; sr++) {
            for (int sc = 0; sc < BOARD_SIZE; sc++) {
                if (s.board[sr][sc] != 0) {
                    continue;
                }
                int localScore = scoreBoard(s.subBoards[sr][sc], BOARD_SIZE);
                if (s.nextR == sr && s.nextC == sc) {
                    localScore *= 2;
                }
                score += localScore;
            }
        }
        return score;
    }

    private int scoreBoard(int[][] board, int size) {
        int score = 0;
        for (int r = 0; r < size; r++) {
            for (int c = 0; c < size; c++) {
                score += scoreWindow(board, size, r, c, 0, 1);
                score += scoreWindow(board, size, r, c, 1, 0);
                score += scoreWindow(board, size, r, c, 1, 1);
                score += scoreWindow(board, size, r, c, 1, -1);
            }
        }
        return score;
    }

    private int scoreReverseBoard(int[][] board, int size) {
        int score = 0;
        for (int r = 0; r < size; r++) {
            for (int c = 0; c < size; c++) {
                score += scoreReverseWindow(board, size, r, c, 0, 1);
                score += scoreReverseWindow(board, size, r, c, 1, 0);
                score += scoreReverseWindow(board, size, r, c, 1, 1);
                score += scoreReverseWindow(board, size, r, c, 1, -1);
            }
        }
        return score;
    }

    private int scoreWindow(int[][] board, int size, int r, int c, int dr, int dc) {
        int endR = r + dr * 2;
        int endC = c + dc * 2;
        if (endR < 0 || endR >= size || endC < 0 || endC >= size) {
            return 0;
        }

        int mine = 0;
        int opp = 0;
        int other = 3 - me;

        for (int k = 0; k < WIN_LENGTH; k++) {
            int cell = board[r + dr * k][c + dc * k];
            if (cell == DRAW_CELL) {
                return 0;
            }
            if (cell == me) {
                mine++;
            } else if (cell == other) {
                opp++;
            }
        }

        if (mine > 0 && opp > 0) {
            return 0;
        }
        if (mine == 2) {
            return 20;
        }
        if (mine == 1) {
            return 5;
        }
        if (opp == 2) {
            return -20;
        }
        if (opp == 1) {
            return -7;
        }
        return 0;
    }

    private int scoreReverseWindow(int[][] board, int size, int r, int c, int dr, int dc) {
        int endR = r + dr * 2;
        int endC = c + dc * 2;
        if (endR < 0 || endR >= size || endC < 0 || endC >= size) {
            return 0;
        }

        int mine = 0;
        int opp = 0;
        int other = 3 - me;

        for (int k = 0; k < WIN_LENGTH; k++) {
            int cell = board[r + dr * k][c + dc * k];
            if (cell == DRAW_CELL) {
                return 0;
            }
            if (cell == me) {
                mine++;
            } else if (cell == other) {
                opp++;
            }
        }

        if (mine > 0 && opp > 0) {
            return 0;
        }
        if (mine == 2) {
            return -30;
        }
        if (mine == 1) {
            return -6;
        }
        if (opp == 2) {
            return 24;
        }
        if (opp == 1) {
            return 4;
        }
        return 0;
    }

    private int minimax(SearchState s, int depth, int alpha, int beta) {
        if (isTerminal(s) || depth <= 0) {
            return evaluate(s, depth);
        }

        if (s.currentPlayer == me) {
            int value = Integer.MIN_VALUE;
            for (Move move : generateMove(s)) {
                SearchState next = applyMove(s, move);
                value = Math.max(value, minimax(next, depth - 1, alpha, beta));
                alpha = Math.max(alpha, value);
                if (alpha >= beta) {
                    break;
                }
            }
            return value;
        }

        int value = Integer.MAX_VALUE;
        for (Move move : generateMove(s)) {
            SearchState next = applyMove(s, move);
            value = Math.min(value, minimax(next, depth - 1, alpha, beta));
            beta = Math.min(beta, value);
            if (alpha >= beta) {
                break;
            }
        }
        return value;
    }

    private boolean isTerminal(SearchState s) {
        return scanWin(s) != 0 || isFull(s);
    }
}
