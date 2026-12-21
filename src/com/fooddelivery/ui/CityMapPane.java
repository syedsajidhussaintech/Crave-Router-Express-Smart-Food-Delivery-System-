package com.fooddelivery.ui;

import com.fooddelivery.dsa.CustomArrayList;
import com.fooddelivery.dsa.WeightedGraph;
import javafx.geometry.VPos;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;

/**
 * Interactive City Delivery Graph renderer built on JavaFX Canvas.
 * Renders all Restaurants, Transit Hubs, and Residential Zones, road distances/times,
 * blocked roads (traffic incidents), and highlights the Dijkstra Shortest Path.
 */
public class CityMapPane extends Pane {
    private final Canvas canvas = new Canvas(680, 420);
    private WeightedGraph graph;
    private WeightedGraph.ShortestPathResult activeRoute;
    private String originId;
    private String destinationId;

    public CityMapPane() {
        getChildren().add(canvas);
        setMinHeight(340);
        setPrefHeight(420);
        setStyle("-fx-background-color: #F8FAFC; -fx-border-color: #CBD5E1; -fx-border-radius: 12; -fx-background-radius: 12;");

        widthProperty().addListener((obs, o, n) -> {
            canvas.setWidth(Math.max(360, n.doubleValue()));
            redraw();
        });
        heightProperty().addListener((obs, o, n) -> {
            canvas.setHeight(Math.max(300, n.doubleValue()));
            redraw();
        });
    }

    public void setGraphData(WeightedGraph graph, WeightedGraph.ShortestPathResult route,
                             String originId, String destinationId) {
        this.graph = graph;
        this.activeRoute = route;
        this.originId = originId;
        this.destinationId = destinationId;
        redraw();
    }

    public void redraw() {
        double w = canvas.getWidth();
        double h = canvas.getHeight();
        GraphicsContext gc = canvas.getGraphicsContext2D();
        gc.clearRect(0, 0, w, h);

        // Subtle grid background
        gc.setFill(Color.web("#F8FAFC"));
        gc.fillRect(0, 0, w, h);
        gc.setStroke(Color.web("#E2E8F0"));
        gc.setLineWidth(0.7);
        for (int gx = 40; gx < w; gx += 48) {
            gc.strokeLine(gx, 0, gx, h);
        }
        for (int gy = 40; gy < h; gy += 48) {
            gc.strokeLine(0, gy, w, gy);
        }

        if (graph == null) return;

        double padX = 68;
        double padY = 48;
        double drawW = Math.max(100, w - padX * 2);
        double drawH = Math.max(100, h - padY * 2);

        // Draw all road edges
        CustomArrayList<WeightedGraph.Edge> edges = graph.getUniqueEdges();
        for (int i = 0; i < edges.size(); i++) {
            WeightedGraph.Edge e = edges.get(i);
            WeightedGraph.Vertex a = graph.getVertex(e.fromId);
            WeightedGraph.Vertex b = graph.getVertex(e.toId);
            if (a == null || b == null) continue;

            double x1 = padX + a.x * drawW;
            double y1 = padY + a.y * drawH;
            double x2 = padX + b.x * drawW;
            double y2 = padY + b.y * drawH;

            boolean onRoute = isEdgeOnActiveRoute(a.id, b.id);

            if (e.blocked) {
                gc.setStroke(Color.web("#EF4444"));
                gc.setLineWidth(2.6);
                gc.setLineDashes(6, 5);
                gc.strokeLine(x1, y1, x2, y2);
                gc.setLineDashes(null);
            } else if (onRoute) {
                // Soft glow under active route
                gc.setStroke(Color.web("#FDBA74"));
                gc.setLineWidth(8.0);
                gc.strokeLine(x1, y1, x2, y2);

                gc.setStroke(Color.web("#EA580C"));
                gc.setLineWidth(3.8);
                gc.strokeLine(x1, y1, x2, y2);
            } else {
                gc.setStroke(Color.web("#CBD5E1"));
                gc.setLineWidth(2.0);
                gc.strokeLine(x1, y1, x2, y2);
            }

            // Edge distance label pill
            double mx = (x1 + x2) / 2.0;
            double my = (y1 + y2) / 2.0;
            String label = e.blocked ? "BLOCKED" : String.format("%.1fkm", e.distanceKm);
            gc.setFill(e.blocked ? Color.web("#FEE2E2") : (onRoute ? Color.web("#FFF7ED") : Color.WHITE));
            gc.fillRoundRect(mx - 22, my - 9, 44, 17, 8, 8);
            gc.setStroke(e.blocked ? Color.web("#FCA5A5") : (onRoute ? Color.web("#FB923C") : Color.web("#E2E8F0")));
            gc.setLineWidth(1.0);
            gc.strokeRoundRect(mx - 22, my - 9, 44, 17, 8, 8);

            gc.setFill(e.blocked ? Color.web("#B91C1C") : (onRoute ? Color.web("#C2410C") : Color.web("#64748B")));
            gc.setFont(Font.font("Segoe UI", FontWeight.BOLD, 9.5));
            gc.setTextAlign(TextAlignment.CENTER);
            gc.setTextBaseline(VPos.CENTER);
            gc.fillText(label, mx, my);
        }

        // Draw vertices
        CustomArrayList<WeightedGraph.Vertex> vertices = graph.getAllVertices();
        for (int i = 0; i < vertices.size(); i++) {
            WeightedGraph.Vertex v = vertices.get(i);
            double cx = padX + v.x * drawW;
            double cy = padY + v.y * drawH;

            boolean isOrigin = v.id.equals(originId);
            boolean isDest = v.id.equals(destinationId);
            boolean onPath = isVertexOnActiveRoute(v.id);

            Color fill;
            Color ring;
            double radius = 13;

            if (isOrigin) {
                fill = Color.web("#EA580C");
                ring = Color.web("#FFEDD5");
                radius = 16;
            } else if (isDest) {
                fill = Color.web("#10B981");
                ring = Color.web("#D1FAE5");
                radius = 16;
            } else if ("RESTAURANT".equals(v.type)) {
                fill = Color.web("#F97316");
                ring = onPath ? Color.web("#FED7AA") : Color.WHITE;
            } else if ("HUB".equals(v.type)) {
                fill = onPath ? Color.web("#0284C7") : Color.web("#334155");
                ring = onPath ? Color.web("#BAE6FD") : Color.WHITE;
                radius = 11;
            } else {
                fill = onPath ? Color.web("#0EA5E9") : Color.web("#64748B");
                ring = onPath ? Color.web("#BAE6FD") : Color.WHITE;
            }

            gc.setFill(ring);
            gc.fillOval(cx - radius - 4, cy - radius - 4, (radius + 4) * 2, (radius + 4) * 2);

            gc.setFill(fill);
            gc.fillOval(cx - radius, cy - radius, radius * 2, radius * 2);

            // Node icon glyph
            String glyph = "RESTAURANT".equals(v.type) ? "R" : ("HUB".equals(v.type) ? "H" : "Z");
            if (isOrigin) glyph = "S";
            if (isDest) glyph = "D";
            gc.setFill(Color.WHITE);
            gc.setFont(Font.font("Segoe UI", FontWeight.BOLD, 11));
            gc.setTextAlign(TextAlignment.CENTER);
            gc.setTextBaseline(VPos.CENTER);
            gc.fillText(glyph, cx, cy);

            // Label pill below vertex
            gc.setFill(Color.web("#0F172A"));
            gc.setFont(Font.font("Segoe UI", isOrigin || isDest ? FontWeight.BOLD : FontWeight.SEMI_BOLD, 11));
            gc.fillText(v.label, cx, cy + radius + 13);
        }

        // Map Legend top-left
        gc.setFill(Color.web("#FFFFFF", 0.92));
        gc.fillRoundRect(12, 10, 322, 26, 8, 8);
        gc.setStroke(Color.web("#E2E8F0"));
        gc.setLineWidth(1);
        gc.strokeRoundRect(12, 10, 322, 26, 8, 8);

        gc.setTextAlign(TextAlignment.LEFT);
        gc.setFont(Font.font("Segoe UI", FontWeight.BOLD, 10.5));
        gc.setFill(Color.web("#EA580C"));
        gc.fillText("S = Origin Restaurant", 20, 23);
        gc.setFill(Color.web("#10B981"));
        gc.fillText("D = Customer Drop", 142, 23);
        gc.setFill(Color.web("#EF4444"));
        gc.fillText("-- Blocked Road", 248, 23);
    }

    private boolean isVertexOnActiveRoute(String id) {
        if (activeRoute == null || !activeRoute.reachable) return false;
        for (int i = 0; i < activeRoute.path.size(); i++) {
            if (activeRoute.path.get(i).id.equals(id)) {
                return true;
            }
        }
        return false;
    }

    private boolean isEdgeOnActiveRoute(String idA, String idB) {
        if (activeRoute == null || !activeRoute.reachable) return false;
        for (int i = 0; i < activeRoute.path.size() - 1; i++) {
            String u = activeRoute.path.get(i).id;
            String v = activeRoute.path.get(i + 1).id;
            if ((u.equals(idA) && v.equals(idB)) || (u.equals(idB) && v.equals(idA))) {
                return true;
            }
        }
        return false;
    }
}
