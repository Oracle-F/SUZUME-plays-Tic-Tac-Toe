/*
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

        if (map[0][0] == 1 || map[0][0] == 3) return null;

        int startStations = (map[0][0] == 2) ? 1 : 0;
        if (startStations > targetStations) return null;

        boolean[][] visited = new boolean[rows][cols];
        visited[0][0] = true;

        List<String> currentPath = new ArrayList<>();
        List<List<String>> bestPaths = new ArrayList<>();
        int[] bestLen = {Integer.MAX_VALUE};

        dfs(map, visited, 0, 0, startStations, targetStations,
            0, bestLen, currentPath, bestPaths);

        if (bestPaths.isEmpty()) return null;
        return new Result(bestLen[0], bestPaths);
    }

    private static void dfs(int[][] map, boolean[][] visited,
                            int r, int c, int stations, int target,
                            int steps, int[] bestLen,
                            List<String> currentPath,
                            List<List<String>> bestPaths) {
        if (steps >= bestLen[0]) return;

        for (int d = 0; d < 4; d++) {
            int nr = r + DR[d];
            int nc = c + DC[d];

            if (nr < 0 || nr >= map.length || nc < 0 || nc >= map[0].length) continue;
            if (map[nr][nc] == 1) continue;
            if (visited[nr][nc]) continue;  

            int ns = stations;
            if (map[nr][nc] == 2) {
                ns++;
                if (ns > target) continue;
            }

            int newSteps = steps + 1;

            if (map[nr][nc] == 3 && ns == target) {
                if (newSteps < bestLen[0]) {
                    bestLen[0] = newSteps;
                    bestPaths.clear();
                    List<String> path = new ArrayList<>(currentPath);
                    path.add(DIR_NAME[d]);
                    bestPaths.add(path);
                } else if (newSteps == bestLen[0]) {
                    List<String> path = new ArrayList<>(currentPath);
                    path.add(DIR_NAME[d]);
                    bestPaths.add(path);
                }
                continue;
            }

            currentPath.add(DIR_NAME[d]);
            visited[nr][nc] = true;
            dfs(map, visited, nr, nc, ns, target, newSteps, bestLen, currentPath, bestPaths);
            visited[nr][nc] = false;
            currentPath.remove(currentPath.size() - 1);
        }
    }


    static class Result {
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