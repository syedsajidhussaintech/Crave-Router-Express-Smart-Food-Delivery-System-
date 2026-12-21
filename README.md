# CraveRoute Express — Online Food Ordering and Delivery Management System (JavaFX)

A complete JavaFX desktop application for **Online Food Ordering and Delivery Management**, built with **100% manually implemented Data Structures and Algorithms** (no `java.util` collections used for core data storage, queues, maps, trees, sorting, or graph routing).

## Separate Portals & Authentication

- **Admin Console** (`.env` password protected):
  - Configured via `ADMIN_PASSWORD` in [`.env`](.env) (default: `admin123`).
  - Strictly separated from Customer ordering — unlocks Order Dispatch, Menu Management, Customer Records, and Routes & DSA Lab.
- **Customer Portal** (Per-User Accounts):
  - Customers sign in with their own email & SHA-256 hashed password or register a brand-new account on the **Create Account** tab.
  - Seeded demo accounts:
    - `ayesha@mail.com` / `ayesha123` (VIP)
    - `bilal@mail.com` / `bilal123`
    - `sara@mail.com` / `sara123`

## Manual Data Structures & Algorithms Mapping

| DSA Concept | Class | Integrated Feature |
|---|---|---|
| Dynamic Array | `CustomArrayList<T>` | Core collection across restaurants, orders, customers, and UI adapters |
| Singly Linked List | `SinglyLinkedList<T>` | Restaurant menus (`Restaurant.menu`), itemized order items, & shopping cart |
| Doubly Linked List | `DoublyLinkedList<T>` | Bidirectional Customer Order History (Newest-First & Oldest-First traversal) |
| Stack (LIFO) | `CustomStack<T>` | Cart Undo (`cartUndoStack`), Admin Menu Undo (`adminUndoStack`), Dijkstra path reversal |
| Queue (FIFO) | `CustomQueue<T>` | Standard kitchen order intake queue (`kitchenFifoQueue`) |
| Binary Max-Heap Priority Queue | `CustomPriorityQueue<T>` | Urgent & VIP delivery prioritization (`dispatchPriorityQueue`) + Dijkstra min-heap |
| Hash Table (Separate Chaining) | `CustomHashMap<K, V>` | $O(1)$ Customer lookup (by ID & Email), Order tracking lookup, Restaurant & Food maps |
| Trie (Prefix Tree) | `Trie<T>` | Real-time autocomplete suggestions for restaurant names, cuisines, & dishes |
| Binary Search Tree (BST) | `BinarySearchTree<T>` | Sorted food catalog traversal (In-Order) & price-range filtering (`rangeSearch`) |
| Merge Sort, Quick Sort, Binary Search | `SortAndSearch` | Menu sorting by Price/Rating/Prep Time & $O(\log n)$ Food ID lookup |
| Weighted Graph + Dijkstra | `WeightedGraph` | City road network shortest path calculation, ETA estimation & traffic road-block rerouting |

## How to Build & Run (PowerShell)

```powershell
cd s:\food_delivery; cmd /c run.bat
```

Run Automated DSA Verification Suite:
```powershell
cd s:\food_delivery; cmd /c build.bat; & "C:\Program Files\Java\jdk1.8.0_231\bin\java.exe" -cp out com.fooddelivery.test.DsaTestSuite
```
