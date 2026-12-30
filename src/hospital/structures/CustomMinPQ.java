package hospital.structures;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.NoSuchElementException;

public class CustomMinPQ<T> {
    private static final int INITIAL_CAPACITY = 16;
    private T[] heap;
    private int size;
    private final Comparator<T> comparator;

    @SuppressWarnings("unchecked")
    public CustomMinPQ(Comparator<T> comparator) {
        if (comparator == null) {
            throw new IllegalArgumentException("Comparator cannot be null.");
        }
        this.heap = (T[]) new Object[INITIAL_CAPACITY + 1];
        this.size = 0;
        this.comparator = comparator;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    public int size() {
        return size;
    }

    public T min() {
        if (isEmpty()) {
            throw new NoSuchElementException("Priority queue is empty.");
        }
        return heap[1];
    }

    public void insert(T item) {
        if (item == null) {
            throw new IllegalArgumentException("Cannot insert null element.");
        }
        if (size == heap.length - 1) {
            resize(heap.length * 2);
        }
        heap[++size] = item;
        swim(size);
    }

    public T delMin() {
        if (isEmpty()) {
            throw new NoSuchElementException("Priority queue is empty.");
        }
        T minItem = heap[1];
        exch(1, size--);
        heap[size + 1] = null;
        sink(1);
        if (size > 0 && size == (heap.length - 1) / 4 && heap.length > INITIAL_CAPACITY + 1) {
            resize(heap.length / 2);
        }
        return minItem;
    }

    public List<T> toList() {
        List<T> snapshot = new ArrayList<>(size);
        for (int i = 1; i <= size; i++) {
            snapshot.add(heap[i]);
        }
        return snapshot;
    }

    private void swim(int k) {
        while (k > 1 && greater(k / 2, k)) {
            exch(k, k / 2);
            k = k / 2;
        }
    }

    private void sink(int k) {
        while (2 * k <= size) {
            int j = 2 * k;
            if (j < size && greater(j, j + 1)) {
                j++;
            }
            if (!greater(k, j)) {
                break;
            }
            exch(k, j);
            k = j;
        }
    }

    private boolean greater(int i, int j) {
        return comparator.compare(heap[i], heap[j]) > 0;
    }

    private void exch(int i, int j) {
        T temp = heap[i];
        heap[i] = heap[j];
        heap[j] = temp;
    }

    @SuppressWarnings("unchecked")
    private void resize(int newCapacity) {
        T[] copy = (T[]) new Object[newCapacity];
        for (int i = 1; i <= size; i++) {
            copy[i] = heap[i];
        }
        heap = copy;
    }
}