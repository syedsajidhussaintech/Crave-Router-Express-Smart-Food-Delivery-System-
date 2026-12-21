package com.fooddelivery.ui;

import com.fooddelivery.dsa.CustomArrayList;
import com.fooddelivery.dsa.WeightedGraph;
import com.fooddelivery.model.Customer;
import com.fooddelivery.model.Order;
import com.fooddelivery.service.FoodDeliverySystem;
import javafx.beans.property.SimpleStringProperty;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.util.function.Consumer;

/**
 * Admin Customer Records Management:
 * O(1) CustomHashMap lookups by ID or Email, full CRUD, and DoublyLinkedList Order History inspection.
 */
public class AdminCustomersView extends HBox {
    private final FoodDeliverySystem system;
    private final Consumer<String> toastCallback;
    private final Runnable onCustomersChanged;

    private final TextField hashLookupField = new TextField();
    private final TableView<Customer> customerTable = new TableView<>();
    private final TextArea historyPreviewArea = new TextArea();

    private final Label formTitle = new Label("Register New Customer");
    private final TextField nameField = new TextField();
    private final TextField emailField = new TextField();
    private final PasswordField passwordField = new PasswordField();
    private final TextField phoneField = new TextField();
    private final ComboBox<WeightedGraph.Vertex> zoneCombo = new ComboBox<>();
    private final TextField addressField = new TextField();
    private final TextField notesField = new TextField();
    private final CheckBox vipCheck = new CheckBox("VIP Priority Member (Priority Score 50)");
    private final Button saveBtn = new Button("Register Customer");

    private Customer editingCustomer = null;

    public AdminCustomersView(FoodDeliverySystem system,
                              Consumer<String> toastCallback,
                              Runnable onCustomersChanged) {
        this.system = system;
        this.toastCallback = toastCallback;
        this.onCustomersChanged = onCustomersChanged;

        setSpacing(16);
        setPadding(new Insets(18, 22, 18, 22));
        buildUi();
        refresh();
    }

    private void buildUi() {
        VBox leftCol = new VBox(12);
        leftCol.getStyleClass().add("card");
        HBox.setHgrow(leftCol, Priority.ALWAYS);

        HBox searchBar = new HBox(10);
        searchBar.setAlignment(Pos.CENTER_LEFT);
        Label title = new Label("Customer Directory (CustomHashMap O(1))");
        title.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");
        Region sp = new Region();
        HBox.setHgrow(sp, Priority.ALWAYS);

        hashLookupField.setPromptText("ID (CUST-101) or Email...");
        hashLookupField.setPrefWidth(200);
        Button lookupBtn = new Button("O(1) Hash Lookup");
        lookupBtn.getStyleClass().add("btn-dark");
        lookupBtn.setOnAction(e -> handleHashLookup());
        searchBar.getChildren().addAll(title, sp, hashLookupField, lookupBtn);

        setupTable();
        VBox.setVgrow(customerTable, Priority.ALWAYS);

        HBox tableActions = new HBox(10);
        Button newBtn = new Button("+ New Customer Mode");
        newBtn.getStyleClass().add("btn-secondary");
        newBtn.setOnAction(e -> resetForm());

        Button deleteBtn = new Button("Delete Customer");
        deleteBtn.getStyleClass().add("btn-danger");
        deleteBtn.setOnAction(e -> handleDelete());

        tableActions.getChildren().addAll(newBtn, deleteBtn);

        Label histLbl = new Label("Selected Customer's DoublyLinkedList Order History:");
        histLbl.setStyle("-fx-font-weight: bold; -fx-font-size: 12px; -fx-text-fill: #475569;");
        historyPreviewArea.setEditable(false);
        historyPreviewArea.setPrefRowCount(4);
        historyPreviewArea.setStyle("-fx-font-family: Consolas, monospace; -fx-font-size: 11.5px;");

        leftCol.getChildren().addAll(searchBar, customerTable, tableActions, histLbl, historyPreviewArea);

        // Right: Customer Form
        VBox formCard = new VBox(10);
        formCard.getStyleClass().add("card");
        formCard.setPrefWidth(340);
        formCard.setMinWidth(320);

        formTitle.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #EA580C;");
        nameField.setPromptText("Full name");
        emailField.setPromptText("email@example.com");
        passwordField.setPromptText("Customer password");
        phoneField.setPromptText("03xx-xxxxxxx");
        addressField.setPromptText("Street / Apartment details");
        notesField.setPromptText("Delivery instructions");

        zoneCombo.setMaxWidth(Double.MAX_VALUE);
        zoneCombo.setCellFactory(lv -> new ListCell<WeightedGraph.Vertex>() {
            @Override
            protected void updateItem(WeightedGraph.Vertex item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? "" : item.label);
            }
        });
        zoneCombo.setButtonCell(new ListCell<WeightedGraph.Vertex>() {
            @Override
            protected void updateItem(WeightedGraph.Vertex item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? "" : item.label);
            }
        });

        saveBtn.getStyleClass().add("btn-primary");
        saveBtn.setMaxWidth(Double.MAX_VALUE);
        saveBtn.setOnAction(e -> handleSave());

        formCard.getChildren().addAll(
                formTitle,
                new Label("Full Name"), nameField,
                new Label("Email (Hash Key)"), emailField,
                new Label("Password (blank keeps existing on edit)"), passwordField,
                new Label("Phone"), phoneField,
                new Label("Default City Zone"), zoneCombo,
                new Label("Street Address"), addressField,
                new Label("Notes"), notesField,
                vipCheck,
                saveBtn
        );

        ScrollPane formScroll = new ScrollPane(formCard);
        formScroll.setFitToWidth(true);
        formScroll.setPrefWidth(356);
        formScroll.setMinWidth(332);
        formScroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);

        getChildren().addAll(leftCol, formScroll);
    }

    @SuppressWarnings("unchecked")
    private void setupTable() {
        TableColumn<Customer, String> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getId()));
        colId.setPrefWidth(85);

        TableColumn<Customer, String> colName = new TableColumn<>("Name");
        colName.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getName()));
        colName.setPrefWidth(135);

        TableColumn<Customer, String> colEmail = new TableColumn<>("Email");
        colEmail.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEmail()));
        colEmail.setPrefWidth(155);

        TableColumn<Customer, String> colTier = new TableColumn<>("Tier");
        colTier.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().isVip() ? "VIP" : "Standard"));
        colTier.setPrefWidth(75);

        TableColumn<Customer, String> colOrders = new TableColumn<>("Orders");
        colOrders.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getOrderHistory().size())));
        colOrders.setPrefWidth(65);

        TableColumn<Customer, String> colSpent = new TableColumn<>("Total Spent");
        colSpent.setCellValueFactory(c -> new SimpleStringProperty(String.format("Rs. %,.0f", c.getValue().getTotalSpent())));
        colSpent.setPrefWidth(95);

        customerTable.getColumns().addAll(colId, colName, colEmail, colTier, colOrders, colSpent);
        customerTable.getSelectionModel().selectedItemProperty().addListener((obs, o, n) -> {
            if (n != null) {
                loadCustomerIntoForm(n);
                renderHistoryPreview(n);
            }
        });
    }

    public void refresh() {
        zoneCombo.getItems().clear();
        CustomArrayList<WeightedGraph.Vertex> vertices = system.getCityGraph().getAllVertices();
        for (int i = 0; i < vertices.size(); i++) {
            WeightedGraph.Vertex v = vertices.get(i);
            if ("ZONE".equals(v.type) || "HUB".equals(v.type)) {
                zoneCombo.getItems().add(v);
            }
        }
        if (zoneCombo.getValue() == null && !zoneCombo.getItems().isEmpty()) {
            zoneCombo.setValue(zoneCombo.getItems().get(0));
        }

        customerTable.setItems(FxBridge.toObservableList(system.getCustomers()));
        customerTable.refresh();
        if (editingCustomer != null) {
            renderHistoryPreview(editingCustomer);
        }
    }

    private void handleHashLookup() {
        String key = hashLookupField.getText().trim();
        if (key.isEmpty()) return;
        Customer found = key.contains("@")
                ? system.findCustomerByEmail(key)
                : system.findCustomerById(key);
        if (found == null) {
            toastCallback.accept("HashMap Lookup: No customer record found for '" + key + "'.");
            return;
        }
        customerTable.getSelectionModel().select(found);
        customerTable.scrollTo(found);
        toastCallback.accept("O(1) HashMap hit: " + found.getName() + " (" + found.getId() + ")");
    }

    private void loadCustomerIntoForm(Customer c) {
        editingCustomer = c;
        formTitle.setText("Editing: " + c.getId());
        saveBtn.setText("Update Customer Record");
        nameField.setText(c.getName());
        emailField.setText(c.getEmail());
        passwordField.clear();
        passwordField.setPromptText("Leave blank to keep current password");
        phoneField.setText(c.getPhone());
        addressField.setText(c.getAddressLabel());
        notesField.setText(c.getNotes());
        vipCheck.setSelected(c.isVip());
        WeightedGraph.Vertex v = system.getCityGraph().getVertex(c.getDefaultNodeId());
        if (v != null) {
            zoneCombo.setValue(v);
        }
    }

    private void renderHistoryPreview(Customer c) {
        CustomArrayList<Order> rev = c.getOrderHistory().toReverseList();
        if (rev.isEmpty()) {
            historyPreviewArea.setText("No orders placed yet for " + c.getName() + ".");
            return;
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < rev.size(); i++) {
            Order o = rev.get(i);
            sb.append(String.format("%s | %-15s | %-10s | Rs. %,.0f | %s\n",
                    o.getOrderId(), o.getRestaurantName(), o.getStatus().getLabel(),
                    o.getTotalAmount(), o.getItemsSummary()));
        }
        historyPreviewArea.setText(sb.toString());
    }

    private void resetForm() {
        editingCustomer = null;
        formTitle.setText("Register New Customer");
        saveBtn.setText("Register Customer");
        nameField.clear();
        emailField.clear();
        passwordField.clear();
        passwordField.setPromptText("Set customer password");
        phoneField.clear();
        addressField.clear();
        notesField.clear();
        vipCheck.setSelected(false);
        customerTable.getSelectionModel().clearSelection();
    }

    private void handleSave() {
        String name = nameField.getText().trim();
        String email = emailField.getText().trim();
        String phone = phoneField.getText().trim();
        WeightedGraph.Vertex zone = zoneCombo.getValue();
        String addr = addressField.getText().trim();
        if (name.isEmpty() || email.isEmpty() || zone == null) {
            toastCallback.accept("Name, Email, and Delivery Zone are required.");
            return;
        }

        String pass = passwordField.getText();
        if (editingCustomer == null) {
            if (system.isEmailRegistered(email)) {
                toastCallback.accept("Email already registered. Choose another email.");
                return;
            }
            if (pass == null || pass.trim().isEmpty()) {
                toastCallback.accept("Password is required for a new customer.");
                return;
            }
            Customer created = system.addCustomer(name, email, phone, pass.trim(), zone.id,
                    addr.isEmpty() ? zone.label : addr, vipCheck.isSelected(), notesField.getText());
            refresh();
            onCustomersChanged.run();
            resetForm();
            toastCallback.accept("Registered " + created.getName() + " (" + created.getId() + ") in HashMap.");
        } else {
            system.updateCustomer(editingCustomer.getId(), name, email, phone, pass, zone.id,
                    addr.isEmpty() ? zone.label : addr, vipCheck.isSelected(), notesField.getText());
            refresh();
            onCustomersChanged.run();
            toastCallback.accept("Updated record for " + editingCustomer.getId());
        }
    }

    private void handleDelete() {
        Customer sel = customerTable.getSelectionModel().getSelectedItem();
        if (sel == null) {
            toastCallback.accept("Select a customer to delete.");
            return;
        }
        if (system.deleteCustomer(sel.getId())) {
            resetForm();
            refresh();
            onCustomersChanged.run();
            toastCallback.accept("Deleted customer record " + sel.getId());
        } else {
            toastCallback.accept("Cannot delete the last remaining customer.");
        }
    }
}
