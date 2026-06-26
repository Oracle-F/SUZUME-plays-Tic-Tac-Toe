package player;

import model.Game;
import game.Reverse;
import game.Ultimate;
import model.Board;
import model.Move;
import model.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * AI 玩家 - 使用 Minimax + Alpha-Beta 剪枝
 * 
 * 三种难度：
 *   Easy   (深度1) : 只往前看一步
 *   Medium (深度3) : 中等搜索深度
 *   Hard   (深度5) : 深度搜索，接近最优
 */
public class AIPlayer implements Player {

    private static final int BOARD_SIZE = 3;
    private static final int WIN_LENGTH = 3;
    private static final int DRAW_CELL = 3;

    private final int me;
    private final int depth;
    private static final Random random = new Random();

    // ===== 游戏状态 =====
    private static class SearchState {
        int[][] board;
        int[][][][] subBoards;
        int size;
        int currentPlayer;
        int nextR = -1;
        int nextC = -1;
        boolean isReverse;
        boolean isUltimate;
    }

    public AIPlayer(int me, int difficulty) {
        this.me = me;
        this.depth = switch (difficulty) {
            case 0 -> 1;    // Easy
            case 1 -> 3;    // Medium
            case 2 -> 5;    // Hard
            default -> 3;
        };
    }

    @Override
    public Move getMove(Game game) {
        SearchState s = captureState(game);
        if (s == null) {
            return getRandomMove(game);
        }

        List<Move> moves = generateMoves(s);
        if (moves.isEmpty()) {
            return null;
        }

        // Easy: 50% 随机
        if (depth == 1) {
            if (random.nextDouble() < 0.5) {
                return moves.get(random.nextInt(moves.size()));
            }
            return getBestMove(s, moves);
        }

        // Medium: 20% 随机
        if (depth == 3) {
            if (random.nextDouble() < 0.2) {
                return moves.get(random.nextInt(moves.size()));
            }
        }

        // Hard: 5% 随机
        if (depth == 5 && random.nextDouble() < 0.05) {
            return moves.get(random.nextInt(moves.size()));
        }

        return searchBestMove(s, moves);
    }

    // ============================================================
    // 核心 AI 算法
    // ============================================================

    private Move searchBestMove(SearchState s, List<Move> moves) {
        int bestScore = Integer.MIN_VALUE;
        Move bestMove = moves.get(0);

        for (Move move : moves) {
            SearchState next = applyMove(s, move);
            int score = minimax(next, depth - 1, Integer.MIN_VALUE, Integer.MAX_VALUE);
            if (score > bestScore) {
                bestScore = score;
                bestMove = move;
            }
        }
        return bestMove;
    }

    private Move getBestMove(SearchState s, List<Move> moves) {
        int bestScore = Integer.MIN_VALUE;
        Move bestMove = moves.get(0);

        for (Move move : moves) {
            SearchState next = applyMove(s, move);
            int score = evaluate(next);
            if (score > bestScore) {
                bestScore = score;
                bestMove = move;
            }
        }
        return bestMove;
    }

    private int minimax(SearchState s, int depth, int alpha, int beta) {
        if (isTerminal(s) || depth <= 0) {
            return evaluate(s);
        }

        if (s.currentPlayer == me) {
            int value = Integer.MIN_VALUE;
            for (Move move : generateMoves(s)) {
                SearchState next = applyMove(s, move);
                value = Math.max(value, minimax(next, depth - 1, alpha, beta));
                alpha = Math.max(alpha, value);
                if (alpha >= beta) break;
            }
            return value;
        } else {
            int value = Integer.MAX_VALUE;
            for (Move move : generateMoves(s)) {
                SearchState next = applyMove(s, move);
                value = Math.min(value, minimax(next, depth - 1, alpha, beta));
                beta = Math.min(beta, value);
                if (alpha >= beta) break;
            }
            return value;
        }
    }

    // ============================================================
    // 评估函数
    // ============================================================

    private int evaluate(SearchState s) {
        int winner = scanWin(s);
        if (winner == me) return 10000;
        if (winner != 0) return -10000;

        if (s.isUltimate) {
            return evaluateUltimate(s);
        }
        return evaluateBoard(s.board, s.size);
    }

    private int evaluateUltimate(SearchState s) {
        int score = evaluateBoard(s.board, s.size) * 8;

        for (int sr = 0; sr < BOARD_SIZE; sr++) {
            for (int sc = 0; sc < BOARD_SIZE; sc++) {
                if (s.board[sr][sc] != 0) continue;
                int localScore = evaluateBoard(s.subBoards[sr][sc], BOARD_SIZE);
                if (s.nextR == sr && s.nextC == sc) {
                    localScore *= 2;
                }
                score += localScore;
            }
        }
        return score;
    }

    private int evaluateBoard(int[][] board, int size) {
        int score = 0;
        for (int r = 0; r < size; r++) {
            for (int c = 0; c < size; c++) {
                score += evaluateWindow(board, size, r, c, 0, 1);
                score += evaluateWindow(board, size, r, c, 1, 0);
                score += evaluateWindow(board, size, r, c, 1, 1);
                score += evaluateWindow(board, size, r, c, 1, -1);
            }
        }
        return score;
    }

    private int evaluateWindow(int[][] board, int size, int r, int c, int dr, int dc) {
        int endR = r + dr * 2;
        int endC = c + dc * 2;
        if (endR < 0 || endR >= size || endC < 0 || endC >= size) return 0;

        int mine = 0;
        int opp = 0;
        int other = 3 - me;

        for (int k = 0; k < WIN_LENGTH; k++) {
            int cell = board[r + dr * k][c + dc * k];
            if (cell == DRAW_CELL) return 0;
            if (cell == me) mine++;
            else if (cell == other) opp++;
        }

        if (mine > 0 && opp > 0) return 0;
        if (mine == 2) return 20;
        if (mine == 1) return 5;
        if (opp == 2) return -20;
        if (opp == 1) return -7;
        return 0;
    }

    // ============================================================
    // 状态管理
    // ============================================================

    private SearchState captureState(Game game) {
        SearchState s = new SearchState();
        s.board = game.copyBoard();
        s.size = game.getSize();
        s.currentPlayer = game.getCurrentPlayer();
        s.isReverse = game instanceof Reverse;
        s.isUltimate = game instanceof Ultimate;

        if (s.isUltimate) {
            Ultimate u = (Ultimate) game;
            s.subBoards = new int[BOARD_SIZE][BOARD_SIZE][BOARD_SIZE][BOARD_SIZE];
            for (int sr = 0; sr < BOARD_SIZE; sr++) {
                for (int sc = 0; sc < BOARD_SIZE; sc++) {
                    Board sub = u.getSubBoard(sr, sc);
                    for (int r = 0; r < BOARD_SIZE; r++) {
                        for (int c = 0; c < BOARD_SIZE; c++) {
                            s.subBoards[sr][sc][r][c] = sub.get(r, c);
                        }
                    }
                }
            }
            s.nextR = u.getNextR();
            s.nextC = u.getNextC();
        }

        return s;
    }

    private SearchState applyMove(SearchState s, Move move) {
        SearchState ns = copyState(s);

        if (s.isUltimate) {
            int sr = move.r / BOARD_SIZE;
            int sc = move.c / BOARD_SIZE;
            int lr = move.r % BOARD_SIZE;
            int lc = move.c % BOARD_SIZE;

            ns.subBoards[sr][sc][lr][lc] = s.currentPlayer;

            int winner = scanSubBoardWin(ns, sr, sc);
            if (winner != 0) {
                ns.board[sr][sc] = winner;
            } else if (isSubBoardFull(ns, sr, sc)) {
                ns.board[sr][sc] = DRAW_CELL;
            }

            if (isSubBoardClosed(ns, lr, lc)) {
                ns.nextR = -1;
                ns.nextC = -1;
            } else {
                ns.nextR = lr;
                ns.nextC = lc;
            }
        } else {
            ns.board[move.r][move.c] = s.currentPlayer;
        }

        ns.currentPlayer = 3 - s.currentPlayer;
        return ns;
    }

    private SearchState copyState(SearchState s) {
        SearchState ns = new SearchState();
        ns.board = copyBoard(s.board);
        ns.size = s.size;
        ns.currentPlayer = s.currentPlayer;
        ns.nextR = s.nextR;
        ns.nextC = s.nextC;
        ns.isReverse = s.isReverse;
        ns.isUltimate = s.isUltimate;

        if (s.isUltimate) {
            ns.subBoards = new int[BOARD_SIZE][BOARD_SIZE][BOARD_SIZE][BOARD_SIZE];
            for (int sr = 0; sr < BOARD_SIZE; sr++) {
                for (int sc = 0; sc < BOARD_SIZE; sc++) {
                    for (int r = 0; r < BOARD_SIZE; r++) {
                        System.arraycopy(s.subBoards[sr][sc][r], 0, ns.subBoards[sr][sc][r], 0, BOARD_SIZE);
                    }
                }
            }
        }
        return ns;
    }

    private int[][] copyBoard(int[][] board) {
        int[][] copy = new int[board.length][board[0].length];
        for (int r = 0; r < board.length; r++) {
            System.arraycopy(board[r], 0, copy[r], 0, board[r].length);
        }
        return copy;
    }

    // ============================================================
    // 走棋生成
    // ============================================================

    private List<Move> generateMoves(SearchState s) {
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
            addSubBoardMoves(moves, s, s.nextR, s.nextC);
            return moves;
        }

        for (int sr = 0; sr < BOARD_SIZE; sr++) {
            for (int sc = 0; sc < BOARD_SIZE; sc++) {
                if (!isSubBoardClosed(s, sr, sc)) {
                    addSubBoardMoves(moves, s, sr, sc);
                }
            }
        }
        return moves;
    }

    private void addSubBoardMoves(List<Move> moves, SearchState s, int sr, int sc) {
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

    // ============================================================
    // 辅助方法
    // ============================================================

    private Move getRandomMove(Game game) {
        int size = game.getSize();
        int maxCoord = (game instanceof Ultimate) ? 8 : size - 1;
        for (int i = 0; i < 100; i++) {
            int r = random.nextInt(maxCoord + 1);
            int c = random.nextInt(maxCoord + 1);
            Move move = new Move(r, c);
            if (game.isValidMove(move)) {
                return move;
            }
        }
        return new Move(0, 0);
    }

    private boolean isTerminal(SearchState s) {
        return scanWin(s) != 0 || isFull(s);
    }

    private boolean isFull(SearchState s) {
        for (int r = 0; r < s.size; r++) {
            for (int c = 0; c < s.size; c++) {
                if (s.board[r][c] == 0) return false;
            }
        }
        return true;
    }

    private boolean isSubBoardFull(SearchState s, int sr, int sc) {
        for (int r = 0; r < BOARD_SIZE; r++) {
            for (int c = 0; c < BOARD_SIZE; c++) {
                if (s.subBoards[sr][sc][r][c] == 0) return false;
            }
        }
        return true;
    }

    private boolean isSubBoardClosed(SearchState s, int sr, int sc) {
        if (s.board[sr][sc] != 0) return true;
        return scanSubBoardWin(s, sr, sc) != 0 || isSubBoardFull(s, sr, sc);
    }

    // ============================================================
    // 胜负检测
    // ============================================================

    private int scanWin(SearchState s) {
        int win = scanBoardWin(s.board, s.size, s.isUltimate);
        return s.isReverse && win != 0 ? 3 - win : win;
    }

    private int scanBoardWin(int[][] board, int size, boolean ignoreDrawCell) {
        for (int r = 0; r < size; r++) {
            for (int c = 0; c < size; c++) {
                int win = checkLine(board, size, r, c, 0, 1, ignoreDrawCell);
                if (win != 0) return win;
                win = checkLine(board, size, r, c, 1, 0, ignoreDrawCell);
                if (win != 0) return win;
                win = checkLine(board, size, r, c, 1, 1, ignoreDrawCell);
                if (win != 0) return win;
                win = checkLine(board, size, r, c, 1, -1, ignoreDrawCell);
                if (win != 0) return win;
            }
        }
        return 0;
    }

    private int checkLine(int[][] board, int size, int r, int c, int dr, int dc, boolean ignoreDrawCell) {
        int endR = r + dr * 2;
        int endC = c + dc * 2;
        if (endR < 0 || endR >= size || endC < 0 || endC >= size) return 0;

        int first = board[r][c];
        if (first == 0 || (ignoreDrawCell && first == DRAW_CELL)) return 0;

        for (int i = 1; i < WIN_LENGTH; i++) {
            if (board[r + dr * i][c + dc * i] != first) return 0;
        }
        return first;
    }

    private int scanSubBoardWin(SearchState s, int sr, int sc) {
        return scanBoardWin(s.subBoards[sr][sc], BOARD_SIZE, false);
    }

    public int getMe() {
        return me;
    }

    public int getDepth() {
        return depth;
    }
}