package medium;

import common.TreeNode;

// https://leetcode.com/problems/binary-tree-upside-down/
public class BinaryTreeUpsideDown {
    public TreeNode upsideDownBinaryTree(TreeNode root) {
        if (root == null || root.left == null)
            return root;
        TreeNode newRoot = flip(root.left, root, root.right);
        root.left = null;
        root.right = null;
        return newRoot;
    }

    private TreeNode flip(TreeNode root, TreeNode parent, TreeNode parentsRight) {
        TreeNode left = root.left;
        TreeNode right = root.right;
        root.left = parentsRight;
        root.right = parent;
        if (left == null)
            return root;
        return flip(left, root, right);
    }

    /*
     * Revision Note — Binary Tree Upside Down (Medium)
     *
     * Pattern: in-place pointer reversal along the left spine. It's Reverse Linked List where each
     * node also carries its right sibling along.
     *
     * Key insight: only the left spine moves. Walking down it, each spine node's new left is its
     * parent's old right child, and its new right is its parent. The deepest left node becomes the
     * new root. Right nodes are leaves by guarantee, so they never need visiting.
     *
     * Gotchas:
     *  - Save a node's left and right before overwriting them, or the walk loses the next level.
     *  - The old root ends up as a leaf, so its left and right must be cleared. Otherwise 1.left
     *    still points at 2 while 2.right points at 1, and the tree loops (first draft: serialize ran
     *    out of memory on Test 1). Same as head.next = null when reversing a list. Clear them only
     *    after reading root.left and root.right.
     *  - An empty tree, or a root with no left child, comes back unchanged (first draft: a
     *    NullPointerException on Tests 2 and 3).
     *  - Starting one level higher, flip(root, null, null), handles both gotchas above: the old root
     *    gets null/null from the same two assignments every other node uses, and only root == null
     *    needs a guard.
     *
     * Complexity: O(h) time, where h is the left-spine length (at most n). O(h) recursion stack;
     * flip is tail-recursive, but Java doesn't eliminate tail calls. The loop below is O(1) space.
     *
     * Template (iterative):
     *   cur = root, parent = null, parentRight = null
     *   while cur != null:
     *       next = cur.left, nextRight = cur.right
     *       cur.left = parentRight, cur.right = parent
     *       parentRight = nextRight, parent = cur, cur = next
     *   return parent
     *
     * Alternative: bottom-up recursion. newRoot = upsideDown(root.left), then root.left.left =
     * root.right, root.left.right = root, root.left = root.right = null, return newRoot.
     */
    public static void main(String[] args) {
        BinaryTreeUpsideDown B = new BinaryTreeUpsideDown();

        // Test 1: LeetCode example 1 — 4 becomes the root, with its old sibling 5 on the left and its
        // old parent 2 on the right
        System.out.println("Test 1: " + TreeNode.serialize(B.upsideDownBinaryTree(TreeNode.createTree(1, 2, 3, 4, 5))) + " (Expected: [4,5,2,null,null,3,1])");

        // Test 2: LeetCode example 2 — empty tree. Reading root.left threw a NullPointerException in
        // the first draft
        System.out.println("Test 2: " + TreeNode.serialize(B.upsideDownBinaryTree(TreeNode.createTree())) + " (Expected: [])");

        // Test 3: LeetCode example 3 — one node, no left child to flip into. The first draft called
        // flip(null, …) and threw
        System.out.println("Test 3: " + TreeNode.serialize(B.upsideDownBinaryTree(TreeNode.createTree(1))) + " (Expected: [1])");

        // Test 4: left children only — there are no right siblings, so every new left is null and the
        // result leans right
        System.out.println("Test 4: " + TreeNode.serialize(B.upsideDownBinaryTree(TreeNode.createTree(1, 2, null, 3))) + " (Expected: [3,null,2,null,1])");

        // Test 5: three nodes — the smallest flip with a right sibling. The first draft left
        // 1.left = 2, so 2 → 1 → 2 looped
        System.out.println("Test 5: " + TreeNode.serialize(B.upsideDownBinaryTree(TreeNode.createTree(1, 2, 3))) + " (Expected: [2,3,1])");

        // Test 6: the deepest left node (6) has no right sibling, so the new root has no left child
        System.out.println("Test 6: " + TreeNode.serialize(B.upsideDownBinaryTree(TreeNode.createTree(1, 2, 3, 4, 5, null, null, 6))) + " (Expected: [6,null,4,5,2,null,null,3,1])");

        // Test 7: four levels — each right node becomes the left child of its own sibling (3 under 2,
        // 5 under 4, 7 under 6, 9 under 8)
        System.out.println("Test 7: " + TreeNode.serialize(B.upsideDownBinaryTree(TreeNode.createTree(1, 2, 3, 4, 5, null, null, 6, 7, null, null, 8, 9))) + " (Expected: [8,9,6,null,null,7,4,null,null,5,2,null,null,3,1])");

        // Test 8: two nodes, root with only a left child — the smallest input that hit the loop
        // (2.right = 1 while 1.left was still 2)
        System.out.println("Test 8: " + TreeNode.serialize(B.upsideDownBinaryTree(TreeNode.createTree(1, 2))) + " (Expected: [2,null,1])");
    }
}
