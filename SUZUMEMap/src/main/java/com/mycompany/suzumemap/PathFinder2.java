/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
/*
     *   1. 从起点(0,0)开始递归搜索
     *   2. 向四个方向探索：上、下、左、右
     *   3. 遇到车站 → 车站数+1，超过目标则剪枝
     *   4. 遇到目的地 → 检查车站数是否等于目标
     *   5. 关键：visited 在递归进入时标记，退出时释放（回溯）
 * 与 PathFinder 的区别：
 *   PathFinder   = 队列迭代（BFS风格），存储所有中间路径，内存占用大
 *   PathFinder2  = 递归DFS（回溯），只存储当前路径，内存占用小
*/

package com.mycompany.suzumemap;
import java.util.LinkedList;
import java.util.Queue;
import java.util.Stack;

import java.util.*;

public class PathFinder2 {

    private static final int[] DR = {-1, 1, 0, 0};
    private static final int[] DC = {0, 0, -1, 1};


    public static int countPathsDFS(int[][] map, int targetStations) {
        int rows = map.length;
        int cols = map[0].length;

        if (map[0][0] == 1 || map[0][0] == 3) return 0;

        int startStations = (map[0][0] == 2) ? 1 : 0;
        if (startStations > targetStations) return 0;

        boolean[][] visited = new boolean[rows][cols];
        visited[0][0] = true;

        return dfs(map, visited, 0, 0, startStations, targetStations);
    }

    private static int dfs(int[][] map, boolean[][] visited,
                           int r, int c, int stations, int target) {
        int total = 0;

        for (int d = 0; d < 4; d++) {
            int nr = r + DR[d];                                                 // 向四个方向探索:d=0上，d=1下，d=2左，d=3右
            int nc = c + DC[d];


            if (nr < 0 || nr >= map.length || nc < 0 || nc >= map[0].length) continue;     // 越界
            
            if (map[nr][nc] == 1) continue;                                     // 障碍
            
            if (visited[nr][nc]) continue;                                      // 同一条路径中已访问

            int ns = stations;                                                  // 车站计数
            if (map[nr][nc] == 2) {
                ns++;
                if (ns > target) continue;
            }

            if (map[nr][nc] == 3) {
                if (ns == target) {
                    total++;
                }
                continue;
            }

            visited[nr][nc] = true;                                             // 递归搜索（核心：标记→递归→回溯）
            total += dfs(map, visited, nr, nc, ns, target);
            visited[nr][nc] = false;
        }

        return total;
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

        int[][] bigMap = MapAssembler.mergeMap(tl, tr, bl, br);
        MapAssembler.removeFakeDestinations(bigMap);
        printMap(bigMap, "Final Map (40x20)");

        System.out.println("\n========================================");
        System.out.println("  Recursive DFS (Backtracking)");
        System.out.println("========================================");

        for (int k = 1; k <= 4; k++) {
            long start = System.currentTimeMillis();
            int paths = countPathsDFS(bigMap, k);
            long end = System.currentTimeMillis();
            System.out.println("k=" + k + "  →  " + paths + " paths  (" + (end - start) + "ms)");
        }

        System.out.println("\n========================================");
        System.out.println("  Final Answer: " + countPathsDFS(bigMap, 4) + " paths");
        System.out.println("========================================");
    }
}