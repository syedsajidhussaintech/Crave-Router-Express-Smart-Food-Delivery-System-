package com.fooddelivery.ui;

import com.fooddelivery.dsa.CustomArrayList;
import com.fooddelivery.dsa.WeightedGraph;
import com.fooddelivery.model.Customer;
import com.fooddelivery.service.FoodDeliverySystem;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.util.function.Consumer;

/**
 * Dedicated Login & Registration Gate separating the Customer Portal and Admin Console.
 * - Customer Sign In / Create Account uses per-user passwords & CustomHashMap O(1) lookup.
 * - Admin Console Login validates a single password read from .env (ADMIN_PASSWORD).
 */
public class AuthView extends StackPane {
    private final FoodDeliverySystem system;
    private final Consumer<Customer> onCustomerAuthenticated;
    private final Runnable onAdminAuthenticated;
    private final Consumer<String> toastCallback;

    private final Button customerModeBtn = new Button("Customer Portal");
    private final Button adminModeBtn = new Button("Admin Console");

    private final StackPane formArea = new StackPane();
    private final VBox customerAuthBox = new VBox(14);
    private final VBox adminAuthBox = new VBox(16);

    // Customer Sign In vs Register toggle
    private final Button signInTabBtn = new Button("Sign In");
    private final Button registerTabBtn = new Button("Create Account");
    private final VBox signInPane = new VBox(12);
    private final ScrollPane registerScroll = new ScrollPane();

    // Sign In fields
    private final TextField loginEmailField = new TextField();
    private final PasswordField loginPassField = new PasswordField();
    private final Label loginErrorLbl = new Label("");

    // Register fields
    private final TextField regNameField = new TextField();
    private final TextField regEmailField = new TextField();
    private final PasswordField regPassField = new PasswordField();
    private final PasswordField regConfirmField = new PasswordField();
    private final TextField regPhoneField = new TextField();
    private final ComboBox<WeightedGraph.Vertex> regZoneCombo = new ComboBox<>();
    private final TextField regAddrField = new TextField();
    private final CheckBox regVipCheck = new CheckBox("Enroll as VIP Member");
    private final Label regErrorLbl = new Label("");

    // Admin fields
    private final PasswordField adminPassField = new PasswordField();
    private final Label adminErrorLbl = new Label("");

    public AuthView(FoodDeliverySystem system,
                    Consumer<Customer> onCustomerAuthenticated,
                    Runnable onAdminAuthenticated,
                    Consumer<String> toastCallback) {
        this.system = system;
        this.onCustomerAuthenticated = onCustomerAuthenticated;
        this.onAdminAuthenticated = onAdminAuthenticated;
        this.toastCallback = toastCallback;

        getStyleClass().add("auth-backdrop");
        setPadding(new Insets(28));
        buildUi();
        switchPortalMode(true);
    }

    private void buildUi() {
        HBox shell = new HBox();
        shell.getStyleClass().add("auth-shell");
        shell.setMaxWidth(940);
        shell.setMaxHeight(610);
        shell.setPrefWidth(920);
        shell.setPrefHeight(590);

        // Left Hero Panel
        VBox hero = new VBox(18);
        hero.getStyleClass().add("auth-hero");
        hero.setPrefWidth(365);
        hero.setMinWidth(340);

        Label pill = new Label("JAVA + JAVAFX • MANUAL DSA");
        pill.setStyle("-fx-background-color: rgba(234, 88, 12, 0.22); -fx-text-fill: #FB923C; -fx-font-size: 10.5px; -fx-font-weight: bold; -fx-padding: 5 12 5 12; -fx-background-radius: 999;");

        Label title = new Label("CraveRoute\nExpress");
        title.setStyle("-fx-font-size: 34px; -fx-font-weight: bold; -fx-text-fill: #FFFFFF;");

        Label desc = new Label("Online Food Ordering & Delivery Management System powered by custom-built Data Structures and Graph Routing.");
        desc.setWrapText(true);
        desc.setStyle("-fx-font-size: 13px; -fx-text-fill: #CBD5E1; -fx-line-spacing: 3;");

        VBox featureList = new VBox(10);
        featureList.setPadding(new Insets(10, 0, 0, 0));
        featureList.getChildren().addAll(
                createHeroPoint("Trie & BST Search", "Instant prefix autocomplete & sorted catalog"),
                createHeroPoint("Max-Heap Urgent Dispatch", "Prioritizes urgent deliveries in O(log n)"),
                createHeroPoint("Dijkstra City Routing", "Shortest delivery path with live roadblocks"),
                createHeroPoint("HashMap & Linked Lists", "O(1) records & bidirectional order history")
        );

        Region sp = new Region();
        VBox.setVgrow(sp, Priority.ALWAYS);

        Label foot = new Label("Customer & Admin portals are strictly separated.");
        foot.setStyle("-fx-font-size: 11px; -fx-text-fill: #64748B;");

        hero.getChildren().addAll(pill, title, desc, featureList, sp, foot);

        // Right Auth Form Panel
        VBox rightPane = new VBox(16);
        rightPane.getStyleClass().add("auth-form-pane");
        HBox.setHgrow(rightPane, Priority.ALWAYS);

        HBox modeBar = new HBox(6);
        modeBar.getStyleClass().add("auth-mode-bar");
        customerModeBtn.setMaxWidth(Double.MAX_VALUE);
        adminModeBtn.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(customerModeBtn, Priority.ALWAYS);
        HBox.setHgrow(adminModeBtn, Priority.ALWAYS);
        customerModeBtn.setOnAction(e -> switchPortalMode(true));
        adminModeBtn.setOnAction(e -> switchPortalMode(false));
        modeBar.getChildren().addAll(customerModeBtn, adminModeBtn);

        buildCustomerAuthPane();
        buildAdminAuthPane();

        formArea.getChildren().addAll(customerAuthBox, adminAuthBox);
        VBox.setVgrow(formArea, Priority.ALWAYS);

        rightPane.getChildren().addAll(modeBar, formArea);
        shell.getChildren().addAll(hero, rightPane);
        getChildren().add(shell);
    }

    private HBox createHeroPoint(String title, String sub) {
        HBox row = new HBox(10);
        row.setAlignment(Pos.TOP_LEFT);
        Label dot = new Label("●");
        dot.setStyle("-fx-text-fill: #F97316; -fx-font-size: 11px; -fx-padding: 2 0 0 0;");
        VBox text = new VBox(1);
        Label t = new Label(title);
        t.setStyle("-fx-text-fill: #F8FAFC; -fx-font-weight: bold; -fx-font-size: 12.5px;");
        Label s = new Label(sub);
        s.setStyle("-fx-text-fill: #94A3B8; -fx-font-size: 11px;");
        text.getChildren().addAll(t, s);
        row.getChildren().addAll(dot, text);
        return row;
    }

    private void buildCustomerAuthPane() {
        HBox subTabs = new HBox(8);
        signInTabBtn.setOnAction(e -> switchCustomerTab(true));
        registerTabBtn.setOnAction(e -> switchCustomerTab(false));
        subTabs.getChildren().addAll(signInTabBtn, registerTabBtn);

        // Sign In Pane
        Label sTitle = new Label("Customer Sign In");
        sTitle.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");
        Label sSub = new Label("Sign in with your personal email and password to order & track food.");
        sSub.setStyle("-fx-font-size: 12px; -fx-text-fill: #64748B;");
        sSub.setWrapText(true);

        loginEmailField.setPromptText("Email (e.g. ayesha@mail.com)");
        loginPassField.setPromptText("Your password");
        loginPassField.setOnAction(e -> handleCustomerLogin());

        loginErrorLbl.setStyle("-fx-text-fill: #DC2626; -fx-font-size: 12px; -fx-font-weight: 600;");
        loginErrorLbl.setVisible(false);
        loginErrorLbl.setManaged(false);

        Button loginBtn = new Button("Sign In to Customer Portal");
        loginBtn.getStyleClass().add("btn-primary");
        loginBtn.setMaxWidth(Double.MAX_VALUE);
        loginBtn.setOnAction(e -> handleCustomerLogin());

        // Quick-fill helper for seeded accounts (still requires Sign In click or verifies password)
        VBox demoBox = new VBox(6);
        demoBox.setStyle("-fx-background-color: #F8FAFC; -fx-padding: 12; -fx-background-radius: 10; -fx-border-color: #E2E8F0; -fx-border-radius: 10;");
        Label demoTitle = new Label("Seeded Demo Accounts (click to autofill):");
        demoTitle.setStyle("-fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: #475569;");
        HBox demoChips = new HBox(8);
        demoChips.getChildren().addAll(
                createDemoChip("Ayesha (VIP)", "ayesha@mail.com", "ayesha123"),
                createDemoChip("Bilal", "bilal@mail.com", "bilal123"),
                createDemoChip("Sara", "sara@mail.com", "sara123")
        );
        demoBox.getChildren().addAll(demoTitle, demoChips);

        signInPane.getChildren().addAll(
                sTitle, sSub,
                new Label("Email Address"), loginEmailField,
                new Label("Password"), loginPassField,
                loginErrorLbl,
                loginBtn,
                demoBox
        );

        // Register Pane
        VBox regBox = new VBox(9);
        regBox.setPadding(new Insets(2, 6, 8, 2));
        Label rTitle = new Label("Create Customer Account");
        rTitle.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        regNameField.setPromptText("Full name");
        regEmailField.setPromptText("Email address");
        regPassField.setPromptText("Choose your own password");
        regConfirmField.setPromptText("Confirm password");
        regPhoneField.setPromptText("03xx-xxxxxxx");
        regAddrField.setPromptText("House / Street / Block");

        regZoneCombo.setMaxWidth(Double.MAX_VALUE);
        regZoneCombo.setCellFactory(lv -> new ListCell<WeightedGraph.Vertex>() {
            @Override
            protected void updateItem(WeightedGraph.Vertex item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? "" : item.label);
            }
        });
        regZoneCombo.setButtonCell(new ListCell<WeightedGraph.Vertex>() {
            @Override
            protected void updateItem(WeightedGraph.Vertex item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? "" : item.label);
            }
        });
        populateZones();

        regErrorLbl.setStyle("-fx-text-fill: #DC2626; -fx-font-size: 12px; -fx-font-weight: 600;");
        regErrorLbl.setVisible(false);
        regErrorLbl.setManaged(false);

        Button registerBtn = new Button("Create Account & Enter Portal");
        registerBtn.getStyleClass().add("btn-primary");
        registerBtn.setMaxWidth(Double.MAX_VALUE);
        registerBtn.setOnAction(e -> handleCustomerRegister());

        regBox.getChildren().addAll(
                rTitle,
                new Label("Full Name"), regNameField,
                new Label("Email"), regEmailField,
                new HBox(10,
                        new VBox(4, new Label("Password"), regPassField),
                        new VBox(4, new Label("Confirm Password"), regConfirmField)
                ),
                new HBox(10,
                        new VBox(4, new Label("Phone"), regPhoneField),
                        new VBox(4, new Label("Delivery Zone"), regZoneCombo)
                ),
                new Label("Street Address"), regAddrField,
                regVipCheck,
                regErrorLbl,
                registerBtn
        );

        registerScroll.setContent(regBox);
        registerScroll.setFitToWidth(true);
        registerScroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        VBox.setVgrow(registerScroll, Priority.ALWAYS);

        customerAuthBox.getChildren().addAll(subTabs, signInPane, registerScroll);
        switchCustomerTab(true);
    }

    private Button createDemoChip(String label, String email, String pass) {
        Button btn = new Button(label);
        btn.getStyleClass().add("chip");
        btn.setOnAction(e -> {
            loginEmailField.setText(email);
            loginPassField.setText(pass);
            loginErrorLbl.setVisible(false);
            loginErrorLbl.setManaged(false);
        });
        return btn;
    }

    private void buildAdminAuthPane() {
        adminAuthBox.setPadding(new Insets(12, 0, 0, 0));

        Label badge = new Label("RESTRICTED ACCESS • .ENV PROTECTED");
        badge.getStyleClass().add("badge-urgent");

        Label aTitle = new Label("Restaurant Admin Login");
        aTitle.setStyle("-fx-font-size: 22px; -fx-font-weight: bold;");

        Label aSub = new Label("Enter the administrator password configured in .env (ADMIN_PASSWORD) to open the Admin Console.");
        aSub.setStyle("-fx-font-size: 12.5px; -fx-text-fill: #64748B;");
        aSub.setWrapText(true);

        adminPassField.setPromptText("Enter Admin Password from .env");
        adminPassField.setOnAction(e -> handleAdminLogin());

        adminErrorLbl.setStyle("-fx-text-fill: #DC2626; -fx-font-size: 12px; -fx-font-weight: 600;");
        adminErrorLbl.setVisible(false);
        adminErrorLbl.setManaged(false);

        Button adminLoginBtn = new Button("Unlock Admin Console");
        adminLoginBtn.getStyleClass().add("btn-dark");
        adminLoginBtn.setMaxWidth(Double.MAX_VALUE);
        adminLoginBtn.setOnAction(e -> handleAdminLogin());

        VBox noteBox = new VBox(4);
        noteBox.setStyle("-fx-background-color: #F8FAFC; -fx-padding: 12; -fx-background-radius: 10; -fx-border-color: #E2E8F0; -fx-border-radius: 10;");
        Label n1 = new Label("Configuration File: s:\\food_delivery\\.env");
        n1.setStyle("-fx-font-family: Consolas, monospace; -fx-font-size: 11.5px; -fx-font-weight: bold; -fx-text-fill: #334155;");
        Label n2 = new Label("Admin manages order dispatch (Max-Heap & FIFO), menus, customer records, and delivery routes.");
        n2.setStyle("-fx-font-size: 11px; -fx-text-fill: #64748B;");
        n2.setWrapText(true);
        noteBox.getChildren().addAll(n1, n2);

        adminAuthBox.getChildren().addAll(
                badge, aTitle, aSub,
                new Label("Admin Password"), adminPassField,
                adminErrorLbl,
                adminLoginBtn,
                noteBox
        );
    }

    private void switchPortalMode(boolean customerPortal) {
        customerModeBtn.getStyleClass().setAll(customerPortal ? "auth-mode-btn-active" : "auth-mode-btn");
        adminModeBtn.getStyleClass().setAll(customerPortal ? "auth-mode-btn" : "auth-mode-btn-active");

        customerAuthBox.setVisible(customerPortal);
        customerAuthBox.setManaged(customerPortal);
        adminAuthBox.setVisible(!customerPortal);
        adminAuthBox.setManaged(!customerPortal);
    }

    private void switchCustomerTab(boolean signIn) {
        signInTabBtn.getStyleClass().setAll(signIn ? "chip-active" : "chip");
        registerTabBtn.getStyleClass().setAll(signIn ? "chip" : "chip-active");

        signInPane.setVisible(signIn);
        signInPane.setManaged(signIn);
        registerScroll.setVisible(!signIn);
        registerScroll.setManaged(!signIn);
    }

    private void populateZones() {
        regZoneCombo.getItems().clear();
        CustomArrayList<WeightedGraph.Vertex> verts = system.getCityGraph().getAllVertices();
        for (int i = 0; i < verts.size(); i++) {
            WeightedGraph.Vertex v = verts.get(i);
            if ("ZONE".equals(v.type)) {
                regZoneCombo.getItems().add(v);
            }
        }
        if (!regZoneCombo.getItems().isEmpty()) {
            regZoneCombo.setValue(regZoneCombo.getItems().get(0));
        }
    }

    private void handleCustomerLogin() {
        String email = loginEmailField.getText().trim();
        String pass = loginPassField.getText();
        if (email.isEmpty() || pass.isEmpty()) {
            showError(loginErrorLbl, "Please enter both email and password.");
            return;
        }
        Customer auth = system.authenticateCustomer(email, pass);
        if (auth == null) {
            showError(loginErrorLbl, "Invalid email or password.");
            return;
        }
        loginErrorLbl.setVisible(false);
        loginErrorLbl.setManaged(false);
        loginPassField.clear();
        onCustomerAuthenticated.accept(auth);
    }

    private void handleCustomerRegister() {
        String name = regNameField.getText().trim();
        String email = regEmailField.getText().trim();
        String pass = regPassField.getText();
        String confirm = regConfirmField.getText();
        String phone = regPhoneField.getText().trim();
        WeightedGraph.Vertex zone = regZoneCombo.getValue();
        String addr = regAddrField.getText().trim();

        if (name.isEmpty() || email.isEmpty() || pass.isEmpty() || zone == null) {
            showError(regErrorLbl, "Name, email, password, and delivery zone are required.");
            return;
        }
        if (pass.length() < 4) {
            showError(regErrorLbl, "Password must be at least 4 characters.");
            return;
        }
        if (!pass.equals(confirm)) {
            showError(regErrorLbl, "Passwords do not match.");
            return;
        }
        if (system.isEmailRegistered(email)) {
            showError(regErrorLbl, "An account with this email already exists.");
            return;
        }

        Customer created = system.addCustomer(
                name, email, phone.isEmpty() ? "N/A" : phone, pass,
                zone.id, addr.isEmpty() ? zone.label : addr,
                regVipCheck.isSelected(), "Self-registered customer");
        system.setActiveCustomer(created);

        regNameField.clear();
        regEmailField.clear();
        regPassField.clear();
        regConfirmField.clear();
        regPhoneField.clear();
        regAddrField.clear();
        regVipCheck.setSelected(false);
        regErrorLbl.setVisible(false);
        regErrorLbl.setManaged(false);

        toastCallback.accept("Account created! Welcome, " + created.getName() + ".");
        onCustomerAuthenticated.accept(created);
    }

    private void handleAdminLogin() {
        String pass = adminPassField.getText();
        if (!system.authenticateAdmin(pass)) {
            showError(adminErrorLbl, "Incorrect Admin Password (check ADMIN_PASSWORD in .env).");
            return;
        }
        adminErrorLbl.setVisible(false);
        adminErrorLbl.setManaged(false);
        adminPassField.clear();
        onAdminAuthenticated.run();
    }

    private void showError(Label lbl, String msg) {
        lbl.setText(msg);
        lbl.setVisible(true);
        lbl.setManaged(true);
    }

    public void resetFields() {
        loginPassField.clear();
        adminPassField.clear();
        loginErrorLbl.setVisible(false);
        loginErrorLbl.setManaged(false);
        adminErrorLbl.setVisible(false);
        adminErrorLbl.setManaged(false);
    }
}
