package com.fooddelivery.test;

import com.fooddelivery.dsa.*;
import com.fooddelivery.model.Customer;
import com.fooddelivery.model.FoodItem;
import com.fooddelivery.model.Order;
import com.fooddelivery.model.OrderStatus;
import com.fooddelivery.service.FoodDeliverySystem;

/**
 * Automated verification suite testing every manually implemented Data Structure,
 * Algorithm, and end-to-end FoodDeliverySystem workflow without JUnit dependencies.
 */
public final class DsaTestSuite {
    public static class TestReport {
        public final int passed;
        public final int failed;
        public final String summary;

        public TestReport(int passed, int failed, String summary) {
            this.passed = passed;
            this.failed = failed;
            this.summary = summary;
        }
    }

    private DsaTestSuite() {
    }

    public static void main(String[] args) {
        TestReport report = runAll();
        System.out.println(report.summary);
        if (report.failed > 0) {
            System.exit(1);
        }
    }

    public static TestReport runAll() {
        StringBuilder log = new StringBuilder();
        int passed = 0;
        int failed = 0;

        try {
            testCustomArrayList();
            log.append("[PASS] CustomArrayList dynamic resize, insert, remove, filter\n");
            passed++;
        } catch (Throwable t) {
            log.append("[FAIL] CustomArrayList: ").append(t.getMessage()).append("\n");
            failed++;
        }

        try {
            testSinglyAndDoublyLinkedLists();
            log.append("[PASS] SinglyLinkedList & DoublyLinkedList forward/reverse traversal + unlink\n");
            passed++;
        } catch (Throwable t) {
            log.append("[FAIL] LinkedLists: ").append(t.getMessage()).append("\n");
            failed++;
        }

        try {
            testStackAndQueue();
            log.append("[PASS] CustomStack (LIFO) & CustomQueue (FIFO) ordering\n");
            passed++;
        } catch (Throwable t) {
            log.append("[FAIL] Stack/Queue: ").append(t.getMessage()).append("\n");
            failed++;
        }

        try {
            testPriorityQueueHeap();
            log.append("[PASS] CustomPriorityQueue Max-Heap insert, extractTop, rebuildHeap\n");
            passed++;
        } catch (Throwable t) {
            log.append("[FAIL] CustomPriorityQueue: ").append(t.getMessage()).append("\n");
            failed++;
        }

        try {
            testCustomHashMap();
            log.append("[PASS] CustomHashMap separate chaining, collision handling & rehashing\n");
            passed++;
        } catch (Throwable t) {
            log.append("[FAIL] CustomHashMap: ").append(t.getMessage()).append("\n");
            failed++;
        }

        try {
            testTrieAndBst();
            log.append("[PASS] Trie prefix autocomplete & BinarySearchTree in-order + rangeSearch\n");
            passed++;
        } catch (Throwable t) {
            log.append("[FAIL] Trie/BST: ").append(t.getMessage()).append("\n");
            failed++;
        }

        try {
            testSortingAndBinarySearch();
            log.append("[PASS] MergeSort, QuickSort & BinarySearch correctness\n");
            passed++;
        } catch (Throwable t) {
            log.append("[FAIL] SortAndSearch: ").append(t.getMessage()).append("\n");
            failed++;
        }

        try {
            testDijkstraGraphRouting();
            log.append("[PASS] WeightedGraph Dijkstra shortest path & dynamic road-block rerouting\n");
            passed++;
        } catch (Throwable t) {
            log.append("[FAIL] WeightedGraph/Dijkstra: ").append(t.getMessage()).append("\n");
            failed++;
        }

        try {
            testEndToEndSystemFlow();
            log.append("[PASS] FoodDeliverySystem end-to-end cart, undo stack, urgent dispatch & history\n");
            passed++;
        } catch (Throwable t) {
            log.append("[FAIL] EndToEndSystem: ").append(t.getMessage()).append("\n");
            failed++;
        }

        log.append(String.format("\nSummary: %d/%d test suites passed.", passed, passed + failed));
        return new TestReport(passed, failed, log.toString());
    }

    private static void check(boolean cond, String msg) {
        if (!cond) {
            throw new AssertionError(msg);
        }
    }

    private static void testCustomArrayList() {
        CustomArrayList<Integer> list = new CustomArrayList<>(2);
        for (int i = 0; i < 30; i++) {
            list.add(i);
        }
        check(list.size() == 30, "Expected size 30");
        list.add(0, 999);
        check(list.get(0) == 999 && list.get(1) == 0, "Insert at 0 failed");
        list.removeAt(0);
        check(list.get(0) == 0 && list.size() == 30, "Remove at 0 failed");
        CustomArrayList<Integer> evens = list.filter(x -> x % 2 == 0);
        check(evens.size() == 15, "Filter expected 15 evens");
    }

    private static void testSinglyAndDoublyLinkedLists() {
        SinglyLinkedList<String> sll = new SinglyLinkedList<>();
        sll.addLast("A");
        sll.addLast("B");
        sll.addFirst("START");
        check(sll.size() == 3, "SLL size mismatch");
        check("START".equals(sll.removeFirst()), "SLL removeFirst mismatch");
        check(sll.removeIf(s -> "B".equals(s)), "SLL removeIf failed");
        check(sll.size() == 1 && "A".equals(sll.getHead().data), "SLL remaining mismatch");

        DoublyLinkedList<Integer> dll = new DoublyLinkedList<>();
        dll.addLast(10);
        dll.addLast(20);
        dll.addLast(30);
        CustomArrayList<Integer> fwd = dll.toForwardList();
        CustomArrayList<Integer> rev = dll.toReverseList();
        check(fwd.get(0) == 10 && fwd.get(2) == 30, "DLL forward order mismatch");
        check(rev.get(0) == 30 && rev.get(2) == 10, "DLL reverse order mismatch");
        dll.removeIf(x -> x == 20);
        check(dll.size() == 2 && dll.toReverseList().get(1) == 10, "DLL unlink failed");
    }

    private static void testStackAndQueue() {
        CustomStack<String> stack = new CustomStack<>();
        stack.push("First");
        stack.push("Second");
        check("Second".equals(stack.peek()), "Stack peek mismatch");
        check("Second".equals(stack.pop()) && "First".equals(stack.pop()), "Stack LIFO mismatch");
        check(stack.isEmpty(), "Stack should be empty");

        CustomQueue<String> queue = new CustomQueue<>();
        queue.enqueue("Order1");
        queue.enqueue("Order2");
        queue.enqueue("Order3");
        queue.removeIf(s -> "Order2".equals(s));
        check("Order1".equals(queue.dequeue()) && "Order3".equals(queue.dequeue()), "Queue FIFO mismatch");
    }

    private static void testPriorityQueueHeap() {
        CustomPriorityQueue<Integer> maxHeap = new CustomPriorityQueue<>((a, b) -> Integer.compare(b, a));
        maxHeap.insert(10);
        maxHeap.insert(100);
        maxHeap.insert(50);
        maxHeap.insert(75);
        check(maxHeap.extractTop() == 100, "Max-Heap extract 1 failed");
        check(maxHeap.extractTop() == 75, "Max-Heap extract 2 failed");
        check(maxHeap.extractTop() == 50, "Max-Heap extract 3 failed");
        check(maxHeap.extractTop() == 10, "Max-Heap extract 4 failed");
    }

    private static void testCustomHashMap() {
        CustomHashMap<String, Integer> map = new CustomHashMap<>(4);
        for (int i = 0; i < 40; i++) {
            map.put("KEY-" + i, i * 10);
        }
        check(map.size() == 40, "HashMap size mismatch after rehash");
        check(map.get("KEY-27") == 270, "HashMap lookup failed");
        map.put("KEY-27", 999);
        check(map.get("KEY-27") == 999, "HashMap overwrite failed");
        map.remove("KEY-27");
        check(!map.containsKey("KEY-27") && map.size() == 39, "HashMap remove failed");
    }

    private static void testTrieAndBst() {
        Trie<String> trie = new Trie<>();
        trie.insert("Biryani", "F1");
        trie.insert("Burrata Pizza", "F2");
        trie.insert("Burger Smash", "F3");
        CustomArrayList<String> hits = trie.searchPrefix("bu", 10);
        check(hits.size() == 2, "Trie prefix 'bu' expected 2 matches");

        BinarySearchTree<Integer> bst = new BinarySearchTree<>(Integer::compare);
        bst.insert(500);
        bst.insert(200);
        bst.insert(800);
        bst.insert(350);
        CustomArrayList<Integer> sorted = bst.inOrderTraversal();
        check(sorted.get(0) == 200 && sorted.get(3) == 800, "BST in-order failed");
        CustomArrayList<Integer> range = bst.rangeSearch(250, 600);
        check(range.size() == 2, "BST rangeSearch expected 2 items (350, 500)");
    }

    private static void testSortingAndBinarySearch() {
        CustomArrayList<Integer> a = new CustomArrayList<>();
        a.add(42); a.add(7); a.add(19); a.add(3); a.add(88); a.add(19);
        SortAndSearch.mergeSort(a, Integer::compare);
        check(a.get(0) == 3 && a.get(5) == 88, "MergeSort failed");

        CustomArrayList<Integer> b = new CustomArrayList<>();
        b.add(42); b.add(7); b.add(19); b.add(3); b.add(88);
        SortAndSearch.quickSort(b, Integer::compare);
        check(b.get(0) == 3 && b.get(4) == 88, "QuickSort failed");

        int idx = SortAndSearch.binarySearch(b, 19, Integer::compare);
        check(idx == 2, "BinarySearch expected index 2, got " + idx);
        check(SortAndSearch.binarySearch(b, 999, Integer::compare) == -1, "BinarySearch miss failed");
    }

    private static void testDijkstraGraphRouting() {
        WeightedGraph g = new WeightedGraph();
        g.addVertex(new WeightedGraph.Vertex("A", "Start", "RESTAURANT", 0, 0));
        g.addVertex(new WeightedGraph.Vertex("B", "Mid", "HUB", 0.5, 0));
        g.addVertex(new WeightedGraph.Vertex("C", "Detour", "HUB", 0.5, 0.5));
        g.addVertex(new WeightedGraph.Vertex("D", "End", "ZONE", 1, 0));

        g.addUndirectedEdge("A", "B", 2.0, 5);
        g.addUndirectedEdge("B", "D", 2.0, 5); // Direct = 4.0 km
        g.addUndirectedEdge("A", "C", 3.0, 8);
        g.addUndirectedEdge("C", "D", 3.5, 9); // Alternate = 6.5 km

        WeightedGraph.ShortestPathResult r1 = g.findShortestPath("A", "D");
        check(r1.reachable && Math.abs(r1.totalDistanceKm - 4.0) < 0.001, "Dijkstra direct path failed");

        // Block A-B and confirm Dijkstra dynamically routes A -> C -> D (6.5 km)
        g.setEdgeBlocked("A", "B", true);
        WeightedGraph.ShortestPathResult r2 = g.findShortestPath("A", "D");
        check(r2.reachable && Math.abs(r2.totalDistanceKm - 6.5) < 0.001, "Dijkstra reroute failed");
    }

    private static void testEndToEndSystemFlow() {
        FoodDeliverySystem sys = new FoodDeliverySystem();
        // Verify .env Admin password auth & separation
        check(!sys.authenticateAdmin("wrong-pass"), "Admin auth accepted invalid password");
        check(sys.authenticateAdmin(com.fooddelivery.service.EnvConfig.getAdminPassword()), "Admin .env password auth failed");

        // Verify per-customer password auth & custom registration
        check(sys.authenticateCustomer("bilal@mail.com", "wrong") == null, "Customer auth accepted wrong password");
        Customer cust = sys.authenticateCustomer("bilal@mail.com", "bilal123");
        check(cust != null, "Seed customer password authentication failed");

        Customer customUser = sys.addCustomer("Hamza Ali", "hamza@mail.com", "0300-1112233",
                "mySecret99", "Z_JOHAR", "Johar Block C", false, "");
        check(sys.authenticateCustomer("hamza@mail.com", "mySecret99") == customUser,
                "Newly registered user password login failed");

        sys.setActiveCustomer(cust);

        FoodItem burger = sys.binarySearchFoodById("F-105");
        check(burger != null, "BinarySearch food item F-105 failed");
        check(sys.addToCart(burger, 2) == null, "Add to cart failed");
        check(sys.getCart().size() == 1, "Cart size should be 1");

        // Undo cart add
        String undoMsg = sys.undoLastCartAction();
        check(undoMsg != null && sys.getCart().isEmpty(), "Cart undo stack failed");

        // Re-add multiple items from DIFFERENT restaurants and place Urgent order
        FoodItem pizza = sys.binarySearchFoodById("F-109");
        check(pizza != null, "BinarySearch food item F-109 failed");
        check(sys.addToCart(burger, 2) == null, "Add burger to cart failed");
        check(sys.addToCart(pizza, 1) == null, "Add item from second restaurant failed");
        check(sys.getCart().size() == 2 && sys.getCartTotalQuantity() == 3, "Multi-item cart count mismatch");
        check(sys.getCartDistinctRestaurants().size() == 2, "Distinct restaurant count expected 2");

        CustomArrayList<Order> placedOrders = sys.placeOrdersFromCart("Z_DHA", true);
        check(placedOrders.size() == 2, "Expected 2 coordinated restaurant orders");
        Order urgentOrder = placedOrders.get(0);
        check(urgentOrder != null && urgentOrder.isUrgent(), "Place urgent order failed");
        check(sys.findOrderById(urgentOrder.getOrderId()) == urgentOrder, "Order HashMap lookup failed");

        // Dispatch highest priority -> must pick an Urgent order
        Order dispatched = sys.dispatchHighestPriorityOrder();
        check(dispatched != null && dispatched.isUrgent(), "Max-Heap dispatch did not prioritize Urgent order");
        check(dispatched.getStatus() == OrderStatus.OUT_FOR_DELIVERY, "Dispatched status update failed");
    }
}
