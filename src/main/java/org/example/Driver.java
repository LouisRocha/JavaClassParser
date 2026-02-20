package org.example;

import javax.swing.*;
import java.awt.*;

/**
 * Driver is the main application frame and entry point.
 * Creates and wires the UI (north/center/south) using Create helpers.
 * Owns the text field, OK button, status label, and DrawBoard.
 * Attaches LoadAction to trigger GitHub loading and rendering.
 * Hosts main(String[]) to launch the GitHub Folder Visualizer.
 *
 * @author Louis Rocha
 * @version 8/14
 */

public class Driver extends JFrame {
    public JTextField urlField;
    public JButton okButton;
    public JLabel statusLabel;
    public DrawBoard drawBoard;
    public GraphPanel graphPanel;

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            Driver app = new Driver();
            app.setVisible(true);
        });
    }
    public Driver() {
        super("GitHub Folder Visualizer");
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setSize(900, 600);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        urlField = new JTextField(40);
        okButton = new JButton("OK");
        statusLabel = new JLabel("Ready.");
        drawBoard = new DrawBoard();
        graphPanel = new GraphPanel();
        okButton.addActionListener(new LoadAction(urlField,statusLabel, drawBoard, graphPanel));

        add(Create.createNorth(urlField, okButton), BorderLayout.NORTH);
        add(Create.createCenter(drawBoard, graphPanel), BorderLayout.CENTER);
        add(Create.createSouth(statusLabel), BorderLayout.SOUTH);
    }
}
