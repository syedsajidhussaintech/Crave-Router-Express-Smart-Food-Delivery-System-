package com.fooddelivery.dsa;

/**
 * Functional interface for custom element comparison without relying on java.util.Comparator.
 */
@FunctionalInterface
public interface CustomComparator<T> {
    int compare(T a, T b);
}
