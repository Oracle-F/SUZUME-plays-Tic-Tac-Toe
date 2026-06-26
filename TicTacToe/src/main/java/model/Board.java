/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

/**
 *
 * @author 15095
 */
public class Board {
    int[][] grid;
    int size;

    public Board(int size) {
        this.size = size;
        this.grid = new int[size][size];
    }

    public int get(int r, int c) {
        return grid[r][c];
    }

    public void set(int r, int c, int player) {
        grid[r][c] = player;
    }

    public boolean isEmpty(int r, int c) {
        return grid[r][c] == 0;
    }
}