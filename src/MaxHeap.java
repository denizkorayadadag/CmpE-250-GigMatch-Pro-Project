import java.util.ArrayList;

public class MaxHeap {
    private ArrayList<Freelancer> heap;

    public MaxHeap() {
        this.heap = new ArrayList<>();
        this.heap.add(null); // Index 0 is unused
    }

    /**
     * Inserts a freelancer into the heap and maintains heap property.
     * Updates the freelancer's heapIndex to track its position.
     * Time Complexity: O(log n)
     */
    public void insert(Freelancer freelancer) {
        heap.add(freelancer);
        int index = heap.size() - 1;
        freelancer.heapIndex = index;
        percolateUp(index);
    }

    /**
     * Removes and returns the freelancer with the highest composite score.
     * Time Complexity: O(log n)
     */
    public Freelancer extractMax() {
        if (heap.size() <= 1) {
            return null;
        }

        Freelancer max = heap.get(1);
        max.heapIndex = -1; // Mark as removed from heap

        int lastIndex = heap.size() - 1;
        if (lastIndex > 1) {
            Freelancer last = heap.get(lastIndex);
            heap.set(1, last);
            last.heapIndex = 1;
            heap.remove(lastIndex);
            percolateDown(1);
        } else {
            heap.remove(1);
        }

        return max;
    }

    /**
     * Removes a specific freelancer from the heap.
     * Used when a freelancer becomes unavailable or changes service.
     * Time Complexity: O(log n)
     */
    public void remove(Freelancer freelancer) {
        int index = freelancer.heapIndex;
        if (index <= 0 || index >= heap.size()) {
            return; // Not in heap
        }
        freelancer.heapIndex = -1;
        int lastIndex = heap.size() - 1;
        if (index == lastIndex) {
            heap.remove(lastIndex);
            return;
        }
        Freelancer last = heap.get(lastIndex);
        heap.set(index, last);
        last.heapIndex = index;
        heap.remove(lastIndex);
        if (index > 1 && compare(heap.get(index), heap.get(parent(index))) > 0) {
            percolateUp(index);
        } else {
            percolateDown(index);
        }
    }

    /**
     * Updates a freelancer's position in the heap after their composite score changes.
     * Time Complexity: O(log n)
     */
    public void update(Freelancer freelancer) {
        int index = freelancer.heapIndex;
        if (index <= 0 || index >= heap.size()) {
            return; // Not in heap
        }
        if (index > 1 && compare(heap.get(index), heap.get(parent(index))) > 0) {
            percolateUp(index);
        } else {
            percolateDown(index);
        }
    }

    /**
     * Moves an element up the heap until heap property is restored.
     */
    private void percolateUp(int index) {
        Freelancer current = heap.get(index);
        while (index > 1) {
            int parentIndex = parent(index);
            Freelancer parent = heap.get(parentIndex);
            if (compare(current, parent) <= 0) {
                break; // Heap property satisfied
            }
            // Swap with parent
            heap.set(index, parent);
            parent.heapIndex = index;
            index = parentIndex;
        }
        heap.set(index, current);
        current.heapIndex = index;
    }

    /**
     * Moves an element down the heap until heap property is restored.
     */
    private void percolateDown(int index) {
        Freelancer current = heap.get(index);
        int size = heap.size();

        while (leftChild(index) < size) {
            int leftIndex = leftChild(index);
            int rightIndex = rightChild(index);
            int largerChild = leftIndex;

            // Find larger child
            if (rightIndex < size && compare(heap.get(rightIndex), heap.get(leftIndex)) > 0) {
                largerChild = rightIndex;
            }

            if (compare(current, heap.get(largerChild)) >= 0) {
                break; // Heap property satisfied
            }

            // Swap with larger child
            Freelancer child = heap.get(largerChild);
            heap.set(index, child);
            child.heapIndex = index;

            index = largerChild;
        }

        heap.set(index, current);
        current.heapIndex = index;
    }

    /**
     * Compares two freelancers by composite score.
     * Tie-breaking: lexicographically smaller freelancerID wins if scores are equal.
     * Returns: positive if f1 > f2, negative if f1 < f2, 0 if equal
     */
    private int compare(Freelancer f1, Freelancer f2) {
        if (f1.compositeScore != f2.compositeScore) {
            return f1.compositeScore - f2.compositeScore;
        }
        return f2.freelancerID.compareTo(f1.freelancerID);
    }
    /**
     * Checks if the heap is empty.
     */
    public boolean isEmpty() {
        return heap.size() <= 1;
    }

    // Helper methods for calculating indices (1-based)
    private int parent(int i) {
        return i / 2;
    }

    private int leftChild(int i) {
        return 2 * i;
    }

    private int rightChild(int i) {
        return 2 * i + 1;
    }
}