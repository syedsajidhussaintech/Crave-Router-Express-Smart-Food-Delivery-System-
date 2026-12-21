package com.fooddelivery.ui;

import com.fooddelivery.dsa.CustomArrayList;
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
 * Restaurant Administrator Console: KPI Overview, Max-Heap Priority Dispatch Queue,
 * FIFO Kitchen Queue, and Full Order Processing Table.
 */
public class AdminDashboardView extends VBox {
    private final FoodDeliverySystem system;
    private final Consumer<String> toastCallback;
    private final Consumer<Order> onInspectRouteCallback;

    private final Label kpiRevenue = new Label("Rs. 0");
    private final Label kpiActive = new Label("0");
    private final Label kpiUrgent = new Label("0");
    private final Label kpiCustomers = new Label("0");

    private final VBox heapCardsBox = new VBox(8);
    private final VBox fifoCardsBox = new VBox(8);
    private final TableView<Order> ordersTable = new TableView<>();

    public AdminDashboardView(FoodDeliverySystem system,
                              Consumer<String> toastCallback,
                              Consumer<Order> onInspectRouteCallback) {
        this.system = system;
        this.toastCallback = toastCallback;
        this.onInspectRouteCallback = onInspectRouteCallback;

        setSpacing(16);
        setPadding(new Insets(18, 22, 18, 22));
        buildUi();
        refresh();
    }

    private void buildUi() {
        // KPI Row
        HBox kpiRow = new HBox(14);
        kpiRow.getChildren().addAll(
                createKpiCard("Total Revenue", kpiRevenue, "#EA580C"),
                createKpiCard("Active Orders", kpiActive, "#0284C7"),
                createKpiCard("Urgent Pending", kpiUrgent, "#DC2626"),
                createKpiCard("Registered Customers", kpiCustomers, "#10B981")
        );

        // Dual Dispatch Queues Row (Max-Heap Priority Queue vs FIFO Queue)
        HBox queuesRow = new HBox(16);

        // Left: Max-Heap Priority Queue
        VBox heapCard = new VBox(10);
        heapCard.getStyleClass().add("card");
        HBox.setHgrow(heapCard, Priority.ALWAYS);

        HBox heapHeader = new HBox(10);
        heapHeader.setAlignment(Pos.CENTER_LEFT);
        VBox heapTitles = new VBox(2);
        Label hTitle = new Label("Urgent & Priority Dispatch (Max-Heap)");
        hTitle.setStyle("-fx-font-size: 15px; -fx-font-weight: bold;");
        Label hSub = new Label("Urgent (100) > VIP (50) > Normal (10) • O(log n) Extract-Max");
        hSub.setStyle("-fx-font-size: 11px; -fx-text-fill: #64748B;");
        heapTitles.getChildren().addAll(hTitle, hSub);
        Region sp1 = new Region();
        HBox.setHgrow(sp1, Priority.ALWAYS);
        Button dispatchMaxBtn = new Button("Dispatch Top Priority");
        dispatchMaxBtn.getStyleClass().add("btn-primary");
        dispatchMaxBtn.setOnAction(e -> {
            Order dispatched = system.dispatchHighestPriorityOrder();
            if (dispatched == null) {
                toastCallback.accept("Priority Queue is empty — no pending orders to dispatch.");
            } else {
                refresh();
                toastCallback.accept("Dispatched " + dispatched.getOrderId() + " ["
                        + dispatched.getPriorityBadge() + "] via " + dispatched.getAssignedRider());
            }
        });
        heapHeader.getChildren().addAll(heapTitles, sp1, dispatchMaxBtn);

        ScrollPane heapScroll = new ScrollPane(heapCardsBox);
        heapScroll.setFitToWidth(true);
        heapScroll.setPrefHeight(185);
        heapScroll.setMinHeight(165);
        heapCard.getChildren().addAll(heapHeader, heapScroll);

        // Right: Standard FIFO Kitchen Queue
        VBox fifoCard = new VBox(10);
        fifoCard.getStyleClass().add("card");
        HBox.setHgrow(fifoCard, Priority.ALWAYS);

        HBox fifoHeader = new HBox(10);
        fifoHeader.setAlignment(Pos.CENTER_LEFT);
        VBox fifoTitles = new VBox(2);
        Label fTitle = new Label("Standard Kitchen Intake (FIFO Queue)");
        fTitle.setStyle("-fx-font-size: 15px; -fx-font-weight: bold;");
        Label fSub = new Label("First-In First-Out kitchen confirmation • O(1) Enqueue/Dequeue");
        fSub.setStyle("-fx-font-size: 11px; -fx-text-fill: #64748B;");
        fifoTitles.getChildren().addAll(fTitle, fSub);
        Region sp2 = new Region();
        HBox.setHgrow(sp2, Priority.ALWAYS);
        Button processFifoBtn = new Button("Process Next FIFO");
        processFifoBtn.getStyleClass().add("btn-dark");
        processFifoBtn.setOnAction(e -> {
            Order processed = system.processNextFifoOrder();
            if (processed == null) {
                toastCallback.accept("Kitchen FIFO Queue is empty.");
            } else {
                refresh();
                toastCallback.accept("Processed FIFO order " + processed.getOrderId()
                        + " → " + processed.getStatus().getLabel());
            }
        });
        fifoHeader.getChildren().addAll(fifoTitles, sp2, processFifoBtn);

        ScrollPane fifoScroll = new ScrollPane(fifoCardsBox);
        fifoScroll.setFitToWidth(true);
        fifoScroll.setPrefHeight(185);
        fifoScroll.setMinHeight(165);
        fifoCard.getChildren().addAll(fifoHeader, fifoScroll);

        queuesRow.getChildren().addAll(heapCard, fifoCard);

        // All Orders Table Card
        VBox tableCard = new VBox(10);
        tableCard.getStyleClass().add("card");
        VBox.setVgrow(tableCard, Priority.ALWAYS);

        HBox tableHeader = new HBox(10);
        tableHeader.setAlignment(Pos.CENTER_LEFT);
        Label tTitle = new Label("All Customer Orders");
        tTitle.setStyle("-fx-font-size: 15px; -fx-font-weight: bold;");
        Region sp3 = new Region();
        HBox.setHgrow(sp3, Priority.ALWAYS);

        Button advanceBtn = new Button("Advance Status");
        advanceBtn.getStyleClass().add("btn-emerald");
        advanceBtn.setOnAction(e -> {
            Order sel = ordersTable.getSelectionModel().getSelectedItem();
            if (sel == null) {
                toastCallback.accept("Select an order from the table first.");
                return;
            }
            if (system.advanceOrderStatus(sel.getOrderId())) {
                refresh();
                toastCallback.accept(sel.getOrderId() + " moved to " + sel.getStatus().getLabel());
            } else {
                toastCallback.accept("Order is already " + sel.getStatus().getLabel());
            }
        });

        Button escalateBtn = new Button("Escalate to Urgent");
        escalateBtn.getStyleClass().add("btn-primary");
        escalateBtn.setOnAction(e -> {
            Order sel = ordersTable.getSelectionModel().getSelectedItem();
            if (sel == null) {
                toastCallback.accept("Select an order to escalate.");
                return;
            }
            if (system.escalateOrderToUrgent(sel.getOrderId())) {
                refresh();
                toastCallback.accept(sel.getOrderId() + " escalated to URGENT & Priority Heap rebuilt!");
            } else {
                toastCallback.accept("Order is already Urgent or closed.");
            }
        });

        Button routeBtn = new Button("View Dijkstra Route");
        routeBtn.getStyleClass().add("btn-secondary");
        routeBtn.setOnAction(e -> {
            Order sel = ordersTable.getSelectionModel().getSelectedItem();
            if (sel == null) {
                toastCallback.accept("Select an order to inspect its route.");
                return;
            }
            onInspectRouteCallback.accept(sel);
        });

        Button cancelBtn = new Button("Cancel");
        cancelBtn.getStyleClass().add("btn-danger");
        cancelBtn.setOnAction(e -> {
            Order sel = ordersTable.getSelectionModel().getSelectedItem();
            if (sel == null) return;
            if (system.cancelOrder(sel.getOrderId())) {
                refresh();
                toastCallback.accept("Cancelled " + sel.getOrderId());
            } else {
                toastCallback.accept("Cannot cancel an order already in prep/delivery.");
            }
        });

        tableHeader.getChildren().addAll(tTitle, sp3, advanceBtn, escalateBtn, routeBtn, cancelBtn);
        setupOrdersTable();
        VBox.setVgrow(ordersTable, Priority.ALWAYS);

        tableCard.getChildren().addAll(tableHeader, ordersTable);
        getChildren().addAll(kpiRow, queuesRow, tableCard);
    }

    private VBox createKpiCard(String title, Label valueLabel, String accentHex) {
        VBox card = new VBox(4);
        card.getStyleClass().add("kpi-card");
        HBox.setHgrow(card, Priority.ALWAYS);

        Label lbl = new Label(title);
        lbl.getStyleClass().add("kpi-label");
        valueLabel.getStyleClass().add("kpi-value");
        valueLabel.setStyle("-fx-font-size: 23px; -fx-font-weight: bold; -fx-text-fill: " + accentHex + ";");

        card.getChildren().addAll(lbl, valueLabel);
        return card;
    }

    @SuppressWarnings("unchecked")
    private void setupOrdersTable() {
        TableColumn<Order, String> colId = new TableColumn<>("Order ID");
        colId.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getOrderId()));
        colId.setPrefWidth(88);

        TableColumn<Order, String> colCust = new TableColumn<>("Customer");
        colCust.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCustomerName()));
        colCust.setPrefWidth(120);

        TableColumn<Order, String> colRest = new TableColumn<>("Restaurant");
        colRest.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getRestaurantName()));
        colRest.setPrefWidth(140);

        TableColumn<Order, String> colDest = new TableColumn<>("Drop Zone");
        colDest.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDestinationLabel()));
        colDest.setPrefWidth(155);

        TableColumn<Order, String> colPri = new TableColumn<>("Priority");
        colPri.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getPriorityBadge() + " (" + c.getValue().getPriorityScore() + ")"));
        colPri.setPrefWidth(105);

        TableColumn<Order, String> colStatus = new TableColumn<>("Status");
        colStatus.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getStatus().getLabel()));
        colStatus.setPrefWidth(120);

        TableColumn<Order, String> colRider = new TableColumn<>("Rider / Stage");
        colRider.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getAssignedRider()));
        colRider.setPrefWidth(145);

        TableColumn<Order, String> colTotal = new TableColumn<>("Total");
        colTotal.setCellValueFactory(c -> new SimpleStringProperty(String.format("Rs. %,.0f", c.getValue().getTotalAmount())));
        colTotal.setPrefWidth(90);

        ordersTable.getColumns().addAll(colId, colCust, colRest, colDest, colPri, colStatus, colRider, colTotal);
    }

    public void refresh() {
        kpiRevenue.setText(String.format("Rs. %,.0f", system.getTotalRevenue()));
        kpiActive.setText(String.valueOf(system.getActiveOrderCount()));
        kpiUrgent.setText(String.valueOf(system.getUrgentActiveOrderCount()));
        kpiCustomers.setText(String.valueOf(system.getCustomers().size()));

        // Refresh Priority Queue preview
        heapCardsBox.getChildren().clear();
        CustomArrayList<Order> heapSorted = system.getDispatchPriorityQueue().toSortedList();
        int heapShown = 0;
        for (int i = 0; i < heapSorted.size(); i++) {
            Order o = heapSorted.get(i);
            if (o.getStatus().isTerminal()) continue;
            heapCardsBox.getChildren().add(createQueueRow(o, "#" + (heapShown + 1) + " • Score " + o.getPriorityScore()));
            heapShown++;
        }
        if (heapShown == 0) {
            Label empty = new Label("All active orders have been dispatched.");
            empty.setStyle("-fx-text-fill: #94A3B8; -fx-padding: 16;");
            heapCardsBox.getChildren().add(empty);
        }

        // Refresh FIFO Queue preview
        fifoCardsBox.getChildren().clear();
        CustomArrayList<Order> fifoList = system.getKitchenFifoQueue().toArrayList();
        int fifoShown = 0;
        for (int i = 0; i < fifoList.size(); i++) {
            Order o = fifoList.get(i);
            if (o.getStatus().isTerminal()) continue;
            fifoCardsBox.getChildren().add(createQueueRow(o, "FIFO Pos " + (fifoShown + 1) + " • " + o.getCreatedTimeText()));
            fifoShown++;
        }
        if (fifoShown == 0) {
            Label empty = new Label("No orders waiting in FIFO intake queue.");
            empty.setStyle("-fx-text-fill: #94A3B8; -fx-padding: 16;");
            fifoCardsBox.getChildren().add(empty);
        }

        ordersTable.setItems(FxBridge.toObservableList(system.getAllOrders()));
        ordersTable.refresh();
    }

    private HBox createQueueRow(Order o, String meta) {
        HBox row = new HBox(10);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setStyle(o.isUrgent()
                ? "-fx-background-color: #FEF2F2; -fx-border-color: #FECACA; -fx-border-radius: 8; -fx-background-radius: 8; -fx-padding: 8 10 8 10;"
                : "-fx-background-color: #F8FAFC; -fx-border-color: #E2E8F0; -fx-border-radius: 8; -fx-background-radius: 8; -fx-padding: 8 10 8 10;");

        Label badge = new Label(o.getPriorityBadge());
        badge.getStyleClass().add(o.isUrgent() ? "badge-urgent" : (o.getPriorityScore() >= 50 ? "badge-vip" : "badge-neutral"));

        VBox info = new VBox(2);
        Label top = new Label(o.getOrderId() + "  •  " + o.getCustomerName() + " (" + o.getRestaurantName() + ")");
        top.setStyle("-fx-font-weight: bold; -fx-font-size: 12px;");
        Label sub = new Label(meta + "  •  " + o.getStatus().getLabel() + "  •  " + o.getDestinationLabel());
        sub.setStyle("-fx-font-size: 11px; -fx-text-fill: #64748B;");
        info.getChildren().addAll(top, sub);

        row.getChildren().addAll(badge, info);
        return row;
    }
}
