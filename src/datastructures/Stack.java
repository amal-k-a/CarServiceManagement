package datastructures;

import java.lang.reflect.Array;

/**
 * Custom Generic LIFO (Last-In, First-Out) Stack Implementation
 * using Singly Linked Nodes.
 * 
 * Used for:
 * - Tracking Recently Completed Services / Recent Center Operations.
 * 
 * Time Complexities (Viva reference):
 * - Push (Insert at Top): O(1)
 * - Pop (Remove from Top): O(1)
 * - Peek (Inspect Top): O(1)
 * - isEmpty: O(1)
 * - Display / Traversal: O(n)
 * 
 * @param <T> Type of element stored in stack
 */
public class Stack<T> {
    private Node<T> top;
    private int size;

    public Stack() {
        this.top = null;
        this.size = 0;
    }

    /**
     * Pushes a new item onto the top of the stack.
     * Time Complexity: O(1).
     */
    public void push(T data) {
        Node<T> newNode = new Node<>(data);
        newNode.next = top;
        top = newNode;
        size++;
    }

    /**
     * Pops and returns the item currently on top of the stack.
     * Time Complexity: O(1).
     * @return Element on top, or null if empty.
     */
    public T pop() {
        if (isEmpty()) {
            return null;
        }
        T data = top.data;
        top = top.next;
        size--;
        return data;
    }

    /**
     * Returns the item at the top without removing it.
     * Time Complexity: O(1).
     */
    public T peek() {
        if (isEmpty()) {
            return null;
        }
        return top.data;
    }

    public boolean isEmpty() {
        return top == null;
    }

    public int size() {
        return size;
    }

    public void clear() {
        top = null;
        size = 0;
    }

    /**
     * Displays all items from Top to Bottom.
     */
    public void display() {
        if (isEmpty()) {
            System.out.println("  [TOP]: (Stack is empty)");
            return;
        }
        System.out.println("  [TOP OF STACK]");
        Node<T> current = top;
        int depth = 1;
        while (current != null) {
            System.out.printf("    |-- (%d) %s%n", depth++, current.data);
            current = current.next;
        }
        System.out.println("  [BOTTOM OF STACK]");
    }

    @SuppressWarnings("unchecked")
    public T[] toArray(Class<T> clazz) {
        T[] array = (T[]) Array.newInstance(clazz, size);
        Node<T> current = top;
        int idx = 0;
        while (current != null) {
            array[idx++] = current.data;
            current = current.next;
        }
        return array;
    }
}
