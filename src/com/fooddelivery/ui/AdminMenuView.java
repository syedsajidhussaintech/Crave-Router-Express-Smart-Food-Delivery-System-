package com.fooddelivery.ui;

import com.fooddelivery.dsa.CustomArrayList;
import com.fooddelivery.model.FoodItem;
import com.fooddelivery.model.Restaurant;
import com.fooddelivery.service.FoodDeliverySystem;
import javafx.beans.property.SimpleStringProperty;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.util.function.Consumer;

/**
 * Admin Menu & Food Item Management:
 * Full CRUD synchronized with SinglyLinkedList, HashMap, Trie, BST, and CustomStack Undo.
 * Includes O(log n) Binary Search lookup by Food ID.
 */
public class AdminMenuView extends HBox {
    private final FoodDeliverySystem system;
    private final Consumer<String> toastCallback;
    private final Runnable onDataChangedCallback;

    private final ComboBox<String> restaurantFilter = new ComboBox<>();
    private final TextField binarySearchIdField = new TextField();
    private final TableView<FoodItem> menuTable = new TableView<>();

    // Editor form controls
    private final ComboBox<Restaurant> formRestaurant = new ComboBox<>();
    private final TextField formName = new TextField();
    private final ComboBox<String> formCategory = new ComboBox<>();
    private final TextField formPrice = new TextField();
    private final TextField formPrepMins = new TextField();
    private final TextField formRating = new TextField();
    private final TextField formTag = new TextField();
    private final TextArea formDesc = new TextArea();
    private final CheckBox formAvailable = new CheckBox("Item Available on Menu");

    private final Label formModeLabel = new Label("Add New Food Item");
    private final Button saveBtn = new Button("Add Item to Menu");
    private final Button undoBtn = new Button("Undo Last Menu Change (Stack)");
    private FoodItem editingItem = null;

    public AdminMenuView(FoodDeliverySystem system,
                         Consumer<String> toastCallback,
                         Runnable onDataChangedCallback) {
        this.system = system;
        this.toastCallback = toastCallback;
        this.onDataChangedCallback = onDataChangedCallback;

        setSpacing(16);
        setPadding(new Insets(18, 22, 18, 22));
        buildUi();
        refresh();
    }

    private void buildUi() {
        // Left: Menu Table & Binary Search
        VBox tableCard = new VBox(12);
        tableCard.getStyleClass().add("card");
        HBox.setHgrow(tableCard, Priority.ALWAYS);

        HBox toolbar = new HBox(10);
        toolbar.setAlignment(Pos.CENTER_LEFT);
        Label title = new Label("Restaurant Menu Catalog (Singly Linked List)");
        title.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");
        Region sp = new Region();
        HBox.setHgrow(sp, Priority.ALWAYS);

        restaurantFilter.setOnAction(e -> refreshTable());

        binarySearchIdField.setPromptText("Food ID (e.g. F-105)");
        binarySearchIdField.setPrefWidth(145);
        Button binSearchBtn = new Button("Binary Search ID");
        binSearchBtn.getStyleClass().add("btn-dark");
        binSearchBtn.setOnAction(e -> handleBinarySearch());

        toolbar.getChildren().addAll(title, sp, restaurantFilter, binarySearchIdField, binSearchBtn);

        setupTable();
        VBox.setVgrow(menuTable, Priority.ALWAYS);

        HBox actionRow = new HBox(10);
        Button newModeBtn = new Button("+ New Item Mode");
        newModeBtn.getStyleClass().add("btn-secondary");
        newModeBtn.setOnAction(e -> resetFormToNew());

        Button deleteBtn = new Button("Delete Selected Item");
        deleteBtn.getStyleClass().add("btn-danger");
        deleteBtn.setOnAction(e -> handleDeleteSelected());

        undoBtn.getStyleClass().add("btn-secondary");
        undoBtn.setOnAction(e -> {
            String msg = system.undoLastAdminMenuAction();
            if (msg != null) {
                refresh();
                onDataChangedCallback.run();
                toastCallback.accept(msg);
            } else {
                toastCallback.accept("Admin Undo Stack is empty.");
            }
        });

        actionRow.getChildren().addAll(newModeBtn, deleteBtn, undoBtn);
        tableCard.getChildren().addAll(toolbar, menuTable, actionRow);

        // Right: Editor Form Card
        VBox formCard = new VBox(10);
        formCard.getStyleClass().add("card");
        formCard.setPrefWidth(340);
        formCard.setMinWidth(320);

        formModeLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #EA580C;");

        formRestaurant.setMaxWidth(Double.MAX_VALUE);
        formCategory.getItems().addAll("Biryani & Desi", "BBQ", "Burgers", "Pizza", "Desserts", "Beverages");
        formCategory.setEditable(true);
        formCategory.setMaxWidth(Double.MAX_VALUE);
        formCategory.setValue("Burgers");

        formName.setPromptText("Dish name");
        formPrice.setPromptText("Price in Rs. (e.g. 850)");
        formPrepMins.setPromptText("Prep minutes (e.g. 15)");
        formRating.setPromptText("Rating 1.0 - 5.0");
        formTag.setPromptText("Badge tag (e.g. Chef Pick)");
        formDesc.setPromptText("Short appetizing description...");
        formDesc.setPrefRowCount(3);
        formDesc.setWrapText(true);
        formAvailable.setSelected(true);

        saveBtn.getStyleClass().add("btn-primary");
        saveBtn.setMaxWidth(Double.MAX_VALUE);
        saveBtn.setOnAction(e -> handleSave());

        formCard.getChildren().addAll(
                formModeLabel,
                new Label("Restaurant"), formRestaurant,
                new Label("Dish Name"), formName,
                new Label("Category"), formCategory,
                new HBox(10,
                        new VBox(4, new Label("Price (Rs.)"), formPrice),
                        new VBox(4, new Label("Prep (min)"), formPrepMins)
                ),
                new HBox(10,
                        new VBox(4, new Label("Rating"), formRating),
                        new VBox(4, new Label("Badge Tag"), formTag)
                ),
                new Label("Description"), formDesc,
                formAvailable,
                saveBtn
        );

        getChildren().addAll(tableCard, formCard);
    }

    @SuppressWarnings("unchecked")
    private void setupTable() {
        TableColumn<FoodItem, String> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getId()));
        colId.setPrefWidth(70);

        TableColumn<FoodItem, String> colName = new TableColumn<>("Dish Name");
        colName.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getName()));
        colName.setPrefWidth(190);

        TableColumn<FoodItem, String> colRest = new TableColumn<>("Restaurant");
        colRest.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getRestaurantName()));
        colRest.setPrefWidth(145);

        TableColumn<FoodItem, String> colCat = new TableColumn<>("Category");
        colCat.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCategory()));
        colCat.setPrefWidth(105);

        TableColumn<FoodItem, String> colPrice = new TableColumn<>("Price");
        colPrice.setCellValueFactory(c -> new SimpleStringProperty(String.format("Rs. %,.0f", c.getValue().getPrice())));
        colPrice.setPrefWidth(85);

        TableColumn<FoodItem, String> colAvail = new TableColumn<>("Status");
        colAvail.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().isAvailable() ? "Available" : "Sold Out"));
        colAvail.setPrefWidth(85);

        menuTable.getColumns().addAll(colId, colName, colRest, colCat, colPrice, colAvail);
        menuTable.getSelectionModel().selectedItemProperty().addListener((obs, o, n) -> {
            if (n != null) {
                loadItemIntoForm(n);
            }
        });
    }

    public void refresh() {
        String prevFilter = restaurantFilter.getValue();
        restaurantFilter.getItems().clear();
        restaurantFilter.getItems().add("ALL Restaurants");
        formRestaurant.getItems().clear();

        CustomArrayList<Restaurant> rests = system.getRestaurants();
        for (int i = 0; i < rests.size(); i++) {
            Restaurant r = rests.get(i);
            restaurantFilter.getItems().add(r.getId() + " - " + r.getName());
            formRestaurant.getItems().add(r);
        }
        if (prevFilter != null && restaurantFilter.getItems().contains(prevFilter)) {
            restaurantFilter.setValue(prevFilter);
        } else {
            restaurantFilter.setValue("ALL Restaurants");
        }
        if (formRestaurant.getValue() == null && !formRestaurant.getItems().isEmpty()) {
            formRestaurant.setValue(formRestaurant.getItems().get(0));
        }

        refreshTable();
        undoBtn.setDisable(system.getAdminUndoStack().isEmpty());
    }

    private void refreshTable() {
        String sel = restaurantFilter.getValue();
        String restId = "ALL";
        if (sel != null && !sel.startsWith("ALL") && sel.contains(" - ")) {
            restId = sel.substring(0, sel.indexOf(" - "));
        }
        CustomArrayList<FoodItem> items = system.queryFoodItems(restId, "All", "", false, "BST In-Order (Name A-Z)");
        menuTable.setItems(FxBridge.toObservableList(items));
    }

    private void handleBinarySearch() {
        String id = binarySearchIdField.getText();
        FoodItem found = system.binarySearchFoodById(id);
        if (found == null) {
            toastCallback.accept("Binary Search: Food ID '" + id + "' not found.");
            return;
        }
        restaurantFilter.setValue("ALL Restaurants");
        refreshTable();
        menuTable.getSelectionModel().select(found);
        menuTable.scrollTo(found);
        loadItemIntoForm(found);
        toastCallback.accept("Binary Search O(log n) located " + found.getName() + " (" + found.getId() + ")");
    }

    private void loadItemIntoForm(FoodItem item) {
        editingItem = item;
        formModeLabel.setText("Editing: " + item.getId());
        saveBtn.setText("Update Food Item");
        formRestaurant.setValue(system.getRestaurantById(item.getRestaurantId()));
        formRestaurant.setDisable(true);
        formName.setText(item.getName());
        formCategory.setValue(item.getCategory());
        formPrice.setText(String.valueOf((int) item.getPrice()));
        formPrepMins.setText(String.valueOf(item.getPrepMinutes()));
        formRating.setText(String.valueOf(item.getRating()));
        formTag.setText(item.getBadgeTag());
        formDesc.setText(item.getDescription());
        formAvailable.setSelected(item.isAvailable());
    }

    private void resetFormToNew() {
        editingItem = null;
        formModeLabel.setText("Add New Food Item");
        saveBtn.setText("Add Item to Menu");
        formRestaurant.setDisable(false);
        formName.clear();
        formPrice.clear();
        formPrepMins.setText("15");
        formRating.setText("4.7");
        formTag.setText("Chef Special");
        formDesc.clear();
        formAvailable.setSelected(true);
        menuTable.getSelectionModel().clearSelection();
    }

    private void handleSave() {
        String name = formName.getText().trim();
        String cat = formCategory.getValue() == null ? "Burgers" : formCategory.getValue().trim();
        if (name.isEmpty()) {
            toastCallback.accept("Dish name is required.");
            return;
        }
        double price;
        int prep;
        double rating;
        try {
            price = Double.parseDouble(formPrice.getText().trim());
            prep = Integer.parseInt(formPrepMins.getText().trim());
            rating = Double.parseDouble(formRating.getText().trim());
        } catch (NumberFormatException ex) {
            toastCallback.accept("Enter valid numeric Price, Prep Minutes, and Rating.");
            return;
        }

        if (editingItem == null) {
            Restaurant rest = formRestaurant.getValue();
            if (rest == null) return;
            FoodItem created = system.addMenuItem(rest.getId(), name, cat, formDesc.getText(),
                    price, prep, Math.min(5.0, Math.max(1.0, rating)), formAvailable.isSelected(), formTag.getText());
            refresh();
            onDataChangedCallback.run();
            resetFormToNew();
            toastCallback.accept("Added " + created.getName() + " (" + created.getId() + ") to " + rest.getName());
        } else {
            system.updateMenuItem(editingItem.getId(), name, cat, formDesc.getText(),
                    price, prep, Math.min(5.0, Math.max(1.0, rating)), formAvailable.isSelected(), formTag.getText());
            refresh();
            onDataChangedCallback.run();
            toastCallback.accept("Updated " + editingItem.getName() + " & rebuilt Trie/BST indices.");
        }
    }

    private void handleDeleteSelected() {
        FoodItem sel = menuTable.getSelectionModel().getSelectedItem();
        if (sel == null) {
            toastCallback.accept("Select a food item to delete.");
            return;
        }
        if (system.deleteMenuItem(sel.getId())) {
            resetFormToNew();
            refresh();
            onDataChangedCallback.run();
            toastCallback.accept("Deleted " + sel.getName() + " (pushed onto Admin Undo Stack).");
        }
    }
}
