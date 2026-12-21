package com.fooddelivery.dsa;

/**
 * Manually implemented Doubly Linked List.
 * Used for Order History so records can be traversed both newest-to-oldest (tail->head)
 * and oldest-to-newest (head->tail) with O(1) append and O(1) node unlinking.
 */
public class DoublyLinkedList<T> {
    public static class Node<T> {
        public T data;
        public Node<T> prev;
        public Node<T> next;

        Node(T data) {
            this.data = data;
        }
    }

    private Node<T> head;
    private Node<T> tail;
    private int size;

    public void addLast(T data) {
        Node<T> node = new Node<>(data);
        if (tail == null) {
            head = tail = node;
        } else {
            tail.next = node;
            node.prev = tail;
            tail = node;
        }
        size++;
    }

    public void addFirst(T data) {
        Node<T> node = new Node<>(data);
        if (head == null) {
            head = tail = node;
        } else {
            node.next = head;
            head.prev = node;
            head = node;
        }
        size++;
    }

    public boolean removeIf(CustomPredicate<T> predicate) {
        Node<T> curr = head;
        while (curr != null) {
            if (predicate.test(curr.data)) {
                unlink(curr);
                return true;
            }
            curr = curr.next;
        }
        return false;
    }

    private void unlink(Node<T> node) {
        if (node.prev != null) {
            node.prev.next = node.next;
        } else {
            head = node.next;
        }
        if (node.next != null) {
            node.next.prev = node.prev;
        } else {
            tail = node.prev;
        }
        node.prev = null;
        node.next = null;
        size--;
    }

    public CustomArrayList<T> toForwardList() {
        CustomArrayList<T> list = new CustomArrayList<>(Math.max(size, 4));
        Node<T> curr = head;
        while (curr != null) {
            list.add(curr.data);
            curr = curr.next;
        }
        return list;
    }

    public CustomArrayList<T> toReverseList() {
        CustomArrayList<T> list = new CustomArrayList<>(Math.max(size, 4));
        Node<T> curr = tail;
        while (curr != null) {
            list.add(curr.data);
            curr = curr.prev;
        }
        return list;
    }

    public Node<T> getHead() {
        return head;
    }

    public Node<T> getTail() {
        return tail;
    }

    public int size() {
        return size;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    public void clear() {
        head = null;
        tail = null;
        size = 0;
    }
}
