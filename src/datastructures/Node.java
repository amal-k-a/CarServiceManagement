package datastructures;

/**
 * Fundamental generic Node class for linear linked data structures
 * (Singly Linked List, Queue, and Stack).
 *
 * @param <T> Type of data stored in this node
 */
public class Node<T> {
    public T data;
    public Node<T> next;

    public Node(T data) {
        this.data = data;
        this.next = null;
    }

    public Node(T data, Node<T> next) {
        this.data = data;
        this.next = next;
    }
}
