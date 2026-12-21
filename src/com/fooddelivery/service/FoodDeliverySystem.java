package com.fooddelivery.service;

import com.fooddelivery.dsa.*;
import com.fooddelivery.model.*;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Central application engine integrating all manually implemented Data Structures & Algorithms.
 * No standard java.util collections are used for core storage, indexing, queuing, sorting, or routing.
 */
public class FoodDeliverySystem {
    public static final double BASE_DELIVERY_FEE = 120.0;
    public static final double URGENT_PRIORITY_FEE = 180.0;

    // 1. Hash Tables (Separate Chaining) for O(1) Record Lookups
    private final CustomHashMap<String, Customer> customerByIdMap = new CustomHashMap<>();
    private final CustomHashMap<String, Customer> customerByEmailMap = new CustomHashMap<>();
    private final CustomHashMap<String, Restaurant> restaurantMap = new CustomHashMap<>();
    private final CustomHashMap<String, FoodItem> foodItemMap = new CustomHashMap<>();
    private final CustomHashMap<String, Order> orderByIdMap = new CustomHashMap<>();

    // Master lists for ordered display & DSA inspection
    private final CustomArrayList<Customer> customerList = new CustomArrayList<>();
    private final CustomArrayList<Restaurant> restaurantList = new CustomArrayList<>();
    private final CustomArrayList<Order> allOrders = new CustomArrayList<>();

    // 2. FIFO Queue for standard incoming kitchen intake
    private final CustomQueue<Order> kitchenFifoQueue = new CustomQueue<>();

    // 3. Binary Max-Heap Priority Queue for Urgent & Dispatch prioritization
    private final CustomPriorityQueue<Order> dispatchPriorityQueue = new CustomPriorityQueue<>(
            (a, b) -> {
                int cmp = Integer.compare(b.getPriorityScore(), a.getPriorityScore());
                if (cmp != 0) {
                    return cmp;
                }
                return Long.compare(a.getSequenceNumber(), b.getSequenceNumber());
            }
    );

    // 4. Singly Linked List for active customer's Shopping Cart
    private final SinglyLinkedList<CartItem> cart = new SinglyLinkedList<>();

    // 5. LIFO Stacks for Undo support in Cart & Admin Menu Management
    private final CustomStack<UndoAction> cartUndoStack = new CustomStack<>();
    private final CustomStack<UndoAction> adminUndoStack = new CustomStack<>();

    // 6. Trie (Prefix Tree) for fast Autocomplete Search
    private final Trie<String> searchTrie = new Trie<>();

    // 7. Binary Search Trees for sorted Food Item indexing & price range queries
    private final BinarySearchTree<FoodItem> priceBst = new BinarySearchTree<>(
            (a, b) -> {
                int cmp = Double.compare(a.getPrice(), b.getPrice());
                return cmp != 0 ? cmp : a.getId().compareTo(b.getId());
            }
    );
    private final BinarySearchTree<FoodItem> nameBst = new BinarySearchTree<>(
            (a, b) -> {
                int cmp = a.getName().compareToIgnoreCase(b.getName());
                return cmp != 0 ? cmp : a.getId().compareTo(b.getId());
            }
    );

    // 8. Weighted Graph + Dijkstra Shortest Path Router for Delivery Routes
    private final WeightedGraph cityGraph = new WeightedGraph();

    private Customer activeCustomer;
    private int nextCustomerNum = 104;
    private int nextFoodNum = 301;
    private int nextOrderNum = 1005;
    private long orderSequence = 1;

    private final CustomArrayList<String> riderPool = new CustomArrayList<>();
    private int riderRoundRobin = 0;

    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("hh:mm a");

    public FoodDeliverySystem() {
        seedCityGraph();
        seedRiders();
        seedRestaurantsAndMenus();
        seedCustomersAndOrders();
        rebuildSearchAndTreeIndices();
    }

    private void seedRiders() {
        riderPool.add("Rider Hamza (Bike #12)");
        riderPool.add("Rider Usman (Bike #07)");
        riderPool.add("Rider Zain (EV #03)");
        riderPool.add("Rider Farhan (Bike #19)");
    }

    private void seedCityGraph() {
        // Restaurant Hubs
        cityGraph.addVertex(new WeightedGraph.Vertex("R_SPICE", "Spice Route Kitchen", "RESTAURANT", 0.16, 0.22));
        cityGraph.addVertex(new WeightedGraph.Vertex("R_SMASH", "SmashCraft Burgers", "RESTAURANT", 0.45, 0.16));
        cityGraph.addVertex(new WeightedGraph.Vertex("R_NAPOLI", "Napoli Woodfire", "RESTAURANT", 0.78, 0.25));
        cityGraph.addVertex(new WeightedGraph.Vertex("R_VELVET", "Velvet Crumb Bakery", "RESTAURANT", 0.24, 0.54));

        // Central Transit Hubs
        cityGraph.addVertex(new WeightedGraph.Vertex("H_CENTRAL", "Central Chowk Hub", "HUB", 0.46, 0.46));
        cityGraph.addVertex(new WeightedGraph.Vertex("H_EAST", "East Boulevard", "HUB", 0.72, 0.50));
        cityGraph.addVertex(new WeightedGraph.Vertex("H_SOUTH", "Canal Crossroad", "HUB", 0.48, 0.72));

        // Residential Delivery Zones
        cityGraph.addVertex(new WeightedGraph.Vertex("Z_MODEL", "Model Town", "ZONE", 0.14, 0.80));
        cityGraph.addVertex(new WeightedGraph.Vertex("Z_GULBERG", "Gulberg Heights", "ZONE", 0.62, 0.34));
        cityGraph.addVertex(new WeightedGraph.Vertex("Z_DHA", "DHA Phase 4", "ZONE", 0.86, 0.76));
        cityGraph.addVertex(new WeightedGraph.Vertex("Z_JOHAR", "Johar Block C", "ZONE", 0.34, 0.88));
        cityGraph.addVertex(new WeightedGraph.Vertex("Z_BAHRIA", "Lakeview Enclave", "ZONE", 0.68, 0.86));

        // Weighted Road Network (distance km, travel minutes)
        cityGraph.addUndirectedEdge("R_SPICE", "R_SMASH", 2.4, 7);
        cityGraph.addUndirectedEdge("R_SPICE", "R_VELVET", 2.1, 6);
        cityGraph.addUndirectedEdge("R_SPICE", "H_CENTRAL", 2.8, 8);

        cityGraph.addUndirectedEdge("R_SMASH", "Z_GULBERG", 1.9, 5);
        cityGraph.addUndirectedEdge("R_SMASH", "H_CENTRAL", 2.2, 6);
        cityGraph.addUndirectedEdge("R_SMASH", "R_NAPOLI", 3.1, 9);

        cityGraph.addUndirectedEdge("R_NAPOLI", "Z_GULBERG", 1.6, 5);
        cityGraph.addUndirectedEdge("R_NAPOLI", "H_EAST", 2.0, 6);

        cityGraph.addUndirectedEdge("R_VELVET", "H_CENTRAL", 1.8, 5);
        cityGraph.addUndirectedEdge("R_VELVET", "Z_MODEL", 2.5, 7);

        cityGraph.addUndirectedEdge("H_CENTRAL", "Z_GULBERG", 1.7, 5);
        cityGraph.addUndirectedEdge("H_CENTRAL", "H_EAST", 2.3, 7);
        cityGraph.addUndirectedEdge("H_CENTRAL", "H_SOUTH", 2.1, 6);

        cityGraph.addUndirectedEdge("H_EAST", "Z_DHA", 2.6, 8);
        cityGraph.addUndirectedEdge("H_EAST", "H_SOUTH", 2.7, 8);

        cityGraph.addUndirectedEdge("H_SOUTH", "Z_MODEL", 2.9, 8);
        cityGraph.addUndirectedEdge("H_SOUTH", "Z_JOHAR", 1.8, 5);
        cityGraph.addUndirectedEdge("H_SOUTH", "Z_BAHRIA", 2.0, 6);

        cityGraph.addUndirectedEdge("Z_MODEL", "Z_JOHAR", 2.0, 6);
        cityGraph.addUndirectedEdge("Z_JOHAR", "Z_BAHRIA", 2.8, 8);
        cityGraph.addUndirectedEdge("Z_BAHRIA", "Z_DHA", 2.2, 7);
    }

    private void seedRestaurantsAndMenus() {
        Restaurant r1 = new Restaurant("RES-01", "Spice Route Kitchen", "Desi & Biryani", 4.8,
                "R_SPICE", "Liberty Market Road", "#EA580C");
        Restaurant r2 = new Restaurant("RES-02", "SmashCraft Burgers", "Burgers & Grill", 4.7,
                "R_SMASH", "MM Alam Avenue", "#DC2626");
        Restaurant r3 = new Restaurant("RES-03", "Napoli Woodfire", "Artisan Pizza", 4.9,
                "R_NAPOLI", "Gulberg Arcade", "#0284C7");
        Restaurant r4 = new Restaurant("RES-04", "Velvet Crumb Bakery", "Desserts & Cafe", 4.6,
                "R_VELVET", "Main Boulevard", "#9333EA");

        addRestaurantInternal(r1);
        addRestaurantInternal(r2);
        addRestaurantInternal(r3);
        addRestaurantInternal(r4);

        // Spice Route Kitchen Menu
        addFoodItemDirect(new FoodItem("F-101", "RES-01", r1.getName(), "Royal Chicken Dum Biryani",
                "Biryani & Desi", "Slow-cooked saffron basmati rice with spiced tender chicken & raita.",
                680, 18, 4.9, true, "Bestseller"));
        addFoodItemDirect(new FoodItem("F-102", "RES-01", r1.getName(), "Charcoal Seekh Kabab Platter",
                "BBQ", "4 smoky beef & chicken seekh kababs served with garlic naan and chutney.",
                890, 22, 4.8, true, "Chef Pick"));
        addFoodItemDirect(new FoodItem("F-103", "RES-01", r1.getName(), "Butter Chicken Handi",
                "Biryani & Desi", "Creamy tomato-cashew gravy simmered with chargrilled chicken tikka.",
                1150, 25, 4.7, true, "Rich"));
        addFoodItemDirect(new FoodItem("F-104", "RES-01", r1.getName(), "Mint Margarita Pitcher",
                "Beverages", "Chilled fresh lime and garden mint cooler.",
                290, 5, 4.6, true, "Fresh"));

        // SmashCraft Burgers Menu
        addFoodItemDirect(new FoodItem("F-105", "RES-02", r2.getName(), "Double Truffle Smash Burger",
                "Burgers", "Two crispy-edged beef patties, aged cheddar, caramelized onions & truffle aioli.",
                950, 14, 4.9, true, "Hot"));
        addFoodItemDirect(new FoodItem("F-106", "RES-02", r2.getName(), "Nashville Crispy Chicken",
                "Burgers", "Buttermilk fried chicken thigh tossed in smoky chili glaze with slaw.",
                780, 15, 4.7, true, "Spicy"));
        addFoodItemDirect(new FoodItem("F-107", "RES-02", r2.getName(), "Loaded Parmesan Fries",
                "Burgers", "Hand-cut fries topped with herb butter, parmesan & jalapeno ranch.",
                460, 10, 4.5, true, "Shareable"));
        addFoodItemDirect(new FoodItem("F-108", "RES-02", r2.getName(), "Salted Caramel Shake",
                "Beverages", "Thick Madagascar vanilla ice cream spun with sea-salt caramel.",
                420, 6, 4.8, true, "Cold"));

        // Napoli Woodfire Menu
        addFoodItemDirect(new FoodItem("F-109", "RES-03", r3.getName(), "Margherita Burrata Pizza",
                "Pizza", "San Marzano tomato base, fresh basil, EVOO and creamy burrata.",
                1390, 18, 4.9, true, "Woodfire"));
        addFoodItemDirect(new FoodItem("F-110", "RES-03", r3.getName(), "Smoked Pepperoni Diavola",
                "Pizza", "Crisp beef pepperoni, mozzarella fior di latte and chili honey drizzle.",
                1550, 20, 4.8, true, "Top Rated"));
        addFoodItemDirect(new FoodItem("F-111", "RES-03", r3.getName(), "Pesto Alfredo Penne",
                "Pizza", "Al dente penne folded in basil pesto cream with roasted garlic bread.",
                1080, 16, 4.6, true, "Classic"));

        // Velvet Crumb Bakery Menu
        addFoodItemDirect(new FoodItem("F-112", "RES-04", r4.getName(), "Belgian Molten Lava Cake",
                "Desserts", "Warm 70% dark chocolate cake with vanilla bean gelato.",
                620, 12, 4.9, true, "Sweet"));
        addFoodItemDirect(new FoodItem("F-113", "RES-04", r4.getName(), "Lotus Biscoff Cheesecake",
                "Desserts", "No-bake spiced cookie crust topped with velvety mascarpone cream.",
                740, 8, 4.8, true, "Trending"));
        addFoodItemDirect(new FoodItem("F-114", "RES-04", r4.getName(), "Iced Spanish Latte",
                "Beverages", "Double espresso ristretto over sweetened condensed milk and ice.",
                490, 5, 4.7, true, "Barista"));
    }

    private void addRestaurantInternal(Restaurant r) {
        restaurantMap.put(r.getId(), r);
        restaurantList.add(r);
    }

    private void addFoodItemDirect(FoodItem item) {
        Restaurant r = restaurantMap.get(item.getRestaurantId());
        if (r != null) {
            r.getMenu().addLast(item);
            foodItemMap.put(item.getId(), item);
        }
    }

    private void seedCustomersAndOrders() {
        Customer c1 = new Customer("CUST-101", "Ayesha Khan", "ayesha@mail.com", "0300-4128891",
                "ayesha123", "Z_GULBERG", "Gulberg Heights, Apt 4B", true, "Prefers contactless drop-off");
        Customer c2 = new Customer("CUST-102", "Bilal Ahmed", "bilal@mail.com", "0321-9844120",
                "bilal123", "Z_DHA", "DHA Phase 4, Street 9", false, "Ring bell twice");
        Customer c3 = new Customer("CUST-103", "Sara Malik", "sara@mail.com", "0333-7721045",
                "sara123", "Z_MODEL", "Model Town, Block K-18", false, "Extra napkins requested");

        registerCustomerInternal(c1);
        registerCustomerInternal(c2);
        registerCustomerInternal(c3);
        this.activeCustomer = null;

        // Seed realistic initial orders across statuses & priorities
        seedOrder(c2, "RES-02", new String[]{"F-105", "F-107"}, new int[]{1, 1},
                false, OrderStatus.PREPARING, "09:05 AM");
        seedOrder(c1, "RES-03", new String[]{"F-110", "F-114"}, new int[]{1, 2},
                true, OrderStatus.CONFIRMED, "09:14 AM");
        seedOrder(c3, "RES-01", new String[]{"F-101", "F-104"}, new int[]{2, 1},
                false, OrderStatus.PLACED, "09:20 AM");
        seedOrder(c1, "RES-04", new String[]{"F-112"}, new int[]{2},
                false, OrderStatus.DELIVERED, "Yesterday");
    }

    private void seedOrder(Customer customer, String restaurantId, String[] foodIds, int[] qtys,
                           boolean urgent, OrderStatus status, String timeText) {
        Restaurant rest = restaurantMap.get(restaurantId);
        if (rest == null) return;

        SinglyLinkedList<OrderItem> items = new SinglyLinkedList<>();
        double subtotal = 0;
        int maxPrep = 0;
        for (int i = 0; i < foodIds.length; i++) {
            FoodItem f = foodItemMap.get(foodIds[i]);
            if (f != null) {
                items.addLast(new OrderItem(f.getId(), f.getName(), f.getPrice(), qtys[i]));
                subtotal += f.getPrice() * qtys[i];
                if (f.getPrepMinutes() > maxPrep) {
                    maxPrep = f.getPrepMinutes();
                }
            }
        }

        WeightedGraph.ShortestPathResult route = cityGraph.findShortestPath(
                rest.getDeliveryNodeId(), customer.getDefaultNodeId());
        String routeText = formatRouteSummary(route);
        int eta = maxPrep + (route.reachable ? route.estimatedMinutes : 15);
        double dist = route.reachable ? route.totalDistanceKm : 0.0;
        int score = urgent ? 100 : (customer.isVip() ? 50 : 10);
        double priorityFee = urgent ? URGENT_PRIORITY_FEE : 0.0;

        String orderId = "ORD-" + (nextOrderNum++);
        Order order = new Order(orderId, customer.getId(), customer.getName(),
                rest.getId(), rest.getName(),
                rest.getDeliveryNodeId(), customer.getDefaultNodeId(), customer.getAddressLabel(),
                items, urgent, score, orderSequence++, timeText, status,
                subtotal, BASE_DELIVERY_FEE, priorityFee, eta, dist, routeText);

        if (status == OrderStatus.OUT_FOR_DELIVERY || status == OrderStatus.DELIVERED) {
            order.setAssignedRider(assignNextRider());
        } else if (status == OrderStatus.PREPARING) {
            order.setAssignedRider("Kitchen Active");
        }

        orderByIdMap.put(order.getOrderId(), order);
        allOrders.add(order);
        customer.getOrderHistory().addLast(order);

        if (!status.isTerminal()) {
            dispatchPriorityQueue.insert(order);
            if (status == OrderStatus.PLACED || status == OrderStatus.CONFIRMED) {
                kitchenFifoQueue.enqueue(order);
            }
        }
    }

    private void registerCustomerInternal(Customer c) {
        customerByIdMap.put(c.getId(), c);
        customerByEmailMap.put(c.getEmail().toLowerCase(), c);
        customerList.add(c);
    }

    public void rebuildSearchAndTreeIndices() {
        searchTrie.clear();
        priceBst.clear();
        nameBst.clear();

        for (int i = 0; i < restaurantList.size(); i++) {
            Restaurant r = restaurantList.get(i);
            searchTrie.insert(r.getName(), r.getId());
            searchTrie.insert(r.getCuisine(), r.getId());

            SinglyLinkedList.Node<FoodItem> curr = r.getMenu().getHead();
            while (curr != null) {
                FoodItem item = curr.data;
                searchTrie.insert(item.getName(), item.getId());
                searchTrie.insert(item.getCategory(), item.getId());
                priceBst.insert(item);
                nameBst.insert(item);
                curr = curr.next;
            }
        }
    }

    // =========================================================================
    // Customer & Role Actions
    // =========================================================================

    public Customer getActiveCustomer() {
        return activeCustomer;
    }

    public void setActiveCustomer(Customer customer) {
        if (customer != null) {
            this.activeCustomer = customer;
            cart.clear();
            cartUndoStack.clear();
        }
    }

    public void logoutCustomer() {
        this.activeCustomer = null;
        cart.clear();
        cartUndoStack.clear();
    }

    public boolean authenticateAdmin(String password) {
        if (password == null) return false;
        return EnvConfig.getAdminPassword().equals(password);
    }

    public Customer authenticateCustomer(String email, String password) {
        Customer c = findCustomerByEmail(email);
        if (c == null || !c.verifyPassword(password)) {
            return null;
        }
        setActiveCustomer(c);
        return c;
    }

    public boolean isEmailRegistered(String email) {
        return findCustomerByEmail(email) != null;
    }

    public Customer findCustomerById(String id) {
        if (id == null) return null;
        return customerByIdMap.get(id.trim().toUpperCase());
    }

    public Customer findCustomerByEmail(String email) {
        if (email == null) return null;
        return customerByEmailMap.get(email.trim().toLowerCase());
    }

    public Customer addCustomer(String name, String email, String phone, String rawPassword,
                                String nodeId, String addressLabel, boolean vip, String notes) {
        String id = "CUST-" + (nextCustomerNum++);
        String safePass = (rawPassword == null || rawPassword.isEmpty()) ? "1234" : rawPassword;
        Customer c = new Customer(id, name.trim(), email.trim(), phone.trim(), safePass,
                nodeId, addressLabel.trim(), vip, notes == null ? "" : notes.trim());
        registerCustomerInternal(c);
        return c;
    }

    public boolean updateCustomer(String id, String name, String email, String phone, String rawPassword,
                                  String nodeId, String addressLabel, boolean vip, String notes) {
        Customer c = customerByIdMap.get(id);
        if (c == null) return false;
        customerByEmailMap.remove(c.getEmail().toLowerCase());
        c.setName(name.trim());
        c.setEmail(email.trim());
        c.setPhone(phone.trim());
        if (rawPassword != null && !rawPassword.trim().isEmpty()) {
            c.setPassword(rawPassword.trim());
        }
        c.setDefaultNodeId(nodeId);
        c.setAddressLabel(addressLabel.trim());
        c.setVip(vip);
        c.setNotes(notes == null ? "" : notes.trim());
        customerByEmailMap.put(c.getEmail().toLowerCase(), c);
        return true;
    }

    public boolean deleteCustomer(String id) {
        Customer c = customerByIdMap.get(id);
        if (c == null || customerList.size() <= 1) {
            return false;
        }
        customerByIdMap.remove(id);
        customerByEmailMap.remove(c.getEmail().toLowerCase());
        customerList.remove(c);
        if (activeCustomer != null && activeCustomer.getId().equals(id)) {
            setActiveCustomer(customerList.get(0));
        }
        return true;
    }

    // =========================================================================
    // Browsing, Trie Search, BST Range Filter, MergeSort / QuickSort / BinarySearch
    // =========================================================================

    public CustomArrayList<Restaurant> getRestaurants() {
        return restaurantList;
    }

    public Restaurant getRestaurantById(String id) {
        return restaurantMap.get(id);
    }

    public CustomArrayList<FoodItem> getAllFoodItems() {
        return foodItemMap.values();
    }

    public CustomArrayList<String> getAutocompleteSuggestions(String prefix) {
        return searchTrie.autocompleteKeys(prefix, 8);
    }

    /**
     * Filters and sorts food items using our manual Trie, BST, MergeSort, and QuickSort.
     */
    public CustomArrayList<FoodItem> queryFoodItems(String restaurantFilterId,
                                                    String categoryFilter,
                                                    String searchQuery,
                                                    boolean onlyAvailable,
                                                    String sortMode) {
        CustomArrayList<FoodItem> base;
        if ("BST In-Order (Name A-Z)".equals(sortMode)) {
            base = nameBst.inOrderTraversal();
        } else if ("BST In-Order (Price Low-High)".equals(sortMode)) {
            base = priceBst.inOrderTraversal();
        } else {
            base = getAllFoodItems();
        }

        // Collect Trie prefix matches if query is provided
        CustomArrayList<String> trieMatches = null;
        String qLower = searchQuery == null ? "" : searchQuery.trim().toLowerCase();
        if (!qLower.isEmpty()) {
            trieMatches = searchTrie.searchPrefix(qLower, 50);
        }

        CustomArrayList<FoodItem> filtered = new CustomArrayList<>();
        for (int i = 0; i < base.size(); i++) {
            FoodItem item = base.get(i);
            if (onlyAvailable && !item.isAvailable()) continue;
            if (restaurantFilterId != null && !"ALL".equals(restaurantFilterId)
                    && !item.getRestaurantId().equals(restaurantFilterId)) {
                continue;
            }
            if (categoryFilter != null && !"All".equals(categoryFilter)
                    && !item.getCategory().equalsIgnoreCase(categoryFilter)) {
                continue;
            }
            if (!qLower.isEmpty()) {
                boolean matchedByTrie = trieMatches != null &&
                        (trieMatches.contains(item.getId()) || trieMatches.contains(item.getRestaurantId()));
                boolean matchedSubstring = item.getName().toLowerCase().contains(qLower)
                        || item.getRestaurantName().toLowerCase().contains(qLower)
                        || item.getCategory().toLowerCase().contains(qLower)
                        || item.getDescription().toLowerCase().contains(qLower);
                if (!matchedByTrie && !matchedSubstring) {
                    continue;
                }
            }
            filtered.add(item);
        }

        if ("MergeSort: Price Low-High".equals(sortMode)) {
            SortAndSearch.mergeSort(filtered, (a, b) -> Double.compare(a.getPrice(), b.getPrice()));
        } else if ("MergeSort: Price High-Low".equals(sortMode)) {
            SortAndSearch.mergeSort(filtered, (a, b) -> Double.compare(b.getPrice(), a.getPrice()));
        } else if ("QuickSort: Top Rated".equals(sortMode)) {
            SortAndSearch.quickSort(filtered, (a, b) -> Double.compare(b.getRating(), a.getRating()));
        } else if ("QuickSort: Fastest Prep".equals(sortMode)) {
            SortAndSearch.quickSort(filtered, (a, b) -> Integer.compare(a.getPrepMinutes(), b.getPrepMinutes()));
        }

        return filtered;
    }

    public CustomArrayList<FoodItem> filterFoodByPriceRangeBst(double minPrice, double maxPrice) {
        FoodItem lowProbe = new FoodItem("", "", "", "", "", "", minPrice, 0, 0, true, "");
        FoodItem highProbe = new FoodItem("ZZZZ", "", "", "", "", "", maxPrice, 0, 0, true, "");
        return priceBst.rangeSearch(lowProbe, highProbe);
    }

    public FoodItem binarySearchFoodById(String foodId) {
        if (foodId == null) return null;
        CustomArrayList<FoodItem> sorted = getAllFoodItems();
        SortAndSearch.mergeSort(sorted, (a, b) -> a.getId().compareToIgnoreCase(b.getId()));
        FoodItem probe = new FoodItem(foodId.trim(), "", "", "", "", "", 0, 0, 0, true, "");
        int idx = SortAndSearch.binarySearch(sorted, probe, (a, b) -> a.getId().compareToIgnoreCase(b.getId()));
        return idx >= 0 ? sorted.get(idx) : null;
    }

    // =========================================================================
    // Shopping Cart (SinglyLinkedList) + Undo (CustomStack)
    // =========================================================================

    public SinglyLinkedList<CartItem> getCart() {
        return cart;
    }

    /**
     * Adds any available food item to the cart (supports multiple items across multiple restaurants).
     * Returns an error message if unavailable, or null on success.
     */
    public String addToCart(FoodItem item, int qty) {
        if (item == null || !item.isAvailable() || qty <= 0) {
            return "Item is currently unavailable.";
        }
        CartItem existing = cart.findFirst(ci -> ci.getFoodItem().getId().equals(item.getId()));
        if (existing != null) {
            int prevQty = existing.getQuantity();
            existing.setQuantity(prevQty + qty);
            cartUndoStack.push(new UndoAction(UndoAction.ActionType.CART_QTY_CHANGE,
                    "Adjusted " + item.getName() + " qty", item.copy(), prevQty));
        } else {
            cart.addLast(new CartItem(item, qty));
            cartUndoStack.push(new UndoAction(UndoAction.ActionType.CART_ADD,
                    "Added " + item.getName() + " to cart", item.copy(), 0));
        }
        return null;
    }

    public int getCartItemQuantity(String foodId) {
        CartItem existing = cart.findFirst(ci -> ci.getFoodItem().getId().equals(foodId));
        return existing == null ? 0 : existing.getQuantity();
    }

    public int getCartTotalQuantity() {
        int total = 0;
        SinglyLinkedList.Node<CartItem> curr = cart.getHead();
        while (curr != null) {
            total += curr.data.getQuantity();
            curr = curr.next;
        }
        return total;
    }

    public CustomArrayList<Restaurant> getCartDistinctRestaurants() {
        CustomArrayList<Restaurant> result = new CustomArrayList<>();
        CustomHashMap<String, Boolean> seen = new CustomHashMap<>();
        SinglyLinkedList.Node<CartItem> curr = cart.getHead();
        while (curr != null) {
            String rid = curr.data.getFoodItem().getRestaurantId();
            if (!seen.containsKey(rid)) {
                seen.put(rid, Boolean.TRUE);
                Restaurant r = restaurantMap.get(rid);
                if (r != null) {
                    result.add(r);
                }
            }
            curr = curr.next;
        }
        return result;
    }

    public void updateCartQuantity(String foodId, int newQty) {
        CartItem existing = cart.findFirst(ci -> ci.getFoodItem().getId().equals(foodId));
        if (existing == null) return;
        int prevQty = existing.getQuantity();
        if (newQty <= 0) {
            cart.removeIf(ci -> ci.getFoodItem().getId().equals(foodId));
            cartUndoStack.push(new UndoAction(UndoAction.ActionType.CART_REMOVE,
                    "Removed " + existing.getFoodItem().getName(), existing.getFoodItem().copy(), prevQty));
        } else {
            existing.setQuantity(newQty);
            cartUndoStack.push(new UndoAction(UndoAction.ActionType.CART_QTY_CHANGE,
                    "Updated " + existing.getFoodItem().getName() + " qty", existing.getFoodItem().copy(), prevQty));
        }
    }

    public void removeFromCart(String foodId) {
        updateCartQuantity(foodId, 0);
    }

    public void clearCart() {
        cart.clear();
        cartUndoStack.clear();
    }

    public String undoLastCartAction() {
        if (cartUndoStack.isEmpty()) {
            return null;
        }
        UndoAction action = cartUndoStack.pop();
        FoodItem liveItem = foodItemMap.get(action.getFoodSnapshot().getId());
        if (liveItem == null) {
            liveItem = action.getFoodSnapshot();
        }
        final String targetId = liveItem.getId();

        switch (action.getType()) {
            case CART_ADD:
                cart.removeIf(ci -> ci.getFoodItem().getId().equals(targetId));
                break;
            case CART_REMOVE:
                CartItem restored = cart.findFirst(ci -> ci.getFoodItem().getId().equals(targetId));
                if (restored != null) {
                    restored.setQuantity(action.getPreviousQuantity());
                } else {
                    cart.addLast(new CartItem(liveItem, action.getPreviousQuantity()));
                }
                break;
            case CART_QTY_CHANGE:
                CartItem existing = cart.findFirst(ci -> ci.getFoodItem().getId().equals(targetId));
                if (existing != null) {
                    if (action.getPreviousQuantity() <= 0) {
                        cart.removeIf(ci -> ci.getFoodItem().getId().equals(targetId));
                    } else {
                        existing.setQuantity(action.getPreviousQuantity());
                    }
                }
                break;
            default:
                break;
        }
        return "Undid: " + action.getSummary();
    }

    public double getCartSubtotal() {
        double sum = 0;
        SinglyLinkedList.Node<CartItem> curr = cart.getHead();
        while (curr != null) {
            sum += curr.data.getSubtotal();
            curr = curr.next;
        }
        return sum;
    }

    // =========================================================================
    // Order Placement, Tracking, History & Priority Dispatch
    // =========================================================================

    public Order placeOrderFromCart(String destinationNodeId, boolean urgent) {
        CustomArrayList<Order> placed = placeOrdersFromCart(destinationNodeId, urgent);
        return placed.isEmpty() ? null : placed.get(0);
    }

    /**
     * Places one or more orders from the cart, grouping items by restaurant via CustomHashMap
     * so multiple items from different restaurants can be ordered together seamlessly.
     */
    public CustomArrayList<Order> placeOrdersFromCart(String destinationNodeId, boolean urgent) {
        CustomArrayList<Order> placedOrders = new CustomArrayList<>();
        if (activeCustomer == null || cart.isEmpty()) {
            return placedOrders;
        }

        CustomHashMap<String, SinglyLinkedList<CartItem>> groupedByRest = new CustomHashMap<>();
        CustomArrayList<String> restOrder = new CustomArrayList<>();

        SinglyLinkedList.Node<CartItem> curr = cart.getHead();
        while (curr != null) {
            CartItem ci = curr.data;
            String rid = ci.getFoodItem().getRestaurantId();
            SinglyLinkedList<CartItem> bucket = groupedByRest.get(rid);
            if (bucket == null) {
                bucket = new SinglyLinkedList<>();
                groupedByRest.put(rid, bucket);
                restOrder.add(rid);
            }
            bucket.addLast(ci);
            curr = curr.next;
        }

        WeightedGraph.Vertex destVertex = cityGraph.getVertex(destinationNodeId);
        String destLabel = destVertex != null ? destVertex.label : activeCustomer.getAddressLabel();
        String now = LocalDateTime.now().format(TIME_FMT);

        for (int i = 0; i < restOrder.size(); i++) {
            String rid = restOrder.get(i);
            Restaurant rest = restaurantMap.get(rid);
            SinglyLinkedList<CartItem> bucket = groupedByRest.get(rid);
            if (rest == null || bucket == null || bucket.isEmpty()) continue;

            SinglyLinkedList<OrderItem> orderItems = new SinglyLinkedList<>();
            double subtotal = 0;
            int maxPrep = 0;
            SinglyLinkedList.Node<CartItem> bNode = bucket.getHead();
            while (bNode != null) {
                CartItem ci = bNode.data;
                FoodItem f = ci.getFoodItem();
                orderItems.addLast(new OrderItem(f.getId(), f.getName(), f.getPrice(), ci.getQuantity()));
                subtotal += ci.getSubtotal();
                if (f.getPrepMinutes() > maxPrep) {
                    maxPrep = f.getPrepMinutes();
                }
                bNode = bNode.next;
            }

            WeightedGraph.ShortestPathResult route = cityGraph.findShortestPath(
                    rest.getDeliveryNodeId(), destinationNodeId);

            int eta = maxPrep + (route.reachable ? route.estimatedMinutes : 20);
            double dist = route.reachable ? route.totalDistanceKm : 0.0;
            String routeText = formatRouteSummary(route);
            int score = urgent ? 100 : (activeCustomer.isVip() ? 50 : 10);
            double priorityFee = urgent ? URGENT_PRIORITY_FEE : 0.0;

            String orderId = "ORD-" + (nextOrderNum++);
            Order order = new Order(orderId, activeCustomer.getId(), activeCustomer.getName(),
                    rest.getId(), rest.getName(),
                    rest.getDeliveryNodeId(), destinationNodeId, destLabel,
                    orderItems, urgent, score, orderSequence++, now, OrderStatus.PLACED,
                    subtotal, BASE_DELIVERY_FEE, priorityFee, eta, dist, routeText);

            orderByIdMap.put(orderId, order);
            allOrders.add(order);
            activeCustomer.getOrderHistory().addLast(order);
            kitchenFifoQueue.enqueue(order);
            dispatchPriorityQueue.insert(order);
            placedOrders.add(order);
        }

        clearCart();
        return placedOrders;
    }

    public Order findOrderById(String orderId) {
        if (orderId == null) return null;
        return orderByIdMap.get(orderId.trim().toUpperCase());
    }

    public boolean cancelOrder(String orderId) {
        Order order = findOrderById(orderId);
        if (order == null) return false;
        if (order.getStatus() != OrderStatus.PLACED && order.getStatus() != OrderStatus.CONFIRMED) {
            return false;
        }
        order.setStatus(OrderStatus.CANCELLED);
        kitchenFifoQueue.removeIf(o -> o.getOrderId().equals(orderId));
        dispatchPriorityQueue.removeIf(o -> o.getOrderId().equals(orderId));
        return true;
    }

    public String reorderToCart(Order pastOrder) {
        if (pastOrder == null) return "Order not found.";
        clearCart();
        SinglyLinkedList.Node<OrderItem> curr = pastOrder.getItems().getHead();
        int added = 0;
        while (curr != null) {
            FoodItem f = foodItemMap.get(curr.data.getFoodItemId());
            if (f != null && f.isAvailable()) {
                addToCart(f, curr.data.getQuantity());
                added++;
            }
            curr = curr.next;
        }
        if (added == 0) {
            return "None of the items from " + pastOrder.getOrderId() + " are currently available.";
        }
        return null;
    }

    /**
     * Admin: Dispatches the single highest-priority active order from the Max-Heap Priority Queue.
     */
    public Order dispatchHighestPriorityOrder() {
        while (!dispatchPriorityQueue.isEmpty()) {
            Order top = dispatchPriorityQueue.extractTop();
            if (top.getStatus().isTerminal()) {
                continue;
            }
            kitchenFifoQueue.removeIf(o -> o.getOrderId().equals(top.getOrderId()));
            if (top.getStatus() == OrderStatus.PLACED || top.getStatus() == OrderStatus.CONFIRMED
                    || top.getStatus() == OrderStatus.PREPARING) {
                top.setStatus(OrderStatus.OUT_FOR_DELIVERY);
            }
            if ("Pending Dispatch".equals(top.getAssignedRider())
                    || "Kitchen Active".equals(top.getAssignedRider())) {
                top.setAssignedRider(assignNextRider());
            }
            recomputeOrderRoute(top);
            return top;
        }
        return null;
    }

    /**
     * Admin: Processes the oldest order from the Standard FIFO Kitchen Queue.
     */
    public Order processNextFifoOrder() {
        while (!kitchenFifoQueue.isEmpty()) {
            Order front = kitchenFifoQueue.dequeue();
            if (front.getStatus().isTerminal()) {
                continue;
            }
            if (front.getStatus() == OrderStatus.PLACED) {
                front.setStatus(OrderStatus.CONFIRMED);
            } else if (front.getStatus() == OrderStatus.CONFIRMED) {
                front.setStatus(OrderStatus.PREPARING);
                front.setAssignedRider("Kitchen Active");
            }
            return front;
        }
        return null;
    }

    public boolean advanceOrderStatus(String orderId) {
        Order order = findOrderById(orderId);
        if (order == null || order.getStatus().isTerminal()) {
            return false;
        }
        OrderStatus next = order.getStatus().nextActiveStatus();
        order.setStatus(next);
        if (next == OrderStatus.PREPARING || next == OrderStatus.OUT_FOR_DELIVERY
                || next == OrderStatus.DELIVERED) {
            kitchenFifoQueue.removeIf(o -> o.getOrderId().equals(orderId));
        }
        if (next == OrderStatus.PREPARING && "Pending Dispatch".equals(order.getAssignedRider())) {
            order.setAssignedRider("Kitchen Active");
        }
        if (next == OrderStatus.OUT_FOR_DELIVERY &&
                ("Pending Dispatch".equals(order.getAssignedRider())
                        || "Kitchen Active".equals(order.getAssignedRider()))) {
            order.setAssignedRider(assignNextRider());
        }
        if (next == OrderStatus.DELIVERED) {
            dispatchPriorityQueue.removeIf(o -> o.getOrderId().equals(orderId));
        }
        return true;
    }

    public boolean escalateOrderToUrgent(String orderId) {
        Order order = findOrderById(orderId);
        if (order == null || order.getStatus().isTerminal() || order.isUrgent()) {
            return false;
        }
        order.escalateToUrgent(URGENT_PRIORITY_FEE);
        // Re-heapify the Priority Queue so the escalated order floats up in O(n) / O(log n)
        dispatchPriorityQueue.rebuildHeap();
        return true;
    }

    public void recomputeOrderRoute(Order order) {
        if (order == null) return;
        WeightedGraph.ShortestPathResult route = cityGraph.findShortestPath(
                order.getOriginNodeId(), order.getDestinationNodeId());
        if (route.reachable) {
            order.setRouteDistanceKm(route.totalDistanceKm);
            order.setEstimatedMinutes(12 + route.estimatedMinutes);
            order.setRouteSummary(formatRouteSummary(route));
        } else {
            order.setRouteSummary("BLOCKED - Alternate path needed");
        }
    }

    public void recomputeAllActiveRoutes() {
        for (int i = 0; i < allOrders.size(); i++) {
            Order o = allOrders.get(i);
            if (!o.getStatus().isTerminal()) {
                recomputeOrderRoute(o);
            }
        }
    }

    // =========================================================================
    // Admin Menu Management (SinglyLinkedList + HashMap + Trie + BST + UndoStack)
    // =========================================================================

    public FoodItem addMenuItem(String restaurantId, String name, String category,
                                String description, double price, int prepMinutes,
                                double rating, boolean available, String badgeTag) {
        Restaurant r = restaurantMap.get(restaurantId);
        if (r == null) return null;
        String id = "F-" + (nextFoodNum++);
        FoodItem item = new FoodItem(id, r.getId(), r.getName(), name.trim(), category.trim(),
                description.trim(), price, prepMinutes, rating, available,
                badgeTag == null || badgeTag.trim().isEmpty() ? "New" : badgeTag.trim());
        r.getMenu().addLast(item);
        foodItemMap.put(id, item);
        adminUndoStack.push(new UndoAction(UndoAction.ActionType.MENU_ADD,
                "Added menu item " + item.getName(), item.copy(), 0));
        rebuildSearchAndTreeIndices();
        return item;
    }

    public boolean updateMenuItem(String foodId, String name, String category,
                                  String description, double price, int prepMinutes,
                                  double rating, boolean available, String badgeTag) {
        FoodItem item = foodItemMap.get(foodId);
        if (item == null) return false;
        adminUndoStack.push(new UndoAction(UndoAction.ActionType.MENU_EDIT,
                "Edited " + item.getName(), item.copy(), 0));
        item.setName(name.trim());
        item.setCategory(category.trim());
        item.setDescription(description.trim());
        item.setPrice(price);
        item.setPrepMinutes(prepMinutes);
        item.setRating(rating);
        item.setAvailable(available);
        item.setBadgeTag(badgeTag == null ? "" : badgeTag.trim());
        rebuildSearchAndTreeIndices();
        return true;
    }

    public boolean deleteMenuItem(String foodId) {
        FoodItem item = foodItemMap.get(foodId);
        if (item == null) return false;
        Restaurant r = restaurantMap.get(item.getRestaurantId());
        if (r == null) return false;
        adminUndoStack.push(new UndoAction(UndoAction.ActionType.MENU_DELETE,
                "Deleted " + item.getName(), item.copy(), 0));
        r.getMenu().removeIf(f -> f.getId().equals(foodId));
        foodItemMap.remove(foodId);
        rebuildSearchAndTreeIndices();
        return true;
    }

    public String undoLastAdminMenuAction() {
        if (adminUndoStack.isEmpty()) {
            return null;
        }
        UndoAction action = adminUndoStack.pop();
        FoodItem snap = action.getFoodSnapshot();
        Restaurant r = restaurantMap.get(snap.getRestaurantId());
        if (r == null) return null;

        switch (action.getType()) {
            case MENU_ADD:
                r.getMenu().removeIf(f -> f.getId().equals(snap.getId()));
                foodItemMap.remove(snap.getId());
                break;
            case MENU_DELETE:
                r.getMenu().addLast(snap);
                foodItemMap.put(snap.getId(), snap);
                break;
            case MENU_EDIT:
                FoodItem current = foodItemMap.get(snap.getId());
                if (current != null) {
                    current.setName(snap.getName());
                    current.setCategory(snap.getCategory());
                    current.setDescription(snap.getDescription());
                    current.setPrice(snap.getPrice());
                    current.setPrepMinutes(snap.getPrepMinutes());
                    current.setRating(snap.getRating());
                    current.setAvailable(snap.isAvailable());
                    current.setBadgeTag(snap.getBadgeTag());
                }
                break;
            default:
                break;
        }
        rebuildSearchAndTreeIndices();
        return "Undid: " + action.getSummary();
    }

    // =========================================================================
    // Helpers & Accessors for Views & DSA Inspector
    // =========================================================================

    private String assignNextRider() {
        String rider = riderPool.get(riderRoundRobin % riderPool.size());
        riderRoundRobin++;
        return rider;
    }

    public String formatRouteSummary(WeightedGraph.ShortestPathResult route) {
        if (route == null || !route.reachable || route.path.isEmpty()) {
            return "Route Unavailable";
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < route.path.size(); i++) {
            if (i > 0) sb.append(" -> ");
            sb.append(route.path.get(i).label);
        }
        return sb.toString();
    }

    public double getTotalRevenue() {
        double sum = 0;
        for (int i = 0; i < allOrders.size(); i++) {
            Order o = allOrders.get(i);
            if (o.getStatus() != OrderStatus.CANCELLED) {
                sum += o.getTotalAmount();
            }
        }
        return sum;
    }

    public int getActiveOrderCount() {
        int count = 0;
        for (int i = 0; i < allOrders.size(); i++) {
            if (!allOrders.get(i).getStatus().isTerminal()) {
                count++;
            }
        }
        return count;
    }

    public int getUrgentActiveOrderCount() {
        int count = 0;
        for (int i = 0; i < allOrders.size(); i++) {
            Order o = allOrders.get(i);
            if (!o.getStatus().isTerminal() && o.isUrgent()) {
                count++;
            }
        }
        return count;
    }

    public CustomArrayList<Customer> getCustomers() { return customerList; }
    public CustomArrayList<Order> getAllOrders() { return allOrders; }
    public CustomQueue<Order> getKitchenFifoQueue() { return kitchenFifoQueue; }
    public CustomPriorityQueue<Order> getDispatchPriorityQueue() { return dispatchPriorityQueue; }
    public CustomStack<UndoAction> getCartUndoStack() { return cartUndoStack; }
    public CustomStack<UndoAction> getAdminUndoStack() { return adminUndoStack; }
    public CustomHashMap<String, Customer> getCustomerByIdMap() { return customerByIdMap; }
    public CustomHashMap<String, Order> getOrderByIdMap() { return orderByIdMap; }
    public Trie<String> getSearchTrie() { return searchTrie; }
    public BinarySearchTree<FoodItem> getPriceBst() { return priceBst; }
    public WeightedGraph getCityGraph() { return cityGraph; }
}
