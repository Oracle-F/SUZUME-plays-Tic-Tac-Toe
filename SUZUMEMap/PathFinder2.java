/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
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
            int nr = r + DR[d];
            int nc = c + DC[d];

            // 越界
            if (nr < 0 || nr >= map.length || nc < 0 || nc >= map[0].length) continue;
            // 障碍
            if (map[nr][nc] == 1) continue;
            // 同一条路径中已访问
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