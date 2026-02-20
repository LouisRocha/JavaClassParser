package org.example;

import javax.swing.*;
import java.awt.*;
import java.util.List;

/**
 * DrawBoard is a custom JPanel that paints the grid of files.
 * Receives a Grid and caches cells for fast painting.
 * Fills each cell with its color and draws a border.
 * Optionally draws the file name inside the square when space allows.
 * Revalidates and repaints when new data is set.
 *
 * @author Louis Rocha
 * @version 8/14
 */

public class DrawBoard extends JPanel {
    private int rows = 0;
    private int cols = 0;
    private Square[][] cells;
    public void setData(Grid grid) {
        if (grid == null) { clear(); return; }

        this.rows = grid.getRows();
        this.cols = grid.getColumns();

        List<Square> squares = grid.getSquares();
        if (rows <= 0 || cols <= 0 || squares == null) { clear(); return; }

        cells = new Square[rows][cols];
        for (Square s : squares) {
            if (s == null) continue;
            int r = s.getRow();
            int c = s.getColumn();
            if (r >= 0 && r < rows && c >= 0 && c < cols) {
                cells[r][c] = s;
            }
        }
        revalidate();
        repaint();
    }
    private void clear() {
        rows = cols = 0;
        cells = null;
        revalidate();
        repaint();
    }
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (rows == 0 || cols == 0 || cells == null) return;

        int cellW = Math.max(10, (getWidth()   - (cols - 1) ) / cols);
        int cellH = Math.max(10, (getHeight()  - (rows - 1) ) / rows);

        Graphics2D g2 = (Graphics2D) g;
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                int x = c * (cellW);
                int y = r * (cellH);

                Square s = cells[r][c];

                g2.setColor(s != null ? s.color : Color.WHITE);
                g2.fillRect(x, y, cellW, cellH);

                g2.setColor(Color.DARK_GRAY);
                g2.drawRect(x, y, cellW, cellH);
                if (s != null) {
                    g2.setColor(Color.BLACK);
                    FontMetrics fm = g2.getFontMetrics();
                    String name = s.getFileName();
                    if (fm.stringWidth(name) > cellW - 4) {
                        while (name.length() > 0 && fm.stringWidth(name + "…") > cellW - 4) {
                            name = name.substring(0, name.length() - 1);
                        }
                        name += "…";
                    }
                    int textX = x + (cellW - fm.stringWidth(name)) / 2;
                    int textY = y + (cellH + fm.getAscent()) / 2 - 2;
                    g2.drawString(name, textX, textY);
                }
            }
        }
    }
}
