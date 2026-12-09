# Smart Car Service Center Management System Using Data Structures

A comprehensive, academic **Data Structures and Algorithms (DSA)** practical project implemented in **Java**.

This project models the complete operational workflow of a smart automobile service center. Unlike generic CRUD applications, **every core data structure and algorithm is custom-built from scratch without relying on Java's built-in collection classes (`ArrayList`, `LinkedList`, `Stack`, `Queue`, `PriorityQueue`, `HashMap`, `TreeMap`)**.

---

## 📑 Table of Contents
1. [Project Objectives](#-project-objectives)
2. [Data Structure & Algorithm Mapping](#-data-structure--algorithm-mapping)
3. [System Architecture](#-system-architecture)
4. [Workflow & Features](#-workflow--features)
5. [Complexity Analysis & Viva Cheat Sheet](#-complexity-analysis--viva-cheat-sheet)
6. [Compilation & Execution](#-compilation--execution)
7. [Viva Voce Q&A Reference](#-viva-voce-qa-reference)

---

## 🎯 Project Objectives
- Manage the complete lifecycle: Customer Arrival $\to$ Vehicle Registration $\to$ Service Request Inspection $\to$ Priority Assignment $\to$ Queue Processing $\to$ Greedy Mechanic Allocation $\to$ Service Completion $\to$ Itemized Tax Billing $\to$ LIFO Stack History.
- Provide manual node/pointer-based implementations for all linear and hierarchical structures.
- Demonstrate time and space complexity trade-offs suitable for project presentation and viva examination.

---

## 🧩 Data Structure & Algorithm Mapping

| # | Data Structure / Algorithm | Service Center Practical Application | Why This Specific Structure? |
|---|-----------------------------|--------------------------------------|------------------------------|
| **1** | **Singly Linked List** | Vehicle Registry, Customer Registry, Vehicle Service History | Dynamic size, $O(1)$ insertions with tail pointer, node pointer demonstration. |
| **2** | **FIFO Queue** | Normal Waiting Vehicles Line | Strict First-Come, First-Served fairness ($O(1)$ enqueue & dequeue). |
| **3** | **Priority Queue** | Emergency & High-Priority Vehicles | Safety-critical requests (brake/engine breakdown) jump ahead; strictly preserves FIFO arrival order for identical priorities. |
| **4** | **LIFO Stack** | Recently Completed Services / Operation Audit | Last-In, First-Out allows inspecting the most recently completed job, undoing status, or printing last invoice ($O(1)$ push/pop). |
| **5** | **Binary Tree** | Department & Service Hierarchy | Organizes service departments hierarchically (HQ $\to$ Mechanical & General $\to$ Engine, Brake, Oil, AC) with Inorder, Preorder, and Postorder traversals. |
| **6** | **Binary Search Tree (BST)** | Vehicle Registration Index & Search | Logarithmic lookup ($O(\log n)$ average) by registration number; Inorder traversal naturally outputs vehicles in alphabetical order. |
| **7** | **Graph (Adjacency List)** | Facility Layout & Area Navigation | Models physical service center zones (Entry, Inspection, Bay, Parts, Wash, Billing, Delivery) and walkways without matrix overhead. |
| **8** | **BFS (Breadth-First Search)** | Facility Route & Zone Discovery | Traverses zones layer-by-layer using our custom FIFO Queue to discover reachable areas and count zone hops ($O(V + E)$). |
| **9** | **Linear Search** | Sequential Scan by ID/Reg Number | Baseline search ($O(n)$) inspecting raw unsorted vehicle and customer records with comparison counters. |
| **10** | **Binary Search** | Logarithmic Vehicle Lookup | Fast probe search ($O(\log n)$) on an array pre-sorted by registration number, showing low/mid/high iterations. |
| **11** | **Insertion Sort** | Sorting Vehicles & Service Costs | In-place, stable sort ($O(n^2)$ worst, $O(n)$ best) ideal for organizing vehicle arrays and service expense reports. |
| **12** | **Greedy Algorithm** | Dynamic Mechanic Allocation | At each vehicle dispatch, greedily picks the locally best available mechanic based on specialization match and lowest active workload. |

---

## 📂 System Architecture

```
CarServiceManagement/
├── src/
│   ├── model/
│   │   ├── Customer.java               # Customer information (ID, name, phone, email)
│   │   ├── Vehicle.java                # Vehicle entity with custom LinkedList serviceHistory
│   │   ├── ServiceRequest.java         # Service request, priority level, status, assigned mechanic
│   │   ├── ServiceRecord.java          # Historical service log item
│   │   ├── Mechanic.java               # Mechanic details, specialization, workload, availability
│   │   ├── Bill.java                   # Itemized invoice with parts, labour, discount, and 18% GST
│   │   ├── PriorityLevel.java          # EMERGENCY(1), HIGH(2), MEDIUM(3), NORMAL(4)
│   │   └── ServiceStatus.java          # WAITING, INSPECTION, ASSIGNED, IN_SERVICE, COMPLETED, BILLED
│   │
│   ├── datastructures/
│   │   ├── Node.java                   # Generic singly-linked node (data, next)
│   │   ├── LinkedList.java             # Custom generic Singly Linked List
│   │   ├── Queue.java                  # Custom generic FIFO Queue using nodes
│   │   ├── PriorityQueue.java          # Custom Priority Queue with FIFO tie-breaking
│   │   ├── Stack.java                  # Custom generic LIFO Stack using nodes
│   │   ├── TreeNode.java               # Node for hierarchical department tree
│   │   ├── BinaryTree.java             # Department hierarchy binary tree with traversals & ASCII render
│   │   ├── BSTNode.java                # Node for Vehicle Binary Search Tree
│   │   ├── BinarySearchTree.java       # Vehicle BST (insert, search, delete, traversals, ASCII render)
│   │   └── Graph.java                  # Service center layout graph using custom Adjacency List
│   │
│   ├── algorithms/
│   │   ├── LinearSearch.java           # Sequential search with step-by-step comparison counting
│   │   ├── BinarySearch.java           # O(log n) search on sorted arrays with probe traces
│   │   ├── InsertionSort.java          # In-place insertion sort for vehicles & costs
│   │   ├── BFS.java                    # Breadth-First Search using custom Queue
│   │   └── GreedyMechanicAllocation.java # Greedy mechanic selection based on skill & load
│   │
│   ├── service/
│   │   └── CarServiceManager.java      # Central coordinator, pre-seeded demo state, workflow engine
│   │
│   └── Main.java                       # Interactive console UI, 21 operations, dashboard, viva guide
│
├── test/
│   ├── Phase1Test.java                 # Tests Linked List, Queue, Stack, Priority Queue
│   ├── Phase2Test.java                 # Tests BinaryTree, BST, Graph, BFS
│   ├── Phase3Test.java                 # Tests LinearSearch, BinarySearch, InsertionSort
│   ├── Phase4Test.java                 # Tests GreedyMechanicAllocation
│   └── EndToEndIntegrationTest.java   # Full automated integration test suite
└── README.md                           # Documentation and viva preparation manual
```

---

## ⚡ Complexity Analysis & Viva Cheat Sheet

| Component / Algorithm | Best Time | Average Time | Worst Time | Space Complexity |
|-----------------------|-----------|--------------|------------|------------------|
| **Linked List: Insert Front/End** | $O(1)$ | $O(1)$ | $O(1)$ | $O(1)$ |
| **Linked List: Delete by Value** | $O(1)$ | $O(n)$ | $O(n)$ | $O(1)$ |
| **Linked List: Search** | $O(1)$ | $O(n)$ | $O(n)$ | $O(1)$ |
| **Queue: Enqueue & Dequeue** | $O(1)$ | $O(1)$ | $O(1)$ | $O(1)$ |
| **Priority Queue: Enqueue** | $O(1)$ | $O(n)$ | $O(n)$ | $O(1)$ |
| **Priority Queue: Dequeue** | $O(1)$ | $O(1)$ | $O(1)$ | $O(1)$ |
| **Stack: Push, Pop & Peek** | $O(1)$ | $O(1)$ | $O(1)$ | $O(1)$ |
| **Binary Tree: Traversals** | $O(n)$ | $O(n)$ | $O(n)$ | $O(h)$ |
| **BST: Search / Insert / Delete** | $O(1)$ | $O(\log n)$ | $O(n)$ *(skewed)* | $O(h)$ |
| **Linear Search** | $O(1)$ | $O(n)$ | $O(n)$ | $O(1)$ |
| **Binary Search** | $O(1)$ | $O(\log n)$ | $O(\log n)$ | $O(1)$ |
| **Insertion Sort** | $O(n)$ *(sorted)* | $O(n^2)$ | $O(n^2)$ *(reverse)* | $O(1)$ *(in-place)* |
| **Graph BFS Traversal** | $O(V + E)$ | $O(V + E)$ | $O(V + E)$ | $O(V)$ |
| **Greedy Mechanic Allocation** | $O(M)$ | $O(M)$ | $O(M)$ | $O(1)$ |

*Note: $n$ = number of records, $h$ = tree height, $V$ = vertices/zones, $E$ = edges/walkways, $M$ = number of mechanics.*

---

## 🚀 Compilation & Execution

### 1. Compile All Files:
```powershell
javac -d bin src\model\*.java src\datastructures\*.java src\algorithms\*.java src\service\*.java src\Main.java
```

### 2. Run Main Application:
```powershell
java -cp bin Main
```

### 3. Run Automated Integration Test Suite:
```powershell
javac -d bin src\model\*.java src\datastructures\*.java src\algorithms\*.java src\service\*.java src\Main.java test\EndToEndIntegrationTest.java
java -ea -cp bin test.EndToEndIntegrationTest
```

---

## 🎓 Viva Voce Q&A Reference

### Q1: Why did you implement custom data structures instead of using `java.util`?
> **Answer**: `java.util` classes like `ArrayList` and `HashMap` hide internal pointers, resizing mechanisms, and memory management. Manually implementing `Node<T>`, `LinkedList<T>`, `Queue<T>`, `Stack<T>`, `BSTNode`, and `Graph` proves a clear understanding of dynamic pointer manipulation, memory allocation, and foundational data structures.

### Q2: How does your Priority Queue guarantee First-In, First-Out (FIFO) order for vehicles of equal priority?
> **Answer**: During insertion, the algorithm traverses nodes until `current.next.priorityRank <= newPriority`. Because we skip over nodes with equal priority rank, the new node is placed *behind* earlier arrivals having the identical priority. This ensures strict FIFO fairness within the same priority tier.

### Q3: Why does BST Inorder Traversal display vehicles in sorted order?
> **Answer**: In a Binary Search Tree, by definition, all nodes in the left subtree have keys smaller than the root, and all nodes in the right subtree have keys greater than the root. Inorder traversal visits `Left Subtree -> Root -> Right Subtree` recursively, which naturally outputs keys in ascending (alphabetical) order in $O(n)$ time.

### Q4: Why is the mechanic allocation strategy classified as a "Greedy Algorithm"?
> **Answer**: At each scheduling step, when a vehicle is ready for service, the algorithm makes the locally optimal choice right now—selecting the available mechanic with matching specialization and lowest active workload—without predicting or waiting for future arrivals. It adheres to the **Greedy Choice Property** and avoids exponential global scheduling overhead.

### Q5: What is the difference between Linear Search and Binary Search in your system?
> **Answer**: Linear Search examines raw vehicle arrays sequentially one by one ($O(n)$ time, works on unsorted data). Binary Search repeatedly divides a sorted search interval in half ($O(\log n)$ time), reducing the search space exponentially with each probe. In our test, Binary Search located the target in just 3 probes compared to Linear Search's 4 comparisons.
