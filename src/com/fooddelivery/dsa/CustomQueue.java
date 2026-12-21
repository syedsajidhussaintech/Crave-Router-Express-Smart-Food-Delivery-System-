package com.fooddelivery.dsa;

/**
 * Manually implemented FIFO Queue backed by singly linked nodes.
 * Used for standard incoming kitchen order intake in arrival sequence.
 */
public class CustomQueue<T> {
    private static class Node<T> {
        T data;
        Node<T> next;

        Node(T data) {
            this.data = data;
        }
    }

    private Node<T> front;
    private Node<T> rear;
    private int size;

    public void enqueue(T item) {
        Node<T> node = new Node<>(item);
        if (rear == null) {
            front = rear = node;
        } else {
            rear.next = node;
            rear = node;
        }
        size++;
    }

    public T dequeue() {
        if (front == null) {
            return null;
        }
        T val = front.data;
        front = front.next;
        if (front == null) {
            rear = null;
        }
        size--;
        return val;
    }

    public T peek() {
        return front == null ? null : front.data;
    }

    public boolean removeIf(CustomPredicate<T> predicate) {
        Node<T> prev = null;
        Node<T> curr = front;
        while (curr != null) {
            if (predicate.test(curr.data)) {
                if (prev == null) {
                    front = curr.next;
                    if (front == null) {
                        rear = null;
                    }
                } else {
                    prev.next = curr.next;
                    if (curr == rear) {
                        rear = prev;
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

    public boolean isEmpty() {
        return size == 0;
    }

    public int size() {
        return size;
    }

    public void clear() {
        front = null;
        rear = null;
        size = 0;
    }

    public CustomArrayList<T> toArrayList() {
        CustomArrayList<T> list = new CustomArrayList<>(Math.max(size, 4));
        Node<T> curr = front;
        while (curr != null) {
            list.add(curr.data);
            curr = curr.next;
        }
        return list;
    }
}
