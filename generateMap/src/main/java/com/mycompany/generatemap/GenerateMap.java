/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package com.mycompany.generatemap;

/**
 *
 * @author 15095
 */
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import javax.imageio.ImageIO;

public class GenerateMap {

     // ==================== 左上碎片 (20x10) ====================
    static int[][] piece_TL() {
        return new int[][] {
            {0, 0, 2, 0, 0, 0, 1, 1, 1, 1},
            {0, 1, 0, 1, 1, 0, 0, 0, 1, 1},
            {0, 1, 0, 1, 1, 0, 1, 0, 1, 1},
            {0, 1, 0, 1, 1, 0, 0, 2, 0, 1},
            {0, 1, 0, 1, 1, 2, 0, 1, 0, 1},
            {0, 1, 0, 1, 1, 0, 1, 1, 0, 1},
            {0, 1, 0, 0, 0, 0, 1, 1, 0, 1},
            {0, 1, 0, 1, 1, 1, 1, 1, 0, 1},
            {0, 1, 0, 1, 1, 1, 1, 0, 0, 1},
            {0, 0, 0, 1, 1, 1, 1, 0, 1, 1},
            {0, 1, 1, 1, 1, 0, 0, 0, 1, 1},
            {0, 1, 1, 0, 0, 2, 1, 1, 1, 1},
            {0, 1, 1, 0, 1, 0, 0, 1, 1, 1},
            {0, 1, 1, 0, 1, 1, 0, 1, 1, 1},
            {0, 1, 1, 0, 1, 1, 0, 1, 1, 1},
            {2, 0, 0, 0, 1, 1, 0, 0, 0, 1},
            {0, 1, 1, 0, 1, 1, 1, 1, 0, 1},
            {0, 1, 1, 0, 1, 1, 1, 1, 0, 1},
            {0, 0, 0, 0, 0, 0, 0, 0, 0, 1},
            {1, 1, 1, 1, 1, 1, 1, 1, 0, 3}
        };
    }

    // ==================== 右上碎片 (20x10) ====================
    static int[][] piece_TR() {
        return new int[][] {
            {0, 0, 2, 0, 0, 0, 0, 0, 0, 0},
            {0, 1, 1, 0, 1, 1, 1, 1, 1, 2},
            {0, 1, 1, 0, 1, 1, 1, 0, 0, 0},
            {0, 0, 0, 2, 1, 1, 1, 0, 1, 0},
            {1, 1, 1, 0, 0, 0, 0, 0, 1, 0},
            {1, 1, 1, 0, 1, 1, 1, 1, 1, 0},
            {1, 1, 1, 0, 1, 1, 1, 1, 1, 0},
            {0, 0, 0, 0, 0, 0, 2, 1, 1, 0},
            {0, 1, 1, 0, 1, 1, 0, 1, 1, 0},
            {0, 1, 1, 0, 1, 1, 0, 1, 1, 0},
            {0, 1, 1, 0, 1, 1, 0, 1, 1, 0},
            {0, 1, 1, 0, 1, 1, 0, 0, 0, 0},
            {0, 1, 1, 0, 1, 1, 0, 1, 1, 0},
            {1, 1, 1, 0, 0, 1, 0, 0, 1, 0},
            {0, 1, 1, 1, 0, 1, 0, 0, 1, 0},
            {0, 1, 1, 1, 0, 1, 1, 0, 1, 0},
            {0, 0, 2, 0, 0, 1, 0, 0, 1, 2},
            {0, 1, 1, 1, 0, 1, 0, 1, 1, 0},
            {0, 1, 1, 1, 0, 1, 0, 1, 1, 0},
            {0, 1, 1, 0, 0, 0, 0, 0, 0, 3}
        };
    }

    // ==================== 左下碎片 (20x10) ====================
    static int[][] piece_BL() {
        return new int[][] {
            {0, 1, 1, 1, 1, 0, 0, 0, 0, 1},
            {0, 0, 0, 2, 0, 0, 1, 1, 0, 1},
            {0, 1, 1, 1, 1, 1, 1, 1, 0, 1},
            {0, 1, 1, 1, 1, 1, 0, 0, 0, 0},
            {0, 0, 0, 2, 1, 1, 0, 1, 0, 1},
            {0, 1, 0, 0, 0, 0, 0, 1, 0, 1},
            {0, 1, 0, 1, 1, 1, 1, 1, 0, 1},
            {0, 1, 0, 0, 0, 1, 1, 1, 0, 1},
            {0, 1, 1, 1, 0, 1, 1, 2, 0, 1},
            {0, 0, 1, 1, 0, 0, 0, 0, 1, 1},
            {1, 0, 1, 1, 0, 1, 1, 1, 1, 1},
            {1, 0, 1, 1, 0, 1, 1, 1, 1, 1},
            {1, 0, 1, 1, 0, 1, 1, 1, 1, 1},
            {2, 0, 0, 0, 0, 1, 1, 1, 1, 1},
            {0, 1, 1, 1, 2, 1, 1, 0, 0, 1},
            {0, 1, 1, 1, 0, 0, 0, 0, 0, 0},
            {0, 1, 0, 0, 0, 1, 1, 1, 1, 1},
            {0, 1, 0, 1, 1, 1, 1, 1, 1, 1},
            {0, 0, 0, 1, 1, 1, 2, 0, 0, 1},
            {1, 1, 0, 0, 0, 0, 0, 1, 0, 3}
        };
    }

    // ==================== 右下碎片 (20x10) ====================
    static int[][] piece_BR() {
        return new int[][] {
            {0, 1, 0, 0, 0, 1, 1, 1, 1, 1},
            {0, 1, 0, 1, 0, 0, 0, 0, 0, 0},
            {0, 1, 0, 1, 1, 1, 0, 1, 1, 0},
            {0, 1, 2, 1, 1, 1, 0, 1, 0, 0},
            {0, 1, 0, 1, 1, 1, 2, 1, 0, 1},
            {0, 1, 0, 1, 1, 1, 0, 1, 0, 1},
            {0, 0, 0, 1, 1, 0, 0, 1, 0, 1},
            {1, 0, 1, 1, 1, 0, 1, 1, 0, 1},
            {1, 0, 1, 1, 1, 0, 0, 0, 0, 1},
            {1, 0, 0, 1, 1, 1, 0, 1, 0, 1},
            {1, 0, 0, 1, 1, 1, 0, 1, 0, 0},
            {1, 1, 0, 1, 1, 1, 0, 1, 1, 0},
            {1, 1, 0, 1, 0, 0, 0, 0, 1, 0},
            {1, 0, 0, 1, 0, 1, 1, 0, 1, 2},
            {1, 1, 0, 0, 0, 0, 2, 0, 1, 0},
            {0, 1, 1, 2, 0, 1, 1, 1, 1, 0},
            {0, 1, 0, 0, 1, 1, 1, 1, 1, 0},
            {0, 0, 0, 1, 1, 1, 1, 1, 1, 0},
            {0, 1, 0, 0, 0, 1, 1, 1, 1, 0},
            {0, 1, 1, 1, 0, 0, 0, 0, 0, 3}
        };
    }

    static void saveAsImage(int[][] matrix, String filePath) throws IOException {
        int rows = matrix.length;
        int cols = matrix[0].length;
        BufferedImage img = new BufferedImage(cols, rows, BufferedImage.TYPE_BYTE_GRAY);

        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                int gray = switch (matrix[r][c]) {
                    case 0 -> 0;
                    case 1 -> 85;
                    case 2 -> 170;
                    case 3 -> 255;
                    default -> 0;
                };
                int rgb = (gray << 16) | (gray << 8) | gray;
                img.setRGB(c, r, rgb);
            }
        }
        ImageIO.write(img, "PNG", new File(filePath));
        System.out.println("Saved: " + filePath);
    }

    static void printMap(int[][] map, String title) {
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

    public static void main(String[] args) throws IOException {
        int[][][] pieces = { piece_TL(), piece_TR(), piece_BL(), piece_BR() };
        String[] names = {"piece_TL.png", "piece_TR.png", "piece_BL.png", "piece_BR.png"};
        String[] labels = {"Top Left", "Top Right", "Bottom Left", "Bottom Right"};

        String outputDir = "C:/Users/15095/Desktop/";

        for (int i = 0; i < 4; i++) {
            printMap(pieces[i], labels[i]);
            saveAsImage(pieces[i], outputDir + names[i]);
        }

        System.out.println("\nDone! All 4 images saved.");
    }
}