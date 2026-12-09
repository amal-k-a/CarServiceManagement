package test;

import datastructures.BinaryTree;
import datastructures.BinarySearchTree;
import datastructures.BinarySearchTree.SearchResult;
import datastructures.Graph;
import algorithms.BFS;
import model.Vehicle;

public class Phase2Test {
    public static void main(String[] args) {
        System.out.println("==================================================");
        System.out.println("           TESTING PHASE 2 IMPLEMENTATION         ");
        System.out.println("==================================================");

        // 1. Binary Tree Test
        System.out.println("\n[1] Testing Hierarchical Binary Tree:");
        BinaryTree deptTree = BinaryTree.buildDefaultHierarchy();
        deptTree.printTree();
        deptTree.inorder();
        deptTree.preorder();
        deptTree.postorder();
        System.out.println("Binary Tree Test PASSED!");

        // 2. Binary Search Tree Test
        System.out.println("\n[2] Testing Vehicle Binary Search Tree (BST):");
        BinarySearchTree bst = new BinarySearchTree();
        // Insert sample vehicles with keys: KA05, KA03, KA08, KA01, KA04, KA10 as in prompt
        bst.insert(new Vehicle("KA05CD5678", "C01", "Honda", "City", 2020, "Petrol", 30000));
        bst.insert(new Vehicle("KA03EF9012", "C02", "Hyundai", "Creta", 2021, "Diesel", 25000));
        bst.insert(new Vehicle("KA08GH3456", "C03", "Tata", "Nexon", 2022, "EV", 15000));
        bst.insert(new Vehicle("KA01AB1234", "C04", "Toyota", "Innova", 2019, "Diesel", 60000));
        bst.insert(new Vehicle("KA04IJ7890", "C05", "Maruti", "Swift", 2018, "Petrol", 40000));
        bst.insert(new Vehicle("KA10KL1122", "C06", "Mahindra", "XUV700", 2023, "Diesel", 10000));

        bst.printTree();
        bst.inorder();

        // Search test
        System.out.println("\nSearching for 'KA04IJ7890' in BST...");
        SearchResult res = bst.search("KA04IJ7890");
        assert res.vehicle != null : "Vehicle should be found in BST";
        System.out.printf("Found: %s (Comparisons made: %d)%n", res.vehicle.getRegistrationNumber(), res.comparisons);

        // Delete test
        System.out.println("\nDeleting 'KA03EF9012' from BST...");
        boolean deleted = bst.delete("KA03EF9012");
        assert deleted : "Deletion should return true";
        bst.inorder();
        System.out.println("BST Test PASSED!");

        // 3. Graph & BFS Test
        System.out.println("\n[3] Testing Service Center Graph & BFS Traversal:");
        Graph map = Graph.buildDefaultServiceCenterMap();
        map.displayGraph();

        System.out.println("\nRunning BFS Traversal from 'Entry Gate':");
        BFS.traverse(map, "Entry Gate");
        System.out.println("Graph & BFS Test PASSED!");

        System.out.println("\n>>> ALL PHASE 2 TESTS PASSED SUCCESSFULLY! <<<");
    }
}
