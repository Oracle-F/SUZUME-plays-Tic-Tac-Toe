/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.suzumemap;

/**
 *   1. 统计单张碎片中经过指定数量车站的路径数（用于验证）
 *   2. 将4张20×10的碎片拼接成40×20的完整地图
 *   3. 移除假目的地，只保留右下角为真正的终点
 */


public class MapAssembler {                                                     // 从(0,0)出发，经过恰好 targetStations 个车站(2)，到达目的地(3)的路径数

    private static final int[] DR = {-1, 1, 0, 0};
    private static final int[] DC = {0, 0, -1, 1};

    public static int countPaths(int[][] piece, int targetStations) {
        int rows = piece.length;                                                // 创建访问标记数组，防止同一条路径重复走同一个格子
        int cols = piece[0].length;
        boolean[][] visited = new boolean[rows][cols];

        if (piece[0][0] == 1 || piece[0][0] == 3) return 0;                    // 检查起点合法性

        int startStations = (piece[0][0] == 2) ? 1 : 0;
        if (startStations > targetStations) return 0;

        visited[0][0] = true;
        return dfs(piece, visited, 0, 0, startStations, targetStations);
    }

    /** 
     *   1. 从当前位置 (r,c) 向四个方向探索
     *   2. 遇到车站(2) → 车站数+1，若超过目标则剪枝
     *   3. 遇到目的地(3) → 检查车站数是否恰好等于目标
     *   4. 继续探索 → 标记 visited，递归，回溯释放
    */
    
    private static int dfs(int[][] map, boolean[][] visited, int r, int c,
                           int stations, int target) {
        int rows = map.length;
        int cols = map[0].length;
        int total = 0;

        for (int d = 0; d < 4; d++) {                                           // 向四个方向探索
            int nr = r + DR[d];
            int nc = c + DC[d];

            if (nr < 0 || nr >= rows || nc < 0 || nc >= cols) continue;
            if (map[nr][nc] == 1) continue;
            if (visited[nr][nc]) continue;

            int ns = stations;                                                  // 车站计数，超过目标则剪枝
            if (map[nr][nc] == 2) {
                ns++;
                if (ns > target) continue;
            }

            if (map[nr][nc] == 3) {                                             // 到达目的地 (3)
                if (ns == target) {
                    total++;
                }
                continue;
            }

            visited[nr][nc] = true;                                             // 标记已访问
            total += dfs(map, visited, nr, nc, ns, target);
            visited[nr][nc] = false;                                            // 回溯
        }

        return total;
    }


    // 拼接大地图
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

    private static void copyPiece(int[][] big, int[][] piece, int startRow, int startCol) {  // 将一张碎片复制到大地图的指定位置的方法
        for (int r = 0; r < piece.length; r++) {
            for (int c = 0; c < piece[0].length; c++) {
                big[startRow + r][startCol + c] = piece[r][c];
            }
        }
    }

    public static void removeFakeDestinations(int[][] bigMap) {                 // 将除右下角以外的所有目的地(3)改为障碍物(1)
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
            
        System.out.println("TL paths: " + countPaths(tl, 3));
        System.out.println("TR paths: " + countPaths(tr, 3));
        System.out.println("BL paths: " + countPaths(bl, 3));
        System.out.println("BR paths: " + countPaths(br, 3));

        int[][] bigMap = mergeMap(tl, tr, bl, br);
        printMap(bigMap, "Merged map (before removing fake D)");
        
        removeFakeDestinations(bigMap);
        printMap(bigMap, "Final map (only 1 D at bottom-right)");

        int count3 = 0;                                                         // 检查是否只剩1个目的地(3)
        for (int[] row : bigMap)
            for (int val : row)
                if (val == 3) count3++;
        System.out.println("\nRemaining D count: " + count3 + " (should be 1)");
    }
}