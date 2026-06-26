/*
 算法：DFS + 剪枝
 *   - DFS 穷举所有可能的路径
 *   - 维护 bestLen（当前已知最短路径长度）
 *   - 如果当前步数 >= bestLen，立即剪枝（不再继续）
 *   - 找到更短路径时，清空之前的结果
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.suzumemap;
import java.util.*;

public class ShortestPath {

    private static final int[] DR = {-1, 1, 0, 0};
    private static final int[] DC = {0, 0, -1, 1};
    private static final String[] DIR_NAME = {"Up", "Down", "Left", "Right"};

    public static Result findAllShortestPaths(int[][] map, int targetStations) {
        int rows = map.length;
        int cols = map[0].length;

        if (map[0][0] == 1 || map[0][0] == 3) return null;                     // 起点合法性检查

        int startStations = (map[0][0] == 2) ? 1 : 0;                           // 统计起点车站数
        if (startStations > targetStations) return null;

        boolean[][] visited = new boolean[rows][cols];                          // 初始化 visited 数组
        visited[0][0] = true;

        List<String> currentPath = new ArrayList<>();                           // 当前路径（方向列表）
        List<List<String>> bestPaths = new ArrayList<>();                       // 存储所有最短路径
        int[] bestLen = {Integer.MAX_VALUE};                                    // 当前已知最短步数

        dfs(map, visited, 0, 0, startStations, targetStations,                  // 启动 DFS 递归搜索
            0, bestLen, currentPath, bestPaths);

        if (bestPaths.isEmpty()) return null;
        return new Result(bestLen[0], bestPaths);
    }

    private static void dfs(int[][] map, boolean[][] visited,
                            int r, int c, int stations, int target,
                            int steps, int[] bestLen,
                            List<String> currentPath,
                            List<List<String>> bestPaths) {
        if (steps >= bestLen[0]) return;                                        // 再走下去也不可能更短了，直接返回！

        for (int d = 0; d < 4; d++) {                                   
            int nr = r + DR[d];
            int nc = c + DC[d];

            if (nr < 0 || nr >= map.length || nc < 0 || nc >= map[0].length) continue;        // 越界
            if (map[nr][nc] == 1) continue;                                     // 障碍物
            if (visited[nr][nc]) continue;                                      // 已访问

            int ns = stations;
            if (map[nr][nc] == 2) {
                ns++;
                if (ns > target) continue;                                      // 超过目标，剪枝
            }

            int newSteps = steps + 1;                                           // 步数 +1

            // 到达目的地 (3) 时的处理
            if (map[nr][nc] == 3 && ns == target) {
                if (newSteps < bestLen[0]) {                                    // 情况1：找到更短的路径！
                    bestLen[0] = newSteps;                                      // 更新最短步数
                    bestPaths.clear();                                           // 清空旧结果
                    List<String> path = new ArrayList<>(currentPath);           // 构建完整路径并保存
                    path.add(DIR_NAME[d]);
                    bestPaths.add(path);
                } else if (newSteps == bestLen[0]) {                            // 情况2：找到同等长度的路径！
                    List<String> path = new ArrayList<>(currentPath);
                    path.add(DIR_NAME[d]);
                    bestPaths.add(path);                                         // 添加到结果列表
                }
                continue;                                                       // 到达目的地后不再继续延伸
            }

            // 继续递归搜索
            currentPath.add(DIR_NAME[d]);                                        // ① 加入当前方向
            visited[nr][nc] = true;                                             // ② 标记已访问
            dfs(map, visited, nr, nc, ns, target, newSteps, bestLen, currentPath, bestPaths);
            visited[nr][nc] = false;                                            // ③ 回溯！释放格子
            currentPath.remove(currentPath.size() - 1);                           // ④ 移除方向
        }
    }


    static class Result {                                                       // 存储最短路径的结果
        int steps;
        List<List<String>> paths;

        Result(int steps, List<List<String>> paths) {
            this.steps = steps;
            this.paths = paths;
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

        System.out.println("========================================");
        System.out.println("  All Shortest Paths (DFS + pruning)");
        System.out.println("========================================");

        Result result = findAllShortestPaths(bigMap, 4);

        if (result == null) {
            System.out.println("No path found!");
        } else {
            System.out.println("Shortest steps: " + result.steps);
            System.out.println("Number of shortest paths: " + result.paths.size());
            System.out.println();
            for (int i = 0; i < result.paths.size(); i++) {
                System.out.println("Path " + (i + 1) + ": "
                    + String.join(", ", result.paths.get(i)));
            }
        }
    }
}