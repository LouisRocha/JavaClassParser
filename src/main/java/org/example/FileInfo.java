package org.example;
/**
 * FileInfo stores metadata about a single file for display and processing.
 * Holds the file's name and the number of lines in the file.
 * Used by handlers to create and display squares in the grid.
 *
 * @author Louis Rocha
 * @version 8/14
 */

public class FileInfo {
    public String fileName;
    public int lineCount;
    public FileInfo(String fileName, int lineCount){
        this.fileName = fileName;
        this.lineCount = lineCount;
    }
}
