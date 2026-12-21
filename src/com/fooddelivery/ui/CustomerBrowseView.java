package com.fooddelivery.ui;

import com.fooddelivery.dsa.CustomArrayList;
import com.fooddelivery.dsa.SinglyLinkedList;
import com.fooddelivery.dsa.WeightedGraph;
import com.fooddelivery.model.*;
import com.fooddelivery.service.FoodDeliverySystem;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.util.function.Consumer;

/**
 * Customer Portal: Browse Restaurants & Food Items (Trie Search, BST Range, MergeSort/QuickSort),
 * plus sticky Shopping Cart Drawer (SinglyLinkedList + CustomStack Undo + Dijkstra ETA preview).
 */
public class CustomerBrowseView extends BorderPane {
    private final FoodDeliverySystem system;
    private final Consumer<String> toastCallback;
    private final Consumer<Order> onOrderPlacedCallback;

    private String selectedRestaurantId = "ALL";
    private String selectedCategory = "All";
    private double maxPriceFilter = 2500.0;

    private final TextField searchField = new TextField();
    private final FlowPane suggestionsPane = new FlowPane(6, 6);
    private final HBox restaurantStrip = new HBox(12);
    private final FlowPane categoryStrip = new FlowPane(8, 8);
    private final ComboBox<String> sortCombo = new ComboBox<>();
    private final CheckBox availableOnlyCheck = new CheckBox("Available Only");
    private final Slider maxPriceSlider = new Slider(300, 2500, 2500);
    private final Label maxPriceLabel = new Label("Max: Rs. 2,500");
    private final FlowPane foodGrid = new FlowPane(14, 14);

    // Cart Drawer controls
    private final VBox cartItemsBox = new VBox(10);
    private final ComboBox<WeightedGraph.Vertex> deliveryZoneCombo = new ComboBox<>();
    private final CheckBox urgentCheck = new CheckBox("Urgent Priority Delivery (+Rs. 180)");
    private final Label routePreviewLabel = new Label("Select items to preview route");
    private final Label subtotalLabel = new Label("Rs. 0");
    private final Label deliveryFeeLabel = new Label("Rs. 0");
    private final Label priorityFeeLabel = new Label("Rs. 0");
    private final Label totalLabel = new Label("Rs. 0");
    private final Button undoCartBtn = new Button("Undo Cart Action");
    private final Button placeOrderBtn = new Button("Place Order Now");
    private final Label cartHeaderSub = new Label("SinglyLinkedList Cart");

    public CustomerBrowseView(FoodDeliverySystem system,
                              Consumer<String> toastCallback,
                              Consumer<Order> onOrderPlacedCallback) {
        this.system = system;
        this.toastCallback = toastCallback;
        this.onOrderPlacedCallback = onOrderPlacedCallback;

        setCenter(buildBrowsePane());
        setRight(buildCartDrawer());
        refresh();
    }

    private VBox buildBrowsePane() {
        VBox container = new VBox(14);
        container.setPadding(new Insets(18, 20, 18, 20));

        // Search & Filter Bar
        VBox searchCard = new VBox(10);
        searchCard.getStyleClass().add("card");

        HBox topSearchRow = new HBox(10);
        topSearchRow.setAlignment(Pos.CENTER_LEFT);

        searchField.setPromptText("Search restaurants, cuisines, or dishes (Trie Prefix Autocomplete)...");
        HBox.setHgrow(searchField, Priority.ALWAYS);
        searchField.textProperty().addListener((obs, o, n) -> {
            updateAutocompleteSuggestions(n);
            refreshFoodGrid();
        });

        sortCombo.getItems().addAll(
                "MergeSort: Price Low-High",
                "MergeSort: Price High-Low",
                "QuickSort: Top Rated",
                "QuickSort: Fastest Prep",
                "BST In-Order (Name A-Z)",
                "BST In-Order (Price Low-High)"
        );
        sortCombo.setValue("QuickSort: Top Rated");
        sortCombo.setOnAction(e -> refreshFoodGrid());

        availableOnlyCheck.setSelected(true);
        availableOnlyCheck.setOnAction(e -> refreshFoodGrid());

        topSearchRow.getChildren().addAll(searchField, sortCombo, availableOnlyCheck);

        HBox priceRow = new HBox(12);
        priceRow.setAlignment(Pos.CENTER_LEFT);
        Label bstHint = new Label("BST Price Ceiling:");
        bstHint.setStyle("-fx-font-weight: bold; -fx-text-fill: #475569;");
        maxPriceSlider.setPrefWidth(220);
        maxPriceSlider.valueProperty().addListener((obs, o, n) -> {
            maxPriceFilter = Math.round(n.doubleValue() / 50.0) * 50.0;
            maxPriceLabel.setText(String.format("Max: Rs. %,.0f", maxPriceFilter));
            refreshFoodGrid();
        });
        maxPriceLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: #EA580C;");
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button resetBtn = new Button("Reset Filters");
        resetBtn.getStyleClass().add("btn-secondary");
        resetBtn.setOnAction(e -> {
            selectedRestaurantId = "ALL";
            selectedCategory = "All";
            searchField.clear();
            maxPriceSlider.setValue(2500);
            availableOnlyCheck.setSelected(true);
            refresh();
        });
        priceRow.getChildren().addAll(bstHint, maxPriceSlider, maxPriceLabel, spacer, resetBtn);

        suggestionsPane.setManaged(false);
        suggestionsPane.setVisible(false);

        searchCard.getChildren().addAll(topSearchRow, priceRow, suggestionsPane);

        // Restaurants Horizontal Strip
        Label restHeading = new Label("Partner Restaurants");
        restHeading.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: #0F172A;");
        restaurantStrip.setAlignment(Pos.CENTER_LEFT);
        ScrollPane restScroll = new ScrollPane(restaurantStrip);
        restScroll.setFitToHeight(true);
        restScroll.setVbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        restScroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        restScroll.setMinHeight(94);

        // Categories
        categoryStrip.setAlignment(Pos.CENTER_LEFT);

        // Food Grid ScrollPane
        foodGrid.setPadding(new Insets(4, 2, 16, 2));
        ScrollPane foodScroll = new ScrollPane(foodGrid);
        foodScroll.setFitToWidth(true);
        VBox.setVgrow(foodScroll, Priority.ALWAYS);

        container.getChildren().addAll(searchCard, restHeading, restScroll, categoryStrip, foodScroll);
        return container;
    }

    private VBox buildCartDrawer() {
        VBox drawer = new VBox(12);
        drawer.getStyleClass().add("cart-drawer");

        HBox header = new HBox(8);
        header.setAlignment(Pos.CENTER_LEFT);
        VBox titles = new VBox(2);
        Label title = new Label("Your Order Cart");
        title.setStyle("-fx-font-size: 17px; -fx-font-weight: bold; -fx-text-fill: #0F172A;");
        cartHeaderSub.setStyle("-fx-font-size: 11px; -fx-text-fill: #64748B;");
        titles.getChildren().addAll(title, cartHeaderSub);
        Region sp = new Region();
        HBox.setHgrow(sp, Priority.ALWAYS);
        Button clearBtn = new Button("Clear");
        clearBtn.getStyleClass().add("btn-secondary");
        clearBtn.setOnAction(e -> {
            system.clearCart();
            refreshCart();
            refreshFoodGrid();
            toastCallback.accept("Cart cleared.");
        });
        header.getChildren().addAll(titles, sp, clearBtn);

        ScrollPane itemsScroll = new ScrollPane(cartItemsBox);
        itemsScroll.setFitToWidth(true);
        VBox.setVgrow(itemsScroll, Priority.ALWAYS);

        undoCartBtn.getStyleClass().add("btn-secondary");
        undoCartBtn.setMaxWidth(Double.MAX_VALUE);
        undoCartBtn.setOnAction(e -> {
            String msg = system.undoLastCartAction();
            refreshCart();
            refreshFoodGrid();
            toastCallback.accept(msg != null ? msg : "Nothing to undo in Cart Stack.");
        });

        // Delivery Options Card
        VBox deliveryBox = new VBox(8);
        deliveryBox.setStyle("-fx-background-color: #F8FAFC; -fx-padding: 12; -fx-background-radius: 10; -fx-border-color: #E2E8F0; -fx-border-radius: 10;");

        Label zoneLbl = new Label("Delivery Zone (City Graph Node):");
        zoneLbl.setStyle("-fx-font-weight: bold; -fx-font-size: 12px;");

        deliveryZoneCombo.setMaxWidth(Double.MAX_VALUE);
        deliveryZoneCombo.setCellFactory(lv -> new ListCell<WeightedGraph.Vertex>() {
            @Override
            protected void updateItem(WeightedGraph.Vertex item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? "" : item.label + " (" + item.type + ")");
            }
        });
        deliveryZoneCombo.setButtonCell(new ListCell<WeightedGraph.Vertex>() {
            @Override
            protected void updateItem(WeightedGraph.Vertex item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? "" : item.label);
            }
        });
        deliveryZoneCombo.setOnAction(e -> updateTotalsAndRoutePreview());

        urgentCheck.setStyle("-fx-font-weight: bold; -fx-text-fill: #DC2626;");
        urgentCheck.setOnAction(e -> updateTotalsAndRoutePreview());

        routePreviewLabel.setWrapText(true);
        routePreviewLabel.setStyle("-fx-font-size: 11px; -fx-text-fill: #0369A1; -fx-background-color: #E0F2FE; -fx-padding: 6 8 6 8; -fx-background-radius: 6;");

        deliveryBox.getChildren().addAll(zoneLbl, deliveryZoneCombo, urgentCheck, routePreviewLabel);

        // Totals breakdown
        GridPane totals = new GridPane();
        totals.setHgap(8);
        totals.setVgap(5);
        ColumnConstraints c1 = new ColumnConstraints();
        c1.setHgrow(Priority.ALWAYS);
        ColumnConstraints c2 = new ColumnConstraints();
        totals.getColumnConstraints().addAll(c1, c2);

        totals.add(new Label("Subtotal"), 0, 0);
        totals.add(subtotalLabel, 1, 0);
        totals.add(new Label("Delivery Fee"), 0, 1);
        totals.add(deliveryFeeLabel, 1, 1);
        totals.add(new Label("Urgent Priority Fee"), 0, 2);
        totals.add(priorityFeeLabel, 1, 2);

        Label totalKey = new Label("Total Payable");
        totalKey.setStyle("-fx-font-size: 15px; -fx-font-weight: bold;");
        totalLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #EA580C;");
        totals.add(totalKey, 0, 3);
        totals.add(totalLabel, 1, 3);

        placeOrderBtn.getStyleClass().add("btn-primary");
        placeOrderBtn.setMaxWidth(Double.MAX_VALUE);
        placeOrderBtn.setOnAction(e -> handlePlaceOrder());

        drawer.getChildren().addAll(header, itemsScroll, undoCartBtn, deliveryBox, totals, placeOrderBtn);
        return drawer;
    }

    public void refresh() {
        populateDeliveryZones();
        refreshRestaurantStrip();
        refreshCategoryChips();
        refreshFoodGrid();
        refreshCart();
    }

    private void populateDeliveryZones() {
        WeightedGraph.Vertex currentSel = deliveryZoneCombo.getValue();
        deliveryZoneCombo.getItems().clear();
        CustomArrayList<WeightedGraph.Vertex> vertices = system.getCityGraph().getAllVertices();
        WeightedGraph.Vertex defaultZone = null;
        Customer active = system.getActiveCustomer();

        for (int i = 0; i < vertices.size(); i++) {
            WeightedGraph.Vertex v = vertices.get(i);
            if ("ZONE".equals(v.type) || "HUB".equals(v.type)) {
                deliveryZoneCombo.getItems().add(v);
                if (active != null && v.id.equals(active.getDefaultNodeId())) {
                    defaultZone = v;
                }
            }
        }
        if (currentSel != null && deliveryZoneCombo.getItems().contains(currentSel)) {
            deliveryZoneCombo.setValue(currentSel);
        } else if (defaultZone != null) {
            deliveryZoneCombo.setValue(defaultZone);
        } else if (!deliveryZoneCombo.getItems().isEmpty()) {
            deliveryZoneCombo.setValue(deliveryZoneCombo.getItems().get(0));
        }
    }

    private void updateAutocompleteSuggestions(String query) {
        suggestionsPane.getChildren().clear();
        if (query == null || query.trim().length() < 1) {
            suggestionsPane.setManaged(false);
            suggestionsPane.setVisible(false);
            return;
        }
        CustomArrayList<String> matches = system.getAutocompleteSuggestions(query);
        if (matches.isEmpty()) {
            suggestionsPane.setManaged(false);
            suggestionsPane.setVisible(false);
            return;
        }
        Label hint = new Label("Trie Suggestions:");
        hint.setStyle("-fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: #64748B;");
        suggestionsPane.getChildren().add(hint);
        for (int i = 0; i < matches.size(); i++) {
            String term = matches.get(i);
            Button pill = new Button(term);
            pill.setStyle("-fx-background-color: #FFF7ED; -fx-text-fill: #C2410C; -fx-border-color: #FDBA74; -fx-border-radius: 999; -fx-background-radius: 999; -fx-padding: 3 10 3 10; -fx-font-size: 11px; -fx-cursor: hand;");
            pill.setOnAction(e -> {
                searchField.setText(term);
                suggestionsPane.setManaged(false);
                suggestionsPane.setVisible(false);
            });
            suggestionsPane.getChildren().add(pill);
        }
        suggestionsPane.setManaged(true);
        suggestionsPane.setVisible(true);
    }

    private void refreshRestaurantStrip() {
        restaurantStrip.getChildren().clear();

        VBox allCard = new VBox(3);
        allCard.getStyleClass().add("ALL".equals(selectedRestaurantId) ? "restaurant-card-selected" : "restaurant-card");
        allCard.setMinWidth(155);
        Label allName = new Label("All Restaurants");
        allName.setStyle("-fx-font-weight: bold; -fx-font-size: 13px;");
        Label allSub = new Label(system.getRestaurants().size() + " Active Kitchens");
        allSub.setStyle("-fx-font-size: 11px; -fx-text-fill: #64748B;");
        Label allRating = new Label("Browse full catalog");
        allRating.setStyle("-fx-font-size: 11px; -fx-text-fill: #EA580C; -fx-font-weight: bold;");
        allCard.getChildren().addAll(allName, allSub, allRating);
        allCard.setOnMouseClicked(e -> {
            selectedRestaurantId = "ALL";
            refreshRestaurantStrip();
            refreshFoodGrid();
        });
        restaurantStrip.getChildren().add(allCard);

        CustomArrayList<Restaurant> rests = system.getRestaurants();
        for (int i = 0; i < rests.size(); i++) {
            Restaurant r = rests.get(i);
            VBox card = new VBox(3);
            boolean sel = r.getId().equals(selectedRestaurantId);
            card.getStyleClass().add(sel ? "restaurant-card-selected" : "restaurant-card");
            card.setMinWidth(195);

            Label name = new Label(r.getName());
            name.setStyle("-fx-font-weight: bold; -fx-font-size: 13px;");
            Label cuisine = new Label(r.getCuisine() + "  •  " + r.getAddressLabel());
            cuisine.setStyle("-fx-font-size: 11px; -fx-text-fill: #64748B;");
            Label meta = new Label(String.format("★ %.1f   •   %d dishes", r.getRating(), r.getMenu().size()));
            meta.setStyle("-fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: " + r.getAccentColor() + ";");

            card.getChildren().addAll(name, cuisine, meta);
            card.setOnMouseClicked(e -> {
                selectedRestaurantId = r.getId();
                refreshRestaurantStrip();
                refreshFoodGrid();
            });
            restaurantStrip.getChildren().add(card);
        }
    }

    private void refreshCategoryChips() {
        categoryStrip.getChildren().clear();
        String[] cats = {"All", "Biryani & Desi", "BBQ", "Burgers", "Pizza", "Desserts", "Beverages"};
        for (String cat : cats) {
            Button btn = new Button(cat);
            btn.getStyleClass().add(cat.equals(selectedCategory) ? "chip-active" : "chip");
            btn.setOnAction(e -> {
                selectedCategory = cat;
                refreshCategoryChips();
                refreshFoodGrid();
            });
            categoryStrip.getChildren().add(btn);
        }
    }

    private void refreshFoodGrid() {
        foodGrid.getChildren().clear();
        CustomArrayList<FoodItem> items = system.queryFoodItems(
                selectedRestaurantId,
                selectedCategory,
                searchField.getText(),
                availableOnlyCheck.isSelected(),
                sortCombo.getValue()
        );

        int shown = 0;
        for (int i = 0; i < items.size(); i++) {
            FoodItem item = items.get(i);
            if (item.getPrice() <= maxPriceFilter) {
                foodGrid.getChildren().add(createFoodCard(item));
                shown++;
            }
        }
        if (shown == 0) {
            Label empty = new Label("No matching dishes found. Try widening your search or price ceiling.");
            empty.setStyle("-fx-font-size: 14px; -fx-text-fill: #64748B; -fx-padding: 30;");
            foodGrid.getChildren().add(empty);
        }
    }

    private VBox createFoodCard(FoodItem item) {
        VBox card = new VBox(0);
        card.getStyleClass().add("food-card");
        card.setPrefWidth(272);
        card.setMinHeight(204);

        Restaurant rest = system.getRestaurantById(item.getRestaurantId());
        String accent = rest != null ? rest.getAccentColor() : "#EA580C";

        Region accentBar = new Region();
        accentBar.setPrefHeight(5);
        accentBar.setStyle("-fx-background-color: " + accent + "; -fx-background-radius: 14 14 0 0;");

        VBox body = new VBox(8);
        body.setPadding(new Insets(12, 14, 14, 14));
        VBox.setVgrow(body, Priority.ALWAYS);

        HBox topRow = new HBox(6);
        topRow.setAlignment(Pos.CENTER_LEFT);
        Label catBadge = new Label(item.getCategory());
        catBadge.getStyleClass().add("badge-info");
        Region sp = new Region();
        HBox.setHgrow(sp, Priority.ALWAYS);
        Label tagBadge = new Label(item.isAvailable() ? item.getBadgeTag() : "Sold Out");
        tagBadge.getStyleClass().add(item.isAvailable() ? "badge-vip" : "badge-urgent");
        topRow.getChildren().addAll(catBadge, sp, tagBadge);

        Label title = new Label(item.getName());
        title.setStyle("-fx-font-size: 14.5px; -fx-font-weight: bold; -fx-text-fill: #0F172A;");
        title.setWrapText(true);

        Label restLbl = new Label(item.getRestaurantName() + "  •  ★ " + String.format("%.1f", item.getRating())
                + "  •  " + item.getPrepMinutes() + " min");
        restLbl.setStyle("-fx-font-size: 11px; -fx-text-fill: #64748B; -fx-font-weight: 600;");

        Label desc = new Label(item.getDescription());
        desc.setWrapText(true);
        desc.setStyle("-fx-font-size: 11.5px; -fx-text-fill: #475569;");
        VBox.setVgrow(desc, Priority.ALWAYS);

        Separator divider = new Separator();
        divider.setStyle("-fx-opacity: 0.45;");

        HBox bottom = new HBox(8);
        bottom.setAlignment(Pos.CENTER_LEFT);
        Label price = new Label(String.format("Rs. %,.0f", item.getPrice()));
        price.setStyle("-fx-font-size: 16.5px; -fx-font-weight: bold; -fx-text-fill: #0F172A;");
        Region sp2 = new Region();
        HBox.setHgrow(sp2, Priority.ALWAYS);

        int inCartQty = system.getCartItemQuantity(item.getId());
        if (inCartQty > 0) {
            HBox qtyBox = new HBox(6);
            qtyBox.setAlignment(Pos.CENTER);
            qtyBox.setStyle("-fx-background-color: #FFF7ED; -fx-border-color: #FB923C; -fx-border-radius: 9; -fx-background-radius: 9; -fx-padding: 3 6 3 6;");

            Button cardMinus = new Button("-");
            cardMinus.getStyleClass().add("btn-secondary");
            cardMinus.setStyle("-fx-padding: 3 9 3 9;");
            cardMinus.setOnAction(e -> {
                system.updateCartQuantity(item.getId(), inCartQty - 1);
                refreshCart();
                refreshFoodGrid();
            });

            Label cardQty = new Label(inCartQty + " in cart");
            cardQty.setStyle("-fx-font-weight: bold; -fx-font-size: 11.5px; -fx-text-fill: #C2410C;");

            Button cardPlus = new Button("+");
            cardPlus.getStyleClass().add("btn-primary");
            cardPlus.setStyle("-fx-padding: 3 9 3 9;");
            cardPlus.setOnAction(e -> {
                system.addToCart(item, 1);
                refreshCart();
                refreshFoodGrid();
            });

            qtyBox.getChildren().addAll(cardMinus, cardQty, cardPlus);
            bottom.getChildren().addAll(price, sp2, qtyBox);
        } else {
            Button addBtn = new Button("+ Add to Cart");
            addBtn.getStyleClass().add("btn-primary");
            addBtn.setDisable(!item.isAvailable());
            addBtn.setOnAction(e -> {
                String err = system.addToCart(item, 1);
                if (err != null) {
                    toastCallback.accept(err);
                } else {
                    refreshCart();
                    refreshFoodGrid();
                    toastCallback.accept("Added " + item.getName() + " to cart.");
                }
            });
            bottom.getChildren().addAll(price, sp2, addBtn);
        }

        body.getChildren().addAll(topRow, title, restLbl, desc, divider, bottom);
        card.getChildren().addAll(accentBar, body);
        return card;
    }

    public void refreshCart() {
        cartItemsBox.getChildren().clear();
        SinglyLinkedList<CartItem> cart = system.getCart();
        Customer active = system.getActiveCustomer();
        String custInfo = active != null ? active.getName() + (active.isVip() ? " (VIP)" : "") : "Guest";
        int kitchenCount = system.getCartDistinctRestaurants().size();
        int totalQty = system.getCartTotalQuantity();
        cartHeaderSub.setText(custInfo + "  •  " + totalQty + " qty (" + cart.size() + " items, " + kitchenCount + " kitchens)");

        if (cart.isEmpty()) {
            Label empty = new Label("Your cart is empty.\nAdd multiple dishes across any restaurant to place your order.");
            empty.setWrapText(true);
            empty.setStyle("-fx-text-fill: #94A3B8; -fx-padding: 24 8 24 8;");
            cartItemsBox.getChildren().add(empty);
        } else {
            SinglyLinkedList.Node<CartItem> curr = cart.getHead();
            while (curr != null) {
                CartItem ci = curr.data;
                cartItemsBox.getChildren().add(createCartRow(ci));
                curr = curr.next;
            }
        }
        undoCartBtn.setDisable(system.getCartUndoStack().isEmpty());
        placeOrderBtn.setDisable(cart.isEmpty());
        placeOrderBtn.setText(kitchenCount > 1
                ? "Place " + kitchenCount + " Kitchen Orders Now"
                : "Place Order Now");
        updateTotalsAndRoutePreview();
    }

    private HBox createCartRow(CartItem ci) {
        HBox row = new HBox(8);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setStyle("-fx-background-color: #F8FAFC; -fx-padding: 8 10 8 10; -fx-background-radius: 9; -fx-border-color: #E2E8F0; -fx-border-radius: 9;");

        VBox info = new VBox(2);
        Label name = new Label(ci.getFoodItem().getName());
        name.setStyle("-fx-font-weight: bold; -fx-font-size: 12px;");
        name.setWrapText(true);
        Label sub = new Label(String.format("%s • Rs. %,.0f → Rs. %,.0f",
                ci.getFoodItem().getRestaurantName(), ci.getFoodItem().getPrice(), ci.getSubtotal()));
        sub.setStyle("-fx-font-size: 10.5px; -fx-text-fill: #64748B;");
        sub.setWrapText(true);
        info.getChildren().addAll(name, sub);
        HBox.setHgrow(info, Priority.ALWAYS);

        Button minus = new Button("-");
        minus.getStyleClass().add("btn-secondary");
        minus.setStyle("-fx-padding: 2 7 2 7;");
        minus.setOnAction(e -> {
            system.updateCartQuantity(ci.getFoodItem().getId(), ci.getQuantity() - 1);
            refreshCart();
            refreshFoodGrid();
        });

        Label qty = new Label(String.valueOf(ci.getQuantity()));
        qty.setStyle("-fx-font-weight: bold; -fx-min-width: 18; -fx-alignment: CENTER;");

        Button plus = new Button("+");
        plus.getStyleClass().add("btn-secondary");
        plus.setStyle("-fx-padding: 2 7 2 7;");
        plus.setOnAction(e -> {
            system.updateCartQuantity(ci.getFoodItem().getId(), ci.getQuantity() + 1);
            refreshCart();
            refreshFoodGrid();
        });

        Button removeBtn = new Button("✕");
        removeBtn.getStyleClass().add("btn-danger");
        removeBtn.setStyle("-fx-padding: 2 6 2 6; -fx-font-size: 10.5px;");
        removeBtn.setOnAction(e -> {
            system.removeFromCart(ci.getFoodItem().getId());
            refreshCart();
            refreshFoodGrid();
        });

        row.getChildren().addAll(info, minus, qty, plus, removeBtn);
        return row;
    }

    private void updateTotalsAndRoutePreview() {
        SinglyLinkedList<CartItem> cart = system.getCart();
        if (cart.isEmpty()) {
            subtotalLabel.setText("Rs. 0");
            deliveryFeeLabel.setText("Rs. 0");
            priorityFeeLabel.setText("Rs. 0");
            totalLabel.setText("Rs. 0");
            routePreviewLabel.setText("Add items to calculate Dijkstra shortest delivery path.");
            return;
        }
        CustomArrayList<Restaurant> kitchens = system.getCartDistinctRestaurants();
        int kitchenCount = Math.max(1, kitchens.size());

        double sub = system.getCartSubtotal();
        double del = FoodDeliverySystem.BASE_DELIVERY_FEE * kitchenCount;
        double pri = urgentCheck.isSelected() ? (FoodDeliverySystem.URGENT_PRIORITY_FEE * kitchenCount) : 0.0;

        subtotalLabel.setText(String.format("Rs. %,.0f", sub));
        deliveryFeeLabel.setText(kitchenCount > 1
                ? String.format("Rs. %,.0f (%d kitchens)", del, kitchenCount)
                : String.format("Rs. %,.0f", del));
        priorityFeeLabel.setText(String.format("Rs. %,.0f", pri));
        totalLabel.setText(String.format("Rs. %,.0f", sub + del + pri));

        WeightedGraph.Vertex dest = deliveryZoneCombo.getValue();
        if (dest != null) {
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < kitchens.size(); i++) {
                Restaurant rest = kitchens.get(i);
                WeightedGraph.ShortestPathResult route = system.getCityGraph()
                        .findShortestPath(rest.getDeliveryNodeId(), dest.id);
                if (i > 0) sb.append("\n");
                if (route.reachable) {
                    sb.append(String.format("%s: %.1f km (%d min)",
                            rest.getName(), route.totalDistanceKm, route.estimatedMinutes));
                } else {
                    sb.append(rest.getName()).append(": Road blocked!");
                }
            }
            routePreviewLabel.setText(sb.toString());
        }
    }

    private void handlePlaceOrder() {
        WeightedGraph.Vertex dest = deliveryZoneCombo.getValue();
        if (dest == null) {
            toastCallback.accept("Please select a delivery zone.");
            return;
        }
        CustomArrayList<Order> placed = system.placeOrdersFromCart(dest.id, urgentCheck.isSelected());
        if (!placed.isEmpty()) {
            urgentCheck.setSelected(false);
            refreshCart();
            refreshFoodGrid();
            if (placed.size() == 1) {
                Order o = placed.get(0);
                toastCallback.accept("Order " + o.getOrderId() + " placed! (" + o.getPriorityBadge() + ")");
            } else {
                StringBuilder ids = new StringBuilder();
                for (int i = 0; i < placed.size(); i++) {
                    if (i > 0) ids.append(", ");
                    ids.append(placed.get(i).getOrderId());
                }
                toastCallback.accept("Placed " + placed.size() + " orders (" + ids + ")!");
            }
            onOrderPlacedCallback.accept(placed.get(placed.size() - 1));
        }
    }
}
