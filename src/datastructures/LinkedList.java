package datastructures;

import java.lang.reflect.Array;

/**
 * Custom Generic Singly Linked List Implementation.
 * 
 * Used for:
 * - Storing customer vehicles and active service records.
 * - Storing individual vehicle service history.
 * 
 * Time Complexities (Viva reference):
 * - Insertion at Front (addFirst): O(1)
 * - Insertion at End (addLast/add): O(1) with tail pointer
 * - Deletion by Value: O(n) (traversal required)
 * - Search by Value: O(n)
 * - Traversal/Display: O(n)
 * 
 * @param <T> Type of element stored
 */
public class LinkedList<T> {
    private Node<T> head;
    private Node<T> tail;
    private int size;

    public LinkedList() {
        this.head = null;
        this.tail = null;
        this.size = 0;
    }

    /**
     * Appends an element to the end of the linked list.
     * Time Complexity: O(1) with tail reference.
     */
    public void add(T data) {
        Node<T> newNode = new Node<>(data);
        if (head == null) {
            head = newNode;
            tail = newNode;
        } else {
            tail.next = newNode;
            tail = newNode;
        }
        size++;
    }

    /**
     * Inserts an element at the beginning of the list.
     * Time Complexity: O(1).
     */
    public void addFirst(T data) {
        Node<T> newNode = new Node<>(data);
        if (head == null) {
            head = newNode;
            tail = newNode;
        } else {
            newNode.next = head;
            head = newNode;
        }
        size++;
    }

    /**
     * Deletes the first occurrence of an element matching target.
     * Time Complexity: O(n).
     * @return true if deleted, false if not found.
     */
    public boolean delete(T target) {
        if (head == null) return false;

        // If target is at head
        if (head.data.equals(target)) {
            head = head.next;
            if (head == null) {
                tail = null;
            }
            size--;
            return true;
        }

        Node<T> current = head;
        while (current.next != null && !current.next.data.equals(target)) {
            current = current.next;
        }

        if (current.next != null) {
            if (current.next == tail) {
                tail = current;
            }
            current.next = current.next.next;
            size--;
            return true;
        }

        return false;
    }

    /**
     * Retrieves element at specified 0-based index.
     * Time Complexity: O(n).
     */
    public T get(int index) {
        if (index < 0 || index >= size) {
            throw new IndexOutOfBoundsException("Index " + index + " out of bounds for size " + size);
        }
        Node<T> current = head;
        for (int i = 0; i < index; i++) {
            current = current.next;
        }
        return current.data;
    }

    /**
     * Searches for an item using linear traversal.
     * Time Complexity: O(n).
     */
    public boolean contains(T target) {
        Node<T> current = head;
        while (current != null) {
            if (current.data.equals(target)) {
                return true;
            }
            current = current.next;
        }
        return false;
    }

    public Node<T> getHead() {
        return head;
    }

    public int size() {
        return size;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    public void clear() {
        head = null;
        tail = null;
        size = 0;
    }

    /**
     * Converts linked list into an array of type T.
     */
    @SuppressWarnings("unchecked")
    public T[] toArray(Class<T> clazz) {
        T[] array = (T[]) Array.newInstance(clazz, size);
        Node<T> current = head;
        int i = 0;
        while (current != null) {
            array[i++] = current.data;
            current = current.next;
        }
        return array;
    }

    /**
     * Traverses and prints each element line by line.
     */
    public void display() {
        if (head == null) {
            System.out.println("  (List is empty)");
            return;
        }
        Node<T> current = head;
        int count = 1;
        while (current != null) {
            System.out.printf("  [%d] %s%n", count++, current.data);
            current = current.next;
        }
    }
}
