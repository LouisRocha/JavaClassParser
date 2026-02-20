package org.example;

import javax.swing.*;
import java.awt.*;
/**
 * Create assembles Swing panels for the application layout.
 * Builds the north panel (label, URL text field, OK button).
 * Builds the center area (scrollable DrawBoard).
 * Builds the south panel (status label).
 * Uses components provided by Driver to avoid duplicate instances.
 *
 * @author Louis Rocha
 * @version 8/14
 */

public class Create{
    public static JPanel createNorth(JTextField urlField, JButton okButton) {
        JPanel north = new JPanel(new BorderLayout(8, 8));
        north.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JPanel row = new JPanel(new BorderLayout(8, 8));
        row.add(new JLabel("GitHub Folder URL:"), BorderLayout.WEST);
        row.add(urlField, BorderLayout.CENTER);
        row.add(okButton, BorderLayout.EAST);

        north.add(row, BorderLayout.CENTER);
        return north;
    }
    public static JSplitPane createCenter(DrawBoard drawBoard, GraphPanel graphPanel) {
        JScrollPane left = new JScrollPane(drawBoard);
        left.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JScrollPane right = new JScrollPane(graphPanel);
        right.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, left, right);
        split.setResizeWeight(0.5); // evenly split
        split.setOneTouchExpandable(true);

        return split;
    }
    public static JPanel createSouth(JLabel statusLabel) {
        JPanel south = new JPanel(new BorderLayout());
        south.setBorder(BorderFactory.createEmptyBorder(0, 12, 8, 12));
        south.add(statusLabel, BorderLayout.CENTER);
        return south;
    }
}
