package com.fooddelivery.dsa;

/**
 * Manually implemented Hash Table using Separate Chaining (linked buckets) and dynamic rehashing.
 * Provides average O(1) lookup, insertion, and deletion for Customers, Orders, and Restaurants.
 */
public class CustomHashMap<K, V> {
    public static class Entry<K, V> {
        public final K key;
        public V value;
        public Entry<K, V> next;

        Entry(K key, V value, Entry<K, V> next) {
            this.key = key;
            this.value = value;
            this.next = next;
        }
    }

    private static final int DEFAULT_CAPACITY = 16;
    private static final double LOAD_FACTOR_THRESHOLD = 0.75;

    private Entry<K, V>[] buckets;
    private int size;

    @SuppressWarnings("unchecked")
    public CustomHashMap() {
        this.buckets = (Entry<K, V>[]) new Entry[DEFAULT_CAPACITY];
        this.size = 0;
    }

    @SuppressWarnings("unchecked")
    public CustomHashMap(int initialCapacity) {
        int cap = initialCapacity > 4 ? initialCapacity : DEFAULT_CAPACITY;
        this.buckets = (Entry<K, V>[]) new Entry[cap];
        this.size = 0;
    }

    private int hash(K key) {
        if (key == null) {
            return 0;
        }
        int h = key.hashCode();
        // Spread bits to reduce clustering
        h ^= (h >>> 16);
        return (h & 0x7FFFFFFF) % buckets.length;
    }

    public void put(K key, V value) {
        if ((double) (size + 1) / buckets.length > LOAD_FACTOR_THRESHOLD) {
            rehash();
        }
        int idx = hash(key);
        Entry<K, V> curr = buckets[idx];
        while (curr != null) {
            if (keysEqual(curr.key, key)) {
                curr.value = value;
                return;
            }
            curr = curr.next;
        }
        buckets[idx] = new Entry<>(key, value, buckets[idx]);
        size++;
    }

    public V get(K key) {
        int idx = hash(key);
        Entry<K, V> curr = buckets[idx];
        while (curr != null) {
            if (keysEqual(curr.key, key)) {
                return curr.value;
            }
            curr = curr.next;
        }
        return null;
    }

    public boolean containsKey(K key) {
        return get(key) != null;
    }

    public V remove(K key) {
        int idx = hash(key);
        Entry<K, V> prev = null;
        Entry<K, V> curr = buckets[idx];
        while (curr != null) {
            if (keysEqual(curr.key, key)) {
                if (prev == null) {
                    buckets[idx] = curr.next;
                } else {
                    prev.next = curr.next;
                }
                size--;
                return curr.value;
            }
            prev = curr;
            curr = curr.next;
        }
        return null;
    }

    public CustomArrayList<K> keys() {
        CustomArrayList<K> result = new CustomArrayList<>(Math.max(size, 4));
        for (int i = 0; i < buckets.length; i++) {
            Entry<K, V> curr = buckets[i];
            while (curr != null) {
                result.add(curr.key);
                curr = curr.next;
            }
        }
        return result;
    }

    public CustomArrayList<V> values() {
        CustomArrayList<V> result = new CustomArrayList<>(Math.max(size, 4));
        for (int i = 0; i < buckets.length; i++) {
            Entry<K, V> curr = buckets[i];
            while (curr != null) {
                result.add(curr.value);
                curr = curr.next;
            }
        }
        return result;
    }

    public int size() {
        return size;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    public int getBucketCount() {
        return buckets.length;
    }

    public int getOccupiedBucketCount() {
        int count = 0;
        for (int i = 0; i < buckets.length; i++) {
            if (buckets[i] != null) {
                count++;
            }
        }
        return count;
    }

    public int getMaxChainLength() {
        int max = 0;
        for (int i = 0; i < buckets.length; i++) {
            int len = 0;
            Entry<K, V> curr = buckets[i];
            while (curr != null) {
                len++;
                curr = curr.next;
            }
            if (len > max) {
                max = len;
            }
        }
        return max;
    }

    public double getLoadFactor() {
        return (double) size / buckets.length;
    }

    public void clear() {
        for (int i = 0; i < buckets.length; i++) {
            buckets[i] = null;
        }
        size = 0;
    }

    @SuppressWarnings("unchecked")
    private void rehash() {
        Entry<K, V>[] oldBuckets = buckets;
        buckets = (Entry<K, V>[]) new Entry[oldBuckets.length * 2];
        size = 0;
        for (int i = 0; i < oldBuckets.length; i++) {
            Entry<K, V> curr = oldBuckets[i];
            while (curr != null) {
                put(curr.key, curr.value);
                curr = curr.next;
            }
        }
    }

    private boolean keysEqual(K a, K b) {
        return a == null ? b == null : a.equals(b);
    }
}
