package com.fooddelivery.dsa;

/**
 * Manually implemented Binary Heap Priority Queue.
 * Comparator defines ordering where "smaller" according to compare(a, b) < 0 has higher priority
 * (so a Min-Heap by comparator, allowing Max-Heap priority by returning negative when a > b).
 * O(log n) insert and extractTop, O(1) peek.
 */
public class CustomPriorityQueue<T> {
    private final CustomArrayList<T> heap;
    private final CustomComparator<T> comparator;

    public CustomPriorityQueue(CustomComparator<T> comparator) {
        this.heap = new CustomArrayList<>();
        this.comparator = comparator;
    }

    public void insert(T item) {
        heap.add(item);
        siftUp(heap.size() - 1);
    }

    public T peek() {
        return heap.isEmpty() ? null : heap.get(0);
    }

    public T extractTop() {
        if (heap.isEmpty()) {
            return null;
        }
        T top = heap.get(0);
        int lastIdx = heap.size() - 1;
        T last = heap.removeAt(lastIdx);
        if (!heap.isEmpty()) {
            heap.set(0, last);
            siftDown(0);
        }
        return top;
    }

    /**
     * Re-heapifies when an element's priority changes (e.g., escalating a normal order to Urgent)
     * or removes an element matching predicate.
     */
    public boolean removeIf(CustomPredicate<T> predicate) {
        for (int i = 0; i < heap.size(); i++) {
            if (predicate.test(heap.get(i))) {
                int lastIdx = heap.size() - 1;
                if (i == lastIdx) {
                    heap.removeAt(lastIdx);
                } else {
                    T replacement = heap.removeAt(lastIdx);
                    heap.set(i, replacement);
                    siftUp(i);
                    siftDown(i);
                }
                return true;
            }
        }
        return false;
    }

    public void rebuildHeap() {
        for (int i = (heap.size() / 2) - 1; i >= 0; i--) {
            siftDown(i);
        }
    }

    public int size() {
        return heap.size();
    }

    public boolean isEmpty() {
        return heap.isEmpty();
    }

    public void clear() {
        heap.clear();
    }

    /**
     * Returns raw heap array snapshot (for DSA Heap Inspector visualization).
     */
    public CustomArrayList<T> getRawHeapSnapshot() {
        return heap.copy();
    }

    /**
     * Returns elements sorted in exact dispatch priority order without mutating the heap.
     */
    public CustomArrayList<T> toSortedList() {
        CustomPriorityQueue<T> clone = new CustomPriorityQueue<>(comparator);
        for (int i = 0; i < heap.size(); i++) {
            clone.insert(heap.get(i));
        }
        CustomArrayList<T> sorted = new CustomArrayList<>(heap.size());
        while (!clone.isEmpty()) {
            sorted.add(clone.extractTop());
        }
        return sorted;
    }

    private void siftUp(int idx) {
        while (idx > 0) {
            int parent = (idx - 1) / 2;
            if (comparator.compare(heap.get(idx), heap.get(parent)) < 0) {
                swap(idx, parent);
                idx = parent;
            } else {
                break;
            }
        }
    }

    private void siftDown(int idx) {
        int n = heap.size();
        while (true) {
            int left = 2 * idx + 1;
            int right = 2 * idx + 2;
            int best = idx;

            if (left < n && comparator.compare(heap.get(left), heap.get(best)) < 0) {
                best = left;
            }
            if (right < n && comparator.compare(heap.get(right), heap.get(best)) < 0) {
                best = right;
            }
            if (best != idx) {
                swap(idx, best);
                idx = best;
            } else {
                break;
            }
        }
    }

    private void swap(int i, int j) {
        T tmp = heap.get(i);
        heap.set(i, heap.get(j));
        heap.set(j, tmp);
    }
}
