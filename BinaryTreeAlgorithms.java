import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Set;
import java.util.TreeMap;

public class BinaryTreeAlgorithms {

    // The traversals collect the values in one StringBuilder for the whole
    // tree. Joining strings with + would copy the text again at every node.
    // They use their own stack instead of recursion, so they also work for
    // very deep trees.

    // Preorder traversal of a binary tree.
    // Returns a string of the node values in preorder
    // (root, left, right).
    // The right child is pushed first, so the left child is on top of the
    // stack and comes out first.
    public static String preorder(BinaryTree tree) {
        StringBuilder output = new StringBuilder();
        if (tree == null || !tree.hasItem()) {
            return "";
        }
        Deque<BinaryTree> stack = new ArrayDeque<>();
        stack.push(tree);
        while (!stack.isEmpty()) {
            BinaryTree node = stack.pop();
            output.append(" ").append(node.getItem());
            if (node.hasRight()) {
                stack.push(node.getRight());
            }
            if (node.hasLeft()) {
                stack.push(node.getLeft());
            }
        }
        return output.toString();
    }

    // Postorder traversal of a binary tree.
    // Returns a string of the node values in postorder
    // (left, right, root).
    // Trick: postorder read backwards is root, right, left. That is a
    // preorder with the two sides swapped, which is easy with a stack. Every
    // visited node goes onto a second stack, and taking them off again turns
    // the order around.
    public static String postorder(BinaryTree tree) {
        if (tree == null || !tree.hasItem()) {
            return "";
        }
        Deque<BinaryTree> stack = new ArrayDeque<>();
        Deque<BinaryTree> reversed = new ArrayDeque<>();
        stack.push(tree);
        while (!stack.isEmpty()) {
            BinaryTree node = stack.pop();
            reversed.push(node);
            // Left first, so the right child comes out of the stack first
            if (node.hasLeft()) {
                stack.push(node.getLeft());
            }
            if (node.hasRight()) {
                stack.push(node.getRight());
            }
        }
        StringBuilder output = new StringBuilder();
        while (!reversed.isEmpty()) {
            output.append(" ").append(reversed.pop().getItem());
        }
        return output.toString();
    }

    // Inorder traversal of a binary tree.
    // Returns a string of the node values in inorder
    // (left, root, right).
    // toSortedList already collects the values in exactly this order, so
    // inorder only joins them into a string. The loop there works for every
    // binary tree, not only for search trees.
    public static String inorder(BinaryTree tree) {
        return joined(toSortedList(tree));
    }

    // Level order traversal (breadth-first search): visits the tree level
    // by level, from left to right. The queue holds the nodes that were
    // discovered but not visited yet: first in, first out.
    public static String levelorder(BinaryTree tree) {
        if (tree == null || !tree.hasItem()) {
            return "";
        }
        StringBuilder output = new StringBuilder();
        Queue<BinaryTree> queue = new ArrayDeque<>();
        queue.add(tree);
        while (!queue.isEmpty()) {
            BinaryTree node = queue.remove();
            output.append(" ").append(node.getItem());
            addChildren(node, queue);
        }
        return output.toString();
    }

    // The values of the tree grouped by level: the first list holds the
    // root, the second its children, and so on. Uses the same idea as
    // height: at the start of each round the queue holds exactly one level.
    // The number of lists is height + 1, an empty tree gives no list at all.
    public static List<List<Integer>> levels(BinaryTree tree) {
        List<List<Integer>> levels = new ArrayList<>();
        if (tree == null || !tree.hasItem()) {
            return levels;
        }
        Queue<BinaryTree> queue = new ArrayDeque<>();
        queue.add(tree);
        while (!queue.isEmpty()) {
            List<Integer> level = new ArrayList<>();
            int nodesOnLevel = queue.size();
            for (int i = 0; i < nodesOnLevel; i++) {
                BinaryTree node = queue.remove();
                level.add(node.getItem());
                addChildren(node, queue);
            }
            levels.add(level);
        }
        return levels;
    }

    // Zigzag level order: like levels, but every second level is read from
    // right to left. The root level goes from left to right, the next one
    // back from right to left, and so on. Example: 50 30 70 20 40 60 80
    // gives [[50], [70, 30], [20, 40, 60, 80]].
    // Builds the normal levels first and turns around the lists at odd
    // positions (1, 3, 5, ...). The queue in levels has to add the children
    // from left to right anyway, so changing the direction afterwards is
    // simpler than changing it while visiting.
    public static List<List<Integer>> zigzagLevels(BinaryTree tree) {
        List<List<Integer>> levels = levels(tree);
        for (int i = 1; i < levels.size(); i += 2) {
            Collections.reverse(levels.get(i));
        }
        return levels;
    }

    // Width of the tree: the largest number of nodes on one level. Empty
    // tree: 0, single node: 1. A perfect tree of height h is widest at the
    // bottom with 2^h nodes, a chain has width 1 however long it is.
    // Uses the same level loop as levels and height, but only keeps the
    // largest level size instead of all the values.
    public static int width(BinaryTree tree) {
        if (tree == null || !tree.hasItem()) {
            return 0;
        }
        int width = 0;
        Queue<BinaryTree> queue = new ArrayDeque<>();
        queue.add(tree);
        while (!queue.isEmpty()) {
            int nodesOnLevel = queue.size();
            width = Math.max(width, nodesOnLevel);
            for (int i = 0; i < nodesOnLevel; i++) {
                addChildren(queue.remove(), queue);
            }
        }
        return width;
    }

    // The values you would see when looking at the tree from the right
    // side: the last node of every level, from the root down. Example: for
    // 50 30 70 20 40 60 80 it is [50, 70, 80]. A node on the left can be
    // seen too, if nothing on its level is further to the right: in the tree
    // 1 with children 2 and 3, where only 2 has a child 4, it is [1, 3, 4].
    // The level loop adds the children from left to right, so the last node
    // taken out in a round is the rightmost one of that level.
    public static List<Integer> rightView(BinaryTree tree) {
        List<Integer> view = new ArrayList<>();
        if (tree == null || !tree.hasItem()) {
            return view;
        }
        Queue<BinaryTree> queue = new ArrayDeque<>();
        queue.add(tree);
        while (!queue.isEmpty()) {
            int nodesOnLevel = queue.size();
            for (int i = 0; i < nodesOnLevel; i++) {
                BinaryTree node = queue.remove();
                if (i == nodesOnLevel - 1) {
                    view.add(node.getItem());
                }
                addChildren(node, queue);
            }
        }
        return view;
    }

    // The values you would see when looking at the tree from the left side:
    // the first node of every level, from the root down. The mirror image of
    // rightView. Example: for 50 30 70 20 40 60 80 it is [50, 30, 20]. A
    // node on the right can be seen too, if it is alone on its level: in
    // 50 30 70 with 80 below 70, it is [50, 30, 80].
    // The same level loop as rightView, only the node taken out first in a
    // round counts, because the children are added from left to right.
    public static List<Integer> leftView(BinaryTree tree) {
        List<Integer> view = new ArrayList<>();
        if (tree == null || !tree.hasItem()) {
            return view;
        }
        Queue<BinaryTree> queue = new ArrayDeque<>();
        queue.add(tree);
        while (!queue.isEmpty()) {
            int nodesOnLevel = queue.size();
            for (int i = 0; i < nodesOnLevel; i++) {
                BinaryTree node = queue.remove();
                if (i == 0) {
                    view.add(node.getItem());
                }
                addChildren(node, queue);
            }
        }
        return view;
    }

    // The values grouped by column, from the leftmost column to the
    // rightmost one. The root is in column 0, a left child one column to the
    // left of its parent and a right child one column to the right. Inside a
    // column, the values come from top to bottom, and on the same level from
    // left to right. Example: 50 30 70 20 40 60 80 gives
    // [[20], [30], [50, 40, 60], [70], [80]]: 40 (left, then right) and 60
    // (right, then left) end up under the root.
    // The two queues move in step, like in hasPathSum: the column taken from
    // "columns" belongs to the node taken from "nodes". Visiting in level
    // order puts the values of a column in the right order by itself. A
    // TreeMap keeps its keys sorted, so the columns come out from left to
    // right, also the negative ones.
    public static List<List<Integer>> verticalOrder(BinaryTree tree) {
        TreeMap<Integer, List<Integer>> byColumn = new TreeMap<>();
        if (tree != null && tree.hasItem()) {
            Queue<BinaryTree> nodes = new ArrayDeque<>();
            Queue<Integer> columns = new ArrayDeque<>();
            nodes.add(tree);
            columns.add(0);
            while (!nodes.isEmpty()) {
                BinaryTree node = nodes.remove();
                int column = columns.remove();
                if (!byColumn.containsKey(column)) {
                    byColumn.put(column, new ArrayList<>());
                }
                byColumn.get(column).add(node.getItem());
                if (node.hasLeft()) {
                    nodes.add(node.getLeft());
                    columns.add(column - 1);
                }
                if (node.hasRight()) {
                    nodes.add(node.getRight());
                    columns.add(column + 1);
                }
            }
        }
        return new ArrayList<>(byColumn.values());
    }

    // The values you would see when looking at the tree from above: the
    // topmost value of every column, from left to right. Example: for
    // 50 30 70 20 40 60 80 it is [20, 30, 50, 70, 80], because 40 and 60 are
    // hidden below the root. verticalOrder lists every column from top to
    // bottom, so the answer is simply the first value of each column.
    public static List<Integer> topView(BinaryTree tree) {
        List<Integer> view = new ArrayList<>();
        for (List<Integer> column : verticalOrder(tree)) {
            view.add(column.get(0));
        }
        return view;
    }

    // The values you would see when looking at the tree from below: the
    // lowest value of every column, from left to right. Example: for
    // 50 30 70 20 40 60 80 it is [20, 30, 60, 70, 80]. 40 and 60 are both at
    // the bottom of the root's column, on the same level, and then the one
    // further to the right counts, because it comes last in that column.
    // Like topView, but with the last value of each column.
    public static List<Integer> bottomView(BinaryTree tree) {
        List<Integer> view = new ArrayList<>();
        for (List<Integer> column : verticalOrder(tree)) {
            view.add(column.get(column.size() - 1));
        }
        return view;
    }

    // The values on the outline of the tree, going around it once against
    // the clock: the root, the left edge from the top down, all leaves from
    // left to right, and the right edge from the bottom up. Example: for
    // 50 30 70 20 40 60 80 it is [50, 30, 20, 40, 60, 80, 70]. Every node
    // comes only once, so the leaves at the end of both edges are not
    // repeated. A tree with only one node gives just that node.
    // The left edge starts at the left child of the root and goes left,
    // or right if there is no left child, until it reaches a leaf. The
    // right edge is the same with the sides swapped. If the root has no left
    // child, there is no left edge: in a chain to the right, only the root,
    // the leaf at the bottom and the right edge going up are left.
    // A preorder with a stack meets the leaves from left to right, so it
    // collects them. Everything uses loops, so very deep trees work, too.
    public static List<Integer> boundary(BinaryTree tree) {
        List<Integer> values = new ArrayList<>();
        if (tree == null || !tree.hasItem()) {
            return values;
        }
        values.add(tree.getItem());
        if (!tree.hasLeft() && !tree.hasRight()) {
            return values;
        }
        BinaryTree node = tree.hasLeft() ? tree.getLeft() : null;
        while (node != null && (node.hasLeft() || node.hasRight())) {
            values.add(node.getItem());
            node = node.hasLeft() ? node.getLeft() : node.getRight();
        }
        Deque<BinaryTree> stack = new ArrayDeque<>();
        stack.push(tree);
        while (!stack.isEmpty()) {
            BinaryTree next = stack.pop();
            if (!next.hasLeft() && !next.hasRight()) {
                values.add(next.getItem());
            }
            if (next.hasRight()) {
                stack.push(next.getRight());
            }
            if (next.hasLeft()) {
                stack.push(next.getLeft());
            }
        }
        // The right edge is found from the top down, but listed bottom up
        List<Integer> rightEdge = new ArrayList<>();
        node = tree.hasRight() ? tree.getRight() : null;
        while (node != null && (node.hasLeft() || node.hasRight())) {
            rightEdge.add(node.getItem());
            node = node.hasRight() ? node.getRight() : node.getLeft();
        }
        Collections.reverse(rightEdge);
        values.addAll(rightEdge);
        return values;
    }

    private static void addChildren(BinaryTree node, Queue<BinaryTree> queue) {
        if (node.hasLeft()) {
            queue.add(node.getLeft());
        }
        if (node.hasRight()) {
            queue.add(node.getRight());
        }
    }

    // All nodes of a non-empty tree in level order. Every child comes after
    // its parent, so going through the list backwards visits the children
    // before their parent. diameter, maxPathSum and maxSumWithoutNeighbors
    // use this to combine the results of both children at a node without
    // recursion.
    private static List<BinaryTree> nodesInLevelOrder(BinaryTree tree) {
        List<BinaryTree> nodes = new ArrayList<>();
        Queue<BinaryTree> queue = new ArrayDeque<>();
        queue.add(tree);
        while (!queue.isEmpty()) {
            BinaryTree node = queue.remove();
            nodes.add(node);
            addChildren(node, queue);
        }
        return nodes;
    }

    // Draws the tree turned 90 degrees to the left: the root is on the left,
    // larger values are above it and smaller values below it. Every level is
    // indented by four more spaces.
    public static String draw(BinaryTree tree) {
        StringBuilder output = new StringBuilder();
        draw(tree, 0, output);
        return output.toString();
    }

    private static void draw(BinaryTree tree, int depth, StringBuilder output) {
        if (tree == null || !tree.hasItem()) {
            return;
        }
        // Right subtree first, because the top line is printed first
        draw(tree.getRight(), depth + 1, output);
        output.append("    ".repeat(depth)).append(tree.getItem()).append("\n");
        draw(tree.getLeft(), depth + 1, output);
    }

    // Turns the tree into its mirror image: at every node, the left and the
    // right subtree swap places. The tree is changed in place. A search tree
    // lists its values in descending order afterwards, so it no longer
    // follows the search tree rule; mirroring a second time restores it.
    // Visits the nodes with a queue, so it also works for very deep trees.
    public static void mirror(BinaryTree tree) {
        if (tree == null || !tree.hasItem()) {
            return;
        }
        Queue<BinaryTree> queue = new ArrayDeque<>();
        queue.add(tree);
        while (!queue.isEmpty()) {
            BinaryTree node = queue.remove();
            BinaryTree oldLeft = node.getLeft();
            node.setLeft(node.getRight());
            node.setRight(oldLeft);
            addChildren(node, queue);
        }
    }

    // Turns the tree into a chain to the right that holds the values in
    // preorder: afterwards no node has a left child, and following the right
    // children from the root visits the values in the same order as
    // preorder. Example: 50 30 70 20 40 becomes 50 -> 30 -> 20 -> 40 -> 70.
    // The tree is changed in place, like mirror, and keeps the same nodes.
    // Call copy first to keep the original.
    // Idea: in preorder, the whole left subtree of a node comes right after
    // the node, and its last value is the rightmost node of that subtree.
    // So the right subtree is hung below that rightmost node, and the left
    // subtree moves into the place of the right one. Then the same is done
    // for the next node of the chain. No stack and no recursion are needed,
    // so it also works for very deep trees.
    public static void flatten(BinaryTree tree) {
        BinaryTree node = tree;
        while (node != null && node.hasItem()) {
            if (node.hasLeft()) {
                BinaryTree last = node.getLeft();
                while (last.hasRight()) {
                    last = last.getRight();
                }
                last.setRight(node.getRight());
                node.setRight(node.getLeft());
                node.setLeft(null);
            }
            node = node.getRight();
        }
    }

    // Returns a deep copy: new nodes with the same values in the same shape.
    // Changing the copy, for example with mirror, insert or delete, leaves
    // the original as it is. Assigning "BinaryTree b = a" would not be
    // enough, because then both variables point to the same nodes.
    // The two queues move in step: the node taken from "originals" belongs
    // to the place taken from "copies", which still needs its children.
    // An empty tree returns null.
    public static BinaryTree copy(BinaryTree tree) {
        if (tree == null || !tree.hasItem()) {
            return null;
        }
        BinaryTree root = new BinaryTree(tree.getItem());
        Queue<BinaryTree> originals = new ArrayDeque<>();
        Queue<BinaryTree> copies = new ArrayDeque<>();
        originals.add(tree);
        copies.add(root);
        while (!originals.isEmpty()) {
            BinaryTree original = originals.remove();
            BinaryTree copyNode = copies.remove();
            if (original.hasLeft()) {
                copyNode.setLeft(new BinaryTree(original.getLeft().getItem()));
                originals.add(original.getLeft());
                copies.add(copyNode.getLeft());
            }
            if (original.hasRight()) {
                copyNode.setRight(new BinaryTree(original.getRight().getItem()));
                originals.add(original.getRight());
                copies.add(copyNode.getRight());
            }
        }
        return root;
    }

    // Checks if two trees have the same shape and the same value at every
    // place. Two empty trees are the same. Equal traversals are not enough:
    // the chains 1 -> 2 (2 on the right) and 2 -> 1 (1 on the left) have
    // the same inorder, but a different shape.
    // Walks through both trees at the same time with two queues, so the
    // nodes taken out together are always at the same place.
    public static boolean sameTree(BinaryTree a, BinaryTree b) {
        boolean aEmpty = a == null || !a.hasItem();
        boolean bEmpty = b == null || !b.hasItem();
        if (aEmpty || bEmpty) {
            return aEmpty && bEmpty;
        }
        Queue<BinaryTree> queueA = new ArrayDeque<>();
        Queue<BinaryTree> queueB = new ArrayDeque<>();
        queueA.add(a);
        queueB.add(b);
        while (!queueA.isEmpty()) {
            BinaryTree nodeA = queueA.remove();
            BinaryTree nodeB = queueB.remove();
            if (nodeA.getItem() != nodeB.getItem()
                    || nodeA.hasLeft() != nodeB.hasLeft()
                    || nodeA.hasRight() != nodeB.hasRight()) {
                return false;
            }
            addChildren(nodeA, queueA);
            addChildren(nodeB, queueB);
        }
        return true;
    }

    // Checks if "part" appears somewhere in "tree" as a whole subtree: one
    // node of the tree together with everything below it is the same tree as
    // part, as sameTree defines it. Example: in 50 30 70 20 40, the tree
    // 30 20 40 is a subtree, but 30 20 alone is not, because 30 also has
    // the child 40 there. An empty part is a subtree of every tree.
    // Visits every node of the tree with a queue and compares from there.
    // sameTree stops at the first difference, usually already at the first
    // value, so most of these comparisons are very short.
    public static boolean isSubtree(BinaryTree tree, BinaryTree part) {
        if (part == null || !part.hasItem()) {
            return true;
        }
        if (tree == null || !tree.hasItem()) {
            return false;
        }
        Queue<BinaryTree> queue = new ArrayDeque<>();
        queue.add(tree);
        while (!queue.isEmpty()) {
            BinaryTree node = queue.remove();
            if (sameTree(node, part)) {
                return true;
            }
            addChildren(node, queue);
        }
        return false;
    }

    // Checks if the tree is symmetric: its left half is the mirror image of
    // its right half, so mirror would not change it. Empty trees and single
    // nodes are symmetric.
    // Works like sameTree, but compares the tree with its own mirror image
    // without building it: queueB adds the children right first, so it
    // walks through the tree as if left and right were swapped. A left child
    // on one side therefore has to match a right child on the other side.
    public static boolean isSymmetric(BinaryTree tree) {
        if (tree == null || !tree.hasItem()) {
            return true;
        }
        Queue<BinaryTree> queueA = new ArrayDeque<>();
        Queue<BinaryTree> queueB = new ArrayDeque<>();
        queueA.add(tree);
        queueB.add(tree);
        while (!queueA.isEmpty()) {
            BinaryTree nodeA = queueA.remove();
            BinaryTree nodeB = queueB.remove();
            if (nodeA.getItem() != nodeB.getItem()
                    || nodeA.hasLeft() != nodeB.hasRight()
                    || nodeA.hasRight() != nodeB.hasLeft()) {
                return false;
            }
            addChildren(nodeA, queueA);
            if (nodeB.hasRight()) {
                queueB.add(nodeB.getRight());
            }
            if (nodeB.hasLeft()) {
                queueB.add(nodeB.getLeft());
            }
        }
        return true;
    }

    // A full binary tree is a binary tree in which every node
    // has either 0 or 2 children. Visits every node with a queue,
    // so it also works for very deep trees.
    public static boolean isFull(BinaryTree tree) {
        if (tree == null || !tree.hasItem()) {
            return true;
        }
        Queue<BinaryTree> queue = new ArrayDeque<>();
        queue.add(tree);
        while (!queue.isEmpty()) {
            BinaryTree node = queue.remove();
            // Exactly one child is the only case that is not allowed
            if (node.hasLeft() != node.hasRight()) {
                return false;
            }
            addChildren(node, queue);
        }
        return true;
    }

    // A perfect binary tree is a full binary tree in which
    // all leaves are also at the same depth.
    // Every level of such a tree is full: 1 + 2 + 4 + ... nodes, which is
    // 2^(height + 1) - 1 in total. Any gap means fewer nodes, so comparing
    // the size with that number is enough. height and size use loops, so
    // this also works for very deep trees.
    public static boolean isPerfect(BinaryTree tree) {
        int height = height(tree);
        // From height 31 on, a perfect tree would have more nodes than an
        // int can count, so such a tall tree cannot be perfect. The long
        // (1L) keeps 2^31 from overflowing at height 30.
        if (height > 30) {
            return false;
        }
        return size(tree) == (1L << (height + 1)) - 1;
    }

    // A complete binary tree is filled level by level from left to right:
    // every level is full, only the last one may have free places on its
    // right end. Visited in level order, no node may follow after a gap.
    public static boolean isComplete(BinaryTree tree) {
        if (tree == null || !tree.hasItem()) {
            return true;
        }
        boolean gapFound = false;
        Queue<BinaryTree> queue = new ArrayDeque<>();
        queue.add(tree);
        while (!queue.isEmpty()) {
            BinaryTree node = queue.remove();
            if (node.hasLeft() && gapFound) {
                return false;
            }
            gapFound = gapFound || !node.hasLeft();
            if (node.hasRight() && gapFound) {
                return false;
            }
            gapFound = gapFound || !node.hasRight();
            addChildren(node, queue);
        }
        return true;
    }

    // Height of the tree: number of edges on the longest path from the
    // root to a leaf. Empty tree: -1, single node: 0.
    // Counts the levels with a queue instead of recursion, so it also works
    // for very deep trees.
    public static int height(BinaryTree tree) {
        if (tree == null || !tree.hasItem()) {
            return -1;
        }
        int height = -1;
        Queue<BinaryTree> queue = new ArrayDeque<>();
        queue.add(tree);
        while (!queue.isEmpty()) {
            height++;
            // At this point the queue holds exactly the nodes of one level.
            // Replace all of them with their children, the next level.
            int nodesOnLevel = queue.size();
            for (int i = 0; i < nodesOnLevel; i++) {
                addChildren(queue.remove(), queue);
            }
        }
        return height;
    }

    // Minimum depth: the number of edges on the shortest path from the root
    // down to a leaf. The opposite of height, which takes the longest path.
    // Empty tree: -1, single node: 0, like height. Example: in
    // 50 30 70 20 40 it is 1, because 70 is a leaf right below the root.
    // A node with only one child is not a leaf, so in the chain 1 -> 2 -> 3
    // the minimum depth is 2, not 0.
    // The same level loop as height, but it stops at the first leaf: level
    // order visits the levels from the top, so the first leaf it meets is on
    // the highest possible level. A tree with a leaf near the root is done
    // after a few levels, even if other parts of it are very deep.
    public static int minDepth(BinaryTree tree) {
        if (tree == null || !tree.hasItem()) {
            return -1;
        }
        int depth = 0;
        Queue<BinaryTree> queue = new ArrayDeque<>();
        queue.add(tree);
        while (true) {
            int nodesOnLevel = queue.size();
            for (int i = 0; i < nodesOnLevel; i++) {
                BinaryTree node = queue.remove();
                if (!node.hasLeft() && !node.hasRight()) {
                    return depth;
                }
                addChildren(node, queue);
            }
            depth++;
        }
    }

    // Number of nodes in the tree. Empty tree: 0.
    // Also uses a queue, so it works for very deep trees.
    public static int size(BinaryTree tree) {
        if (tree == null || !tree.hasItem()) {
            return 0;
        }
        int size = 0;
        Queue<BinaryTree> queue = new ArrayDeque<>();
        queue.add(tree);
        while (!queue.isEmpty()) {
            size++;
            addChildren(queue.remove(), queue);
        }
        return size;
    }

    // Number of leaves: nodes without any child. Empty tree: 0, single
    // node: 1. Works like size, but only counts the nodes that add nothing
    // to the queue. A perfect tree of height h has 2^h leaves, a chain only 1.
    public static int leaves(BinaryTree tree) {
        if (tree == null || !tree.hasItem()) {
            return 0;
        }
        int leaves = 0;
        Queue<BinaryTree> queue = new ArrayDeque<>();
        queue.add(tree);
        while (!queue.isEmpty()) {
            BinaryTree node = queue.remove();
            if (!node.hasLeft() && !node.hasRight()) {
                leaves++;
            }
            addChildren(node, queue);
        }
        return leaves;
    }

    // Diameter of the tree: the number of edges on the longest path between
    // any two nodes. Empty tree and single node: 0. In 50 30 70 20 40 60 80
    // it is 4, for example from 20 up to 50 and down to 80.
    // The longest path bends at some node and goes down into its left and
    // its right subtree as far as possible. At a node, that is
    // (height of left + 1) + (height of right + 1) edges, and the diameter is
    // the largest of these values. The path does not have to go through the
    // root: in a tree with a long left part and a short right part, it can
    // bend lower down on the left.
    // To know the heights of both children before their parent, the nodes
    // are first listed in level order and then handled from the back: every
    // child comes after its parent in level order, so backwards it comes
    // first. The heights go into a map, so nothing is computed twice and no
    // recursion is needed for very deep trees.
    public static int diameter(BinaryTree tree) {
        if (tree == null || !tree.hasItem()) {
            return 0;
        }
        List<BinaryTree> nodes = nodesInLevelOrder(tree);
        // BinaryTree does not override equals, so the map tells nodes apart
        // by identity, even if two of them hold the same value
        Map<BinaryTree, Integer> heights = new HashMap<>();
        int diameter = 0;
        for (int i = nodes.size() - 1; i >= 0; i--) {
            BinaryTree node = nodes.get(i);
            int left = node.hasLeft() ? heights.get(node.getLeft()) : -1;
            int right = node.hasRight() ? heights.get(node.getRight()) : -1;
            diameter = Math.max(diameter, left + right + 2);
            heights.put(node, 1 + Math.max(left, right));
        }
        return diameter;
    }

    // The largest sum of the values on any path between two nodes. Like in
    // diameter, the path can bend at any node and does not have to go
    // through the root or end at a leaf. A single node is a path, too.
    // Example: in 50 30 70 20 40 60 80, the best path is 40, 30, 50, 70, 80
    // with the sum 270. With negative values it can pay to stop early: in
    // -10 with the children 5 and 20, the best path is only 20.
    // The empty tree has no path, so it throws, like min and max.
    // The same idea as diameter, but with sums instead of heights: for every
    // node, "down" is the best sum of a path that starts at the node and goes
    // down on one side only. A child is only worth taking if its "down" is
    // positive. The best path that bends at a node takes the node and the
    // worth-taking "down" of both children. The sums are long, so adding
    // many large ints cannot overflow.
    public static long maxPathSum(BinaryTree tree) {
        if (tree == null || !tree.hasItem()) {
            throw new IllegalArgumentException("The tree is empty.");
        }
        List<BinaryTree> nodes = nodesInLevelOrder(tree);
        // Children come after their parent in level order, so going
        // backwards, both "down" sums of a node are known before the node
        Map<BinaryTree, Long> down = new HashMap<>();
        long best = Long.MIN_VALUE;
        for (int i = nodes.size() - 1; i >= 0; i--) {
            BinaryTree node = nodes.get(i);
            long left = node.hasLeft() ? Math.max(0, down.get(node.getLeft())) : 0;
            long right = node.hasRight() ? Math.max(0, down.get(node.getRight())) : 0;
            best = Math.max(best, node.getItem() + left + right);
            down.put(node, node.getItem() + Math.max(left, right));
        }
        return best;
    }

    // The largest sum of values that can be picked from the tree when no two
    // picked nodes are neighbors, that is, parent and child. This is known
    // as the "house robber" problem on a tree, or as the largest independent
    // set with weights. Example: in 50 30 70 20 40 60 80, picking the root
    // and the four leaves gives 250, more than 30 + 70 + ... would, because
    // 30 and 70 block all the others. Picking nothing is allowed and gives 0,
    // so negative values are never picked and the empty tree gives 0.
    // Every node gets two answers for its subtree: "with" is the best sum if
    // the node itself is picked, then its children must not be, and
    // "without" is the best sum if it is not, then each child may or may not
    // be picked, whichever is better. Like in diameter and maxPathSum, the
    // nodes are handled from the back of the level order, so both children
    // are done before their parent, and there is no recursion. The sums are
    // long, so adding many large ints cannot overflow.
    public static long maxSumWithoutNeighbors(BinaryTree tree) {
        if (tree == null || !tree.hasItem()) {
            return 0;
        }
        List<BinaryTree> nodes = nodesInLevelOrder(tree);
        Map<BinaryTree, Long> with = new HashMap<>();
        Map<BinaryTree, Long> without = new HashMap<>();
        for (int i = nodes.size() - 1; i >= 0; i--) {
            BinaryTree node = nodes.get(i);
            long picked = node.getItem();
            long notPicked = 0;
            for (BinaryTree child : new BinaryTree[] {node.getLeft(), node.getRight()}) {
                if (child != null && child.hasItem()) {
                    picked += without.get(child);
                    notPicked += Math.max(with.get(child), without.get(child));
                }
            }
            with.put(node, picked);
            without.put(node, notPicked);
        }
        return Math.max(with.get(tree), without.get(tree));
    }

    // Checks if there is a path from the root down to a leaf whose values add
    // up to the target. Example: in 50 30 70 20 40, the path 50, 30, 20 adds
    // up to 100, so hasPathSum(tree, 100) is true. The path has to end at a
    // leaf: 50 + 30 = 80 is not enough, because 30 still has children.
    // An empty tree has no path at all, so the answer is false.
    // The two queues move in step, like in copy: the sum taken from "sums"
    // is the sum of the path from the root down to the node taken from
    // "nodes". The sums are long, so adding many large ints cannot overflow.
    public static boolean hasPathSum(BinaryTree tree, long target) {
        if (tree == null || !tree.hasItem()) {
            return false;
        }
        Queue<BinaryTree> nodes = new ArrayDeque<>();
        Queue<Long> sums = new ArrayDeque<>();
        nodes.add(tree);
        sums.add((long) tree.getItem());
        while (!nodes.isEmpty()) {
            BinaryTree node = nodes.remove();
            long sum = sums.remove();
            if (!node.hasLeft() && !node.hasRight() && sum == target) {
                return true;
            }
            if (node.hasLeft()) {
                nodes.add(node.getLeft());
                sums.add(sum + node.getLeft().getItem());
            }
            if (node.hasRight()) {
                nodes.add(node.getRight());
                sums.add(sum + node.getRight().getItem());
            }
        }
        return false;
    }

    // All paths from the root down to a leaf, from the leftmost leaf to the
    // rightmost one. Example: 50 30 70 20 40 gives [[50, 30, 20],
    // [50, 30, 40], [50, 70]]. There is one path per leaf, so the number of
    // lists is the same as leaves. An empty tree has no path at all.
    // hasPathSum is true exactly when one of these paths adds up to the
    // target, but it does not need to build them.
    // A stack visits the nodes in preorder, so the leaves come out from left
    // to right. Every node remembers its parent in a map. At a leaf, the way
    // back up to the root is the path, only in the wrong order, so it is
    // reversed. No path has to be copied at every node, which would be slow
    // for long paths, and there is no recursion for very deep trees.
    public static List<List<Integer>> rootToLeafPaths(BinaryTree tree) {
        List<List<Integer>> paths = new ArrayList<>();
        if (tree == null || !tree.hasItem()) {
            return paths;
        }
        // Compared by identity, like the heights in diameter
        Map<BinaryTree, BinaryTree> parents = new HashMap<>();
        Deque<BinaryTree> stack = new ArrayDeque<>();
        stack.push(tree);
        while (!stack.isEmpty()) {
            BinaryTree node = stack.pop();
            if (!node.hasLeft() && !node.hasRight()) {
                List<Integer> path = new ArrayList<>();
                for (BinaryTree up = node; up != null; up = parents.get(up)) {
                    path.add(up.getItem());
                }
                Collections.reverse(path);
                paths.add(path);
            }
            // Right first, so the left child is on top of the stack
            if (node.hasRight()) {
                parents.put(node.getRight(), node);
                stack.push(node.getRight());
            }
            if (node.hasLeft()) {
                parents.put(node.getLeft(), node);
                stack.push(node.getLeft());
            }
        }
        return paths;
    }

    // Counts the paths going down whose values add up to the target. A path
    // may start at any node and end at the same node or any node below it,
    // so unlike hasPathSum it does not have to start at the root or end at a
    // leaf. Example: in 50 30 70 20 40 60 80, the sum 70 is reached twice,
    // by 70 alone and by 30, 40. An empty tree has no path, so the count is 0.
    // The idea is a prefix sum: for every node, "sum" is the total of the
    // values from the root down to it. A path from just below an ancestor
    // down to the node adds up to (sum of the node) - (sum of the ancestor).
    // So the number of paths that end at a node and reach the target is the
    // number of nodes above it with the sum (sum - target). The map counts
    // these sums for the nodes on the current way down, with 0 standing for
    // "above the root", so paths starting at the root count, too. That makes
    // one look-up per node instead of walking back up every time.
    // A node's sum must leave the map again once its subtree is done,
    // because it is not above the nodes in other subtrees. The stack holds
    // every node twice: first to count it and add its sum, and a second time,
    // below its children, to take the sum out after them. The sums are long,
    // so large ints cannot overflow, and so is the count: a chain of 100,000
    // zeros has 5,000,050,000 paths with the sum 0.
    public static long countPathsWithSum(BinaryTree tree, long target) {
        if (tree == null || !tree.hasItem()) {
            return 0;
        }
        Map<Long, Integer> sumsAbove = new HashMap<>();
        sumsAbove.put(0L, 1);
        // Three stacks that move in step, like the queues in hasPathSum
        Deque<BinaryTree> nodes = new ArrayDeque<>();
        Deque<Long> sums = new ArrayDeque<>();
        Deque<Boolean> leaving = new ArrayDeque<>();
        nodes.push(tree);
        sums.push((long) tree.getItem());
        leaving.push(false);
        long count = 0;
        while (!nodes.isEmpty()) {
            BinaryTree node = nodes.pop();
            long sum = sums.pop();
            if (leaving.pop()) {
                // The subtree is done: this node is no longer above the rest
                sumsAbove.put(sum, sumsAbove.get(sum) - 1);
                continue;
            }
            // Count before adding the own sum, so a path always has a node
            count += sumsAbove.getOrDefault(sum - target, 0);
            sumsAbove.put(sum, sumsAbove.getOrDefault(sum, 0) + 1);
            nodes.push(node);
            sums.push(sum);
            leaving.push(true);
            if (node.hasRight()) {
                nodes.push(node.getRight());
                sums.push(sum + node.getRight().getItem());
                leaving.push(false);
            }
            if (node.hasLeft()) {
                nodes.push(node.getLeft());
                sums.push(sum + node.getLeft().getItem());
                leaving.push(false);
            }
        }
        return count;
    }

    // A tree is balanced if, at every node, the heights of the left and the
    // right subtree differ by at most 1.
    // A balanced tree of a given height needs a minimum number of nodes. A
    // tree with fewer nodes, like a long chain, cannot be balanced. height and
    // size use loops, so this first check also works for very deep trees.
    // Every tree that passes it is at most about 45 levels high, so the
    // recursion in balancedHeight stays short.
    public static boolean isBalanced(BinaryTree tree) {
        if (size(tree) < minBalancedSize(height(tree))) {
            return false;
        }
        return balancedHeight(tree) != UNBALANCED;
    }

    // Smallest number of nodes a balanced tree of the given height can have:
    // the root plus the smallest balanced subtrees of height - 1 and
    // height - 2. Height -1 (empty): 0, height 0: 1, then 2, 4, 7, 12, ...
    // This grows like the Fibonacci numbers. As soon as it is larger than any
    // int size, the loop stops, so a long cannot overflow either.
    private static long minBalancedSize(int height) {
        if (height < 0) {
            return 0;
        }
        long twoBelow = 0; // height - 2
        long oneBelow = 1; // height - 1
        for (int h = 1; h <= height && oneBelow <= Integer.MAX_VALUE; h++) {
            long current = 1 + oneBelow + twoBelow;
            twoBelow = oneBelow;
            oneBelow = current;
        }
        return oneBelow;
    }

    private static final int UNBALANCED = -2;

    // Returns the height of the tree, or UNBALANCED as soon as one node breaks
    // the rule. Checking and measuring together visits every node only once;
    // calling height() again at every node would repeat the same work.
    private static int balancedHeight(BinaryTree tree) {
        if (tree == null || !tree.hasItem()) {
            return -1;
        }
        int left = balancedHeight(tree.getLeft());
        if (left == UNBALANCED) {
            return UNBALANCED;
        }
        int right = balancedHeight(tree.getRight());
        if (right == UNBALANCED || Math.abs(left - right) > 1) {
            return UNBALANCED;
        }
        return 1 + Math.max(left, right);
    }

    // Checks the search tree rule for the whole tree: everything in the left
    // subtree is smaller than the node, everything in the right is larger.
    // Comparing a node only with its direct children is not enough. Instead,
    // the inorder traversal (left, root, right) is used: it lists the values
    // in strictly ascending order exactly when the rule holds everywhere.
    // It is the same loop as in toSortedList, but it only remembers the
    // previous value instead of collecting all of them, and it stops at the
    // first value that is not larger. A mistake near the start of the order
    // is found without visiting the rest of the tree.
    public static boolean isSearchTree(BinaryTree tree) {
        // Integer, so that "no previous value yet" can be null
        Integer previous = null;
        Deque<BinaryTree> stack = new ArrayDeque<>();
        BinaryTree node = tree;
        while ((node != null && node.hasItem()) || !stack.isEmpty()) {
            while (node != null && node.hasItem()) {
                stack.push(node);
                node = node.getLeft();
            }
            node = stack.pop();
            if (previous != null && previous >= node.getItem()) {
                return false;
            }
            previous = node.getItem();
            node = node.getRight();
        }
        return true;
    }

    // Searches for a value in a binary search tree. Returns true if the
    // value was found, otherwise false.
    // Uses a loop instead of recursion: only one path is followed, and a
    // very deep tree would otherwise cause a StackOverflowError.
    public static boolean search(BinaryTree tree, int target) {
        while (tree != null && tree.hasItem()) {
            if (target == tree.getItem()) {
                return true;
            }
            tree = target < tree.getItem() ? tree.getLeft() : tree.getRight();
        }
        return false;
    }

    // The values on the way from the root down to the target, in the order
    // search visits them. Example: in the tree 50 30 70 20 40, the path to
    // 40 is [50, 30, 40]. The length of the path minus 1 is the depth of the
    // value. If the value is not in the tree, the list is empty.
    public static List<Integer> pathTo(BinaryTree tree, int target) {
        List<Integer> path = new ArrayList<>();
        while (tree != null && tree.hasItem()) {
            path.add(tree.getItem());
            if (target == tree.getItem()) {
                return path;
            }
            tree = target < tree.getItem() ? tree.getLeft() : tree.getRight();
        }
        return new ArrayList<>();
    }

    // Inserts a value into a binary search tree and returns the root.
    // Values that are already in the tree are not inserted again.
    // An empty tree object is filled in place. Only for null a new tree has
    // to be created, so always keep using the returned root.
    public static BinaryTree insert(BinaryTree tree, int value) {
        if (tree == null) {
            return new BinaryTree(value);
        }
        if (!tree.hasItem()) {
            tree.setItem(value);
            return tree;
        }
        // Walk down until the value is found or its place is free. The loop
        // keeps working when sorted input turns the tree into a long chain.
        BinaryTree node = tree;
        while (value != node.getItem()) {
            if (value < node.getItem()) {
                if (!node.hasLeft()) {
                    node.setLeft(new BinaryTree(value));
                }
                node = node.getLeft();
            } else {
                if (!node.hasRight()) {
                    node.setRight(new BinaryTree(value));
                }
                node = node.getRight();
            }
        }
        return tree;
    }

    // Deletes a value from a binary search tree and returns the new root.
    // Three cases: a leaf is simply removed, a node with one child is
    // replaced by that child, and a node with two children takes the
    // smallest value of its right subtree (its inorder successor), whose
    // old node is then removed instead. If the value is not in the tree,
    // nothing changes. Deleting the last value returns null (empty tree).
    // Uses loops, so it also works for very deep trees.
    public static BinaryTree delete(BinaryTree tree, int value) {
        // Find the node and remember its parent, because the parent is the
        // one that has to be linked to something else afterwards
        BinaryTree parent = null;
        BinaryTree node = tree;
        while (node != null && node.hasItem() && node.getItem() != value) {
            parent = node;
            node = value < node.getItem() ? node.getLeft() : node.getRight();
        }
        if (node == null || !node.hasItem()) {
            return tree;
        }
        if (node.hasLeft() && node.hasRight()) {
            BinaryTree successor = node.getRight();
            parent = node;
            while (successor.hasLeft()) {
                parent = successor;
                successor = successor.getLeft();
            }
            node.setItem(successor.getItem());
            node = successor;
        }
        // Now the node to remove has at most one child
        BinaryTree child = node.hasLeft() ? node.getLeft() : node.getRight();
        if (parent == null) {
            return child;
        }
        if (parent.getLeft() == node) {
            parent.setLeft(child);
        } else {
            parent.setRight(child);
        }
        return tree;
    }

    // Smallest value in a binary search tree: the leftmost node.
    public static int min(BinaryTree tree) {
        if (tree == null || !tree.hasItem()) {
            throw new IllegalArgumentException("The tree is empty.");
        }
        while (tree.hasLeft()) {
            tree = tree.getLeft();
        }
        return tree.getItem();
    }

    // Largest value in a binary search tree: the rightmost node.
    public static int max(BinaryTree tree) {
        if (tree == null || !tree.hasItem()) {
            throw new IllegalArgumentException("The tree is empty.");
        }
        while (tree.hasRight()) {
            tree = tree.getRight();
        }
        return tree.getItem();
    }

    // Largest value in a binary search tree that is smaller than or equal to
    // the target, or null if there is none. Example: in 20 30 40, the floor
    // of 35 is 30. Works like TreeSet.floor. The return type is Integer
    // instead of int, because an int cannot be null.
    // At a node that is too large, the answer can only be on the left. At a
    // node that is small enough, it is the best answer so far, but a larger
    // one may still be on its right.
    public static Integer floor(BinaryTree tree, int target) {
        Integer best = null;
        while (tree != null && tree.hasItem()) {
            int value = tree.getItem();
            if (value == target) {
                return value;
            }
            if (value > target) {
                tree = tree.getLeft();
            } else {
                best = value;
                tree = tree.getRight();
            }
        }
        return best;
    }

    // Smallest value in a binary search tree that is larger than or equal to
    // the target, or null if there is none. The mirror image of floor.
    public static Integer ceiling(BinaryTree tree, int target) {
        Integer best = null;
        while (tree != null && tree.hasItem()) {
            int value = tree.getItem();
            if (value == target) {
                return value;
            }
            if (value < target) {
                tree = tree.getRight();
            } else {
                best = value;
                tree = tree.getLeft();
            }
        }
        return best;
    }

    // Largest value that is strictly smaller than the target, or null if
    // there is none. Example: in 20 30 40, lower(30) is 20, while floor(30)
    // would be 30 itself. Works like TreeSet.lower. The same loop as floor,
    // only an equal value counts as too large.
    public static Integer lower(BinaryTree tree, int target) {
        Integer best = null;
        while (tree != null && tree.hasItem()) {
            int value = tree.getItem();
            if (value >= target) {
                tree = tree.getLeft();
            } else {
                best = value;
                tree = tree.getRight();
            }
        }
        return best;
    }

    // Smallest value that is strictly larger than the target, or null if
    // there is none. For a value in the tree, this is its inorder successor.
    // Works like TreeSet.higher.
    public static Integer higher(BinaryTree tree, int target) {
        Integer best = null;
        while (tree != null && tree.hasItem()) {
            int value = tree.getItem();
            if (value <= target) {
                tree = tree.getRight();
            } else {
                best = value;
                tree = tree.getLeft();
            }
        }
        return best;
    }

    // The value in a binary search tree that is closest to the target, or
    // null for an empty tree. If two values are equally close, the smaller
    // one wins. Example: in 20 30 40, the closest value to 33 is 30, and to
    // 35 it is also 30 (35 is just as far from 30 as from 40).
    // The answer is always the floor or the ceiling of the target, so a
    // single walk down like in search is enough: every node on the way is a
    // candidate, and the search tree rule says which side can hold a closer
    // one. The distances are long, because the distance from
    // Integer.MIN_VALUE to Integer.MAX_VALUE does not fit into an int.
    public static Integer closest(BinaryTree tree, int target) {
        Integer best = null;
        long bestDistance = Long.MAX_VALUE;
        while (tree != null && tree.hasItem()) {
            int value = tree.getItem();
            long distance = Math.abs((long) value - target);
            if (distance < bestDistance || (distance == bestDistance && value < best)) {
                best = value;
                bestDistance = distance;
            }
            if (value == target) {
                return value;
            }
            tree = value > target ? tree.getLeft() : tree.getRight();
        }
        return best;
    }

    // Lowest common ancestor of two values in a binary search tree: the
    // deepest node that has both values in its subtree. A node counts as its
    // own ancestor. Both values must be in the tree.
    // As long as both values are on the same side, the answer is on that side
    // too. The first node where the paths split is the result.
    public static int lowestCommonAncestor(BinaryTree tree, int a, int b) {
        if (!search(tree, a) || !search(tree, b)) {
            throw new IllegalArgumentException("Both values must be in the tree.");
        }
        while (true) {
            int value = tree.getItem();
            if (a < value && b < value) {
                tree = tree.getLeft();
            } else if (a > value && b > value) {
                tree = tree.getRight();
            } else {
                return value;
            }
        }
    }

    // Number of edges between two values in a binary search tree: up from
    // a to the lowest common ancestor, then down to b. Example: in
    // 50 30 70 20 40, the distance from 20 to 70 is 3 (20, 30, 50, 70).
    // A value has distance 0 to itself. Both values must be in the tree.
    // Both paths start at the root and run together until they split at the
    // lowest common ancestor. The shared part is counted once in each path,
    // so it is subtracted twice: the rest are exactly the edges between a
    // and b.
    public static int distance(BinaryTree tree, int a, int b) {
        List<Integer> pathA = pathTo(tree, a);
        List<Integer> pathB = pathTo(tree, b);
        if (pathA.isEmpty() || pathB.isEmpty()) {
            throw new IllegalArgumentException("Both values must be in the tree.");
        }
        int shared = 0;
        while (shared < pathA.size() && shared < pathB.size()
                && pathA.get(shared).equals(pathB.get(shared))) {
            shared++;
        }
        return pathA.size() + pathB.size() - 2 * shared;
    }

    // All values exactly k edges away from the target, in ascending order.
    // The way may go up to the parent as well as down to the children.
    // Example: in 50 30 70 20 40 60 80, the values at distance 2 from 30 are
    // [70] (up to 50, down to 70), and at distance 3 they are [60, 80].
    // Distance 0 gives only the target itself. Works for any tree, not only
    // search trees. If the target appears more than once, the node that
    // level order meets first counts. A target that is not in the tree, or
    // a negative k, throws an IllegalArgumentException.
    // Idea: with links to the parents, the tree is like a network of roads
    // between the nodes. First a level order walk finds the target and
    // remembers the parent of every node. Then a second walk starts at the
    // target and goes one step further in every round, to the left child,
    // the right child and the parent. The "seen" set makes sure no node is
    // visited twice, otherwise a step down would come straight back up.
    // After k rounds, the queue holds exactly the nodes at distance k.
    public static List<Integer> nodesAtDistance(BinaryTree tree, int target, int k) {
        if (k < 0) {
            throw new IllegalArgumentException("The distance cannot be negative.");
        }
        // Compared by identity, like the heights in diameter
        Map<BinaryTree, BinaryTree> parents = new HashMap<>();
        BinaryTree start = null;
        if (tree != null && tree.hasItem()) {
            Queue<BinaryTree> queue = new ArrayDeque<>();
            queue.add(tree);
            while (!queue.isEmpty() && start == null) {
                BinaryTree node = queue.remove();
                if (node.getItem() == target) {
                    start = node;
                }
                for (BinaryTree child : new BinaryTree[] {node.getLeft(), node.getRight()}) {
                    if (child != null && child.hasItem()) {
                        parents.put(child, node);
                        queue.add(child);
                    }
                }
            }
        }
        if (start == null) {
            throw new IllegalArgumentException("The target must be in the tree.");
        }
        Set<BinaryTree> seen = new HashSet<>();
        Queue<BinaryTree> queue = new ArrayDeque<>();
        queue.add(start);
        seen.add(start);
        for (int step = 0; step < k && !queue.isEmpty(); step++) {
            int nodesThisStep = queue.size();
            for (int i = 0; i < nodesThisStep; i++) {
                BinaryTree node = queue.remove();
                BinaryTree[] neighbours = {node.getLeft(), node.getRight(), parents.get(node)};
                for (BinaryTree next : neighbours) {
                    // add returns false if the node was already in the set
                    if (next != null && next.hasItem() && seen.add(next)) {
                        queue.add(next);
                    }
                }
            }
        }
        List<Integer> values = new ArrayList<>();
        for (BinaryTree node : queue) {
            values.add(node.getItem());
        }
        Collections.sort(values);
        return values;
    }

    // Checks if two values are cousins: on the same level, but with
    // different parents. Example: in 50 30 70 20 40 60 80, 20 and 60 are
    // cousins, but 20 and 40 are not (they are siblings, with the same
    // parent 30), and neither are 30 and 20 (different levels). The root has
    // no parent, so it has no cousins. Works for any tree, not only search
    // trees. The two values should be different from each other; a value
    // that is not in the tree gives false.
    // The level loop of rightView looks at one level per round. Every node
    // looks at its own children, so when a child holds a or b, the node is
    // its parent. After a round there are three cases: both were found on
    // the next level (cousins if the parents differ), only one was found
    // (different levels, so no), or none (go on with the next level).
    public static boolean isCousins(BinaryTree tree, int a, int b) {
        if (tree == null || !tree.hasItem() || a == b) {
            return false;
        }
        Queue<BinaryTree> queue = new ArrayDeque<>();
        queue.add(tree);
        while (!queue.isEmpty()) {
            BinaryTree parentOfA = null;
            BinaryTree parentOfB = null;
            int nodesOnLevel = queue.size();
            for (int i = 0; i < nodesOnLevel; i++) {
                BinaryTree node = queue.remove();
                for (BinaryTree child : new BinaryTree[] {node.getLeft(), node.getRight()}) {
                    if (child != null && child.hasItem()) {
                        if (child.getItem() == a) {
                            parentOfA = node;
                        }
                        if (child.getItem() == b) {
                            parentOfB = node;
                        }
                        queue.add(child);
                    }
                }
            }
            if (parentOfA != null && parentOfB != null) {
                // Compared by identity: two different nodes can hold the same value
                return parentOfA != parentOfB;
            }
            if (parentOfA != null || parentOfB != null) {
                return false;
            }
        }
        return false;
    }

    // All values of a binary search tree in ascending order. This is an
    // inorder traversal with our own stack instead of recursion, so it also
    // works for very deep trees. For a tree that is not a search tree, the
    // values come in inorder, which is then simply not sorted.
    public static List<Integer> toSortedList(BinaryTree tree) {
        List<Integer> values = new ArrayList<>();
        Deque<BinaryTree> stack = new ArrayDeque<>();
        BinaryTree node = tree;
        while ((node != null && node.hasItem()) || !stack.isEmpty()) {
            // Go left as far as possible and remember the way back
            while (node != null && node.hasItem()) {
                stack.push(node);
                node = node.getLeft();
            }
            node = stack.pop();
            values.add(node.getItem());
            node = node.getRight();
        }
        return values;
    }

    // The k-th smallest value of a binary search tree, counting from 1:
    // k = 1 is the minimum, k = size is the maximum. Runs the same inorder
    // loop as toSortedList, but stops after k values instead of collecting
    // all of them, so a small k is fast even in a large tree.
    public static int kthSmallest(BinaryTree tree, int k) {
        if (k < 1) {
            throw new IllegalArgumentException("k must be at least 1.");
        }
        int count = 0;
        Deque<BinaryTree> stack = new ArrayDeque<>();
        BinaryTree node = tree;
        while ((node != null && node.hasItem()) || !stack.isEmpty()) {
            while (node != null && node.hasItem()) {
                stack.push(node);
                node = node.getLeft();
            }
            node = stack.pop();
            count++;
            if (count == k) {
                return node.getItem();
            }
            node = node.getRight();
        }
        throw new IllegalArgumentException("The tree has fewer than " + k + " values.");
    }

    // Number of values in a binary search tree that are smaller than the
    // target. Example: in 20 30 40, the rank of 35 is 2. It is the opposite
    // of kthSmallest: for a value in the tree, kthSmallest(rank + 1) gives
    // the value back. The target does not have to be in the tree.
    // Counts during the same inorder loop and stops at the first value that
    // is not smaller, because all the following ones are larger still.
    public static int rank(BinaryTree tree, int target) {
        int count = 0;
        Deque<BinaryTree> stack = new ArrayDeque<>();
        BinaryTree node = tree;
        while ((node != null && node.hasItem()) || !stack.isEmpty()) {
            while (node != null && node.hasItem()) {
                stack.push(node);
                node = node.getLeft();
            }
            node = stack.pop();
            if (node.getItem() >= target) {
                break;
            }
            count++;
            node = node.getRight();
        }
        return count;
    }

    // All values from "from" to "to" (both included) in ascending order.
    // The same loop as in toSortedList, but it uses the search tree rule to
    // skip work: if a node is already too small, everything to its left is
    // too small as well, so the way down to the left stops there. And as soon
    // as one value is too large, all the following ones are larger still,
    // so the loop ends. Works for very deep trees, too.
    public static List<Integer> valuesBetween(BinaryTree tree, int from, int to) {
        List<Integer> values = new ArrayList<>();
        Deque<BinaryTree> stack = new ArrayDeque<>();
        BinaryTree node = tree;
        while ((node != null && node.hasItem()) || !stack.isEmpty()) {
            while (node != null && node.hasItem()) {
                stack.push(node);
                node = node.getItem() > from ? node.getLeft() : null;
            }
            node = stack.pop();
            int value = node.getItem();
            if (value > to) {
                break;
            }
            if (value >= from) {
                values.add(value);
            }
            node = node.getRight();
        }
        return values;
    }

    // Removes every value outside the range from "from" to "to" (both
    // included) from a binary search tree and returns the new root, or null
    // if no value is left. Example: trimming 50 30 70 20 40 60 80 to 35..65
    // keeps 40, 50 and 60. The tree is changed in place, like delete, so
    // always keep using the returned root. Call copy first to keep the
    // original.
    // Uses the search tree rule instead of deleting the values one by one:
    // 1. As long as the root is too small, the new root can only be on its
    //    right, and if it is too large, only on its left.
    // 2. Everything on the left of the new root is smaller than it, so it
    //    cannot be too large there. If a left child is too small, the child
    //    and its whole left subtree go, but its right subtree may still hold
    //    values in the range, so it moves up into the child's place.
    // 3. The right side is the mirror image of the left side.
    // Each step goes one level down, so this also works for very deep trees.
    public static BinaryTree trim(BinaryTree tree, int from, int to) {
        while (tree != null && tree.hasItem()
                && (tree.getItem() < from || tree.getItem() > to)) {
            tree = tree.getItem() < from ? tree.getRight() : tree.getLeft();
        }
        if (tree == null || !tree.hasItem()) {
            return null;
        }
        BinaryTree node = tree;
        while (node.hasLeft()) {
            BinaryTree left = node.getLeft();
            if (left.getItem() < from) {
                node.setLeft(left.getRight());
            } else {
                node = left;
            }
        }
        node = tree;
        while (node.hasRight()) {
            BinaryTree right = node.getRight();
            if (right.getItem() > to) {
                node.setRight(right.getLeft());
            } else {
                node = right;
            }
        }
        return tree;
    }

    // Builds the one binary tree that has the given preorder and inorder
    // values. It does not have to be a search tree: for a search tree, the
    // preorder alone is enough (insert the values one by one), but for any
    // other tree, the shape is only clear with both lists. Example: preorder
    // [1, 2, 4, 3] and inorder [4, 2, 1, 3] give 1 with the children 2 and
    // 3, and 4 as the left child of 2.
    // The values must be different from each other, otherwise there can be
    // more than one tree. Lists of different length, repeated values and
    // lists that do not belong to the same tree throw an
    // IllegalArgumentException. Two empty lists give null.
    // Idea: preorder says which node comes next, inorder says where it goes.
    // The stack holds the nodes on the way down whose left side may still
    // get values. "next" points to the first inorder value that is not
    // placed yet.
    // 1. If the node on top of the stack is not that inorder value yet, the
    //    inorder still has to visit something on its left first, so the new
    //    value is its left child.
    // 2. Otherwise, the left side of that node is done. Inorder now visits
    //    it and maybe some of the nodes above it, so they come off the stack
    //    as long as they are next in inorder. The new value is the right
    //    child of the last one taken off.
    // This uses no recursion, so it also works for very deep trees.
    public static BinaryTree fromPreorderAndInorder(List<Integer> preorder, List<Integer> inorder) {
        if (preorder.size() != inorder.size()) {
            throw new IllegalArgumentException("Both lists must have the same length.");
        }
        if (new HashSet<>(preorder).size() != preorder.size()) {
            throw new IllegalArgumentException("The values must be different from each other.");
        }
        if (preorder.isEmpty()) {
            return null;
        }
        BinaryTree root = new BinaryTree(preorder.get(0));
        Deque<BinaryTree> stack = new ArrayDeque<>();
        stack.push(root);
        int next = 0;
        for (int i = 1; i < preorder.size(); i++) {
            BinaryTree child = new BinaryTree(preorder.get(i));
            BinaryTree node = stack.peek();
            if (next >= inorder.size() || node.getItem() != inorder.get(next)) {
                node.setLeft(child);
            } else {
                while (!stack.isEmpty() && next < inorder.size()
                        && stack.peek().getItem() == inorder.get(next)) {
                    node = stack.pop();
                    next++;
                }
                node.setRight(child);
            }
            stack.push(child);
        }
        // Wrong input still builds some tree, so check that it really has
        // the given traversals
        if (!preorder(root).equals(joined(preorder)) || !inorder(root).equals(joined(inorder))) {
            throw new IllegalArgumentException("The lists do not belong to the same tree.");
        }
        return root;
    }

    // Builds the one binary tree that has the given postorder and inorder
    // values. Example: postorder [4, 2, 3, 1] and inorder [4, 2, 1, 3] give
    // the same tree as in fromPreorderAndInorder: 1 with the children 2 and
    // 3, and 4 as the left child of 2. The same rules apply: different
    // values, lists of the same length, two empty lists give null, and wrong
    // input throws an IllegalArgumentException.
    // Idea: read backwards, postorder (left, right, root) becomes root,
    // right, left. That is the preorder of the mirror image, and inorder
    // backwards is the inorder of the mirror image. So
    // fromPreorderAndInorder builds the mirror from the two reversed lists,
    // and mirroring it once more gives the tree we want. Nothing new has to
    // be checked, and it works for very deep trees, too.
    public static BinaryTree fromPostorderAndInorder(List<Integer> postorder, List<Integer> inorder) {
        // Copies, so the lists of the caller stay as they are
        List<Integer> mirrorPreorder = new ArrayList<>(postorder);
        List<Integer> mirrorInorder = new ArrayList<>(inorder);
        Collections.reverse(mirrorPreorder);
        Collections.reverse(mirrorInorder);
        BinaryTree tree = fromPreorderAndInorder(mirrorPreorder, mirrorInorder);
        mirror(tree);
        return tree;
    }

    // Writes the tree as one line of text that keeps its exact shape, so
    // deserialize can build the same tree again, for example after saving it
    // to a file. Traversals alone lose the shape (see sameTree), and
    // fromPreorderAndInorder needs two lists with different values; this
    // works for any tree, also with repeated values.
    // The values are listed in level order, and "#" marks a place where a
    // child is missing. Example: 50 with the children 30 and 70, where only
    // 30 has a right child 40, gives "50 30 70 # 40". The "#" at the end of
    // the line are left out, because nothing comes after them. An empty tree
    // gives "".
    // Uses a queue like levelorder, so it also works for very deep trees.
    public static String serialize(BinaryTree tree) {
        if (tree == null || !tree.hasItem()) {
            return "";
        }
        List<String> parts = new ArrayList<>();
        Queue<BinaryTree> queue = new ArrayDeque<>();
        queue.add(tree);
        parts.add(String.valueOf(tree.getItem()));
        while (!queue.isEmpty()) {
            BinaryTree node = queue.remove();
            for (BinaryTree child : new BinaryTree[] {node.getLeft(), node.getRight()}) {
                if (child != null && child.hasItem()) {
                    parts.add(String.valueOf(child.getItem()));
                    queue.add(child);
                } else {
                    parts.add("#");
                }
            }
        }
        // Every leaf adds two "#", so the line always ends with some of them
        while (parts.get(parts.size() - 1).equals("#")) {
            parts.remove(parts.size() - 1);
        }
        return String.join(" ", parts);
    }

    // Builds the tree back from a line written by serialize, so that
    // sameTree(tree, deserialize(serialize(tree))) is always true. "" gives
    // null (empty tree). The parts may be separated by any whitespace, also
    // by several spaces, tabs or line breaks, so a tree written over a few
    // lines of a text file can be read back, too.
    // Works like serialize, but backwards: the queue holds the nodes that
    // still wait for their children, and every node takes the next two parts
    // of the line, first for its left and then for its right child. When the
    // line ends early, the missing parts are the "#" that serialize left out.
    // A part that is neither a number nor "#", or more parts than there are
    // places for children, throws an IllegalArgumentException.
    public static BinaryTree deserialize(String line) {
        String text = line.trim();
        if (text.isEmpty()) {
            return null;
        }
        // In the pattern, \s is any whitespace character and + means "one or
        // more". The backslash is written twice inside a Java string.
        String[] parts = text.split("\\s+");
        if (parts[0].equals("#")) {
            throw new IllegalArgumentException("The root cannot be missing.");
        }
        BinaryTree root = new BinaryTree(parseValue(parts[0]));
        Queue<BinaryTree> queue = new ArrayDeque<>();
        queue.add(root);
        int next = 1;
        while (!queue.isEmpty() && next < parts.length) {
            BinaryTree node = queue.remove();
            if (!parts[next].equals("#")) {
                node.setLeft(new BinaryTree(parseValue(parts[next])));
                queue.add(node.getLeft());
            }
            next++;
            if (next < parts.length && !parts[next].equals("#")) {
                node.setRight(new BinaryTree(parseValue(parts[next])));
                queue.add(node.getRight());
            }
            next++;
        }
        if (next < parts.length) {
            throw new IllegalArgumentException("There are more parts than places in the tree.");
        }
        return root;
    }

    // Integer.parseInt throws a NumberFormatException, which is a kind of
    // IllegalArgumentException, but its message does not say what is wrong
    private static int parseValue(String part) {
        try {
            return Integer.parseInt(part);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("\"" + part + "\" is neither a number nor \"#\".");
        }
    }

    // The values in the same form as the traversals: " 1 2 3"
    private static String joined(List<Integer> values) {
        StringBuilder output = new StringBuilder();
        for (int value : values) {
            output.append(" ").append(value);
        }
        return output.toString();
    }

    // Returns a new balanced search tree with the same values. The original
    // tree is not changed. Sorted input makes a search tree as slow as a
    // list; after balancing, search needs about log2(n) steps again.
    // An empty tree returns null.
    public static BinaryTree balance(BinaryTree tree) {
        List<Integer> values = toSortedList(tree);
        return buildBalanced(values, 0, values.size() - 1);
    }

    // The middle value becomes the root, so both sides get (almost) the same
    // number of nodes. Both halves are built in the same way.
    private static BinaryTree buildBalanced(List<Integer> values, int from, int to) {
        if (from > to) {
            return null;
        }
        int middle = (from + to) / 2;
        return new BinaryTree(values.get(middle),
                buildBalanced(values, from, middle - 1),
                buildBalanced(values, middle + 1, to));
    }
}
