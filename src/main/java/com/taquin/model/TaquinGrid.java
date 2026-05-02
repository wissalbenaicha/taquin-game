package com.taquin.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class TaquinGrid implements Serializable {

    private int[][] grid;
    private int size;
    private int emptyRow;
    private int emptyCol;
    private int moves = 0;

    public TaquinGrid(int level) {
        this.size = level == 1 ? 2 : (level == 2 ? 3 : 4);
        this.grid = new int[size][size];
        initAndShuffle();
    }

    private void initAndShuffle() {
        List<Integer> numbers = new ArrayList<>();
        for (int i = 0; i < size * size; i++) numbers.add(i);

        do { Collections.shuffle(numbers); } while (!isSolvable(numbers));

        int idx = 0;
        for (int i = 0; i < size; i++) {
            for (int j = 0; j < size; j++) {
                grid[i][j] = numbers.get(idx++);
                if (grid[i][j] == 0) { emptyRow = i; emptyCol = j; }
            }
        }
    }

    private boolean isSolvable(List<Integer> nums) {
        int inversions = 0;
        for (int i = 0; i < nums.size(); i++)
            for (int j = i + 1; j < nums.size(); j++)
                if (nums.get(i) != 0 && nums.get(j) != 0 && nums.get(i) > nums.get(j))
                    inversions++;

        if (size % 2 == 1) return inversions % 2 == 0;

        int zeroRow = 0;
        for (int i = 0; i < nums.size(); i++)
            if (nums.get(i) == 0) { zeroRow = i / size; break; }

        return (inversions + zeroRow) % 2 == 1;
    }

    public boolean movePiece(int row, int col) {
        if (Math.abs(row - emptyRow) + Math.abs(col - emptyCol) != 1) return false;
        grid[emptyRow][emptyCol] = grid[row][col];
        grid[row][col] = 0;
        emptyRow = row; emptyCol = col;
        moves++;
        return true;
    }

    public boolean isSolved() {
        int expected = 1;
        for (int i = 0; i < size; i++)
            for (int j = 0; j < size; j++) {
                if (i == size - 1 && j == size - 1) { if (grid[i][j] != 0) return false; }
                else { if (grid[i][j] != expected) return false; expected++; }
            }
        return true;
    }

    public String getGridAsString() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < size; i++)
            for (int j = 0; j < size; j++)
                sb.append(grid[i][j]).append(j < size - 1 ? "," : (i < size - 1 ? ";" : ""));
        return sb.toString();
    }
    

    public void loadFromString(String s) {
        String[] rows = s.split(";");
        for (int i = 0; i < rows.length; i++) {
            String[] cols = rows[i].split(",");
            for (int j = 0; j < cols.length; j++) {
                grid[i][j] = Integer.parseInt(cols[j]);
                if (grid[i][j] == 0) { emptyRow = i; emptyCol = j; }
            }
        }
    }

    public int[][] getGrid() { return grid; }
    public int getSize() { return size; }
    public int getEmptyRow() { return emptyRow; }
    public int getEmptyCol() { return emptyCol; }
    public int getMoves() { return moves; }
    public void setMoves(int moves) { this.moves = moves; }
}
