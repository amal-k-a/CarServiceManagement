package datastructures;

import model.Vehicle;

/**
 * Node for Binary Search Tree (BST) storing Vehicle records,
 * keyed by vehicle registration number.
 */
public class BSTNode {
    public String key;
    public Vehicle vehicle;
    public BSTNode left;
    public BSTNode right;

    public BSTNode(Vehicle vehicle) {
        this.vehicle = vehicle;
        this.key = vehicle.getRegistrationNumber().toUpperCase().trim();
        this.left = null;
        this.right = null;
    }
}
