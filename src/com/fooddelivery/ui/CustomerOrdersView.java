package com.fooddelivery.ui;

import com.fooddelivery.dsa.CustomArrayList;
import com.fooddelivery.dsa.WeightedGraph;
import com.fooddelivery.model.Customer;
import com.fooddelivery.model.Order;
import com.fooddelivery.model.OrderStatus;
import com.fooddelivery.service.FoodDeliverySystem;
import javafx.beans.property.SimpleStringProperty;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.util.function.Consumer;

/**
 * Customer Portal: O(1) HashMap Order Tracking, 5-Stage Progress Stepper,
 * Live Dijkstra Route Map, and DoublyLinkedList Bidirectional Order History.
 */
public class CustomerOrdersView extends VBox {
    private final FoodDeliverySystem system;
    private final Consumer<String> toastCallback;
    private final Runnable onReorderToBrowse;

    private final TextField trackOrderField = new TextField();
    private final Label trackedHeaderLabel = new Label("Select an order to track");
    private final Label trackedMetaLabel = new Label("");
    private final HBox stepperBox = new HBox(8);
    private final CityMapPane mapPane = new CityMapPane();
    private final Label routeDetailsLabel = new Label("");

    private final ToggleButton newestFirstToggle = new ToggleButton("Newest First (Tail → Head)");
    private final TableView<Order> historyTable = new TableView<>();
    private final Button cancelBtn = new Button("Cancel Pending Order");
    private final Button reorderBtn = new Button("Reorder to Cart");

    private Order selectedOrder;

    public CustomerOrdersView(FoodDeliverySystem system,
                              Consumer<String> toastCallback,
                              Runnable onReorderToBrowse) {
        this.system = system;
        this.toastCallback = toastCallback;
        this.onReorderToBrowse = onReorderToBrowse;

        setSpacing(16);
        setPadding(new Insets(18, 22, 18, 22));
        buildUi();
        refresh(null);
    }

    private void buildUi() {
        // Top Tracking Card
        VBox trackCard = new VBox(12);
        trackCard.getStyleClass().add("card");

        HBox searchRow = new HBox(10);
        searchRow.setAlignment(Pos.CENTER_LEFT);
        Label title = new Label("Live Order Tracker & Route Map");
        title.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");
        Region sp = new Region();
        HBox.setHgrow(sp, Priority.ALWAYS);

        trackOrderField.setPromptText("Enter Order ID (e.g. ORD-1002)");
        trackOrderField.setPrefWidth(210);
        Button lookupBtn = new Button("Track O(1) HashMap");
        lookupBtn.getStyleClass().add("btn-dark");
        lookupBtn.setOnAction(e -> {
            Order found = system.findOrderById(trackOrderField.getText());
            if (found == null) {
                toastCallback.accept("Order ID not found in HashMap.");
            } else {
                selectedOrder = found;
                renderTrackedOrder();
                toastCallback.accept("Located " + found.getOrderId() + " in O(1) via CustomHashMap.");
            }
        });
        searchRow.getChildren().addAll(title, sp, trackOrderField, lookupBtn);

        trackedHeaderLabel.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: #EA580C;");
        trackedMetaLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #475569;");

        stepperBox.setAlignment(Pos.CENTER_LEFT);

        mapPane.setPrefHeight(290);
        mapPane.setMinHeight(260);

        routeDetailsLabel.setStyle("-fx-font-size: 12px; -fx-font-weight: 600; -fx-text-fill: #0369A1; -fx-background-color: #E0F2FE; -fx-padding: 8 12 8 12; -fx-background-radius: 8;");
        routeDetailsLabel.setWrapText(true);

        trackCard.getChildren().addAll(searchRow, trackedHeaderLabel, trackedMetaLabel, stepperBox, mapPane, routeDetailsLabel);

        // Bottom Order History Card (DoublyLinkedList)
        VBox historyCard = new VBox(10);
        historyCard.getStyleClass().add("card");
        VBox.setVgrow(historyCard, Priority.ALWAYS);

        HBox histHeader = new HBox(10);
        histHeader.setAlignment(Pos.CENTER_LEFT);
        Label histTitle = new Label("Customer Order History (Doubly Linked List)");
        histTitle.setStyle("-fx-font-size: 15px; -fx-font-weight: bold;");
        Region sp2 = new Region();
        HBox.setHgrow(sp2, Priority.ALWAYS);

        newestFirstToggle.setSelected(true);
        newestFirstToggle.getStyleClass().add("btn-secondary");
        newestFirstToggle.setOnAction(e -> {
            newestFirstToggle.setText(newestFirstToggle.isSelected()
                    ? "Newest First (Tail → Head)"
                    : "Oldest First (Head → Tail)");
            refreshHistoryTable();
        });

        cancelBtn.getStyleClass().add("btn-danger");
        cancelBtn.setOnAction(e -> {
            if (selectedOrder == null) return;
            if (system.cancelOrder(selectedOrder.getOrderId())) {
                toastCallback.accept("Order " + selectedOrder.getOrderId() + " cancelled.");
                refresh(selectedOrder);
            } else {
                toastCallback.accept("Only Placed or Confirmed orders can be cancelled.");
            }
        });

        reorderBtn.getStyleClass().add("btn-primary");
        reorderBtn.setOnAction(e -> {
            if (selectedOrder == null) return;
            String err = system.reorderToCart(selectedOrder);
            if (err != null) {
                toastCallback.accept(err);
            } else {
                toastCallback.accept("Loaded items from " + selectedOrder.getOrderId() + " into cart!");
                onReorderToBrowse.run();
            }
        });

        histHeader.getChildren().addAll(histTitle, sp2, newestFirstToggle, cancelBtn, reorderBtn);

        setupHistoryTable();
        VBox.setVgrow(historyTable, Priority.ALWAYS);

        historyCard.getChildren().addAll(histHeader, historyTable);
        getChildren().addAll(trackCard, historyCard);
    }

    @SuppressWarnings("unchecked")
    private void setupHistoryTable() {
        TableColumn<Order, String> colId = new TableColumn<>("Order ID");
        colId.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getOrderId()));
        colId.setPrefWidth(95);

        TableColumn<Order, String> colRest = new TableColumn<>("Restaurant");
        colRest.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getRestaurantName()));
        colRest.setPrefWidth(155);

        TableColumn<Order, String> colItems = new TableColumn<>("Items");
        colItems.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getItemsSummary()));
        colItems.setPrefWidth(240);

        TableColumn<Order, String> colPri = new TableColumn<>("Priority");
        colPri.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getPriorityBadge()));
        colPri.setPrefWidth(85);

        TableColumn<Order, String> colStatus = new TableColumn<>("Status");
        colStatus.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getStatus().getLabel()));
        colStatus.setPrefWidth(120);

        TableColumn<Order, String> colTotal = new TableColumn<>("Total");
        colTotal.setCellValueFactory(c -> new SimpleStringProperty(String.format("Rs. %,.0f", c.getValue().getTotalAmount())));
        colTotal.setPrefWidth(95);

        TableColumn<Order, String> colTime = new TableColumn<>("Placed");
        colTime.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCreatedTimeText()));
        colTime.setPrefWidth(95);

        historyTable.getColumns().addAll(colId, colRest, colItems, colPri, colStatus, colTotal, colTime);
        historyTable.getSelectionModel().selectedItemProperty().addListener((obs, o, n) -> {
            if (n != null) {
                selectedOrder = n;
                renderTrackedOrder();
            }
        });
    }

    public void refresh(Order focusOrder) {
        if (focusOrder != null) {
            selectedOrder = focusOrder;
        }
        refreshHistoryTable();
        if (selectedOrder == null && !historyTable.getItems().isEmpty()) {
            selectedOrder = historyTable.getItems().get(0);
            historyTable.getSelectionModel().select(0);
        }
        renderTrackedOrder();
    }

    private void refreshHistoryTable() {
        Customer active = system.getActiveCustomer();
        if (active == null) {
            historyTable.getItems().clear();
            return;
        }
        CustomArrayList<Order> orders = newestFirstToggle.isSelected()
                ? active.getOrderHistory().toReverseList()
                : active.getOrderHistory().toForwardList();
        historyTable.setItems(FxBridge.toObservableList(orders));
    }

    private void renderTrackedOrder() {
        stepperBox.getChildren().clear();
        if (selectedOrder == null) {
            trackedHeaderLabel.setText("No order selected");
            trackedMetaLabel.setText("Place an order or select one from your history below.");
            mapPane.setGraphData(system.getCityGraph(), null, null, null);
            routeDetailsLabel.setText("No active route.");
            cancelBtn.setDisable(true);
            reorderBtn.setDisable(true);
            return;
        }

        trackedHeaderLabel.setText(selectedOrder.getOrderId() + "  •  " + selectedOrder.getRestaurantName()
                + "  →  " + selectedOrder.getDestinationLabel()
                + "  [" + selectedOrder.getPriorityBadge() + "]");
        trackedMetaLabel.setText("Customer: " + selectedOrder.getCustomerName()
                + "  |  Items: " + selectedOrder.getItemsSummary()
                + "  |  Rider: " + selectedOrder.getAssignedRider()
                + String.format("  |  Total: Rs. %,.0f", selectedOrder.getTotalAmount()));

        if (selectedOrder.getStatus() == OrderStatus.CANCELLED) {
            Label cancelled = new Label("ORDER CANCELLED");
            cancelled.getStyleClass().add("badge-urgent");
            stepperBox.getChildren().add(cancelled);
        } else {
            OrderStatus[] stages = {
                    OrderStatus.PLACED, OrderStatus.CONFIRMED, OrderStatus.PREPARING,
                    OrderStatus.OUT_FOR_DELIVERY, OrderStatus.DELIVERED
            };
            int activeIdx = selectedOrder.getStatus().getStepIndex();
            for (int i = 0; i < stages.length; i++) {
                boolean done = i <= activeIdx;
                Label step = new Label((done ? "✓ " : "○ ") + stages[i].getLabel());
                step.setStyle(done
                        ? "-fx-background-color: #10B981; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 6 12 6 12; -fx-background-radius: 999;"
                        : "-fx-background-color: #F1F5F9; -fx-text-fill: #64748B; -fx-font-weight: 600; -fx-padding: 6 12 6 12; -fx-background-radius: 999;");
                stepperBox.getChildren().add(step);
                if (i < stages.length - 1) {
                    Label arrow = new Label("→");
                    arrow.setStyle("-fx-text-fill: #94A3B8; -fx-font-weight: bold;");
                    stepperBox.getChildren().add(arrow);
                }
            }
        }

        WeightedGraph.ShortestPathResult route = system.getCityGraph()
                .findShortestPath(selectedOrder.getOriginNodeId(), selectedOrder.getDestinationNodeId());
        mapPane.setGraphData(system.getCityGraph(), route,
                selectedOrder.getOriginNodeId(), selectedOrder.getDestinationNodeId());

        if (route.reachable) {
            routeDetailsLabel.setText(String.format(
                    "Dijkstra Shortest Delivery Route: %s  |  Distance: %.1f km  |  Est. Total ETA: %d mins",
                    system.formatRouteSummary(route), route.totalDistanceKm, selectedOrder.getEstimatedMinutes()));
        } else {
            routeDetailsLabel.setText("Route temporarily blocked due to road closure. Contact admin to reroute.");
        }

        boolean cancellable = selectedOrder.getStatus() == OrderStatus.PLACED
                || selectedOrder.getStatus() == OrderStatus.CONFIRMED;
        cancelBtn.setDisable(!cancellable);
        reorderBtn.setDisable(false);
    }
}
