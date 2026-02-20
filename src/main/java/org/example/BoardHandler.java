package org.example;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/**
 * BoardHandler converts file stats into a near-square grid of squares.
 * Accepts a List<FileInfo> and computes an optimal rows×cols layout.
 * Maps line counts to color buckets (green/yellow/red).
 * Creates Square objects with assigned row, column, and color.
 * Returns a Grid consumed by DrawBoard for rendering.
 *
 * @author Louis Rocha
 * @version 8/14
 */

public class BoardHandler {
    public static final int SMALL = 10;
    public static final int MEDIUM = 20;
    public static final Color RED = new Color(235, 76, 66);
    public static final Color YELLOW = new Color(255, 249, 168);
    public static final Color GREEN = new Color(155, 236, 170);
    public static Grid buildGrid(List<FileInfo> allInfo){
        int n = allInfo.size();
        int cols = (int) Math.ceil(Math.sqrt(n));
        int rows = (int) Math.ceil(n / (double) cols);

        List<Square> squares = new ArrayList<>(n);
        int r = 0;
        int c = 0;
        for (FileInfo f : allInfo) {
            squares.add(new Square(f.fileName, f.lineCount, r, c, colorDeterminer(f.lineCount)));
            c++;
            if (c >= cols) {
                c = 0; r++;
            }
        }
        return new Grid(rows, cols, squares);
    }
    public static Color colorDeterminer(int lines){
        if (lines < SMALL) return GREEN;
        if (lines < MEDIUM) return YELLOW;
        return RED;
    }
}
