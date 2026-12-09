package datastructures;

import java.lang.reflect.Array;

/**
 * Custom Priority Queue manually implemented using a Sorted Linked List.
 * 
 * Lower priority rank values indicate HIGHER scheduling priority:
 * 1 = EMERGENCY (Highest)
 * 2 = HIGH
 * 3 = MEDIUM
 * 4 = NORMAL (Lowest)
 * 
 * Stability Guarantee:
 * Equal-priority elements maintain strict FIFO (First-In, First-Out) arrival order.
 * 
 * Time Complexities (Viva reference):
 * - Enqueue (Insert by Priority): O(n)
 * - Dequeue (Extract Highest Priority / Head): O(1)
 * - Peek: O(1)
 * - isEmpty: O(1)
 * 
 * @param <T> Type of data held in queue
 */
public class PriorityQueue<T> {

    /**
     * Internal node storing item data, priority rank, and pointer to next node.
     */
    public static class PQNode<T> {
        public T data;
        public int priorityRank;
        public PQNode<T> next;

        public PQNode(T data, int priorityRank) {
            this.data = data;
            this.priorityRank = priorityRank;
            this.next = null;
        }
    }

    private PQNode<T> head;
    private int size;

    public PriorityQueue() {
        this.head = null;
        this.size = 0;
    }

    /**
     * Inserts item according to priority rank.
     * Items with lower rank number (e.g. 1 vs 4) are placed closer to head.
     * For equal rank, the new item is placed behind earlier arrivals (FIFO).
     * Time Complexity: O(n).
     */
    public void enqueue(T data, int priorityRank) {
        PQNode<T> newNode = new PQNode<>(data, priorityRank);

        // Case 1: Empty list or higher priority than head
        if (head == null || priorityRank < head.priorityRank) {
            newNode.next = head;
            head = newNode;
        } else {
            // Case 2: Traverse to find correct insertion point
            // While next node exists and next node has priority <= this item, skip it
            // (Using <= ensures FIFO order for identical priorities)
            PQNode<T> current = head;
            while (current.next != null && current.next.priorityRank <= priorityRank) {
                current = current.next;
            }
            newNode.next = current.next;
            current.next = newNode;
        }
        size++;
    }

    /**
     * Removes and returns the highest priority element (at head).
     * Time Complexity: O(1).
     */
    public T dequeue() {
        if (isEmpty()) {
            return null;
        }
        T data = head.data;
        head = head.next;
        size--;
        return data;
    }

    /**
     * Inspects the highest priority element without removing.
     * Time Complexity: O(1).
     */
    public T peek() {
        if (isEmpty()) {
            return null;
        }
        return head.data;
    }

    public int peekPriority() {
        if (isEmpty()) {
            return -1;
        }
        return head.priorityRank;
    }

    public boolean isEmpty() {
        return head == null;
    }

    public int size() {
        return size;
    }

    public void clear() {
        head = null;
        size = 0;
    }

    /**
     * Displays all items in priority order.
     */
    public void display() {
        if (isEmpty()) {
            System.out.println("  (Priority Queue is empty)");
            return;
        }
        PQNode<T> current = head;
        int rankIndex = 1;
        System.out.println("  [HIGHEST PRIORITY]");
        while (current != null) {
            System.out.printf("    #%d [Rank %d] -> %s%n", rankIndex++, current.priorityRank, current.data);
            current = current.next;
        }
        System.out.println("  [LOWEST PRIORITY]");
    }

    @SuppressWarnings("unchecked")
    public T[] toArray(Class<T> clazz) {
        T[] array = (T[]) Array.newInstance(clazz, size);
        PQNode<T> current = head;
        int idx = 0;
        while (current != null) {
            array[idx++] = current.data;
            current = current.next;
        }
        return array;
    }
}
