package medium;

import java.util.HashMap;

// https://leetcode.com/problems/validate-binary-tree-nodes/
public class ValidateBinaryTreeNodes {
    public boolean validateBinaryTreeNodes(int n, int[] leftChild, int[] rightChild) {
        HashMap<Integer, BinaryTreeNode> nodes = new HashMap<>();
        for (int i = 0; i < n; i++)
            nodes.put(i, new BinaryTreeNode(i));
        for (int i = 0; i < n; i++) {
            BinaryTreeNode node = nodes.get(i);
            BinaryTreeNode left = leftChild[i] == -1 ? null : nodes.get(leftChild[i]);
            BinaryTreeNode right = rightChild[i] == -1 ? null : nodes.get(rightChild[i]);
            if (left != null && left.parent != null)
                return false;
            node.left = left;
            if (left != null)
                left.parent = node;
            if (right != null && right.parent != null)
                return false;
            node.right = right;
            if (right != null)
                right.parent = node;
        }
        int rootCount = 0;
        int root = -1;
        for (int i = 0; i < n; i++) {
            if (nodes.get(i).parent == null) {
                root = i;
                rootCount++;
            }
        }
        if(rootCount != 1)
            return false;
        return countNodes(nodes.get(root)) == n;
    }

    private int countNodes(BinaryTreeNode root) {
        if (root == null)
            return 0;
        return 1 + countNodes(root.left) + countNodes(root.right);
    }

    class BinaryTreeNode {
        public int val;
        public BinaryTreeNode left;
        public BinaryTreeNode right;
        public BinaryTreeNode parent;

        BinaryTreeNode() {}

        BinaryTreeNode(int val) {
            this.val = val;
        }
    }

    /*
     * Revision Note — Validate Binary Tree Nodes (Medium)
     *
     * Pattern: tree validation on a directed parent → child graph. Three checks, all needed:
     *   1. every node has at most one parent
     *   2. exactly one node has no parent: the root
     *   3. a traversal from the root reaches all n nodes
     *
     * Key insight: checks 1 and 2 force exactly n − 1 links, but n − 1 links don't make a tree. A
     * cycle can sit beside a real root with every node still having one parent (Test 7). It's the
     * same split as 261 Graph Valid Tree: n − 1 edges AND connected. Check 3 is the "connected" half.
     *
     * Gotchas:
     *  - The root isn't always node 0, so find it rather than assume it (Test 5).
     *  - The same node as both children is two parents from one node. Linking left before checking
     *    right catches it (Test 6).
     *  - A cycle with no root at all fails check 2 with zero roots (Test 3). A cycle next to a real
     *    root passes checks 1 and 2, and only the count catches it (Test 7, the first draft's bug).
     *  - Two separate trees fail check 2 with two roots (Test 8).
     *  - countNodes needs no visited set. Once every node has at most one parent, no cycle can be
     *    reachable from the root: the node where the path enters the cycle would have two parents,
     *    and the root has none, so it can't be on a cycle either. The recursion always ends.
     *  - The recursion goes n deep on a chain (10^4). That's fine in Java (a 10^4 chain runs in a few
     *    ms), but an iterative stack avoids the question entirely.
     *
     * Complexity: O(n) time (each node linked once and counted once), O(n) space (the map, the node
     * objects and the recursion stack).
     *
     * Template:
     *   parents = int[n]
     *   for i: for c in (left[i], right[i]): if c != -1: if ++parents[c] > 1: return false
     *   roots = nodes with parents == 0;  if roots.size != 1: return false
     *   return count(root) == n          // count(v) = v == -1 ? 0 : 1 + count(left[v]) + count(right[v])
     *
     * Alternative: union-find. For each link p → c: if c already has a parent, or find(p) == find(c)
     * (the link would close a cycle), return false; otherwise union them. At the end the answer is
     * "exactly one component". Same O(n·α(n)), and no separate traversal.
     */
    public static void main(String[] args) {
        ValidateBinaryTreeNodes V = new ValidateBinaryTreeNodes();

        // Test 1: LeetCode example 1 — root 0, children 1 and 2, and 2 → 3
        System.out.println("Test 1: " + V.validateBinaryTreeNodes(4, new int[]{1, -1, 3, -1}, new int[]{2, -1, -1, -1}) + " (Expected: true)");

        // Test 2: LeetCode example 2 — node 3 is a child of both 1 and 2
        System.out.println("Test 2: " + V.validateBinaryTreeNodes(4, new int[]{1, -1, 3, -1}, new int[]{2, 3, -1, -1}) + " (Expected: false)");

        // Test 3: LeetCode example 3 — 0 and 1 point at each other, so there's no root at all
        System.out.println("Test 3: " + V.validateBinaryTreeNodes(2, new int[]{1, 0}, new int[]{-1, -1}) + " (Expected: false)");

        // Test 4: a single node — it's the root and the whole tree
        System.out.println("Test 4: " + V.validateBinaryTreeNodes(1, new int[]{-1}, new int[]{-1}) + " (Expected: true)");

        // Test 5: n = 4 with edges 2→1, 2→0, 0→3 — a valid tree whose root is 2, not 0
        System.out.println("Test 5: " + V.validateBinaryTreeNodes(4, new int[]{3, -1, 1, -1}, new int[]{-1, -1, 0, -1}) + " (Expected: true)");

        // Test 6: the same node as both children — node 1 gets two parent links from node 0
        System.out.println("Test 6: " + V.validateBinaryTreeNodes(2, new int[]{1, -1}, new int[]{1, -1}) + " (Expected: false)");

        // Test 7: n = 4 with edges 0→1, 2→3, 3→2 — one parent each and one root (0), but 2 and 3 form
        // a loop the root never reaches. Parent and root checks alone returned true here
        System.out.println("Test 7: " + V.validateBinaryTreeNodes(4, new int[]{1, -1, 3, 2}, new int[]{-1, -1, -1, -1}) + " (Expected: false)");

        // Test 8: n = 4 with edges 0→1, 2→3 — two separate trees, so two roots
        System.out.println("Test 8: " + V.validateBinaryTreeNodes(4, new int[]{1, -1, 3, -1}, new int[]{-1, -1, -1, -1}) + " (Expected: false)");
    }
}
