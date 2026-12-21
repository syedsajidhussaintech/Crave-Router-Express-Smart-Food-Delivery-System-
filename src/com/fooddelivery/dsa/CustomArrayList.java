package com.fooddelivery.dsa;

/**
 * Manually implemented resizable dynamic array (similar to ArrayList).
 * Doubles capacity when full and supports O(1) amortized append and O(1) indexed access.
 */
public class CustomArrayList<T> {
    private static final int DEFAULT_CAPACITY = 16;
    private Object[] data;
    private int size;

    public CustomArrayList() {
        this.data = new Object[DEFAULT_CAPACITY];
        this.size = 0;
    }

    public CustomArrayList(int initialCapacity) {
        int cap = initialCapacity > 0 ? initialCapacity : DEFAULT_CAPACITY;
        this.data = new Object[cap];
        this.size = 0;
    }

    public void add(T item) {
        ensureCapacity(size + 1);
        data[size++] = item;
    }

    public void add(int index, T item) {
        if (index < 0 || index > size) {
            throw new IndexOutOfBoundsException("Index: " + index + ", Size: " + size);
        }
        ensureCapacity(size + 1);
        for (int i = size; i > index; i--) {
            data[i] = data[i - 1];
        }
        data[index] = item;
        size++;
    }

    @SuppressWarnings("unchecked")
    public T get(int index) {
        checkIndex(index);
        return (T) data[index];
    }

    @SuppressWarnings("unchecked")
    public T set(int index, T item) {
        checkIndex(index);
        T old = (T) data[index];
        data[index] = item;
        return old;
    }

    @SuppressWarnings("unchecked")
    public T removeAt(int index) {
        checkIndex(index);
        T removed = (T) data[index];
        for (int i = index; i < size - 1; i++) {
            data[i] = data[i + 1];
        }
        data[--size] = null;
        return removed;
    }

    public boolean remove(T item) {
        int idx = indexOf(item);
        if (idx >= 0) {
            removeAt(idx);
            return true;
        }
        return false;
    }

    public int indexOf(T item) {
        for (int i = 0; i < size; i++) {
            if (item == null ? data[i] == null : item.equals(data[i])) {
                return i;
            }
        }
        return -1;
    }

    public boolean contains(T item) {
        return indexOf(item) >= 0;
    }

    public int size() {
        return size;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    public void clear() {
        for (int i = 0; i < size; i++) {
            data[i] = null;
        }
        size = 0;
    }

    public CustomArrayList<T> filter(CustomPredicate<T> predicate) {
        CustomArrayList<T> result = new CustomArrayList<>();
        for (int i = 0; i < size; i++) {
            T item = get(i);
            if (predicate.test(item)) {
                result.add(item);
            }
        }
        return result;
    }

    public CustomArrayList<T> copy() {
        CustomArrayList<T> copy = new CustomArrayList<>(Math.max(size, DEFAULT_CAPACITY));
        for (int i = 0; i < size; i++) {
            copy.add(get(i));
        }
        return copy;
    }

    private void ensureCapacity(int minCapacity) {
        if (minCapacity <= data.length) {
            return;
        }
        int newCapacity = data.length * 2;
        if (newCapacity < minCapacity) {
            newCapacity = minCapacity;
        }
        Object[] next = new Object[newCapacity];
        for (int i = 0; i < size; i++) {
            next[i] = data[i];
        }
        data = next;
    }

    private void checkIndex(int index) {
        if (index < 0 || index >= size) {
            throw new IndexOutOfBoundsException("Index: " + index + ", Size: " + size);
        }
    }
}
