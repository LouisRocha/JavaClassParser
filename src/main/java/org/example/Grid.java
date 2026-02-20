package org.example;

import java.util.List;

/**
 * Grid is a simple data container describing the board layout.
 * Stores the computed number of rows and columns.
 * Holds the list of Square objects in row/column positions.
 * Produced by BoardHandler and consumed by DrawBoard for painting.
 *
 * @author Louis Rocha
 * @version 8/14
 */

public class Grid {
    public int rows;
    public int columns;
    public List<Square> squares;
    public Grid(int rows, int columns, List<Square> squares){
        this.rows = rows;
        this.columns = columns;
        this.squares = squares;
    }
    public int getRows() {
        return rows;
    }
    public int getColumns() {
        return columns;
    }
    public List<Square> getSquares() {
        return squares;
    }
}
