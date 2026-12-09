package datastructures;

import java.lang.reflect.Array;

/**
 * Custom Generic FIFO (First-In, First-Out) Queue Implementation
 * using Singly Linked Nodes.
 * 
 * Used for:
 * - Managing the Normal Service Waiting Queue.
 * 
 * Time Complexities (Viva reference):
 * - Enqueue (Insert at Rear): O(1)
 * - Dequeue (Remove from Front): O(1)
 * - Peek (Inspect Front): O(1)
 * - isEmpty: O(1)
 * - Display / Traversal: O(n)
 * 
 * @param <T> Type of element stored in queue
 */
public class Queue<T> {
    private Node<T> front;
    private Node<T> rear;
    private int size;

    public Queue() {
        this.front = null;
        this.rear = null;
        this.size = 0;
    }

    /**
     * Adds an element to the rear of the queue.
     * Time Complexity: O(1).
     */
    public void enqueue(T data) {
        Node<T> newNode = new Node<>(data);
        if (rear == null) {
            front = newNode;
            rear = newNode;
        } else {
            rear.next = newNode;
            rear = newNode;
        }
        size++;
    }

    /**
     * Removes and returns the element at the front of the queue.
     * Time Complexity: O(1).
     * @return Element at front, or null if empty.
     */
    public T dequeue() {
        if (isEmpty()) {
            return null;
        }
        T data = front.data;
        front = front.next;
        if (front == null) {
            rear = null;
        }
        size--;
        return data;
    }

    /**
     * Returns the element at the front without removing it.
     * Time Complexity: O(1).
     */
    public T peek() {
        if (isEmpty()) {
            return null;
        }
        return front.data;
    }

    public boolean isEmpty() {
        return front == null;
    }

    public int size() {
        return size;
    }

    public void clear() {
        front = null;
        rear = null;
        size = 0;
    }

    /**
     * Displays all elements from Front to Rear.
     */
    public void display() {
        if (isEmpty()) {
            System.out.println("  [FRONT -> REAR]: (Queue is empty)");
            return;
        }
        System.out.print("  [FRONT] ");
        Node<T> current = front;
        int count = 1;
        while (current != null) {
            System.out.printf("%n    (%d) %s", count++, current.data);
            current = current.next;
        }
        System.out.println("\n  [REAR]");
    }

    @SuppressWarnings("unchecked")
    public T[] toArray(Class<T> clazz) {
        T[] array = (T[]) Array.newInstance(clazz, size);
        Node<T> current = front;
        int idx = 0;
        while (current != null) {
            array[idx++] = current.data;
            current = current.next;
        }
        return array;
    }
}
