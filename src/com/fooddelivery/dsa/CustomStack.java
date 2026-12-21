package com.fooddelivery.dsa;

/**
 * Manually implemented LIFO Stack backed by linked nodes.
 * Used for Undo functionality (cart & admin menu edits) and navigation history.
 */
public class CustomStack<T> {
    private static class Node<T> {
        T data;
        Node<T> next;

        Node(T data, Node<T> next) {
            this.data = data;
            this.next = next;
        }
    }

    private Node<T> top;
    private int size;

    public void push(T item) {
        top = new Node<>(item, top);
        size++;
    }

    public T pop() {
        if (top == null) {
            return null;
        }
        T val = top.data;
        top = top.next;
        size--;
        return val;
    }

    public T peek() {
        return top == null ? null : top.data;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    public int size() {
        return size;
    }

    public void clear() {
        top = null;
        size = 0;
    }

    public CustomArrayList<T> toListTopFirst() {
        CustomArrayList<T> list = new CustomArrayList<>(Math.max(size, 4));
        Node<T> curr = top;
        while (curr != null) {
            list.add(curr.data);
            curr = curr.next;
        }
        return list;
    }
}
