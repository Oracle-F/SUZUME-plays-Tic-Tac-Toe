/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.suzumemap;

/**
 *
 * @author 15095
 */


public class MapAssembler {

    private static final int[] DR = {-1, 1, 0, 0};
    private static final int[] DC = {0, 0, -1, 1};

    public static int countPaths(int[][] piece, int targetStations) {
        int rows = piece.length;
        int cols = piece[0].length;
        boolean[][] visited = new boolean[rows][cols];

        if (piece[0][0] == 1 || piece[0][0] == 3) return 0;

        int startStations = (piece[0][0] == 2) ? 1 : 0;
        if (startStations > targetStations) return 0;

        visited[0][0] = true;
        return dfs(piece, visited, 0, 0, startStations, targetStations);
    }

    private static int dfs(int[][] map, boolean[][] visited, int r, int c,
                           int stations, int target) {
        int rows = map.length;
        int cols = map[0].length;
        int total = 0;

        for (int d = 0; d < 4; d++) {
            int nr = r + DR[d];
            int nc = c + DC[d];

            // 越界
            if (nr < 0 || nr >= rows || nc < 0 || nc >= cols) continue;
            // 障碍
            if (map[nr][nc] == 1) continue;
            // 已访问（同一条路径不走回头路）
            if (visited[nr][nc]) continue;

            // 车站计数
            int ns = stations;
            if (map[nr][nc] == 2) {
                ns++;
                if (ns > target) continue;
            }

            // 到达目的地
            if (map[nr][nc] == 3) {
                if (ns == target) {
                    total++;
                }
                continue;
            }

            // 继续搜索
            visited[nr][nc] = true;
            total += dfs(map, visited, nr, nc, ns, target);
            visited[nr][nc] = false;  // 回溯
        }

        return total;
    }


    // ==================== 拼接大地图 ====================

    public static int[][] mergeMap(int[][] topLeft, int[][] topRight,
                                   int[][] bottomLeft, int[][] bottomRight) {
        int rows = topLeft.length;       // 20
        int cols = topLeft[0].length;    // 10
        int[][] bigMap = new int[rows * 2][cols * 2];  // 40×20

        copyPiece(bigMap, topLeft, 0, 0);
        copyPiece(bigMap, topRight, 0, cols);
        copyPiece(bigMap, bottomLeft, rows, 0);
        copyPiece(bigMap, bottomRight, rows, cols);

        return bigMap;
    }

    private static void copyPiece(int[][] big, int[][] piece, int startRow, int startCol) {
        for (int r = 0; r < piece.length; r++) {
            for (int c = 0; c < piece[0].length; c++) {
                big[startRow + r][startCol + c] = piece[r][c];
            }
        }
    }

    public static void removeFakeDestinations(int[][] bigMap) {
        int rows = bigMap.length;       // 40
        int cols = bigMap[0].length;    // 20
        int trueDestR = rows - 1;       // 39
        int trueDestC = cols - 1;       // 19

        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                if (bigMap[r][c] == 3 && !(r == trueDestR && c == trueDestC)) {
                    bigMap[r][c] = 1;
                }
            }
        }
    }


    public static void printMap(int[][] map, String title) {
        System.out.println("\n===== " + title + " (" + map.length + "x" + map[0].length + ") =====");
        for (int[] row : map) {
            for (int val : row) {
                System.out.print(switch (val) {
                    case 0 -> ". ";
                    case 1 -> "# ";
                    case 2 -> "S ";
                    case 3 -> "D ";
                    default -> "? ";
                });
            }
            System.out.println();
        }
    }


    public static void main(String[] args) throws Exception {
        String[] files = {"piece_TL.png", "piece_TR.png", "piece_BL.png", "piece_BR.png"};

        int[][] tl = PixelReader.readImage(files[0]);
        int[][] tr = PixelReader.readImage(files[1]);
        int[][] bl = PixelReader.readImage(files[2]);
        int[][] br = PixelReader.readImage(files[3]);

        // 统计每张碎片路径数
        System.out.println("TL paths: " + countPaths(tl, 3));
        System.out.println("TR paths: " + countPaths(tr, 3));
        System.out.println("BL paths: " + countPaths(bl, 3));
        System.out.println("BR paths: " + countPaths(br, 3));

        // 拼接大地图
        int[][] bigMap = mergeMap(tl, tr, bl, br);
        printMap(bigMap, "Merged map (before removing fake D)");

        // 处理假目的地
        removeFakeDestinations(bigMap);
        printMap(bigMap, "Final map (only 1 D at bottom-right)");

        // 验证
        int count3 = 0;
        for (int[] row : bigMap)
            for (int val : row)
                if (val == 3) count3++;
        System.out.println("\nRemaining D count: " + count3 + " (should be 1)");
    }
}