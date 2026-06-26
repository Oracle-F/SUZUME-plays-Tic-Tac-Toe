/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.suzumemap;


import java.util.*;

public class PathFinder {

    private static final int[] DR = {-1, 1, 0, 0};
    private static final int[] DC = {0, 0, -1, 1};


    public static int countPaths(int[][] map, int targetStations) {
        int rows = map.length;
        int cols = map[0].length;

        if (map[0][0] == 1 || map[0][0] == 3) return 0;

        int startStations = (map[0][0] == 2) ? 1 : 0;
        if (startStations > targetStations) return 0;

        Queue<PathState> queue = new LinkedList<>();

        // Start path
        List<int[]> startPath = new ArrayList<>();
        startPath.add(new int[]{0, 0});
        queue.offer(new PathState(startPath, startStations));

        int totalPaths = 0;

        while (!queue.isEmpty()) {
            PathState cur = queue.poll();
            List<int[]> path = cur.path;
            int stations = cur.stations;

            int[] last = path.get(path.size() - 1);
            int r = last[0], c = last[1];

            for (int d = 0; d < 4; d++) {
                int nr = r + DR[d];
                int nc = c + DC[d];

                if (nr < 0 || nr >= rows || nc < 0 || nc >= cols) continue;
                if (map[nr][nc] == 1) continue;

                // Check if (nr, nc) already in this path
                if (contains(path, nr, nc)) continue;

                int ns = stations;
                if (map[nr][nc] == 2) {
                    ns++;
                    if (ns > targetStations) continue;
                }

                // Destination reached
                if (map[nr][nc] == 3) {
                    if (ns == targetStations) {
                        totalPaths++;
                    }
                    continue;
                }

                // Extend path
                List<int[]> newPath = new ArrayList<>(path);
                newPath.add(new int[]{nr, nc});
                queue.offer(new PathState(newPath, ns));
            }
        }

        return totalPaths;
    }

    private static boolean contains(List<int[]> path, int r, int c) {
        for (int[] p : path) {
            if (p[0] == r && p[1] == c) return true;
        }
        return false;
    }

    static class PathState {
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
        String[] files = {"piece_TL.png", "piece_TR.png", "piece_BL.png", "piece_BR.png"};
        int[][] tl = PixelReader.readImage(files[0]);
        int[][] tr = PixelReader.readImage(files[1]);
        int[][] bl = PixelReader.readImage(files[2]);
        int[][] br = PixelReader.readImage(files[3]);

        int[][] bigMap = MapAssembler.mergeMap(tl, tr, bl, br);
        MapAssembler.removeFakeDestinations(bigMap);
        printMap(bigMap, "Final Map (40x20)");

        System.out.println("\n========================================");
        System.out.println("  Exhaustive Enumeration (Queue-based)");
        System.out.println("========================================");

        for (int k = 1; k <= 4; k++) {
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