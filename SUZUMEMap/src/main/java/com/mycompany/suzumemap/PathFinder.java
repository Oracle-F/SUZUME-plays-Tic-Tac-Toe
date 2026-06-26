/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.suzumemap;

/**
使用队列枚举所有路径，统计经过恰好 targetStations 个车站的路径数
     * 
     * 算法思想（BFS风格穷举）：
     *   1. 从起点开始，将完整路径存入队列
     *   2. 每次从队列取出一个路径，向四个方向扩展
     *   3. 到达目的地时检查车站数是否匹配
*/

import java.util.*;

public class PathFinder {

    private static final int[] DR = {-1, 1, 0, 0};
    private static final int[] DC = {0, 0, -1, 1};


    public static int countPaths(int[][] map, int targetStations) {
        int rows = map.length;
        int cols = map[0].length;

        if (map[0][0] == 1 || map[0][0] == 3) return 0;                        // 起点不能是障碍物(1)或目的地(3)                         // 


        int startStations = (map[0][0] == 2) ? 1 : 0;                          // 路径以坐标列表表示：[(0,0), (1,0), (0,1), ...]
        if (startStations > targetStations) return 0;

        Queue<PathState> queue = new LinkedList<>();

        List<int[]> startPath = new ArrayList<>();
        startPath.add(new int[]{0, 0});
        queue.offer(new PathState(startPath, startStations));

        int totalPaths = 0;

        while (!queue.isEmpty()) {
            PathState cur = queue.poll();
            List<int[]> path = cur.path;                                        // 当前完整路径
            int stations = cur.stations;                                        // 当前已过车站数

            int[] last = path.get(path.size() - 1);                              // 获取路径的最后一个位置
            int r = last[0], c = last[1];

            // 向四个方向扩展
            for (int d = 0; d < 4; d++) {
                int nr = r + DR[d];
                int nc = c + DC[d];

                if (nr < 0 || nr >= rows || nc < 0 || nc >= cols) continue;     // 越界检查
                if (map[nr][nc] == 1) continue;                                 // 障碍物检查

                if (contains(path, nr, nc)) continue;                           // 重复检查：当前路径中是否已访问过该格子

                // 车站计数
                int ns = stations;
                if (map[nr][nc] == 2) {
                    ns++;
                    if (ns > targetStations) continue;                          // 超过目标，剪枝
                }

                // 到达目的地 (3)
                if (map[nr][nc] == 3) {
                    if (ns == targetStations) {
                        totalPaths++;                                           // 到达目的地 (3)
                    }
                    continue;
                }
                
                // 扩展路径并入队
                List<int[]> newPath = new ArrayList<>(path);                    // 将新坐标添加到路径末尾，形成新路径                  
                newPath.add(new int[]{nr, nc});
                queue.offer(new PathState(newPath, ns));
            }
        }

        return totalPaths;
    }

    private static boolean contains(List<int[]> path, int r, int c) {          // 检查坐标是否已在路径中
        for (int[] p : path) {
            if (p[0] == r && p[1] == c) return true;
        }
        return false;
    }

    static class PathState {                                                    // pathstate类：存储一条完整的路径及其已过车站数
        List<int[]> path;
        int stations;
        PathState(List<int[]> path, int stations) {
            this.path = path;
            this.stations = stations;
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
        String[] files = {"piece_TL.png", "piece_TR.png", "piece_BL.png", "piece_BR.png"};    //读取四张碎片
        int[][] tl = PixelReader.readImage(files[0]);
        int[][] tr = PixelReader.readImage(files[1]);
        int[][] bl = PixelReader.readImage(files[2]);
        int[][] br = PixelReader.readImage(files[3]);

        int[][] bigMap = MapAssembler.mergeMap(tl, tr, bl, br);                 // 拼接完整地图
        MapAssembler.removeFakeDestinations(bigMap);
        printMap(bigMap, "Final Map (40x20)");

        System.out.println("\n========================================");
        System.out.println("  Exhaustive Enumeration (Queue-based)");
        System.out.println("========================================");

        for (int k = 1; k <= 4; k++) {                                          // 统计经过 1-4 个车站的路径数      
            long start = System.currentTimeMillis();
            int paths = countPaths(bigMap, k);
            long end = System.currentTimeMillis();
            System.out.println("k=" + k + "  →  " + paths + " paths  (" + (end - start) + "ms)");
        }

        System.out.println("\n========================================");
        System.out.println("  Final Answer: " + countPaths(bigMap, 4) + " paths");
        System.out.println("========================================");
    }
}