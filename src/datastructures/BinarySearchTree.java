package datastructures;

import model.Vehicle;

/**
 * Custom Binary Search Tree (BST) for Vehicle Registration Records.
 * 
 * Keys are vehicle registration numbers compared lexicographically.
 * 
 * Time Complexities (Viva reference):
 * - Search:  Average O(log n), Worst O(n) (unbalanced/skewed tree)
 * - Insert:  Average O(log n), Worst O(n)
 * - Delete:  Average O(log n), Worst O(n)
 * - Inorder Traversal: O(n) (produces naturally sorted sequence of vehicles)
 * - Space Complexity: O(h) recursion stack
 */
public class BinarySearchTree {
    private BSTNode root;
    private int size;

    public BinarySearchTree() {
        this.root = null;
        this.size = 0;
    }

    /**
     * Inserts a vehicle into the BST based on registration number.
     * @return true if inserted, false if duplicate registration exists.
     */
    public boolean insert(Vehicle vehicle) {
        if (vehicle == null || vehicle.getRegistrationNumber() == null) {
            return false;
        }
        int initialSize = size;
        root = insertRec(root, vehicle);
        return size > initialSize;
    }

    private BSTNode insertRec(BSTNode current, Vehicle vehicle) {
        if (current == null) {
            size++;
            return new BSTNode(vehicle);
        }

        String key = vehicle.getRegistrationNumber().toUpperCase().trim();
        int cmp = key.compareTo(current.key);

        if (cmp < 0) {
            current.left = insertRec(current.left, vehicle);
        } else if (cmp > 0) {
            current.right = insertRec(current.right, vehicle);
        } else {
            // Duplicate registration number not allowed
            System.out.printf("  [BST Warning] Duplicate vehicle registration '%s' not inserted.%n", key);
        }

        return current;
    }

    /**
     * Searches for a vehicle by registration number.
     * Returns the Vehicle if found, null otherwise.
     * Tracks comparison count for viva demonstration.
     */
    public SearchResult search(String regNumber) {
        if (regNumber == null) return new SearchResult(null, 0);
        String targetKey = regNumber.toUpperCase().trim();
        int[] comparisons = new int[]{0};
        Vehicle found = searchRec(root, targetKey, comparisons);
        return new SearchResult(found, comparisons[0]);
    }

    private Vehicle searchRec(BSTNode current, String targetKey, int[] comparisons) {
        if (current == null) {
            return null;
        }

        comparisons[0]++;
        int cmp = targetKey.compareTo(current.key);

        if (cmp == 0) {
            return current.vehicle;
        } else if (cmp < 0) {
            return searchRec(current.left, targetKey, comparisons);
        } else {
            return searchRec(current.right, targetKey, comparisons);
        }
    }

    /**
     * Helper record/class for returning search result along with step count.
     */
    public static class SearchResult {
        public Vehicle vehicle;
        public int comparisons;

        public SearchResult(Vehicle vehicle, int comparisons) {
            this.vehicle = vehicle;
            this.comparisons = comparisons;
        }
    }

    /**
     * Deletes a vehicle by registration number.
     * Handles: Leaf node, Single-child node, Two-children node (inorder successor).
     * @return true if deleted, false if not found.
     */
    public boolean delete(String regNumber) {
        if (regNumber == null) return false;
        String targetKey = regNumber.toUpperCase().trim();
        int initialSize = size;
        root = deleteRec(root, targetKey);
        return size < initialSize;
    }

    private BSTNode deleteRec(BSTNode current, String targetKey) {
        if (current == null) {
            return null;
        }

        int cmp = targetKey.compareTo(current.key);
        if (cmp < 0) {
            current.left = deleteRec(current.left, targetKey);
        } else if (cmp > 0) {
            current.right = deleteRec(current.right, targetKey);
        } else {
            // Target found: perform deletion
            size--;

            // Case 1 & 2: Node has 0 or 1 child
            if (current.left == null) {
                return current.right;
            } else if (current.right == null) {
                return current.left;
            }

            // Case 3: Node with 2 children
            // Find smallest in right subtree (Inorder Successor)
            BSTNode minNode = findMin(current.right);
            current.key = minNode.key;
            current.vehicle = minNode.vehicle;

            // Delete the inorder successor from right subtree
            // Re-increment size temporarily because deleteRec will decrement it
            size++;
            current.right = deleteRec(current.right, minNode.key);
        }

        return current;
    }

    private BSTNode findMin(BSTNode node) {
        while (node.left != null) {
            node = node.left;
        }
        return node;
    }

    /**
     * Inorder Traversal (Left, Root, Right).
     * Displays vehicles in sorted alphabetical order by registration number.
     */
    public void inorder() {
        if (root == null) {
            System.out.println("  (BST is empty)");
            return;
        }
        System.out.println("  === BST Inorder Traversal (Alphabetically Sorted) ===");
        int[] counter = new int[]{1};
        inorderRec(root, counter);
        System.out.println("  ===================================================");
    }

    private void inorderRec(BSTNode current, int[] counter) {
        if (current != null) {
            inorderRec(current.left, counter);
            System.out.printf("  [%d] Key: %-12s | %s%n",
                    counter[0]++, current.key, current.vehicle);
            inorderRec(current.right, counter);
        }
    }

    /**
     * Preorder Traversal (Root, Left, Right).
     */
    public void preorder() {
        if (root == null) {
            System.out.println("  (BST is empty)");
            return;
        }
        System.out.println("  === BST Preorder Traversal (Root -> Left -> Right) ===");
        preorderRec(root);
        System.out.println("\n  ======================================================");
    }

    private void preorderRec(BSTNode current) {
        if (current != null) {
            System.out.print("[" + current.key + "] ");
            preorderRec(current.left);
            preorderRec(current.right);
        }
    }

    /**
     * Postorder Traversal (Left, Right, Root).
     */
    public void postorder() {
        if (root == null) {
            System.out.println("  (BST is empty)");
            return;
        }
        System.out.println("  === BST Postorder Traversal (Left -> Right -> Root) ===");
        postorderRec(root);
        System.out.println("\n  =======================================================");
    }

    private void postorderRec(BSTNode current) {
        if (current != null) {
            postorderRec(current.left);
            postorderRec(current.right);
            System.out.print("[" + current.key + "] ");
        }
    }

    /**
     * Visual ASCII tree print.
     */
    public void printTree() {
        if (root == null) {
            System.out.println("  (BST is empty)");
            return;
        }
        System.out.println("\n  === VEHICLE BST STRUCTURE ===");
        printTreeHelper(root, "", true);
        System.out.println("  ==============================\n");
    }

    private void printTreeHelper(BSTNode node, String prefix, boolean isTail) {
        if (node != null) {
            System.out.println("  " + prefix + (isTail ? "\\-- " : "+-- ") + node.key);
            if (node.left != null || node.right != null) {
                if (node.left != null) {
                    printTreeHelper(node.left, prefix + (isTail ? "    " : "|   "), node.right == null);
                }
                if (node.right != null) {
                    printTreeHelper(node.right, prefix + (isTail ? "    " : "|   "), true);
                }
            }
        }
    }

    public int size() {
        return size;
    }

    public boolean isEmpty() {
        return root == null;
    }
}
