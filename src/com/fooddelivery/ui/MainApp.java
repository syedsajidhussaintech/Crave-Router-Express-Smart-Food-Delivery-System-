package com.fooddelivery.ui;

import com.fooddelivery.model.Customer;
import com.fooddelivery.model.Order;
import com.fooddelivery.service.FoodDeliverySystem;
import javafx.animation.PauseTransition;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.net.URL;

/**
 * Main JavaFX Application Entry Point for CraveRoute Express.
 * Enforces strict separation between Customer Portal and Restaurant Admin Console via AuthView.
 */
public class MainApp extends Application {
    private enum NavPage {
        CUSTOMER_BROWSE("Browse & Order", "Search restaurants, browse menus, and place standard or urgent orders"),
        CUSTOMER_ORDERS("Track & History", "O(1) order tracking, Dijkstra route map, and DoublyLinkedList history"),
        ADMIN_DISPATCH("Order Dispatch", "Manage kitchen FIFO queue, Max-Heap urgent dispatch, and order statuses"),
        ADMIN_MENU("Menu Management", "CRUD restaurant food items with Binary Search & Undo Stack"),
        ADMIN_CUSTOMERS("Customer Records", "O(1) HashMap customer lookup, profiles, VIP status & order history"),
        ROUTES_DSA("Routes & DSA Lab", "Interactive Dijkstra City Graph, roadblocks, and live DSA Inspector");

        final String title;
        final String subtitle;

        NavPage(String title, String subtitle) {
            this.title = title;
            this.subtitle = subtitle;
        }
    }

    private final FoodDeliverySystem system = new FoodDeliverySystem();

    private AuthView authView;
    private CustomerBrowseView browseView;
    private CustomerOrdersView ordersView;
    private AdminDashboardView adminDashboardView;
    private AdminMenuView adminMenuView;
    private AdminCustomersView adminCustomersView;
    private RoutesAndDsaView routesAndDsaView;

    private final StackPane rootStack = new StackPane();
    private final BorderPane portalShell = new BorderPane();
    private final VBox sidebarMenuBox = new VBox(6);

    private final Label headerTitle = new Label();
    private final Label headerSubtitle = new Label();
    private final HBox topbarIdentityBox = new HBox(10);

    private final Button navBrowse = new Button("Browse & Order");
    private final Button navTrack = new Button("Track & History");
    private final Button navDispatch = new Button("Order Dispatch");
    private final Button navMenu = new Button("Menu Management");
    private final Button navCustomers = new Button("Customer Records");
    private final Button navRoutesDsa = new Button("Routes & DSA Lab");

    private final Label toastLabel = new Label("");
    private PauseTransition toastTimer;
    private boolean adminSession = false;

    @Override
    public void start(Stage primaryStage) {
        authView = new AuthView(
                system,
                this::enterCustomerPortal,
                this::enterAdminConsole,
                this::showToast
        );

        browseView = new CustomerBrowseView(system, this::showToast, order -> {
            refreshAllViews();
            navigateTo(NavPage.CUSTOMER_ORDERS, order);
        });
        ordersView = new CustomerOrdersView(system, this::showToast, () -> {
            browseView.refreshCart();
            navigateTo(NavPage.CUSTOMER_BROWSE, null);
        });
        adminDashboardView = new AdminDashboardView(system, this::showToast, order -> {
            navigateTo(NavPage.ROUTES_DSA, null);
            routesAndDsaView.inspectOrderRoute(order);
        });
        adminMenuView = new AdminMenuView(system, this::showToast, () -> browseView.refresh());
        adminCustomersView = new AdminCustomersView(system, this::showToast, () -> { });
        routesAndDsaView = new RoutesAndDsaView(system, this::showToast);

        portalShell.setLeft(buildSidebarContainer());
        portalShell.setTop(buildTopbar());
        portalShell.setVisible(false);
        portalShell.setManaged(false);

        toastLabel.getStyleClass().add("toast-banner");
        toastLabel.setVisible(false);
        toastLabel.setManaged(false);
        StackPane.setAlignment(toastLabel, Pos.BOTTOM_CENTER);
        StackPane.setMargin(toastLabel, new Insets(0, 0, 22, 0));

        rootStack.getChildren().addAll(authView, portalShell, toastLabel);

        Scene scene = new Scene(rootStack, 1340, 820);
        URL cssUrl = getClass().getResource("/com/fooddelivery/ui/styles.css");
        if (cssUrl != null) {
            scene.getStylesheets().add(cssUrl.toExternalForm());
        }

        primaryStage.setTitle("CraveRoute Express — Online Food Ordering & Delivery Management System");
        primaryStage.setMinWidth(1120);
        primaryStage.setMinHeight(720);
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private VBox buildSidebarContainer() {
        VBox sidebar = new VBox(8);
        sidebar.getStyleClass().add("sidebar");

        Label brand = new Label("CraveRoute");
        brand.getStyleClass().add("brand-title");
        Label brandSub = new Label("Food Ordering & Delivery");
        brandSub.getStyleClass().add("brand-subtitle");

        VBox brandBox = new VBox(2, brand, brandSub);
        brandBox.setPadding(new Insets(0, 8, 12, 8));

        configureNavButton(navBrowse, NavPage.CUSTOMER_BROWSE);
        configureNavButton(navTrack, NavPage.CUSTOMER_ORDERS);
        configureNavButton(navDispatch, NavPage.ADMIN_DISPATCH);
        configureNavButton(navMenu, NavPage.ADMIN_MENU);
        configureNavButton(navCustomers, NavPage.ADMIN_CUSTOMERS);
        configureNavButton(navRoutesDsa, NavPage.ROUTES_DSA);

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        VBox dsaFooter = new VBox(3);
        dsaFooter.setStyle("-fx-background-color: #1E293B; -fx-padding: 10 12 10 12; -fx-background-radius: 10;");
        Label f1 = new Label("100% Manual DSA Engine");
        f1.setStyle("-fx-text-fill: #F8FAFC; -fx-font-weight: bold; -fx-font-size: 11px;");
        Label f2 = new Label("HashMap • MaxHeap • Trie • BST\nSLL/DLL • Stack/Queue • Dijkstra");
        f2.setStyle("-fx-text-fill: #94A3B8; -fx-font-size: 10.5px;");
        dsaFooter.getChildren().addAll(f1, f2);

        sidebar.getChildren().addAll(brandBox, sidebarMenuBox, spacer, dsaFooter);
        return sidebar;
    }

    private void configureNavButton(Button btn, NavPage page) {
        btn.setMaxWidth(Double.MAX_VALUE);
        btn.getStyleClass().add("nav-button");
        btn.setOnAction(e -> navigateTo(page, null));
    }

    private HBox buildTopbar() {
        HBox topbar = new HBox(14);
        topbar.getStyleClass().add("topbar");
        topbar.setAlignment(Pos.CENTER_LEFT);

        headerTitle.getStyleClass().add("page-title");
        headerSubtitle.getStyleClass().add("page-subtitle");
        VBox titleBox = new VBox(2, headerTitle, headerSubtitle);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        topbarIdentityBox.setAlignment(Pos.CENTER_RIGHT);

        Button signOutBtn = new Button("Sign Out");
        signOutBtn.getStyleClass().add("btn-secondary");
        signOutBtn.setOnAction(e -> handleSignOut());

        topbar.getChildren().addAll(titleBox, spacer, topbarIdentityBox, signOutBtn);
        return topbar;
    }

    private void enterCustomerPortal(Customer customer) {
        adminSession = false;
        sidebarMenuBox.getChildren().clear();
        Label sec = new Label("CUSTOMER PORTAL");
        sec.getStyleClass().add("nav-section-label");
        sidebarMenuBox.getChildren().addAll(sec, navBrowse, navTrack);

        topbarIdentityBox.getChildren().clear();
        HBox pill = new HBox(8);
        pill.getStyleClass().add("user-pill");
        pill.setAlignment(Pos.CENTER_LEFT);
        Label nameLbl = new Label(customer.getName());
        nameLbl.setStyle("-fx-font-weight: bold; -fx-text-fill: #0F172A;");
        Label tierLbl = new Label(customer.isVip() ? "VIP" : "STANDARD");
        tierLbl.getStyleClass().add(customer.isVip() ? "badge-vip" : "badge-info");
        pill.getChildren().addAll(nameLbl, tierLbl);
        topbarIdentityBox.getChildren().add(pill);

        authView.setVisible(false);
        authView.setManaged(false);
        portalShell.setVisible(true);
        portalShell.setManaged(true);

        refreshAllViews();
        navigateTo(NavPage.CUSTOMER_BROWSE, null);
        showToast("Signed in as " + customer.getName());
    }

    private void enterAdminConsole() {
        adminSession = true;
        system.logoutCustomer();

        sidebarMenuBox.getChildren().clear();
        Label secAdmin = new Label("ADMIN CONSOLE");
        secAdmin.getStyleClass().add("nav-section-label");
        Label secLab = new Label("NETWORK & DSA");
        secLab.getStyleClass().add("nav-section-label");
        sidebarMenuBox.getChildren().addAll(secAdmin, navDispatch, navMenu, navCustomers, secLab, navRoutesDsa);

        topbarIdentityBox.getChildren().clear();
        HBox pill = new HBox(8);
        pill.getStyleClass().add("admin-pill");
        pill.setAlignment(Pos.CENTER_LEFT);
        Label adminLbl = new Label("Restaurant Administrator");
        adminLbl.setStyle("-fx-font-weight: bold; -fx-text-fill: #FFFFFF; -fx-font-size: 12px;");
        Label envBadge = new Label(".env Verified");
        envBadge.setStyle("-fx-background-color: #10B981; -fx-text-fill: #FFFFFF; -fx-font-size: 10.5px; -fx-font-weight: bold; -fx-padding: 2 8 2 8; -fx-background-radius: 999;");
        pill.getChildren().addAll(adminLbl, envBadge);
        topbarIdentityBox.getChildren().add(pill);

        authView.setVisible(false);
        authView.setManaged(false);
        portalShell.setVisible(true);
        portalShell.setManaged(true);

        refreshAllViews();
        navigateTo(NavPage.ADMIN_DISPATCH, null);
        showToast("Admin Console unlocked.");
    }

    private void handleSignOut() {
        adminSession = false;
        system.logoutCustomer();
        authView.resetFields();

        portalShell.setVisible(false);
        portalShell.setManaged(false);
        authView.setVisible(true);
        authView.setManaged(true);
        showToast("Signed out.");
    }

    private void navigateTo(NavPage page, Order focusOrder) {
        headerTitle.setText(page.title);
        headerSubtitle.setText(page.subtitle);

        Button[] allNav = {navBrowse, navTrack, navDispatch, navMenu, navCustomers, navRoutesDsa};
        for (Button b : allNav) {
            b.getStyleClass().setAll("nav-button");
        }

        switch (page) {
            case CUSTOMER_BROWSE:
                if (adminSession) return;
                navBrowse.getStyleClass().setAll("nav-button-active");
                browseView.refresh();
                portalShell.setCenter(browseView);
                break;
            case CUSTOMER_ORDERS:
                if (adminSession) return;
                navTrack.getStyleClass().setAll("nav-button-active");
                ordersView.refresh(focusOrder);
                portalShell.setCenter(ordersView);
                break;
            case ADMIN_DISPATCH:
                if (!adminSession) return;
                navDispatch.getStyleClass().setAll("nav-button-active");
                adminDashboardView.refresh();
                portalShell.setCenter(adminDashboardView);
                break;
            case ADMIN_MENU:
                if (!adminSession) return;
                navMenu.getStyleClass().setAll("nav-button-active");
                adminMenuView.refresh();
                portalShell.setCenter(adminMenuView);
                break;
            case ADMIN_CUSTOMERS:
                if (!adminSession) return;
                navCustomers.getStyleClass().setAll("nav-button-active");
                adminCustomersView.refresh();
                portalShell.setCenter(adminCustomersView);
                break;
            case ROUTES_DSA:
                if (!adminSession) return;
                navRoutesDsa.getStyleClass().setAll("nav-button-active");
                routesAndDsaView.refresh();
                portalShell.setCenter(routesAndDsaView);
                break;
        }
    }

    private void refreshAllViews() {
        browseView.refresh();
        ordersView.refresh(null);
        adminDashboardView.refresh();
        adminMenuView.refresh();
        adminCustomersView.refresh();
        routesAndDsaView.refresh();
    }

    private void showToast(String message) {
        if (message == null || message.trim().isEmpty()) return;
        toastLabel.setText(message);
        toastLabel.setManaged(true);
        toastLabel.setVisible(true);
        if (toastTimer != null) {
            toastTimer.stop();
        }
        toastTimer = new PauseTransition(Duration.seconds(3.2));
        toastTimer.setOnFinished(e -> {
            toastLabel.setVisible(false);
            toastLabel.setManaged(false);
        });
        toastTimer.play();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
