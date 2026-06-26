/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.suzumemap;



import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import javax.imageio.ImageIO;

public class PixelReader {

    public static int[][] readImage(String filePath) throws IOException {
        BufferedImage img = ImageIO.read(new File(filePath));

        if (img == null) {
            throw new IOException("Cannot read image: " + filePath);  // 读取图片 
        }

        int rows = img.getHeight();                                   // 获取图片尺寸,返回行数，返回列数
        int cols = img.getWidth();
        int[][] map = new int[rows][cols];                            // 每个格子存储一个 0-3 的数字                         

        for (int r = 0; r < rows; r++) {                              // 遍历每个像素
            for (int c = 0; c < cols; c++) {
                int pixel = img.getRGB(c, r);
                int gray = pixel & 0xFF;
                map[r][c] = grayToValue(gray);
            }
        }
        return map;                                                    
    }

    static int grayToValue(int gray) {                                 // 将 0-255 的灰度值映射到 0-3
        if (gray < 42)       return 0;
        else if (gray < 128) return 1;
        else if (gray < 212) return 2;
        else                 return 3;
    }

    public static void printMap(int[][] map, String title) {           // 打印地图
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

    public static void main(String[] args) {
        String[] files = {"piece_TL.png", "piece_TR.png", "piece_BL.png", "piece_BR.png"};

        for (String file : files) {
            try {
                int[][] map = readImage(file);
                printMap(map, file);
            } catch (IOException e) {
                System.err.println("Failed: " + file + " — " + e.getMessage());
            }
        }
    }
}                                                                                   