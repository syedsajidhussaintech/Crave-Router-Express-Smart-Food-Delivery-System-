package com.fooddelivery.ui;

import com.fooddelivery.dsa.*;
import com.fooddelivery.model.*;
import com.fooddelivery.service.FoodDeliverySystem;
import com.fooddelivery.test.DsaTestSuite;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.util.function.Consumer;

/**
 * Combines Interactive City Delivery Route Planner (Dijkstra + Traffic Road-Blocking)
 * and Live DSA Architecture Inspector + Automated Test Suite Runner.
 */
public class RoutesAndDsaView extends TabPane {
    private final FoodDeliverySystem system;
    private final Consumer<String> toastCallback;

    // Route Planner Tab controls
    private final ComboBox<WeightedGraph.Vertex> originCombo = new ComboBox<>();
    private final ComboBox<WeightedGraph.Vertex> destCombo = new ComboBox<>();
    private final CityMapPane mapPane = new CityMapPane();
    private final Label routeSummaryLabel = new Label("");
    private final TextArea dijkstraTraceArea = new TextArea();
    private final VBox roadControlsBox = new VBox(6);

    // DSA Inspector Tab controls
    private final TextArea dsaStateArea = new TextArea();
    private final TextField trieProbeField = new TextField();
    private final Label trieProbeOutput = new Label("Type a prefix to probe Trie nodes...");
    private final TextArea testOutputArea = new TextArea();

    public RoutesAndDsaView(FoodDeliverySystem system, Consumer<String> toastCallback) {
        this.system = system;
        this.toastCallback = toastCallback;

        setTabClosingPolicy(TabClosingPolicy.UNAVAILABLE);
        getTabs().addAll(
                new Tab("City Delivery Routes (Dijkstra Graph)", buildRoutePlannerTab()),
                new Tab("Live DSA Inspector & Self-Test", buildDsaInspectorTab())
        );
        refresh();
    }

    private BorderPane buildRoutePlannerTab() {
        BorderPane root = new BorderPane();
        root.setPadding(new Insets(16, 20, 16, 20));

        // Top Selector Bar
        HBox topBar = new HBox(12);
        topBar.setAlignment(Pos.CENTER_LEFT);
        topBar.getStyleClass().add("card");
        BorderPane.setMargin(topBar, new Insets(0, 0, 14, 0));

        configureVertexCombo(originCombo);
        configureVertexCombo(destCombo);

        Button computeBtn = new Button("Compute Shortest Route");
        computeBtn.getStyleClass().add("btn-primary");
        computeBtn.setOnAction(e -> computeAndRenderRoute());

        Button unblockAllBtn = new Button("Clear All Roadblocks");
        unblockAllBtn.getStyleClass().add("btn-secondary");
        unblockAllBtn.setOnAction(e -> {
            CustomArrayList<WeightedGraph.Edge> edges = system.getCityGraph().getUniqueEdges();
            for (int i = 0; i < edges.size(); i++) {
                WeightedGraph.Edge edge = edges.get(i);
                system.getCityGraph().setEdgeBlocked(edge.fromId, edge.toId, false);
            }
            system.recomputeAllActiveRoutes();
            refreshRoadList();
            computeAndRenderRoute();
            toastCallback.accept("All roads cleared; active order routes recalculated.");
        });

        topBar.getChildren().addAll(
                new Label("Origin:"), originCombo,
                new Label("Destination:"), destCombo,
                computeBtn, unblockAllBtn
        );
        root.setTop(topBar);

        // Center: Map + Summary
        VBox centerBox = new VBox(12);
        centerBox.getStyleClass().add("card");
        VBox.setVgrow(mapPane, Priority.ALWAYS);
        routeSummaryLabel.setWrapText(true);
        routeSummaryLabel.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: #0369A1; -fx-background-color: #E0F2FE; -fx-padding: 10 12 10 12; -fx-background-radius: 8;");
        centerBox.getChildren().addAll(mapPane, routeSummaryLabel);
        root.setCenter(centerBox);

        // Right: Road Traffic Toggle + Dijkstra Step Trace
        VBox rightCol = new VBox(12);
        rightCol.setPrefWidth(360);
        BorderPane.setMargin(rightCol, new Insets(0, 0, 0, 14));

        VBox roadsCard = new VBox(8);
        roadsCard.getStyleClass().add("card");
        Label rTitle = new Label("Traffic & Road Closure Simulator");
        rTitle.setStyle("-fx-font-weight: bold; -fx-font-size: 14px;");
        Label rSub = new Label("Block a road segment to watch Dijkstra reroute automatically:");
        rSub.setStyle("-fx-font-size: 11px; -fx-text-fill: #64748B;");
        rSub.setWrapText(true);

        ScrollPane roadScroll = new ScrollPane(roadControlsBox);
        roadScroll.setFitToWidth(true);
        roadScroll.setPrefHeight(220);
        roadsCard.getChildren().addAll(rTitle, rSub, roadScroll);

        VBox traceCard = new VBox(8);
        traceCard.getStyleClass().add("card");
        VBox.setVgrow(traceCard, Priority.ALWAYS);
        Label tTitle = new Label("Dijkstra Relaxation Log");
        tTitle.setStyle("-fx-font-weight: bold; -fx-font-size: 14px;");
        dijkstraTraceArea.setEditable(false);
        dijkstraTraceArea.setStyle("-fx-font-family: Consolas, monospace; -fx-font-size: 11px;");
        VBox.setVgrow(dijkstraTraceArea, Priority.ALWAYS);
        traceCard.getChildren().addAll(tTitle, dijkstraTraceArea);

        rightCol.getChildren().addAll(roadsCard, traceCard);
        root.setRight(rightCol);
        return root;
    }

    private VBox buildDsaInspectorTab() {
        VBox root = new VBox(14);
        root.setPadding(new Insets(16, 20, 16, 20));

        HBox topRow = new HBox(14);
        topRow.setAlignment(Pos.CENTER_LEFT);
        topRow.getStyleClass().add("card");

        Label title = new Label("Manual Data Structures Live Memory & State Inspector");
        title.setStyle("-fx-font-size: 15px; -fx-font-weight: bold;");
        Region sp = new Region();
        HBox.setHgrow(sp, Priority.ALWAYS);

        Button refreshBtn = new Button("Refresh Live Snapshot");
        refreshBtn.getStyleClass().add("btn-dark");
        refreshBtn.setOnAction(e -> refreshDsaSnapshot());

        Button runTestsBtn = new Button("Run Automated DSA Verification Suite");
        runTestsBtn.getStyleClass().add("btn-emerald");
        runTestsBtn.setOnAction(e -> {
            DsaTestSuite.TestReport report = DsaTestSuite.runAll();
            testOutputArea.setText(report.summary);
            toastCallback.accept("DSA Test Suite: " + report.passed + "/" + (report.passed + report.failed) + " passed!");
        });

        topRow.getChildren().addAll(title, sp, refreshBtn, runTestsBtn);

        // Trie Live Probe Bar
        HBox trieBar = new HBox(10);
        trieBar.setAlignment(Pos.CENTER_LEFT);
        trieBar.getStyleClass().add("card");
        trieProbeField.setPromptText("Probe Trie prefix (e.g. 'bi', 'nap', 'ch')...");
        trieProbeField.setPrefWidth(250);
        trieProbeField.textProperty().addListener((obs, o, n) -> {
            CustomArrayList<String> keys = system.getSearchTrie().autocompleteKeys(n, 8);
            if (keys.isEmpty()) {
                trieProbeOutput.setText("No Trie keys with prefix '" + n + "'");
            } else {
                StringBuilder sb = new StringBuilder("Matched Trie keys: ");
                for (int i = 0; i < keys.size(); i++) {
                    if (i > 0) sb.append(", ");
                    sb.append(keys.get(i));
                }
                trieProbeOutput.setText(sb.toString());
            }
        });
        trieProbeOutput.setStyle("-fx-font-weight: 600; -fx-text-fill: #EA580C;");
        trieBar.getChildren().addAll(new Label("Live Trie Prefix Probe:"), trieProbeField, trieProbeOutput);

        HBox split = new HBox(14);
        VBox.setVgrow(split, Priority.ALWAYS);

        VBox stateCard = new VBox(8);
        stateCard.getStyleClass().add("card");
        HBox.setHgrow(stateCard, Priority.ALWAYS);
        Label sLbl = new Label("Live DSA Structures Snapshot");
        sLbl.setStyle("-fx-font-weight: bold;");
        dsaStateArea.setEditable(false);
        dsaStateArea.setStyle("-fx-font-family: Consolas, monospace; -fx-font-size: 12px;");
        VBox.setVgrow(dsaStateArea, Priority.ALWAYS);
        stateCard.getChildren().addAll(sLbl, dsaStateArea);

        VBox testCard = new VBox(8);
        testCard.getStyleClass().add("card");
        testCard.setPrefWidth(450);
        Label tLbl = new Label("Automated DSA Verification Results");
        tLbl.setStyle("-fx-font-weight: bold;");
        testOutputArea.setEditable(false);
        testOutputArea.setStyle("-fx-font-family: Consolas, monospace; -fx-font-size: 12px;");
        testOutputArea.setText("Click 'Run Automated DSA Verification Suite' to execute unit tests on all manual DSA classes.");
        VBox.setVgrow(testOutputArea, Priority.ALWAYS);
        testCard.getChildren().addAll(tLbl, testOutputArea);

        split.getChildren().addAll(stateCard, testCard);
        root.getChildren().addAll(topRow, trieBar, split);
        return root;
    }

    private void configureVertexCombo(ComboBox<WeightedGraph.Vertex> combo) {
        combo.setPrefWidth(190);
        combo.setCellFactory(lv -> new ListCell<WeightedGraph.Vertex>() {
            @Override
            protected void updateItem(WeightedGraph.Vertex item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? "" : item.label + " (" + item.type + ")");
            }
        });
        combo.setButtonCell(new ListCell<WeightedGraph.Vertex>() {
            @Override
            protected void updateItem(WeightedGraph.Vertex item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? "" : item.label);
            }
        });
    }

    public void inspectOrderRoute(Order order) {
        getSelectionModel().select(0);
        if (order != null) {
            WeightedGraph.Vertex o = system.getCityGraph().getVertex(order.getOriginNodeId());
            WeightedGraph.Vertex d = system.getCityGraph().getVertex(order.getDestinationNodeId());
            if (o != null) originCombo.setValue(o);
            if (d != null) destCombo.setValue(d);
            computeAndRenderRoute();
        }
    }

    public void refresh() {
        WeightedGraph.Vertex prevO = originCombo.getValue();
        WeightedGraph.Vertex prevD = destCombo.getValue();
        originCombo.getItems().clear();
        destCombo.getItems().clear();

        CustomArrayList<WeightedGraph.Vertex> vertices = system.getCityGraph().getAllVertices();
        for (int i = 0; i < vertices.size(); i++) {
            WeightedGraph.Vertex v = vertices.get(i);
            originCombo.getItems().add(v);
            destCombo.getItems().add(v);
        }
        originCombo.setValue(prevO != null ? prevO : system.getCityGraph().getVertex("R_SPICE"));
        destCombo.setValue(prevD != null ? prevD : system.getCityGraph().getVertex("Z_DHA"));

        refreshRoadList();
        computeAndRenderRoute();
        refreshDsaSnapshot();
    }

    private void refreshRoadList() {
        roadControlsBox.getChildren().clear();
        WeightedGraph graph = system.getCityGraph();
        CustomArrayList<WeightedGraph.Edge> edges = graph.getUniqueEdges();
        for (int i = 0; i < edges.size(); i++) {
            WeightedGraph.Edge e = edges.get(i);
            WeightedGraph.Vertex a = graph.getVertex(e.fromId);
            WeightedGraph.Vertex b = graph.getVertex(e.toId);
            CheckBox cb = new CheckBox(String.format("%s ↔ %s (%.1f km, %dm)",
                    a.label, b.label, e.distanceKm, e.baseMinutes));
            cb.setSelected(e.blocked);
            cb.setStyle(e.blocked ? "-fx-text-fill: #DC2626; -fx-font-weight: bold;" : "-fx-font-size: 11.5px;");
            cb.setOnAction(ev -> {
                graph.setEdgeBlocked(e.fromId, e.toId, cb.isSelected());
                system.recomputeAllActiveRoutes();
                refreshRoadList();
                computeAndRenderRoute();
                toastCallback.accept((cb.isSelected() ? "Blocked road: " : "Reopened road: ") + a.label + " ↔ " + b.label);
            });
            roadControlsBox.getChildren().add(cb);
        }
    }

    private void computeAndRenderRoute() {
        WeightedGraph.Vertex o = originCombo.getValue();
        WeightedGraph.Vertex d = destCombo.getValue();
        if (o == null || d == null) return;

        WeightedGraph.ShortestPathResult result = system.getCityGraph().findShortestPath(o.id, d.id);
        mapPane.setGraphData(system.getCityGraph(), result, o.id, d.id);

        if (result.reachable) {
            routeSummaryLabel.setText(String.format("Optimal Path: %s  |  Total Distance: %.1f km  |  Road Time: %d mins",
                    system.formatRouteSummary(result), result.totalDistanceKm, result.estimatedMinutes));
        } else {
            routeSummaryLabel.setText("NO OPEN ROUTE! Unblock at least one connecting road segment.");
        }

        StringBuilder trace = new StringBuilder();
        for (int i = 0; i < result.algorithmSteps.size(); i++) {
            trace.append(result.algorithmSteps.get(i)).append("\n");
        }
        dijkstraTraceArea.setText(trace.toString());
    }

    private void refreshDsaSnapshot() {
        StringBuilder sb = new StringBuilder();
        CustomHashMap<String, Customer> custMap = system.getCustomerByIdMap();
        CustomHashMap<String, Order> orderMap = system.getOrderByIdMap();

        sb.append("=== 1. CUSTOM HASH MAPS (Separate Chaining) ===\n");
        sb.append(String.format("CustomerMap: size=%d, buckets=%d, occupied=%d, load=%.2f, maxChain=%d\n",
                custMap.size(), custMap.getBucketCount(), custMap.getOccupiedBucketCount(),
                custMap.getLoadFactor(), custMap.getMaxChainLength()));
        sb.append(String.format("OrderMap:    size=%d, buckets=%d, occupied=%d, load=%.2f, maxChain=%d\n\n",
                orderMap.size(), orderMap.getBucketCount(), orderMap.getOccupiedBucketCount(),
                orderMap.getLoadFactor(), orderMap.getMaxChainLength()));

        sb.append("=== 2. BINARY MAX-HEAP (Urgent Dispatch Priority Queue) ===\n");
        CustomArrayList<Order> rawHeap = system.getDispatchPriorityQueue().getRawHeapSnapshot();
        sb.append("Heap Array [0..").append(Math.max(0, rawHeap.size() - 1)).append("]: ");
        for (int i = 0; i < rawHeap.size(); i++) {
            Order o = rawHeap.get(i);
            if (i > 0) sb.append(" | ");
            sb.append(o.getOrderId()).append("(P=").append(o.getPriorityScore()).append(")");
        }
        sb.append("\n\n");

        sb.append("=== 3. FIFO QUEUE (Standard Kitchen Intake) ===\n");
        CustomArrayList<Order> fifo = system.getKitchenFifoQueue().toArrayList();
        sb.append("Front -> ");
        for (int i = 0; i < fifo.size(); i++) {
            if (i > 0) sb.append(" -> ");
            sb.append(fifo.get(i).getOrderId());
        }
        if (fifo.isEmpty()) sb.append("[empty]");
        sb.append("\n\n");

        sb.append("=== 4. DOUBLY LINKED LIST (Active Customer Order History) ===\n");
        Customer active = system.getActiveCustomer();
        if (active != null) {
            sb.append("Customer: ").append(active.getName()).append(" (").append(active.getId()).append(")\n");
            CustomArrayList<Order> rev = active.getOrderHistory().toReverseList();
            sb.append("Tail -> Head: ");
            for (int i = 0; i < rev.size(); i++) {
                if (i > 0) sb.append(" <-> ");
                sb.append(rev.get(i).getOrderId());
            }
            if (rev.isEmpty()) sb.append("[none]");
        }
        sb.append("\n\n");

        sb.append("=== 5. SINGLY LINKED LIST (Cart) & LIFO STACKS (Undo) ===\n");
        sb.append("Cart SinglyLinkedList items: ").append(system.getCart().size()).append("\n");
        sb.append("Cart UndoStack depth: ").append(system.getCartUndoStack().size());
        if (!system.getCartUndoStack().isEmpty()) {
            sb.append(" (Top: ").append(system.getCartUndoStack().peek().getSummary()).append(")");
        }
        sb.append("\nAdmin UndoStack depth: ").append(system.getAdminUndoStack().size());
        if (!system.getAdminUndoStack().isEmpty()) {
            sb.append(" (Top: ").append(system.getAdminUndoStack().peek().getSummary()).append(")");
        }
        sb.append("\n\n");

        sb.append("=== 6. TRIE & BINARY SEARCH TREE (Catalog Indexing) ===\n");
        sb.append("Search Trie indexed keywords: ").append(system.getSearchTrie().getIndexedEntryCount()).append("\n");
        sb.append("Price BST nodes: ").append(system.getPriceBst().size())
                .append(", tree height: ").append(system.getPriceBst().height()).append("\n");
        CustomArrayList<FoodItem> cheapest = system.getPriceBst().inOrderTraversal();
        sb.append("BST In-Order cheapest 3: ");
        for (int i = 0; i < Math.min(3, cheapest.size()); i++) {
            if (i > 0) sb.append(", ");
            sb.append(cheapest.get(i).getName()).append(" (Rs.").append((int) cheapest.get(i).getPrice()).append(")");
        }
        sb.append("\n\n");

        sb.append("=== 7. CITY WEIGHTED GRAPH (Dijkstra Network) ===\n");
        sb.append("Vertices: ").append(system.getCityGraph().getAllVertices().size())
                .append("  |  Undirected Road Edges: ").append(system.getCityGraph().getUniqueEdges().size()).append("\n");

        dsaStateArea.setText(sb.toString());
    }
}
