package com.fooddelivery.dsa;

/**
 * Functional interface for filtering elements manually.
 */
@FunctionalInterface
public interface CustomPredicate<T> {
    boolean test(T item);
}
