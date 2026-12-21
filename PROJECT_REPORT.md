# CraveRoute Express — Online Food Ordering and Delivery Management System

**Detailed Technical & DSA Project Report**  
**Technology Stack:** Java 8 (`jdk1.8.0_231`) + JavaFX 8 + Custom CSS  
**Core Constraint Met:** All Data Structures and Algorithms (DSA) are manually implemented from scratch inside `com.fooddelivery.dsa` with **zero `java.util` collection dependencies** (`ArrayList`, `LinkedList`, `HashMap`, `PriorityQueue`, `Stack`, `Queue`, `TreeMap`, `Collections.sort` are not used in core logic).

---

## 1. Problem Statement Alignment

Every requirement from the project problem statement is implemented and verified end-to-end:

| Problem Statement Requirement | Implemented Solution |
|---|---|
| **Browse food items** | Responsive JavaFX food catalog (`CustomerBrowseView`) with category filter chips, restaurant cards, availability toggle, BST price-ceiling slider, and MergeSort / QuickSort / BST In-Order sorting. |
| **Search for restaurants & dishes** | Real-time prefix autocomplete search powered by a manual `Trie<String>` indexing restaurant names, cuisines, dish names, and categories. |
| **Place orders (including multi-item & multi-restaurant)** | `SinglyLinkedList<CartItem>` shopping cart supporting multiple items across any combination of restaurants, inline quantity steppers, `CustomStack` Undo, delivery zone selection, and Standard vs Urgent checkout (`placeOrdersFromCart`). |
| **Track their orders** | $O(1)$ Order ID lookup via `CustomHashMap`, 5-stage visual progress stepper (`Placed` → `Confirmed` → `Preparing` → `Out for Delivery` → `Delivered`), rider assignment, and live Dijkstra route map (`CityMapPane`). |
| **Manage order history** | Per-customer `DoublyLinkedList<Order>` allowing bidirectional traversal (`Newest First` tail→head and `Oldest First` head→tail), one-click **Reorder to Cart**, and cancellation of `Placed`/`Confirmed` orders. |
| **Admin: Manage food items & menus** | Full Menu CRUD (`AdminMenuView`) updating `SinglyLinkedList<FoodItem>`, `CustomHashMap`, `Trie`, and `BinarySearchTree` indices, with $O(\log n)$ Binary Search by Food ID and `CustomStack` Undo. |
| **Admin: Process customer orders** | Dual-queue dispatch board (`AdminDashboardView`) separating Standard FIFO Kitchen Intake (`CustomQueue`) from Priority Dispatch (`CustomPriorityQueue`), plus single-click status progression and cancellation. |
| **Admin: Prioritize urgent deliveries** | Binary Max-Heap (`CustomPriorityQueue`) ordering Urgent (`100`) > VIP (`50`) > Normal (`10`) with sequence-number tie-breaking and live `rebuildHeap()` escalation. |
| **Admin: Maintain customer records** | `AdminCustomersView` with $O(1)$ `CustomHashMap` search by ID or Email, Add/Edit/Delete customer records, VIP membership toggle, per-user password management, and customer order history inspection. |
| **Organize delivery routes** | 12-node weighted `WeightedGraph` city network + Dijkstra's shortest path (`findShortestPath`), visual route rendering on JavaFX `Canvas`, step-by-step relaxation trace, and live roadblock simulation that dynamically reroutes active orders. |
| **Strict Portal Separation & Security** | Dedicated `AuthView` entry gate: Customers register/sign in with personal SHA-256 hashed passwords; Admin Console unlocks exclusively via single password (`ADMIN_PASSWORD`) stored in `.env`. |

---

## 2. System Architecture & File Inventory

### 2.1 High-Level Architecture

```mermaid
flowchart TD
    Auth["AuthView (Login & Sign Up Gate)"] -->|Customer Email + SHA-256 Pass| CustPortal["Customer Portal"]
    Auth -->|.env ADMIN_PASSWORD| AdminConsole["Admin Console"]

    CustPortal --> Browse["CustomerBrowseView (Catalog + Multi-Item Cart)"]
    CustPortal --> Track["CustomerOrdersView (O(1) Tracking + History)"]

    AdminConsole --> Dispatch["AdminDashboardView (Max-Heap + FIFO Dispatch)"]
    AdminConsole --> MenuMgr["AdminMenuView (Menu CRUD + Binary Search)"]
    AdminConsole --> CustMgr["AdminCustomersView (O(1) Customer Records)"]
    AdminConsole --> RoutesLab["RoutesAndDsaView (Dijkstra Map + DSA Inspector)"]

    Browse --> Engine["FoodDeliverySystem (Central Engine)"]
    Track --> Engine
    Dispatch --> Engine
    MenuMgr --> Engine
    CustMgr --> Engine
    RoutesLab --> Engine

    Engine --> DSA["Manual DSA Layer (com.fooddelivery.dsa)"]
    Engine --> Env[".env & EnvConfig"]
```

### 2.2 Complete Source & Resource Inventory (35 Files + Build/Config)

| Package / Path | Files | Responsibility |
|---|---|---|
| `com.fooddelivery.dsa` | `CustomArrayList.java`, `CustomComparator.java`, `CustomPredicate.java`, `SinglyLinkedList.java`, `DoublyLinkedList.java`, `CustomStack.java`, `CustomQueue.java`, `CustomPriorityQueue.java`, `CustomHashMap.java`, `Trie.java`, `BinarySearchTree.java`, `SortAndSearch.java`, `WeightedGraph.java` | All manually implemented data structures and algorithms (13 files). |
| `com.fooddelivery.model` | `CartItem.java`, `Customer.java`, `FoodItem.java`, `Order.java`, `OrderItem.java`, `OrderStatus.java`, `Restaurant.java`, `UndoAction.java` | Domain entities and order lifecycle state machine (8 files). |
| `com.fooddelivery.service` | `EnvConfig.java`, `FoodDeliverySystem.java` | `.env` configuration loader, SHA-256 hashing, seed data, and unified business/DSA orchestration (2 files). |
| `com.fooddelivery.ui` | `MainApp.java`, `AuthView.java`, `CustomerBrowseView.java`, `CustomerOrdersView.java`, `AdminDashboardView.java`, `AdminMenuView.java`, `AdminCustomersView.java`, `RoutesAndDsaView.java`, `CityMapPane.java`, `FxBridge.java` | JavaFX 8 desktop UI views, Canvas route visualizer, and thin `ObservableList` adapter (10 files). |
| `com.fooddelivery.test` | `DsaTestSuite.java` | Automated verification suite covering all DSA structures, routing, authentication, and end-to-end order flow (1 file). |
| `resources/com/fooddelivery/ui` | `styles.css` | Modern JavaFX 8 stylesheet (deep slate sidebar, coral-orange accents, cards, badges, and auth shell). |
| Project Root | `.env`, `build.bat`, `run.bat`, `README.md`, `PROJECT_REPORT.md` | Environment config, JDK 8 build/run scripts, and documentation. |

---

## 3. Authentication & Portal Separation

- **Admin Protection (`.env`)**:
  - [.env](file:///s:/food_delivery/.env) defines `ADMIN_PASSWORD=admin123`.
  - [EnvConfig.java](file:///s:/food_delivery/src/com/fooddelivery/service/EnvConfig.java) parses `.env` directly using `BufferedReader` (stripping optional quotes and ignoring `#` comments) and falls back cleanly if missing.
  - Admin Console (`Order Dispatch`, `Menu Management`, `Customer Records`, `Routes & DSA Lab`) cannot be entered without passing `system.authenticateAdmin(password)`.
- **Customer Per-User Accounts**:
  - [Customer.java](file:///s:/food_delivery/src/com/fooddelivery/model/Customer.java) stores a SHA-256 `passwordHash` generated via `EnvConfig.hashPassword(...)`.
  - Customers can sign in using their personal email & password (`system.authenticateCustomer(email, password)` using $O(1)$ `CustomHashMap` lookup) or create a brand-new account via **Create Account** in [AuthView.java](file:///s:/food_delivery/src/com/fooddelivery/ui/AuthView.java) with duplicate-email validation.
  - Seeded demo accounts for quick testing:
    - `ayesha@mail.com` / `ayesha123` (VIP)
    - `bilal@mail.com` / `bilal123`
    - `sara@mail.com` / `sara123`
- **Strict UI Isolation**:
  - Logged-in Customers only see `Browse & Order` and `Track & History` plus their own profile pill and **Sign Out**.
  - Logged-in Admins only see `Order Dispatch`, `Menu Management`, `Customer Records`, and `Routes & DSA Lab` plus a `.env Verified` badge and **Sign Out**.

---

## 4. Manual Data Structures & Algorithms — Technical Breakdown

### 4.1 `CustomArrayList<T>`
- **Implementation**: Object array `Object[] data` starting at capacity `16` (or custom initial capacity) that doubles capacity via manual array copy when full. Includes `add`, `add(index, item)`, `get`, `set`, `removeAt`, `remove`, `indexOf`, `filter(CustomPredicate<T>)`, and `copy()`.
- **System Usage**: Master lists of restaurants, customers, orders, graph vertices/edges, and `FxBridge` rendering.
- **Complexity**: Amortized $O(1)$ append, $O(1)$ indexed access, $O(n)$ arbitrary insert/delete/linear search.

### 4.2 `SinglyLinkedList<T>`
- **Implementation**: Linked `Node<T>(data, next)` with `head` and `tail` pointers supporting $O(1)$ `addFirst`, $O(1)$ `addLast`, $O(1)$ `removeFirst`, `removeIf(CustomPredicate<T>)`, and `findFirst`.
- **System Usage**:
  - Each `Restaurant` stores its menu in `SinglyLinkedList<FoodItem>`.
  - Active customer's shopping cart (`cart`) is a `SinglyLinkedList<CartItem>`.
  - Each `Order` stores its line items in `SinglyLinkedList<OrderItem>`.
- **Complexity**: $O(1)$ head/tail insertion, $O(n)$ search/predicate removal.

### 4.3 `DoublyLinkedList<T>`
- **Implementation**: Linked `Node<T>(data, prev, next)` with `head` and `tail` pointers and bidirectional traversal (`toForwardList()` from `head`, `toReverseList()` from `tail`), plus $O(1)$ node unlinking (`unlink`).
- **System Usage**: Each `Customer` maintains their personal `orderHistory` as a `DoublyLinkedList<Order>`, enabling instant toggling between **Newest First (Tail → Head)** and **Oldest First (Head → Tail)** in `CustomerOrdersView` and `AdminCustomersView`.
- **Complexity**: $O(1)$ append/prepend/unlink once node is located; $O(n)$ traversal.

### 4.4 `CustomStack<T>` (LIFO)
- **Implementation**: Linked-node top pointer (`push`, `pop`, `peek`, `toListTopFirst`).
- **System Usage**:
  1. `cartUndoStack`: Tracks `CART_ADD`, `CART_REMOVE`, and `CART_QTY_CHANGE` snapshots (`UndoAction`) so customers can undo cart changes step-by-step.
  2. `adminUndoStack`: Tracks `MENU_ADD`, `MENU_EDIT`, and `MENU_DELETE` snapshots (`UndoAction`) so admins can revert menu edits or restore deleted dishes.
  3. `WeightedGraph.findShortestPath`: Reverses predecessor parent pointers from destination back to origin in $O(V)$.
- **Complexity**: $O(1)$ `push`, `pop`, and `peek`.

### 4.5 `CustomQueue<T>` (FIFO)
- **Implementation**: Linked-node `front` and `rear` pointers supporting `enqueue`, `dequeue`, `peek`, and `removeIf`.
- **System Usage**: `kitchenFifoQueue` maintains standard arrival-order processing for incoming orders (`Placed` → `Confirmed` → `Preparing`).
- **Complexity**: $O(1)$ `enqueue` and `dequeue`.

### 4.6 `CustomPriorityQueue<T>` (Binary Heap)
- **Implementation**: Array-backed binary heap (`CustomArrayList<T>`) driven by `CustomComparator<T>`, with `siftUp`, `siftDown`, `insert`, `peek`, `extractTop`, `removeIf`, `rebuildHeap` (Floyd's $O(n)$ bottom-up heapify), `getRawHeapSnapshot`, and `toSortedList`.
- **System Usage**:
  1. `dispatchPriorityQueue`: Prioritizes `Order` objects by `priorityScore` descending (`Urgent = 100`, `VIP = 50`, `Normal = 10`) and earlier `sequenceNumber` ascending for tie-breaking. Calling **Escalate to Urgent** updates the score and invokes `rebuildHeap()`.
  2. `WeightedGraph.findShortestPath`: Used as the min-distance priority queue in Dijkstra's algorithm.
- **Complexity**: $O(\log n)$ `insert` and `extractTop`, $O(1)$ `peek`, $O(n)$ `rebuildHeap`.

### 4.7 `CustomHashMap<K, V>` (Separate Chaining)
- **Implementation**: Array of `Entry<K, V>` linked-list buckets with bit-spread hashing (`h ^ (h >>> 16)`), load-factor threshold `0.75`, automatic `2x` table rehashing, and live diagnostics (`getBucketCount()`, `getOccupiedBucketCount()`, `getMaxChainLength()`, `getLoadFactor()`).
- **System Usage**:
  - `customerByIdMap` & `customerByEmailMap`: $O(1)$ customer record lookup & login authentication.
  - `orderByIdMap`: $O(1)$ live order tracking by Order ID.
  - `restaurantMap` & `foodItemMap`: $O(1)$ catalog lookups.
  - `placeOrdersFromCart`: Groups multi-restaurant cart items into per-kitchen buckets in $O(k)$ time.
  - `WeightedGraph`: Vertex, adjacency list, distance, predecessor, and visited maps.
- **Complexity**: Average $O(1)$ `put`, `get`, `containsKey`, and `remove`; worst-case $O(n)$ if all keys collide.

### 4.8 `Trie<T>` (Prefix Tree)
- **Implementation**: Character-transition tree (`TrieNode` storing child nodes in `CustomArrayList` to cleanly support mixed case, spaces, and punctuation) with `insert`, `searchPrefix`, and `autocompleteKeys`.
- **System Usage**: `searchTrie` indexes all restaurant names, cuisines, food item names, and categories for real-time prefix autocomplete pills in `CustomerBrowseView` and live prefix probing in `RoutesAndDsaView`.
- **Complexity**: $O(L)$ insert/prefix walk where $L$ is the query/key length.

### 4.9 `BinarySearchTree<T>`
- **Implementation**: Linked binary tree (`left`, `right`) parameterized by `CustomComparator<T>`, supporting `insert` (ties placed right to preserve duplicate prices), `inOrderTraversal`, `rangeSearch(lowProbe, highProbe)` with branch pruning, and `height()`.
- **System Usage**:
  - `priceBst`: Sorted price catalog + price-ceiling/range queries.
  - `nameBst`: Alphabetical In-Order food traversal (`BST In-Order (Name A-Z)`).
- **Complexity**: Average $O(\log n)$ insert/range lookup, $O(n)$ In-Order traversal.

### 4.10 `SortAndSearch`
- **Merge Sort (`mergeSort`)**: Stable divide-and-conquer sort ($O(n \log n)$ worst-case) used for sorting food items by Price Low-High and Price High-Low, and pre-sorting for Binary Search.
- **Quick Sort (`quickSort`)**: In-place sort using median-of-three pivot selection (average $O(n \log n)$) used for Top Rated and Fastest Prep sorting.
- **Binary Search (`binarySearch`)**: Iterative $O(\log n)$ search used in `AdminMenuView` (`binarySearchFoodById`) to locate any Food ID in sorted catalog order.

### 4.11 `WeightedGraph` & Dijkstra's Shortest Path
- **Implementation**: Undirected weighted adjacency-list graph of `Vertex(id, label, type, x, y)` and `Edge(fromId, toId, distanceKm, baseMinutes, blocked)`.
- **Dijkstra Algorithm (`findShortestPath`)**:
  - Initializes distances via `CustomHashMap`, explores closest unvisited vertex via `CustomPriorityQueue`, skips edges where `edge.blocked == true`, records every relaxation step in `algorithmSteps`, and reconstructs the optimal route via `CustomStack`.
- **Dynamic Traffic / Roadblock Rerouting**: Blocking or unblocking any road segment in `RoutesAndDsaView` updates both edge directions in the adjacency list and automatically invokes `system.recomputeAllActiveRoutes()` so active orders reroute around closed roads.
- **Complexity**: $O((V + E) \log V)$ per route calculation.

---

## 5. Multi-Item & Multi-Restaurant Cart Workflow

Customers can add **multiple items and quantities** across **one or multiple restaurants** into the same cart:
1. Adding any dish pushes it onto `SinglyLinkedList<CartItem>` (or increments existing quantity) and records an `UndoAction` on `cartUndoStack`.
2. Food cards display an inline **`-  X in cart  +`** stepper once an item is in the cart, while the Cart Drawer shows each item's restaurant, `- / + / ✕` controls, distinct kitchen count, per-kitchen delivery fee (`Rs. 120 × kitchens`), optional Urgent surcharge (`Rs. 180 × kitchens`), and live Dijkstra routes from every kitchen to the selected delivery zone.
3. On checkout (`placeOrdersFromCart`), `FoodDeliverySystem` groups cart items by `restaurantId` using `CustomHashMap`, generates one `Order` per kitchen with its own optimal Dijkstra path and ETA, adds each order to the customer's `DoublyLinkedList`, `orderByIdMap`, `kitchenFifoQueue`, and `dispatchPriorityQueue`, and clears the cart.

---

## 6. Seeded City Network & Initial Dataset

- **City Graph (`12` Vertices, `21` Undirected Road Edges)**:
  - **4 Restaurant Nodes**: `R_SPICE` (Spice Route Kitchen), `R_SMASH` (SmashCraft Burgers), `R_NAPOLI` (Napoli Woodfire), `R_VELVET` (Velvet Crumb Bakery).
  - **3 Transit Hubs**: `H_CENTRAL` (Central Chowk Hub), `H_EAST` (East Boulevard), `H_SOUTH` (Canal Crossroad).
  - **5 Residential Zones**: `Z_MODEL` (Model Town), `Z_GULBERG` (Gulberg Heights), `Z_DHA` (DHA Phase 4), `Z_JOHAR` (Johar Block C), `Z_BAHRIA` (Lakeview Enclave).
- **Menu Catalog**: 14 seeded dishes across 4 restaurants (`Biryani & Desi`, `BBQ`, `Burgers`, `Pizza`, `Desserts`, `Beverages`).
- **Initial Orders**: 4 seeded orders (`ORD-1001` through `ORD-1004`) spanning `PLACED`, `CONFIRMED` (Urgent), `PREPARING`, and `DELIVERED`.

---

## 7. Verification & Test Results

Automated verification is implemented in [DsaTestSuite.java](file:///s:/food_delivery/src/com/fooddelivery/test/DsaTestSuite.java) and can also be triggered live inside the UI under **Routes & DSA Lab → Live DSA Inspector & Self-Test**.

Observed verification results after the final code edit:
- **Compilation (`build.bat` with `javac 1.8.0_231`)**: Exited with code `0` (`[OK] Build succeeded cleanly into out\`).
- **`DsaTestSuite` Execution**: **9 / 9 test suites passed**:
  1. `[PASS] CustomArrayList dynamic resize, insert, remove, filter`
  2. `[PASS] SinglyLinkedList & DoublyLinkedList forward/reverse traversal + unlink`
  3. `[PASS] CustomStack (LIFO) & CustomQueue (FIFO) ordering`
  4. `[PASS] CustomPriorityQueue Max-Heap insert, extractTop, rebuildHeap`
  5. `[PASS] CustomHashMap separate chaining, collision handling & rehashing`
  6. `[PASS] Trie prefix autocomplete & BinarySearchTree in-order + rangeSearch`
  7. `[PASS] MergeSort, QuickSort & BinarySearch correctness`
  8. `[PASS] WeightedGraph Dijkstra shortest path & dynamic road-block rerouting`
  9. `[PASS] FoodDeliverySystem end-to-end cart, undo stack, urgent dispatch & history` (covers `.env` Admin auth, per-user registration/login, multi-item & multi-restaurant cart splitting, and Max-Heap urgent dispatch)
- **JavaFX UI Startup Smoke Check (`MainApp`)**: Launched cleanly (`ALIVE=True`) with `STDERR_EMPTY` (zero CSS or JavaFX runtime errors).

---

## 8. Build & Execution Commands (Windows PowerShell)

**Build and Launch JavaFX Application:**
```powershell
cd s:\food_delivery; cmd /c run.bat
```

**Compile Only:**
```powershell 
cd s:\food_delivery; cmd /c build.bat
```

**Run Automated DSA & System Verification Suite:**
```powershell
cd s:\food_delivery; cmd /c build.bat; & "C:\Program Files\Java\jdk1.8.0_231\bin\java.exe" -cp out com.fooddelivery.test.DsaTestSuite
```
