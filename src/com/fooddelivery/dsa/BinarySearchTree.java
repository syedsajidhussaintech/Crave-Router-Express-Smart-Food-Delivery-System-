package com.fooddelivery.dsa;

/**
 * Manually implemented Binary Search Tree (BST).
 * Used to index food items by comparator (e.g., Price or Name) for O(log n) average insertion,
 * sorted In-Order traversal, and price-range filtering.
 */
public class BinarySearchTree<T> {
    private static class Node<T> {
        T data;
        Node<T> left;
        Node<T> right;

        Node(T data) {
            this.data = data;
        }
    }

    private Node<T> root;
    private int size;
    private final CustomComparator<T> comparator;

    public BinarySearchTree(CustomComparator<T> comparator) {
        this.comparator = comparator;
    }

    public void insert(T item) {
        root = insertRec(root, item);
        size++;
    }

    private Node<T> insertRec(Node<T> node, T item) {
        if (node == null) {
            return new Node<>(item);
        }
        int cmp = comparator.compare(item, node.data);
        if (cmp < 0) {
            node.left = insertRec(node.left, item);
        } else {
            // Tie-breaks go right so duplicate keys (e.g. equal prices) are preserved
            node.right = insertRec(node.right, item);
        }
        return node;
    }

    public CustomArrayList<T> inOrderTraversal() {
        CustomArrayList<T> result = new CustomArrayList<>(Math.max(size, 4));
        inOrderRec(root, result);
        return result;
    }

    private void inOrderRec(Node<T> node, CustomArrayList<T> out) {
        if (node == null) {
            return;
        }
        inOrderRec(node.left, out);
        out.add(node.data);
        inOrderRec(node.right, out);
    }

    /**
     * Collects items in [lowProbe, highProbe] inclusive according to the BST comparator,
     * pruning branches outside the range.
     */
    public CustomArrayList<T> rangeSearch(T lowProbe, T highProbe) {
        CustomArrayList<T> result = new CustomArrayList<>();
        rangeRec(root, lowProbe, highProbe, result);
        return result;
    }

    private void rangeRec(Node<T> node, T low, T high, CustomArrayList<T> out) {
        if (node == null) {
            return;
        }
        int cmpLow = comparator.compare(node.data, low);
        int cmpHigh = comparator.compare(node.data, high);

        if (cmpLow > 0) {
            rangeRec(node.left, low, high, out);
        }
        if (cmpLow >= 0 && cmpHigh <= 0) {
            out.add(node.data);
        }
        if (cmpHigh < 0) {
            rangeRec(node.right, low, high, out);
        }
    }

    public int height() {
        return heightRec(root);
    }

    private int heightRec(Node<T> node) {
        if (node == null) {
            return 0;
        }
        int lh = heightRec(node.left);
        int rh = heightRec(node.right);
        return 1 + (lh > rh ? lh : rh);
    }

    public int size() {
        return size;
    }

    public void clear() {
        root = null;
        size = 0;
    }
}
