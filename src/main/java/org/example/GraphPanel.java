package org.example;

import javax.swing.*;
import java.awt.*;
import java.util.*;
import java.util.List;

public class GraphPanel extends JPanel {
    // filename -> color
    private Map<String, Color> nodeColors = new LinkedHashMap<>();
    // edges: from -> to (and kind)
    private List<Relation> edges = List.of();

    // cached layout: filename -> node rect
    private final Map<String, Rectangle> rects = new HashMap<>();

    // sizing
    private static final int NODE_W = 140;
    private static final int NODE_H = 60;
    private static final int PAD_X = 24;
    private static final int PAD_Y = 24;

    public GraphPanel() {
        setBackground(new Color(235, 235, 245));
    }

    /** Call this after LoadAction finishes. */
    public void setData(Map<String, Color> filenameToColor, List<Relation> relations) {
        this.nodeColors = new LinkedHashMap<>(filenameToColor);
        this.edges = relations != null ? relations : List.of();
        layoutNodes();
        revalidate();
        repaint();
    }

    private void layoutNodes() {
        rects.clear();
        int n = nodeColors.size();
        if (n == 0) return;

        // simple grid layout that fills available width
        int w = getWidth() > 0 ? getWidth() : 800;
        int cols = Math.max(1, w / (NODE_W + PAD_X));
        int r = 0, c = 0;

        for (String name : nodeColors.keySet()) {
            int x = PAD_X + c * (NODE_W + PAD_X);
            int y = PAD_Y + r * (NODE_H + PAD_Y);
            rects.put(name, new Rectangle(x, y, NODE_W, NODE_H));

            c++;
            if (c >= cols) { c = 0; r++; }
        }

        // grow panel to fit content for scroll containers
        int rows = r + 1;
        int prefW = Math.max(w, cols * (NODE_W + PAD_X) + PAD_X);
        int prefH = rows * (NODE_H + PAD_Y) + PAD_Y;
        setPreferredSize(new Dimension(prefW, Math.max(prefH, 400)));
    }

    @Override public void invalidate() {
        super.invalidate();
        // recompute layout on resize
        SwingUtilities.invokeLater(() -> { layoutNodes(); repaint(); });
    }

    @Override protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // 1) Draw edges first so nodes sit on top
        g2.setStroke(new BasicStroke(2f));
        g2.setColor(Color.DARK_GRAY);

        for (Relation rel : edges) {
            // only show DEPENDENCY and AGGREGATION
            if (rel.kind != RelationKind.DEPENDENCY && rel.kind != RelationKind.AGGREGATION) continue;
            Rectangle a = rects.get(rel.getSourceClass());
            Rectangle b = rects.get(rel.getTargetClass());
            if (a == null || b == null) continue;

            int x1 = a.x + a.width;
            int y1 = a.y + a.height / 2;
            int x2 = b.x;
            int y2 = b.y + b.height / 2;

            // simple polyline with a mid “dogleg” for readability
            int mx = (x1 + x2) / 2;
            g2.drawLine(x1, y1, mx, y1);
            g2.drawLine(mx, y1, mx, y2);
            g2.drawLine(mx, y2, x2, y2);

            // small arrow head
            drawArrow(g2, x2, y2, x2 - 10, y2);

        }

        // 2) Draw nodes (rectangles)
        for (Map.Entry<String, Color> e : nodeColors.entrySet()) {
            String name = e.getKey();
            Color fill = e.getValue();
            Rectangle r = rects.get(name);
            if (r == null) continue;

            g2.setColor(fill);
            g2.fillRoundRect(r.x, r.y, r.width, r.height, 16, 16);

            g2.setColor(Color.BLACK);
            g2.drawRoundRect(r.x, r.y, r.width, r.height, 16, 16);

            // label
            FontMetrics fm = g2.getFontMetrics();
            int tx = r.x + (r.width - fm.stringWidth(name)) / 2;
            int ty = r.y + (r.height + fm.getAscent() - fm.getDescent()) / 2;
            g2.drawString(name, tx, ty);
        }

        g2.dispose();
    }

    private static void drawArrow(Graphics2D g2, int x1, int y1, int x2, int y2) {
        double phi = Math.toRadians(25);
        int barb = 10;
        double dy = y1 - y2, dx = x1 - x2, theta = Math.atan2(dy, dx);
        for (int j = 0; j < 2; j++) {
            double rho = theta + (j == 0 ? phi : -phi);
            int x = (int) Math.round(x1 - barb * Math.cos(rho));
            int y = (int) Math.round(y1 - barb * Math.sin(rho));
            g2.drawLine(x1, y1, x, y);
        }
    }
}
