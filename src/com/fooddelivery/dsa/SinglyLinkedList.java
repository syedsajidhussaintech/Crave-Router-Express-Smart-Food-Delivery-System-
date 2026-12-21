package com.fooddelivery.dsa;

/**
 * Manually implemented Singly Linked List.
 * Used for restaurant menus and shopping cart items where dynamic insertions/removals occur.
 */
public class SinglyLinkedList<T> {
    public static class Node<T> {
        public T data;
        public Node<T> next;

        Node(T data) {
            this.data = data;
        }
    }

    private Node<T> head;
    private Node<T> tail;
    private int size;

    public void addFirst(T data) {
        Node<T> node = new Node<>(data);
        if (head == null) {
            head = tail = node;
        } else {
            node.next = head;
            head = node;
        }
        size++;
    }

    public void addLast(T data) {
        Node<T> node = new Node<>(data);
        if (tail == null) {
            head = tail = node;
        } else {
            tail.next = node;
            tail = node;
        }
        size++;
    }

    public T removeFirst() {
        if (head == null) {
            return null;
        }
        T val = head.data;
        head = head.next;
        if (head == null) {
            tail = null;
        }
        size--;
        return val;
    }

    public boolean removeIf(CustomPredicate<T> predicate) {
        Node<T> prev = null;
        Node<T> curr = head;
        while (curr != null) {
            if (predicate.test(curr.data)) {
                if (prev == null) {
                    head = curr.next;
                    if (head == null) {
                        tail = null;
                    }
                } else {
                    prev.next = curr.next;
                    if (curr == tail) {
                        tail = prev;
                    }
                }
                size--;
                return true;
            }
            prev = curr;
            curr = curr.next;
        }
        return false;
    }

    public T findFirst(CustomPredicate<T> predicate) {
        Node<T> curr = head;
        while (curr != null) {
            if (predicate.test(curr.data)) {
                return curr.data;
            }
            curr = curr.next;
        }
        return null;
    }

    public CustomArrayList<T> toArrayList() {
        CustomArrayList<T> list = new CustomArrayList<>(Math.max(size, 4));
        Node<T> curr = head;
        while (curr != null) {
            list.add(curr.data);
            curr = curr.next;
        }
        return list;
    }

    public Node<T> getHead() {
        return head;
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
