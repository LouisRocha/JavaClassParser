package org.example;
import java.awt.*;

/**
 * Square represents one file’s cell in the board.
 * Stores file name, line count, and its grid row/column.
 * Includes the precomputed color based on the line-count bucket.
 * Used by DrawBoard to paint each cell and optional text.
 *
 * @author Louis Rocha
 * @version 8/14
 */

public class Square {
    public String fileName;
    public int row;
    public int column;
    public Color color;
    public int lineCount;
    public Square(String fileName, int lineCount, int row, int column, Color color){
        this.fileName = fileName;
        this.lineCount = lineCount;
        this.row = row;
        this.column = column;
        this.color = color;
    }
    @Override
    public String toString() {
        return String.format("(%d,%d) %s [%s]", row, column, fileName, color);
    }
    public int getRow() {
        return row;
    }

    public int getColumn() {
        return column;
    }
    public String getFileName(){
        return fileName;
    }

    public String getName() {
        return fileName;
    }

    public Color getColor() {
        return color;
    }
}
