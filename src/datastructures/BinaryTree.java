package datastructures;


public class BinaryTree {
    private TreeNode root;

    public BinaryTree() {
        this.root = null;
    }

    public BinaryTree(TreeNode root) {
        this.root = root;
    }

    public TreeNode getRoot() {
        return root;
    }

    public void setRoot(TreeNode root) {
        this.root = root;
    }

    /**
     * Builds the standard Service Center Department Hierarchy specified in requirements.
     */
    public static BinaryTree buildDefaultHierarchy() {
        TreeNode engineNode = new TreeNode("Engine Repairs");
        TreeNode brakeNode = new TreeNode("Brake Systems");
        TreeNode oilNode = new TreeNode("Oil & Lubricants");
        TreeNode acNode = new TreeNode("AC & Climate");

        TreeNode mechanical = new TreeNode("Mechanical Dept", engineNode, brakeNode);
        TreeNode general = new TreeNode("General Services", oilNode, acNode);

        TreeNode rootNode = new TreeNode("SERVICE CENTER HQ", mechanical, general);
        return new BinaryTree(rootNode);
    }

    /**
     * Inorder Traversal: Left -> Root -> Right
     */
    public void inorder() {
        System.out.print("  Inorder Traversal   (Left -> Root -> Right) : ");
        inorderHelper(root);
        System.out.println();
    }

    private void inorderHelper(TreeNode node) {
        if (node != null) {
            inorderHelper(node.left);
            System.out.print("[" + node.data + "] ");
            inorderHelper(node.right);
        }
    }

    /**
     * Preorder Traversal: Root -> Left -> Right
     */
    public void preorder() {
        System.out.print("  Preorder Traversal  (Root -> Left -> Right) : ");
        preorderHelper(root);
        System.out.println();
    }

    private void preorderHelper(TreeNode node) {
        if (node != null) {
            System.out.print("[" + node.data + "] ");
            preorderHelper(node.left);
            preorderHelper(node.right);
        }
    }

    /**
     * Postorder Traversal: Left -> Right -> Root
     */
    public void postorder() {
        System.out.print("  Postorder Traversal (Left -> Right -> Root) : ");
        postorderHelper(root);
        System.out.println();
    }

    private void postorderHelper(TreeNode node) {
        if (node != null) {
            postorderHelper(node.left);
            postorderHelper(node.right);
            System.out.print("[" + node.data + "] ");
        }
    }

    /**
     * Prints an ASCII visualization of the tree structure.
     */
    public void printTree() {
        System.out.println("\n  === SERVICE CENTER HIERARCHICAL TREE ===");
        printTreeHelper(root, "", true);
        System.out.println("  ========================================\n");
    }

    private void printTreeHelper(TreeNode node, String prefix, boolean isTail) {
        if (node != null) {
            System.out.println("  " + prefix + (isTail ? "\\-- " : "+-- ") + node.data);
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
}
