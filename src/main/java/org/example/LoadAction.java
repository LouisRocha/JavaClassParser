package org.example;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class LoadAction implements ActionListener {

    private final JTextField urlField;
    private final JLabel statusLabel;
    private final DrawBoard drawBoard;
    private final GraphPanel graphPanel; // NEW: right-side view

    public LoadAction(JTextField urlField, JLabel statusLabel, DrawBoard drawBoard, GraphPanel graphPanel) {
        this.urlField = urlField;
        this.statusLabel = statusLabel;
        this.drawBoard = drawBoard;
        this.graphPanel = graphPanel;
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        final String url = urlField.getText().trim();
        if (url.isEmpty()) {
            JOptionPane.showMessageDialog(null, "Please enter a GitHub folder URL.");
            return;
        }

        statusLabel.setText("Loading…");

        new SwingWorker<Grid, Void>() {

            @Override
            protected Grid doInBackground() {
                try {
                    // 1) Fetch .java files into the Blackboard
                    GithubHandler gh = new GithubHandler(url);
                    Thread fetch = new Thread(new GitFolderFetcher(gh));
                    fetch.start();
                    fetch.join();

                    // 2) Parse sources → classes & relations in the Blackboard
                    new JavaParserAnalyzer().run();

                    // 3) Build the left-panel Grid from FILES
                    @SuppressWarnings("unchecked")
                    List<FileInfo> files = Blackboard.getInstance().read(Blackboard.FILES);
                    if (files == null || files.isEmpty()) return null;

                    return new BoardHandler().buildGrid(files);

                } catch (IllegalArgumentException badUrl) {
                    throw badUrl; // url parse/validation from GithubHandler
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                    throw new RuntimeException("Interrupted while loading repository.", ie);
                } catch (Exception ex) {
                    throw new RuntimeException(ex);
                }
            }

            @Override
            protected void done() {
                try {
                    Grid grid = get();

                    // read relations that JavaParserAnalyzer put on the blackboard
                    @SuppressWarnings("unchecked")
                    List<Relation> relations = Blackboard.getInstance().read(Blackboard.RELATIONS);

                    if (grid == null || grid.getSquares() == null || grid.getSquares().isEmpty()) {

                        // Left panel
                        drawBoard.setData(null);
                        // Right panel: clear
                        graphPanel.setData(new LinkedHashMap<>(), List.of());
                        graphPanel.repaint();

                        statusLabel.setText("No .java files found.");
                        return;
                    }

                    // LEFT: Grid
                    drawBoard.setData(grid);
                    drawBoard.revalidate();
                    drawBoard.repaint();

                    // RIGHT: Rectangles + edges
                    // Build filename -> color map from grid squares so colors match left & right
                    Map<String, Color> colorMap = new LinkedHashMap<>();
                    for (Square s : grid.getSquares()) {
                        // Adjust getters if your Square uses different names
                        colorMap.put(s.getName(), s.getColor());
                    }
                    graphPanel.setData(colorMap, relations != null ? relations : List.of());
                    graphPanel.revalidate();
                    graphPanel.repaint();

                    statusLabel.setText("Loaded " + grid.getSquares().size() + " files.");

                } catch (Exception ex) {
                    drawBoard.setData(null);
                    graphPanel.setData(new LinkedHashMap<>(), List.of());
                    statusLabel.setText("Error.");
                    JOptionPane.showMessageDialog(null, "Error: " + ex.getMessage());
                }
            }
        }.execute();
    }
}
