package com.fooddelivery.dsa;

/**
 * Manually implemented Sorting (Merge Sort & Quick Sort) and Searching (Binary Search) algorithms
 * operating on CustomArrayList<T>.
 */
public final class SortAndSearch {
    private SortAndSearch() {
    }

    /**
     * Stable O(n log n) Merge Sort.
     */
    public static <T> void mergeSort(CustomArrayList<T> list, CustomComparator<T> comparator) {
        if (list == null || list.size() <= 1) {
            return;
        }
        @SuppressWarnings("unchecked")
        T[] aux = (T[]) new Object[list.size()];
        mergeSortRec(list, aux, 0, list.size() - 1, comparator);
    }

    private static <T> void mergeSortRec(CustomArrayList<T> list, T[] aux, int left, int right,
                                         CustomComparator<T> comparator) {
        if (left >= right) {
            return;
        }
        int mid = left + (right - left) / 2;
        mergeSortRec(list, aux, left, mid, comparator);
        mergeSortRec(list, aux, mid + 1, right, comparator);
        merge(list, aux, left, mid, right, comparator);
    }

    private static <T> void merge(CustomArrayList<T> list, T[] aux, int left, int mid, int right,
                                  CustomComparator<T> comparator) {
        for (int k = left; k <= right; k++) {
            aux[k] = list.get(k);
        }
        int i = left;
        int j = mid + 1;
        int k = left;

        while (i <= mid && j <= right) {
            if (comparator.compare(aux[i], aux[j]) <= 0) {
                list.set(k++, aux[i++]);
            } else {
                list.set(k++, aux[j++]);
            }
        }
        while (i <= mid) {
            list.set(k++, aux[i++]);
        }
        while (j <= right) {
            list.set(k++, aux[j++]);
        }
    }

    /**
     * In-place Quick Sort (average O(n log n)) using median-of-three pivot selection.
     */
    public static <T> void quickSort(CustomArrayList<T> list, CustomComparator<T> comparator) {
        if (list == null || list.size() <= 1) {
            return;
        }
        quickSortRec(list, 0, list.size() - 1, comparator);
    }

    private static <T> void quickSortRec(CustomArrayList<T> list, int low, int high,
                                         CustomComparator<T> comparator) {
        if (low >= high) {
            return;
        }
        int pivotIndex = partition(list, low, high, comparator);
        quickSortRec(list, low, pivotIndex - 1, comparator);
        quickSortRec(list, pivotIndex + 1, high, comparator);
    }

    private static <T> int partition(CustomArrayList<T> list, int low, int high,
                                       CustomComparator<T> comparator) {
        int mid = low + (high - low) / 2;
        // Median-of-three pivot
        if (comparator.compare(list.get(mid), list.get(low)) < 0) {
            swap(list, low, mid);
        }
        if (comparator.compare(list.get(high), list.get(low)) < 0) {
            swap(list, low, high);
        }
        if (comparator.compare(list.get(mid), list.get(high)) < 0) {
            swap(list, mid, high);
        }
        T pivot = list.get(high);
        int i = low - 1;
        for (int j = low; j < high; j++) {
            if (comparator.compare(list.get(j), pivot) <= 0) {
                i++;
                swap(list, i, j);
            }
        }
        swap(list, i + 1, high);
        return i + 1;
    }

    private static <T> void swap(CustomArrayList<T> list, int i, int j) {
        if (i != j) {
            T tmp = list.get(i);
            list.set(i, list.get(j));
            list.set(j, tmp);
        }
    }

    /**
     * Iterative O(log n) Binary Search on a pre-sorted CustomArrayList<T>.
     * Returns index if found, or -1 if not present.
     */
    public static <T> int binarySearch(CustomArrayList<T> sortedList, T target,
                                       CustomComparator<T> comparator) {
        int low = 0;
        int high = sortedList.size() - 1;
        while (low <= high) {
            int mid = low + (high - low) / 2;
            int cmp = comparator.compare(sortedList.get(mid), target);
            if (cmp == 0) {
                return mid;
            } else if (cmp < 0) {
                low = mid + 1;
            } else {
                high = mid - 1;
            }
        }
        return -1;
    }
}
