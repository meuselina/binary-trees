import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Random;
import java.util.TreeSet;

/**
 * Automated tests for every method in BinaryTreeAlgorithms.
 * No external library needed: just compile and run.
 *
 *   javac *.java
 *   java BinaryTreeAlgorithmsTest
 */
public class BinaryTreeAlgorithmsTest {

    private static int passed = 0;
    private static int failed = 0;

    private static void check(String name, Object expected, Object actual) {
        if (expected.equals(actual)) {
            passed++;
        } else {
            failed++;
            System.out.println("FAILED " + name + ": expected <" + expected + ">, got <" + actual + ">");
        }
    }

    private static BinaryTree build(int... values) {
        BinaryTree tree = null;
        for (int value : values) {
            tree = BinaryTreeAlgorithms.insert(tree, value);
        }
        return tree;
    }

    // The tree that inserting 1, 2, 3, ... in sorted order would produce:
    // every node only has a right child. Built from the bottom up, because
    // inserting that many sorted values one by one would be slow.
    private static BinaryTree chain(int size) {
        BinaryTree tree = null;
        for (int value = size; value >= 1; value--) {
            tree = new BinaryTree(value, null, tree);
        }
        return tree;
    }

    // A tree of random shape that holds the given values, usually not a
    // search tree. Every new value walks down from the root, turning left or
    // right at random, and is placed at the first free spot.
    private static BinaryTree randomShape(List<Integer> values, Random random) {
        BinaryTree tree = new BinaryTree(values.get(0));
        for (int i = 1; i < values.size(); i++) {
            BinaryTree node = tree;
            while (true) {
                if (random.nextBoolean()) {
                    if (!node.hasLeft()) {
                        node.setLeft(new BinaryTree(values.get(i)));
                        break;
                    }
                    node = node.getLeft();
                } else {
                    if (!node.hasRight()) {
                        node.setRight(new BinaryTree(values.get(i)));
                        break;
                    }
                    node = node.getRight();
                }
            }
        }
        return tree;
    }

    // Turns the output of a traversal like " 50 30 20" back into numbers.
    // trim removes the space at the start, so split does not return an
    // empty first part.
    private static int[] valuesOf(String traversal) {
        String[] parts = traversal.trim().split(" ");
        int[] values = new int[parts.length];
        for (int i = 0; i < parts.length; i++) {
            values[i] = Integer.parseInt(parts[i]);
        }
        return values;
    }

    // Like valuesOf, but as a list, which fromPreorderAndInorder expects.
    private static List<Integer> listOf(String traversal) {
        List<Integer> values = new ArrayList<>();
        for (int value : valuesOf(traversal)) {
            values.add(value);
        }
        return values;
    }

    // The slow way to count the paths going down with a given sum: every
    // node is a start, and from there every path down is followed with two
    // lists used as stacks that move in step, one for the nodes and one for
    // the sums.
    private static long slowPathCount(BinaryTree tree, long target) {
        long count = 0;
        List<BinaryTree> starts = new ArrayList<>(List.of(tree));
        while (!starts.isEmpty()) {
            BinaryTree start = starts.remove(starts.size() - 1);
            if (start.hasLeft()) {
                starts.add(start.getLeft());
            }
            if (start.hasRight()) {
                starts.add(start.getRight());
            }
            List<BinaryTree> nodes = new ArrayList<>(List.of(start));
            List<Long> sums = new ArrayList<>(List.of((long) start.getItem()));
            while (!nodes.isEmpty()) {
                BinaryTree node = nodes.remove(nodes.size() - 1);
                long sum = sums.remove(sums.size() - 1);
                if (sum == target) {
                    count++;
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
        }
        return count;
    }

    // Runs the action and reports whether it threw an IllegalArgumentException.
    private static boolean throwsIllegalArgument(Runnable action) {
        try {
            action.run();
            return false;
        } catch (IllegalArgumentException e) {
            return true;
        }
    }

    // Runs random inserts, deletes, searches, range queries, floor, ceiling,
    // lower, higher, closest, rank, kthSmallest, min and max on our tree and
    // on Java's own TreeSet, and compares both after every step. Returns a
    // description of the first difference, or "no difference".
    // The fixed seed makes every run use the same numbers, so a failure can
    // be reproduced.
    private static String compareWithTreeSet(long seed, int steps) {
        Random random = new Random(seed);
        TreeSet<Integer> expected = new TreeSet<>();
        BinaryTree tree = null;
        for (int step = 1; step <= steps; step++) {
            int value = random.nextInt(100);
            if (random.nextBoolean()) {
                tree = BinaryTreeAlgorithms.insert(tree, value);
                expected.add(value);
            } else {
                tree = BinaryTreeAlgorithms.delete(tree, value);
                expected.remove(value);
            }
            int target = random.nextInt(100);
            if (!BinaryTreeAlgorithms.toSortedList(tree).equals(new ArrayList<>(expected))
                    || !BinaryTreeAlgorithms.isSearchTree(tree)
                    || BinaryTreeAlgorithms.size(tree) != expected.size()
                    || BinaryTreeAlgorithms.search(tree, target) != expected.contains(target)
                    || !BinaryTreeAlgorithms.valuesBetween(tree, target, target + 20)
                            .equals(new ArrayList<>(expected.subSet(target, true, target + 20, true)))
                    || !Objects.equals(BinaryTreeAlgorithms.floor(tree, target), expected.floor(target))
                    || !Objects.equals(BinaryTreeAlgorithms.ceiling(tree, target), expected.ceiling(target))
                    || !Objects.equals(BinaryTreeAlgorithms.lower(tree, target), expected.lower(target))
                    || !Objects.equals(BinaryTreeAlgorithms.higher(tree, target), expected.higher(target))) {
                return "difference in step " + step + " (value " + value + ")";
            }
            // headSet(target) holds exactly the values smaller than the target
            if (BinaryTreeAlgorithms.rank(tree, target) != expected.headSet(target).size()) {
                return "difference in rank in step " + step;
            }
            // TreeSet has no closest, so the expected value is worked out
            // from its floor and ceiling: the nearer one, the floor on a tie
            Integer below = expected.floor(target);
            Integer above = expected.ceiling(target);
            Integer nearest = below == null ? above
                    : above == null || target - below <= above - target ? below : above;
            if (!Objects.equals(BinaryTreeAlgorithms.closest(tree, target), nearest)) {
                return "difference in closest in step " + step;
            }
            // min, max and kthSmallest throw for an empty tree, so only
            // compare them when there is at least one value
            if (!expected.isEmpty()) {
                int k = 1 + random.nextInt(expected.size());
                if (BinaryTreeAlgorithms.min(tree) != expected.first()
                        || BinaryTreeAlgorithms.max(tree) != expected.last()
                        || BinaryTreeAlgorithms.kthSmallest(tree, k) != new ArrayList<>(expected).get(k - 1)) {
                    return "difference in min, max or kthSmallest in step " + step;
                }
            }
        }
        return "no difference";
    }

    public static void main(String[] args) {
        BinaryTree perfect = build(50, 30, 70, 20, 40, 60, 80);

        check("preorder", " 50 30 20 40 70 60 80", BinaryTreeAlgorithms.preorder(perfect));
        check("inorder", " 20 30 40 50 60 70 80", BinaryTreeAlgorithms.inorder(perfect));
        check("postorder", " 20 40 30 60 80 70 50", BinaryTreeAlgorithms.postorder(perfect));
        check("height of perfect tree", 2, BinaryTreeAlgorithms.height(perfect));
        check("perfect tree is full", true, BinaryTreeAlgorithms.isFull(perfect));
        check("perfect tree is perfect", true, BinaryTreeAlgorithms.isPerfect(perfect));
        check("search existing value", true, BinaryTreeAlgorithms.search(perfect, 60));
        check("search missing value", false, BinaryTreeAlgorithms.search(perfect, 65));

        // Empty tree
        check("height of empty tree", -1, BinaryTreeAlgorithms.height(new BinaryTree()));
        check("height of null", -1, BinaryTreeAlgorithms.height(null));
        check("preorder of empty tree", "", BinaryTreeAlgorithms.preorder(null));
        check("inorder of empty tree", "", BinaryTreeAlgorithms.inorder(new BinaryTree()));
        check("search in empty tree", false, BinaryTreeAlgorithms.search(null, 1));

        // Traversals also work for trees that are no search trees
        //        1
        //       / \
        //      2   3
        //     /
        //    4
        BinaryTree notSorted = new BinaryTree(1,
                new BinaryTree(2, new BinaryTree(4), null), new BinaryTree(3));
        check("preorder of a tree that is not sorted", " 1 2 4 3", BinaryTreeAlgorithms.preorder(notSorted));
        check("inorder of a tree that is not sorted", " 4 2 1 3", BinaryTreeAlgorithms.inorder(notSorted));
        check("postorder of a tree that is not sorted", " 4 2 3 1", BinaryTreeAlgorithms.postorder(notSorted));
        check("postorder of empty tree", "", BinaryTreeAlgorithms.postorder(null));
        check("postorder of single node", " 7", BinaryTreeAlgorithms.postorder(new BinaryTree(7)));

        // Traversals of very deep chains: one goes only to the right, the
        // other one only to the left
        BinaryTree rightChain = chain(100_000);
        BinaryTree leftChain = null;
        for (int value = 1; value <= 100_000; value++) {
            leftChain = new BinaryTree(value, leftChain, null);
        }
        check("preorder of a very deep chain to the right", true,
                BinaryTreeAlgorithms.preorder(rightChain).startsWith(" 1 2 3 "));
        check("preorder of a very deep chain to the left", true,
                BinaryTreeAlgorithms.preorder(leftChain).startsWith(" 100000 99999 "));
        check("inorder of a very deep chain to the right", true,
                BinaryTreeAlgorithms.inorder(rightChain).endsWith(" 99999 100000"));
        check("inorder of a very deep chain to the left", true,
                BinaryTreeAlgorithms.inorder(leftChain).startsWith(" 1 2 3 "));
        check("postorder of a very deep chain to the right", true,
                BinaryTreeAlgorithms.postorder(rightChain).startsWith(" 100000 99999 "));
        check("postorder of a very deep chain to the left", true,
                BinaryTreeAlgorithms.postorder(leftChain).endsWith(" 99999 100000"));

        // Single node
        BinaryTree single = new BinaryTree(7);
        check("height of single node", 0, BinaryTreeAlgorithms.height(single));
        check("single node is perfect", true, BinaryTreeAlgorithms.isPerfect(single));

        // The longest path decides, no matter on which side it is
        check("height with the longest path on the left", 3, BinaryTreeAlgorithms.height(build(50, 30, 70, 40, 35)));

        // minDepth: the shortest path from the root down to a leaf
        check("min depth of perfect tree", 2, BinaryTreeAlgorithms.minDepth(perfect));
        check("min depth with a leaf right below the root", 1, BinaryTreeAlgorithms.minDepth(build(50, 30, 70, 20, 40)));
        check("min depth of single node", 0, BinaryTreeAlgorithms.minDepth(single));
        check("min depth of empty tree", -1, BinaryTreeAlgorithms.minDepth(new BinaryTree()));
        check("min depth of null", -1, BinaryTreeAlgorithms.minDepth(null));
        // A node with one child is not a leaf, so the chain only ends at 3
        check("min depth of a short chain", 2, BinaryTreeAlgorithms.minDepth(build(1, 2, 3)));
        check("min depth of a very deep chain", 99_999, BinaryTreeAlgorithms.minDepth(chain(100_000)));
        // The leaf -1 is found on level 1, before the long chain is visited
        check("min depth stops at the first leaf", 1,
                BinaryTreeAlgorithms.minDepth(new BinaryTree(0, new BinaryTree(-1), chain(100_000))));
        check("an empty child object is no leaf", 2,
                BinaryTreeAlgorithms.minDepth(new BinaryTree(1, new BinaryTree(), build(2, 3))));

        // Node with only one child: neither full nor perfect
        BinaryTree lopsided = build(10, 5);
        check("lopsided tree is full", false, BinaryTreeAlgorithms.isFull(lopsided));
        check("lopsided tree is perfect", false, BinaryTreeAlgorithms.isPerfect(lopsided));

        // Full but not perfect (leaves on different levels)
        BinaryTree fullNotPerfect = build(50, 30, 70, 60, 80);
        check("full but not perfect: full", true, BinaryTreeAlgorithms.isFull(fullNotPerfect));
        check("full but not perfect: perfect", false, BinaryTreeAlgorithms.isPerfect(fullNotPerfect));
        check("empty tree is full and perfect", true,
                BinaryTreeAlgorithms.isFull(null) && BinaryTreeAlgorithms.isPerfect(new BinaryTree()));
        // Full at the root, but a node further down has only one child
        check("one child deeper in the tree is not full", false,
                BinaryTreeAlgorithms.isFull(build(50, 30, 70, 20, 40, 10)));

        // Complete: filled level by level from the left, without gaps
        check("perfect tree is complete", true, BinaryTreeAlgorithms.isComplete(perfect));
        check("empty tree is complete", true, BinaryTreeAlgorithms.isComplete(new BinaryTree()));
        check("only a left child is complete", true, BinaryTreeAlgorithms.isComplete(lopsided));
        check("only a right child is not complete", false, BinaryTreeAlgorithms.isComplete(build(5, 10)));
        check("last level filled from the left is complete", true,
                BinaryTreeAlgorithms.isComplete(build(50, 30, 70, 20, 40, 60)));
        check("gap between two nodes of the last level", false,
                BinaryTreeAlgorithms.isComplete(build(50, 30, 70, 20, 60)));
        check("full but not complete", false, BinaryTreeAlgorithms.isComplete(fullNotPerfect));

        // Duplicate values are not inserted again
        BinaryTree duplicates = build(5, 3, 5, 3);
        check("no duplicates", " 3 5", BinaryTreeAlgorithms.inorder(duplicates));

        // Inserting into an empty tree object fills that object
        BinaryTree startedEmpty = new BinaryTree();
        BinaryTreeAlgorithms.insert(startedEmpty, 5);
        BinaryTreeAlgorithms.insert(startedEmpty, 3);
        check("insert into empty tree object", " 3 5", BinaryTreeAlgorithms.inorder(startedEmpty));

        // Delete: leaf, one child, two children, root, missing value, last value
        check("delete leaf", " 30 40 50 60 70 80",
                BinaryTreeAlgorithms.inorder(BinaryTreeAlgorithms.delete(build(50, 30, 70, 20, 40, 60, 80), 20)));
        check("delete node with one child", " 50 60",
                BinaryTreeAlgorithms.inorder(BinaryTreeAlgorithms.delete(build(50, 70, 60), 70)));
        check("delete node with two children", " 20 30 40 50 60 80",
                BinaryTreeAlgorithms.inorder(BinaryTreeAlgorithms.delete(build(50, 30, 70, 20, 40, 60, 80), 70)));
        BinaryTree withoutRoot = BinaryTreeAlgorithms.delete(build(50, 30, 70, 20, 40, 60, 80), 50);
        check("delete root: successor moves up", 60, withoutRoot.getItem());
        check("delete root: still sorted", " 20 30 40 60 70 80", BinaryTreeAlgorithms.inorder(withoutRoot));
        // The successor 60 is not the direct right child and has a child itself
        check("delete root: child of the successor is kept", " 60 30 80 65 90 62",
                BinaryTreeAlgorithms.levelorder(BinaryTreeAlgorithms.delete(build(50, 30, 80, 60, 90, 65, 62), 50)));
        check("delete missing value", " 20 30 40 50 60 70 80",
                BinaryTreeAlgorithms.inorder(BinaryTreeAlgorithms.delete(build(50, 30, 70, 20, 40, 60, 80), 65)));
        check("delete last value", true, BinaryTreeAlgorithms.delete(new BinaryTree(7), 7) == null);
        check("min of search tree", 20, BinaryTreeAlgorithms.min(build(50, 30, 70, 20, 40, 60, 80)));

        // Level order: level by level, also when the tree has gaps
        check("levelorder", " 50 30 70 20 40 60 80", BinaryTreeAlgorithms.levelorder(perfect));
        check("levelorder with gaps", " 50 30 70 40 60 35",
                BinaryTreeAlgorithms.levelorder(build(50, 30, 40, 35, 70, 60)));
        check("levelorder of empty tree", "", BinaryTreeAlgorithms.levelorder(new BinaryTree()));

        // Levels: the same order as levelorder, but one list per level
        check("levels", List.of(List.of(50), List.of(30, 70), List.of(20, 40, 60, 80)),
                BinaryTreeAlgorithms.levels(perfect));
        check("levels with gaps", List.of(List.of(50), List.of(30, 70), List.of(40, 60), List.of(35)),
                BinaryTreeAlgorithms.levels(build(50, 30, 40, 35, 70, 60)));
        check("levels of a tree that is not sorted", List.of(List.of(1), List.of(2, 3), List.of(4)),
                BinaryTreeAlgorithms.levels(notSorted));
        check("levels of single node", List.of(List.of(7)), BinaryTreeAlgorithms.levels(new BinaryTree(7)));
        check("levels of empty tree", List.of(), BinaryTreeAlgorithms.levels(null));
        check("one level per node in a very deep chain", 100_000,
                BinaryTreeAlgorithms.levels(chain(100_000)).size());

        // Zigzag: every second level from right to left
        check("zigzag levels", List.of(List.of(50), List.of(70, 30), List.of(20, 40, 60, 80)),
                BinaryTreeAlgorithms.zigzagLevels(perfect));
        check("zigzag levels with gaps", List.of(List.of(50), List.of(70, 30), List.of(40, 60), List.of(35)),
                BinaryTreeAlgorithms.zigzagLevels(build(50, 30, 40, 35, 70, 60)));
        // Level 3 goes from right to left again
        check("zigzag turns every second level", List.of(List.of(4), List.of(6, 2), List.of(1, 3, 5, 7), List.of(8, 0)),
                BinaryTreeAlgorithms.zigzagLevels(build(4, 2, 6, 1, 3, 5, 7, 0, 8)));
        check("zigzag of single node", List.of(List.of(7)), BinaryTreeAlgorithms.zigzagLevels(new BinaryTree(7)));
        check("zigzag of empty tree", List.of(), BinaryTreeAlgorithms.zigzagLevels(null));
        // A level with one value looks the same in both directions
        check("zigzag of a chain is the same as levels", BinaryTreeAlgorithms.levels(chain(1_000)),
                BinaryTreeAlgorithms.zigzagLevels(chain(1_000)));

        // Max, and min/max when there is no value to return
        check("max of search tree", 80, BinaryTreeAlgorithms.max(perfect));
        check("max is the root if there is no right subtree", 10, BinaryTreeAlgorithms.max(lopsided));
        check("min of empty tree throws", true, throwsIllegalArgument(() -> BinaryTreeAlgorithms.min(null)));
        check("max of empty tree throws", true,
                throwsIllegalArgument(() -> BinaryTreeAlgorithms.max(new BinaryTree())));

        // Search tree rule
        check("inserted values form a search tree", true, BinaryTreeAlgorithms.isSearchTree(perfect));
        check("empty tree is a search tree", true, BinaryTreeAlgorithms.isSearchTree(null));
        check("still a search tree after deleting the root", true, BinaryTreeAlgorithms.isSearchTree(withoutRoot));
        check("left child too large", false,
                BinaryTreeAlgorithms.isSearchTree(new BinaryTree(10, new BinaryTree(15), null)));
        // 20 is fine next to its parent 5, but it is in the left subtree of 10
        BinaryTree hiddenMistake = new BinaryTree(10, new BinaryTree(5, null, new BinaryTree(20)), new BinaryTree(30));
        check("mistake deeper in the tree", false, BinaryTreeAlgorithms.isSearchTree(hiddenMistake));
        check("duplicate value is not allowed", false,
                BinaryTreeAlgorithms.isSearchTree(new BinaryTree(5, new BinaryTree(5), null)));
        check("smallest and largest int are allowed", true,
                BinaryTreeAlgorithms.isSearchTree(build(0, Integer.MIN_VALUE, Integer.MAX_VALUE)));

        // Very deep tree: must not end in a StackOverflowError
        BinaryTree deep = chain(100_000);
        check("search in a very deep tree", true, BinaryTreeAlgorithms.search(deep, 100_000));
        BinaryTreeAlgorithms.insert(deep, 100_001);
        check("insert into a very deep tree", 100_001, BinaryTreeAlgorithms.max(deep));

        BinaryTreeAlgorithms.insert(deep, 100_002);
        BinaryTreeAlgorithms.delete(deep, 100_002);
        check("delete from a very deep tree", 100_001, BinaryTreeAlgorithms.max(deep));
        check("height of a very deep tree", 100_000, BinaryTreeAlgorithms.height(deep));
        check("size of a very deep tree", 100_001, BinaryTreeAlgorithms.size(deep));
        // Very deep but full: every node of the long right side also has a
        // leaf as its left child, so checking it has to go all the way down
        BinaryTree deepFull = new BinaryTree(100_000);
        for (int value = 99_998; value >= 0; value -= 2) {
            deepFull = new BinaryTree(value, new BinaryTree(value - 1), deepFull);
        }
        check("very deep full tree is full", true, BinaryTreeAlgorithms.isFull(deepFull));
        check("very deep full tree is not perfect", false, BinaryTreeAlgorithms.isPerfect(deepFull));
        check("very deep tree is a search tree", true, BinaryTreeAlgorithms.isSearchTree(deep));
        deep.getRight().setItem(0);
        check("mistake near the top of a very deep tree", false, BinaryTreeAlgorithms.isSearchTree(deep));
        deep.getRight().setItem(2);
        // The same mistake at the very end of the order: the last node of the
        // chain gets a value that is smaller than the one above it
        BinaryTree last = deep;
        while (last.hasRight()) {
            last = last.getRight();
        }
        last.setItem(5);
        check("mistake at the bottom of a very deep tree", false, BinaryTreeAlgorithms.isSearchTree(deep));
        last.setItem(100_001);
        check("very deep tree is a search tree again", true, BinaryTreeAlgorithms.isSearchTree(deep));
        check("single node is a search tree", true, BinaryTreeAlgorithms.isSearchTree(new BinaryTree(7)));

        // Size
        check("size", 7, BinaryTreeAlgorithms.size(perfect));
        check("size of empty tree", 0, BinaryTreeAlgorithms.size(new BinaryTree()));
        check("size ignores duplicates", 2, BinaryTreeAlgorithms.size(duplicates));
        check("size after deleting the root", 6, BinaryTreeAlgorithms.size(withoutRoot));

        // Leaves: nodes without children
        check("leaves of perfect tree", 4, BinaryTreeAlgorithms.leaves(perfect));
        check("leaves of empty tree", 0, BinaryTreeAlgorithms.leaves(new BinaryTree()));
        check("leaves of null", 0, BinaryTreeAlgorithms.leaves(null));
        check("single node is a leaf", 1, BinaryTreeAlgorithms.leaves(new BinaryTree(7)));
        check("leaves of a tree that is not sorted", 2, BinaryTreeAlgorithms.leaves(notSorted));
        check("a chain has one leaf", 1, BinaryTreeAlgorithms.leaves(deep));
        check("leaves of a very deep full tree", 50_001, BinaryTreeAlgorithms.leaves(deepFull));

        // Width: the largest number of nodes on one level
        check("width of perfect tree", 4, BinaryTreeAlgorithms.width(perfect));
        check("width of empty tree", 0, BinaryTreeAlgorithms.width(new BinaryTree()));
        check("width of null", 0, BinaryTreeAlgorithms.width(null));
        check("width of single node", 1, BinaryTreeAlgorithms.width(new BinaryTree(7)));
        // notSorted has two nodes on level 1 and only one on level 2
        check("widest level is not the last one", 2, BinaryTreeAlgorithms.width(notSorted));
        check("width of a very deep chain", 1, BinaryTreeAlgorithms.width(deep));
        check("width of a very deep full tree", 2, BinaryTreeAlgorithms.width(deepFull));

        // Right view: the last node of every level
        check("right view of perfect tree", List.of(50, 70, 80), BinaryTreeAlgorithms.rightView(perfect));
        check("right view of empty tree", List.of(), BinaryTreeAlgorithms.rightView(new BinaryTree()));
        check("right view of single node", List.of(7), BinaryTreeAlgorithms.rightView(new BinaryTree(7)));
        check("a left node is seen if nothing is to its right", List.of(1, 3, 4),
                BinaryTreeAlgorithms.rightView(notSorted));
        check("right view of a chain to the left", List.of(30, 20, 10),
                BinaryTreeAlgorithms.rightView(build(30, 20, 10)));
        check("right view of a very deep chain has every value", 100_001,
                BinaryTreeAlgorithms.rightView(deep).size());
        // In deepFull the right child is always the larger, even value
        check("right view of a very deep full tree ends at the bottom", 100_000,
                BinaryTreeAlgorithms.rightView(deepFull).get(50_000));

        // Left view: the first node of every level
        check("left view of perfect tree", List.of(50, 30, 20), BinaryTreeAlgorithms.leftView(perfect));
        check("left view of empty tree", List.of(), BinaryTreeAlgorithms.leftView(new BinaryTree()));
        check("left view of null", List.of(), BinaryTreeAlgorithms.leftView(null));
        check("left view of single node", List.of(7), BinaryTreeAlgorithms.leftView(new BinaryTree(7)));
        check("left view of a tree that is not sorted", List.of(1, 2, 4), BinaryTreeAlgorithms.leftView(notSorted));
        check("a right node is seen if it is alone on its level", List.of(50, 30, 80),
                BinaryTreeAlgorithms.leftView(build(50, 30, 70, 80)));
        check("left view of a very deep chain to the right has every value", 100_001,
                BinaryTreeAlgorithms.leftView(deep).size());
        // Mirroring swaps the two sides, so the left view becomes the right view
        BinaryTree mirroredPerfect = BinaryTreeAlgorithms.copy(perfect);
        BinaryTreeAlgorithms.mirror(mirroredPerfect);
        check("left view of the mirror is the right view", BinaryTreeAlgorithms.rightView(perfect),
                BinaryTreeAlgorithms.leftView(mirroredPerfect));

        // verticalOrder: root in column 0, left child one column to the left
        check("vertical order of perfect tree", List.of(List.of(20), List.of(30), List.of(50, 40, 60),
                List.of(70), List.of(80)), BinaryTreeAlgorithms.verticalOrder(perfect));
        check("vertical order of empty tree", List.of(), BinaryTreeAlgorithms.verticalOrder(new BinaryTree()));
        check("vertical order of null", List.of(), BinaryTreeAlgorithms.verticalOrder(null));
        check("vertical order of single node", List.of(List.of(7)),
                BinaryTreeAlgorithms.verticalOrder(new BinaryTree(7)));
        // 4 is the left child of 2, two columns left of the root
        check("vertical order of tree that is not sorted", List.of(List.of(4), List.of(2), List.of(1), List.of(3)),
                BinaryTreeAlgorithms.verticalOrder(notSorted));
        // 5 (right child of 2) and 6 (left child of 3) are both in column 0,
        // below the root and on the same level, so the left one comes first
        BinaryTree crossing = new BinaryTree(1,
                new BinaryTree(2, null, new BinaryTree(5)),
                new BinaryTree(3, new BinaryTree(6), null));
        check("vertical order puts a column from top to bottom, then left to right",
                List.of(List.of(2), List.of(1, 5, 6), List.of(3)), BinaryTreeAlgorithms.verticalOrder(crossing));
        // A chain to the right has one column per node
        check("vertical order of a very deep chain", 100_000,
                BinaryTreeAlgorithms.verticalOrder(chain(100_000)).size());

        // topView and bottomView: the first and the last value of every column
        check("top view of perfect tree", List.of(20, 30, 50, 70, 80), BinaryTreeAlgorithms.topView(perfect));
        check("bottom view of perfect tree", List.of(20, 30, 60, 70, 80), BinaryTreeAlgorithms.bottomView(perfect));
        check("top view of empty tree", List.of(), BinaryTreeAlgorithms.topView(new BinaryTree()));
        check("bottom view of null", List.of(), BinaryTreeAlgorithms.bottomView(null));
        check("top view of single node", List.of(7), BinaryTreeAlgorithms.topView(new BinaryTree(7)));
        check("bottom view of single node", List.of(7), BinaryTreeAlgorithms.bottomView(new BinaryTree(7)));
        // In the root's column, 1 is on top and 6 is the last one at the bottom
        check("top view of crossing tree", List.of(2, 1, 3), BinaryTreeAlgorithms.topView(crossing));
        check("bottom view of crossing tree", List.of(2, 6, 3), BinaryTreeAlgorithms.bottomView(crossing));
        // A node deeper down hides the one above it from below, but not from above
        BinaryTree zigzag = new BinaryTree(1, new BinaryTree(2, null, new BinaryTree(3,
                null, new BinaryTree(4))), null);
        check("top view of zigzag", List.of(2, 1, 4), BinaryTreeAlgorithms.topView(zigzag));
        check("bottom view of zigzag", List.of(2, 3, 4), BinaryTreeAlgorithms.bottomView(zigzag));
        check("top view of a very deep chain", 100_000,
                BinaryTreeAlgorithms.topView(chain(100_000)).size());

        // boundary: root, left edge, leaves, right edge from the bottom up
        check("boundary of perfect tree", List.of(50, 30, 20, 40, 60, 80, 70),
                BinaryTreeAlgorithms.boundary(perfect));
        check("boundary of empty tree", List.of(), BinaryTreeAlgorithms.boundary(new BinaryTree()));
        check("boundary of null", List.of(), BinaryTreeAlgorithms.boundary(null));
        check("boundary of single node", List.of(7), BinaryTreeAlgorithms.boundary(new BinaryTree(7)));
        // 1 has the children 2 and 3, only 2 has a child 4: 2 is on the left
        // edge, 4 and 3 are leaves, and the right edge is empty
        check("boundary of a tree that is not sorted", List.of(1, 2, 4, 3),
                BinaryTreeAlgorithms.boundary(notSorted));
        // Without a left child there is no left edge: the leaf 5, then 4, 3, 2 going up
        check("boundary of a chain to the right", List.of(1, 5, 4, 3, 2),
                BinaryTreeAlgorithms.boundary(chain(5)));
        check("boundary of a chain to the left", List.of(30, 20, 10),
                BinaryTreeAlgorithms.boundary(build(30, 20, 10)));
        // The left edge turns right at 2, because 2 has no left child; 5 is
        // inside the tree and not on the outline
        BinaryTree outline = new BinaryTree(1,
                new BinaryTree(2, null, new BinaryTree(4, new BinaryTree(6), null)),
                new BinaryTree(3, new BinaryTree(5, null, new BinaryTree(7)), new BinaryTree(8)));
        check("boundary edge turns when a child is missing", List.of(1, 2, 4, 6, 7, 8, 3),
                BinaryTreeAlgorithms.boundary(outline));
        check("boundary of a very deep chain has every value", 100_000,
                BinaryTreeAlgorithms.boundary(chain(100_000)).size());

        // Diameter: edges on the longest path between any two nodes
        check("diameter of perfect tree", 4, BinaryTreeAlgorithms.diameter(perfect));
        check("diameter of empty tree", 0, BinaryTreeAlgorithms.diameter(new BinaryTree()));
        check("diameter of null", 0, BinaryTreeAlgorithms.diameter(null));
        check("diameter of single node", 0, BinaryTreeAlgorithms.diameter(new BinaryTree(7)));
        check("diameter of two nodes", 1, BinaryTreeAlgorithms.diameter(build(10, 5)));
        // 4 -> 2 -> 1 -> 3
        check("diameter of a tree that is not sorted", 3, BinaryTreeAlgorithms.diameter(notSorted));
        // The longest path 5 -> 10 -> 20 -> 30 -> 40 -> 35 -> 33 bends at 30,
        // below the root 50, whose right side has only one node
        BinaryTree bendsBelowRoot = build(50, 30, 60, 20, 40, 10, 35, 45, 33, 37, 5);
        check("longest path does not go through the root", 6,
                BinaryTreeAlgorithms.diameter(bendsBelowRoot));
        check("duplicate values are still different nodes", 2,
                BinaryTreeAlgorithms.diameter(new BinaryTree(5, new BinaryTree(5), new BinaryTree(5))));
        check("diameter of a very deep chain", 100_000, BinaryTreeAlgorithms.diameter(deep));
        // From -1 at the top: up to 0, then down the right side to 100_000
        check("diameter of a very deep full tree", 50_001, BinaryTreeAlgorithms.diameter(deepFull));

        // Max path sum: maxPathSum returns a long, so the expected values are
        // long too (270L), otherwise equals would compare a Long to an Integer
        // 40 -> 30 -> 50 -> 70 -> 80
        check("max path sum of perfect tree", 270L, BinaryTreeAlgorithms.maxPathSum(perfect));
        check("max path sum of single node", 7L, BinaryTreeAlgorithms.maxPathSum(new BinaryTree(7)));
        check("max path sum of a negative single node", -5L, BinaryTreeAlgorithms.maxPathSum(new BinaryTree(-5)));
        // Only negative values: the best path is the largest single value
        check("max path sum with only negative values", -1L, BinaryTreeAlgorithms.maxPathSum(
                new BinaryTree(-3, new BinaryTree(-1), new BinaryTree(-2))));
        // Going through the root -10 would only make the sum smaller
        check("max path sum leaves out a negative root", 20L, BinaryTreeAlgorithms.maxPathSum(
                new BinaryTree(-10, new BinaryTree(5), new BinaryTree(20))));
        // 20 -> 10 -> 30 bends below the root -100
        check("max path sum bends below the root", 60L, BinaryTreeAlgorithms.maxPathSum(
                new BinaryTree(-100, new BinaryTree(10, new BinaryTree(20), new BinaryTree(30)), null)));
        // 50 -> -1 -> 10 -> 20: losing 1 is worth it to reach the 50
        check("max path sum goes through a negative value", 79L, BinaryTreeAlgorithms.maxPathSum(
                new BinaryTree(10, new BinaryTree(-1, new BinaryTree(50), null), new BinaryTree(20))));
        check("max path sum larger than an int", 3L * Integer.MAX_VALUE, BinaryTreeAlgorithms.maxPathSum(
                new BinaryTree(Integer.MAX_VALUE, new BinaryTree(Integer.MAX_VALUE), new BinaryTree(Integer.MAX_VALUE))));
        // 1 + 2 + ... + 100_000 = 100_000 * 100_001 / 2
        check("max path sum of a very deep chain", 5_000_050_000L, BinaryTreeAlgorithms.maxPathSum(chain(100_000)));
        check("max path sum of empty tree throws", true,
                throwsIllegalArgument(() -> BinaryTreeAlgorithms.maxPathSum(new BinaryTree())));
        check("max path sum of null throws", true,
                throwsIllegalArgument(() -> BinaryTreeAlgorithms.maxPathSum(null)));

        // Largest sum without picking a parent and its child together
        check("sum without neighbors of perfect tree", 250L, BinaryTreeAlgorithms.maxSumWithoutNeighbors(perfect));
        // 3 on top, 3 and 1 two levels down: 3 + 3 + 1 beats 2 + 3
        check("sum without neighbors skips a level", 7L,
                BinaryTreeAlgorithms.maxSumWithoutNeighbors(BinaryTreeAlgorithms.deserialize("3 2 3 # 3 # 1")));
        // Here the two children 4 and 5 beat the root with its grandchildren
        check("sum without neighbors leaves out the root", 9L,
                BinaryTreeAlgorithms.maxSumWithoutNeighbors(BinaryTreeAlgorithms.deserialize("3 4 5 1 3 # 1")));
        // Two nodes that are not neighbors can still be on the same path:
        // in the chain 5 1 1 5, the best is 5 and 5 at both ends
        check("sum without neighbors on a short chain", 10L, BinaryTreeAlgorithms.maxSumWithoutNeighbors(
                new BinaryTree(5, new BinaryTree(1, new BinaryTree(1, new BinaryTree(5), null), null), null)));
        check("sum without neighbors of single node", 7L,
                BinaryTreeAlgorithms.maxSumWithoutNeighbors(new BinaryTree(7)));
        check("negative single node is not picked", 0L,
                BinaryTreeAlgorithms.maxSumWithoutNeighbors(new BinaryTree(-5)));
        check("only negative values give 0", 0L, BinaryTreeAlgorithms.maxSumWithoutNeighbors(
                new BinaryTree(-3, new BinaryTree(-1), new BinaryTree(-2))));
        check("negative root is skipped for its children", 9L, BinaryTreeAlgorithms.maxSumWithoutNeighbors(
                new BinaryTree(-10, new BinaryTree(4), new BinaryTree(5))));
        check("sum without neighbors of empty tree", 0L, BinaryTreeAlgorithms.maxSumWithoutNeighbors(null));
        check("sum without neighbors of empty tree object", 0L,
                BinaryTreeAlgorithms.maxSumWithoutNeighbors(new BinaryTree()));
        check("sum without neighbors larger than an int", 2L * Integer.MAX_VALUE,
                BinaryTreeAlgorithms.maxSumWithoutNeighbors(new BinaryTree(Integer.MAX_VALUE,
                        new BinaryTree(Integer.MAX_VALUE), new BinaryTree(Integer.MAX_VALUE))));
        // In the chain 1 to 100,000 every second value can be picked, and the
        // even ones 2 + 4 + ... + 100,000 = 2,500,050,000 are the better half
        check("sum without neighbors of a very deep chain", 2_500_050_000L,
                BinaryTreeAlgorithms.maxSumWithoutNeighbors(chain(100_000)));

        // Path sum: the paths of perfect add up to 100, 120, 180 and 200
        check("path sum 50 30 20", true, BinaryTreeAlgorithms.hasPathSum(perfect, 100));
        check("path sum 50 70 80", true, BinaryTreeAlgorithms.hasPathSum(perfect, 200));
        check("no path with this sum", false, BinaryTreeAlgorithms.hasPathSum(perfect, 150));
        // 50 + 30 = 80, but 30 is no leaf, so that path does not count
        check("path must end at a leaf", false, BinaryTreeAlgorithms.hasPathSum(perfect, 80));
        check("root alone is no path in a bigger tree", false, BinaryTreeAlgorithms.hasPathSum(perfect, 50));
        check("single node is its own path", true, BinaryTreeAlgorithms.hasPathSum(new BinaryTree(7), 7));
        check("empty tree has no path", false, BinaryTreeAlgorithms.hasPathSum(null, 0));
        check("negative values", true,
                BinaryTreeAlgorithms.hasPathSum(new BinaryTree(1, new BinaryTree(-2), new BinaryTree(3)), -1));
        // 2 * Integer.MAX_VALUE does not fit into an int, but into a long
        BinaryTree twoLarge = new BinaryTree(Integer.MAX_VALUE, null, new BinaryTree(Integer.MAX_VALUE));
        check("path sum larger than an int", true,
                BinaryTreeAlgorithms.hasPathSum(twoLarge, 2L * Integer.MAX_VALUE));
        // 1 + 2 + ... + 100_000 = 100_000 * 100_001 / 2
        check("path sum of a very deep chain", true,
                BinaryTreeAlgorithms.hasPathSum(chain(100_000), 100_000L * 100_001 / 2));

        // Root to leaf paths, from the leftmost leaf to the rightmost one
        check("paths of perfect tree",
                List.of(List.of(50, 30, 20), List.of(50, 30, 40), List.of(50, 70, 60), List.of(50, 70, 80)),
                BinaryTreeAlgorithms.rootToLeafPaths(perfect));
        check("paths of a tree that is not sorted", List.of(List.of(1, 2, 4), List.of(1, 3)),
                BinaryTreeAlgorithms.rootToLeafPaths(notSorted));
        check("path of single node", List.of(List.of(7)), BinaryTreeAlgorithms.rootToLeafPaths(new BinaryTree(7)));
        check("paths of empty tree", List.of(), BinaryTreeAlgorithms.rootToLeafPaths(null));
        check("paths of empty tree object", List.of(), BinaryTreeAlgorithms.rootToLeafPaths(new BinaryTree()));
        // Equal values are still different nodes, so both paths are listed
        check("paths with equal values",
                List.of(List.of(5, 5), List.of(5, 5)),
                BinaryTreeAlgorithms.rootToLeafPaths(new BinaryTree(5, new BinaryTree(5), new BinaryTree(5))));
        BinaryTree uneven = build(50, 30, 70, 20, 25, 80);
        check("one path per leaf", BinaryTreeAlgorithms.leaves(uneven),
                BinaryTreeAlgorithms.rootToLeafPaths(uneven).size());
        check("paths of different lengths", List.of(List.of(50, 30, 20, 25), List.of(50, 70, 80)),
                BinaryTreeAlgorithms.rootToLeafPaths(uneven));
        // The sums of the paths are exactly the targets hasPathSum accepts
        boolean sumsMatch = true;
        for (List<Integer> path : BinaryTreeAlgorithms.rootToLeafPaths(perfect)) {
            long sum = 0;
            for (int value : path) {
                sum += value;
            }
            sumsMatch = sumsMatch && BinaryTreeAlgorithms.hasPathSum(perfect, sum);
        }
        check("every path sum is found by hasPathSum", true, sumsMatch);
        List<List<Integer>> deepPaths = BinaryTreeAlgorithms.rootToLeafPaths(chain(100_000));
        check("very deep chain has one path", 1, deepPaths.size());
        check("path of a very deep chain ends at the last value", 100_000,
                deepPaths.get(0).get(deepPaths.get(0).size() - 1));

        // Paths going down with a given sum, starting and ending anywhere
        check("paths with sum 70: 70 alone and 30 40", 2L, BinaryTreeAlgorithms.countPathsWithSum(perfect, 70));
        check("paths with sum 100: only 50 30 20", 1L, BinaryTreeAlgorithms.countPathsWithSum(perfect, 100));
        check("paths with sum 20: the leaf 20", 1L, BinaryTreeAlgorithms.countPathsWithSum(perfect, 20));
        check("no path with sum 1", 0L, BinaryTreeAlgorithms.countPathsWithSum(perfect, 1));
        // 30 and 70 add up to 100, but they are siblings, not one path down
        check("siblings are no path", 0L, BinaryTreeAlgorithms.countPathsWithSum(
                new BinaryTree(0, new BinaryTree(30), new BinaryTree(70)), 100));
        // The example 10 5 -3 3 2 # 11 3 -2 # 1 has three paths with the sum
        // 8: 5 3, 5 2 1 and -3 11
        check("paths with sum 8 in a tree with negative values", 3L, BinaryTreeAlgorithms.countPathsWithSum(
                BinaryTreeAlgorithms.deserialize("10 5 -3 3 2 # 11 3 -2 # 1"), 8));
        // In the chain 1 -1 1, the sum 0 comes from 1 -1 and -1 1, and the
        // sum 1 from both single 1s and the whole chain
        BinaryTree upAndDown = new BinaryTree(1, new BinaryTree(-1, new BinaryTree(1), null), null);
        check("paths with sum 0 in 1 -1 1", 2L, BinaryTreeAlgorithms.countPathsWithSum(upAndDown, 0));
        check("paths with sum 1 in 1 -1 1", 3L, BinaryTreeAlgorithms.countPathsWithSum(upAndDown, 1));
        check("single node with the target", 1L, BinaryTreeAlgorithms.countPathsWithSum(new BinaryTree(7), 7));
        // A path needs at least one node, so the sum 0 is not found for free
        check("single node without the target", 0L, BinaryTreeAlgorithms.countPathsWithSum(new BinaryTree(7), 0));
        check("empty tree has no path with a sum", 0L, BinaryTreeAlgorithms.countPathsWithSum(null, 0));
        check("empty tree object has no path with a sum", 0L,
                BinaryTreeAlgorithms.countPathsWithSum(new BinaryTree(), 0));
        check("path sum count larger than an int", 1L,
                BinaryTreeAlgorithms.countPathsWithSum(twoLarge, 2L * Integer.MAX_VALUE));
        check("path sum count of a very deep chain", 1L,
                BinaryTreeAlgorithms.countPathsWithSum(chain(100_000), 100_000L * 100_001 / 2));
        // In a chain of 100,000 zeros every piece of the chain adds up to 0:
        // 100,000 * 100,001 / 2 pieces, more than an int can hold
        BinaryTree zeros = null;
        for (int i = 0; i < 100_000; i++) {
            zeros = new BinaryTree(0, zeros, null);
        }
        check("count of a very deep chain of zeros", 5_000_050_000L,
                BinaryTreeAlgorithms.countPathsWithSum(zeros, 0));

        // Balanced: the subtree heights differ by at most 1 at every node
        check("perfect tree is balanced", true, BinaryTreeAlgorithms.isBalanced(perfect));
        check("empty tree is balanced", true, BinaryTreeAlgorithms.isBalanced(null));
        check("height difference of 1 is balanced", true, BinaryTreeAlgorithms.isBalanced(lopsided));
        check("chain is not balanced", false, BinaryTreeAlgorithms.isBalanced(chain(3)));
        // Both subtrees of the root have height 2, the problem is further down
        check("unbalanced deeper in the tree", false,
                BinaryTreeAlgorithms.isBalanced(build(50, 30, 20, 10, 70, 80, 90)));
        // The smallest balanced tree of height 3 has 7 nodes
        check("smallest balanced tree of height 3", true,
                BinaryTreeAlgorithms.isBalanced(build(50, 30, 70, 20, 40, 80, 10)));
        check("very deep tree is not balanced", false, BinaryTreeAlgorithms.isBalanced(chain(100_000)));
        check("very deep full tree is not balanced", false, BinaryTreeAlgorithms.isBalanced(deepFull));

        // Sorted list
        check("sorted list", List.of(20, 30, 40, 50, 60, 70, 80), BinaryTreeAlgorithms.toSortedList(perfect));
        check("sorted list of a tree with gaps", List.of(30, 35, 40, 50, 60, 70),
                BinaryTreeAlgorithms.toSortedList(build(50, 30, 40, 35, 70, 60)));
        check("sorted list of empty tree", List.of(), BinaryTreeAlgorithms.toSortedList(new BinaryTree()));
        check("sorted list of a very deep tree", 100_001, BinaryTreeAlgorithms.toSortedList(deep).size());

        // Range: both limits are included and do not have to be in the tree
        check("values between two values of the tree", List.of(30, 40, 50, 60),
                BinaryTreeAlgorithms.valuesBetween(perfect, 30, 60));
        check("values between limits that are not in the tree", List.of(40, 50),
                BinaryTreeAlgorithms.valuesBetween(perfect, 35, 55));
        check("range of a single value", List.of(40), BinaryTreeAlgorithms.valuesBetween(perfect, 40, 40));
        check("range over all ints", BinaryTreeAlgorithms.toSortedList(perfect),
                BinaryTreeAlgorithms.valuesBetween(perfect, Integer.MIN_VALUE, Integer.MAX_VALUE));
        check("range without values", List.of(), BinaryTreeAlgorithms.valuesBetween(perfect, 41, 49));
        check("limits in the wrong order", List.of(), BinaryTreeAlgorithms.valuesBetween(perfect, 60, 30));
        check("range of empty tree", List.of(), BinaryTreeAlgorithms.valuesBetween(null, 1, 10));

        // trim changes the tree, so every check works on its own copy
        check("trim keeps the values in the range", " 40 50 60",
                BinaryTreeAlgorithms.inorder(BinaryTreeAlgorithms.trim(BinaryTreeAlgorithms.copy(perfect), 35, 65)));
        check("trim keeps the root if it is in the range", 50,
                BinaryTreeAlgorithms.trim(BinaryTreeAlgorithms.copy(perfect), 35, 65).getItem());
        // 50 and everything on its left are too small, so 70 is the new root
        check("trim with a new root on the right", 70,
                BinaryTreeAlgorithms.trim(BinaryTreeAlgorithms.copy(perfect), 55, 100).getItem());
        check("trim with a new root on the left", " 30 20",
                BinaryTreeAlgorithms.preorder(BinaryTreeAlgorithms.trim(BinaryTreeAlgorithms.copy(perfect), 0, 30)));
        check("trim to the whole range changes nothing", true,
                BinaryTreeAlgorithms.sameTree(perfect,
                        BinaryTreeAlgorithms.trim(BinaryTreeAlgorithms.copy(perfect), 20, 80)));
        check("trim to a single value", " 40",
                BinaryTreeAlgorithms.preorder(BinaryTreeAlgorithms.trim(BinaryTreeAlgorithms.copy(perfect), 40, 40)));
        check("trim without values in the range", true,
                BinaryTreeAlgorithms.trim(BinaryTreeAlgorithms.copy(perfect), 41, 49) == null);
        check("trim with limits in the wrong order", true,
                BinaryTreeAlgorithms.trim(BinaryTreeAlgorithms.copy(perfect), 60, 30) == null);
        check("trim an empty tree", true, BinaryTreeAlgorithms.trim(null, 1, 10) == null);
        check("trim an empty tree object", true, BinaryTreeAlgorithms.trim(new BinaryTree(), 1, 10) == null);
        // 40 is too small, but its right child 45 is in the range and moves up
        check("trim keeps the right subtree of a removed left child", " 45 50",
                BinaryTreeAlgorithms.inorder(BinaryTreeAlgorithms.trim(build(50, 40, 45), 42, 60)));
        check("trimmed tree is still a search tree", true,
                BinaryTreeAlgorithms.isSearchTree(BinaryTreeAlgorithms.trim(build(50, 30, 70, 20, 40, 35, 45, 60, 65), 33, 62)));
        BinaryTree trimmedChain = BinaryTreeAlgorithms.trim(chain(100_000), 50_001, 100_000);
        check("trim the lower half of a deep chain", 50_000, BinaryTreeAlgorithms.size(trimmedChain));
        check("trimmed deep chain starts at the first kept value", 50_001, trimmedChain.getItem());
        check("range at the bottom of a very deep tree", List.of(99_999, 100_000, 100_001),
                BinaryTreeAlgorithms.valuesBetween(deep, 99_999, 200_000));
        check("whole range of a very deep tree", 100_001,
                BinaryTreeAlgorithms.valuesBetween(deep, Integer.MIN_VALUE, Integer.MAX_VALUE).size());

        // Floor and ceiling: the closest value below or above, null if none
        check("floor of a value in the tree", 40, BinaryTreeAlgorithms.floor(perfect, 40));
        check("floor between two values", 40, BinaryTreeAlgorithms.floor(perfect, 45));
        check("floor can be higher up in the tree", 50, BinaryTreeAlgorithms.floor(perfect, 55));
        check("floor below the minimum", true, BinaryTreeAlgorithms.floor(perfect, 10) == null);
        check("floor above the maximum", 80, BinaryTreeAlgorithms.floor(perfect, 1000));
        check("ceiling of a value in the tree", 40, BinaryTreeAlgorithms.ceiling(perfect, 40));
        check("ceiling between two values", 50, BinaryTreeAlgorithms.ceiling(perfect, 45));
        check("ceiling above the maximum", true, BinaryTreeAlgorithms.ceiling(perfect, 81) == null);
        check("floor and ceiling of empty tree", true,
                BinaryTreeAlgorithms.floor(null, 5) == null && BinaryTreeAlgorithms.ceiling(new BinaryTree(), 5) == null);
        check("floor in a very deep tree", 100_001, BinaryTreeAlgorithms.floor(deep, 200_000));

        // Lower and higher: like floor and ceiling, but never the target itself
        check("lower of a value in the tree", 30, BinaryTreeAlgorithms.lower(perfect, 40));
        check("lower between two values", 40, BinaryTreeAlgorithms.lower(perfect, 45));
        check("lower can be higher up in the tree", 50, BinaryTreeAlgorithms.lower(perfect, 60));
        check("lower of the minimum", true, BinaryTreeAlgorithms.lower(perfect, 20) == null);
        check("higher of a value in the tree", 50, BinaryTreeAlgorithms.higher(perfect, 40));
        check("higher of the root is the smallest value on the right", 60, BinaryTreeAlgorithms.higher(perfect, 50));
        check("higher of the maximum", true, BinaryTreeAlgorithms.higher(perfect, 80) == null);
        check("lower and higher of empty tree", true,
                BinaryTreeAlgorithms.lower(null, 5) == null && BinaryTreeAlgorithms.higher(new BinaryTree(), 5) == null);

        // Closest: the floor or the ceiling, whichever is nearer
        check("closest to a value in the tree", 60, BinaryTreeAlgorithms.closest(perfect, 60));
        check("closest is the floor", 40, BinaryTreeAlgorithms.closest(perfect, 42));
        check("closest is the ceiling", 50, BinaryTreeAlgorithms.closest(perfect, 48));
        // 45 is 5 away from 40 and from 50
        check("closest on a tie is the smaller value", 40, BinaryTreeAlgorithms.closest(perfect, 45));
        check("closest below the minimum", 20, BinaryTreeAlgorithms.closest(perfect, -1000));
        check("closest above the maximum", 80, BinaryTreeAlgorithms.closest(perfect, 1000));
        // 51 is closer to the root 50 than to 60, which is found further down
        check("closest can be higher up in the tree", 50, BinaryTreeAlgorithms.closest(perfect, 51));
        check("closest of empty tree", true, BinaryTreeAlgorithms.closest(new BinaryTree(), 5) == null);
        check("closest of null", true, BinaryTreeAlgorithms.closest(null, 5) == null);
        // The distance from MIN_VALUE to MAX_VALUE does not fit into an int
        check("closest without overflow", Integer.MAX_VALUE,
                BinaryTreeAlgorithms.closest(build(Integer.MAX_VALUE), Integer.MIN_VALUE));
        check("closest between the int limits", Integer.MIN_VALUE,
                BinaryTreeAlgorithms.closest(build(Integer.MIN_VALUE, Integer.MAX_VALUE), -1));
        check("higher in a very deep tree", 100_001, BinaryTreeAlgorithms.higher(deep, 100_000));

        // k-th smallest value, counting from 1
        check("1st smallest is the minimum", 20, BinaryTreeAlgorithms.kthSmallest(perfect, 1));
        check("4th smallest", 50, BinaryTreeAlgorithms.kthSmallest(perfect, 4));
        check("7th smallest is the maximum", 80, BinaryTreeAlgorithms.kthSmallest(perfect, 7));
        check("k larger than the size throws", true,
                throwsIllegalArgument(() -> BinaryTreeAlgorithms.kthSmallest(perfect, 8)));
        check("k = 0 throws", true, throwsIllegalArgument(() -> BinaryTreeAlgorithms.kthSmallest(perfect, 0)));
        check("k-th smallest in empty tree throws", true,
                throwsIllegalArgument(() -> BinaryTreeAlgorithms.kthSmallest(null, 1)));
        check("last value of a very deep tree", 100_001, BinaryTreeAlgorithms.kthSmallest(deep, 100_001));

        // Rank: how many values are smaller than the target
        check("rank of the minimum", 0, BinaryTreeAlgorithms.rank(perfect, 20));
        check("rank of a value in the tree", 3, BinaryTreeAlgorithms.rank(perfect, 50));
        check("rank between two values", 2, BinaryTreeAlgorithms.rank(perfect, 35));
        check("rank above the maximum", 7, BinaryTreeAlgorithms.rank(perfect, 1000));
        check("rank of empty tree", 0, BinaryTreeAlgorithms.rank(null, 5));
        check("rank is the opposite of kthSmallest", 60,
                BinaryTreeAlgorithms.kthSmallest(perfect, BinaryTreeAlgorithms.rank(perfect, 60) + 1));
        check("rank in a very deep tree", 100_000, BinaryTreeAlgorithms.rank(deep, 100_001));

        // Path from the root to a value
        check("path to the root", List.of(50), BinaryTreeAlgorithms.pathTo(perfect, 50));
        check("path to a leaf", List.of(50, 30, 40), BinaryTreeAlgorithms.pathTo(perfect, 40));
        check("path to a missing value is empty", List.of(), BinaryTreeAlgorithms.pathTo(perfect, 45));
        check("path in empty tree is empty", List.of(), BinaryTreeAlgorithms.pathTo(null, 5));
        check("path length is depth + 1 in a very deep tree", 100_001,
                BinaryTreeAlgorithms.pathTo(deep, 100_001).size());

        // Lowest common ancestor
        check("common ancestor of two siblings", 30, BinaryTreeAlgorithms.lowestCommonAncestor(perfect, 20, 40));
        check("common ancestor on both sides of the root", 50,
                BinaryTreeAlgorithms.lowestCommonAncestor(perfect, 40, 60));
        check("common ancestor: order does not matter", 50,
                BinaryTreeAlgorithms.lowestCommonAncestor(perfect, 60, 40));
        check("common ancestor can be one of the values", 70,
                BinaryTreeAlgorithms.lowestCommonAncestor(perfect, 70, 80));
        check("common ancestor of a value with itself", 20,
                BinaryTreeAlgorithms.lowestCommonAncestor(perfect, 20, 20));
        check("common ancestor of a missing value throws", true,
                throwsIllegalArgument(() -> BinaryTreeAlgorithms.lowestCommonAncestor(perfect, 20, 65)));
        check("common ancestor in an empty tree throws", true,
                throwsIllegalArgument(() -> BinaryTreeAlgorithms.lowestCommonAncestor(null, 1, 2)));

        // Distance: edges between two values, via their common ancestor
        check("distance between siblings", 2, BinaryTreeAlgorithms.distance(perfect, 20, 40));
        check("distance across the root", 4, BinaryTreeAlgorithms.distance(perfect, 20, 80));
        check("distance from a node to its child", 1, BinaryTreeAlgorithms.distance(perfect, 70, 60));
        check("distance from the root to a leaf", 2, BinaryTreeAlgorithms.distance(perfect, 50, 40));
        check("distance does not depend on the order", 3, BinaryTreeAlgorithms.distance(perfect, 70, 20));
        check("distance from a value to itself", 0, BinaryTreeAlgorithms.distance(perfect, 30, 30));
        check("distance to a missing value throws", true,
                throwsIllegalArgument(() -> BinaryTreeAlgorithms.distance(perfect, 20, 65)));
        check("distance in an empty tree throws", true,
                throwsIllegalArgument(() -> BinaryTreeAlgorithms.distance(null, 1, 2)));

        // nodesAtDistance: k steps up or down from the target
        check("nodes at distance 1 from 30", List.of(20, 40, 50), BinaryTreeAlgorithms.nodesAtDistance(perfect, 30, 1));
        check("nodes at distance 2 from 30", List.of(70), BinaryTreeAlgorithms.nodesAtDistance(perfect, 30, 2));
        check("nodes at distance 3 from 30", List.of(60, 80), BinaryTreeAlgorithms.nodesAtDistance(perfect, 30, 3));
        check("nodes at distance 2 from the root", List.of(20, 40, 60, 80),
                BinaryTreeAlgorithms.nodesAtDistance(perfect, 50, 2));
        // From 20, the sibling 40 and the uncle 70 are both two steps away
        check("nodes at distance 2 from a leaf", List.of(40, 50), BinaryTreeAlgorithms.nodesAtDistance(perfect, 20, 2));
        check("nodes at distance 0 is the target", List.of(30), BinaryTreeAlgorithms.nodesAtDistance(perfect, 30, 0));
        check("nodes further away than the tree reaches", List.of(),
                BinaryTreeAlgorithms.nodesAtDistance(perfect, 20, 5));
        // From 4 up to 2 and 1, then down to 3
        check("nodes at distance in a tree that is not sorted", List.of(3),
                BinaryTreeAlgorithms.nodesAtDistance(notSorted, 4, 3));
        check("nodes at distance in a single node", List.of(),
                BinaryTreeAlgorithms.nodesAtDistance(new BinaryTree(7), 7, 1));
        check("nodes at distance from a missing target throw", true,
                throwsIllegalArgument(() -> BinaryTreeAlgorithms.nodesAtDistance(perfect, 65, 1)));
        check("nodes at distance in an empty tree throw", true,
                throwsIllegalArgument(() -> BinaryTreeAlgorithms.nodesAtDistance(null, 1, 1)));
        check("nodes at a negative distance throw", true,
                throwsIllegalArgument(() -> BinaryTreeAlgorithms.nodesAtDistance(perfect, 30, -1)));
        // The way up from the bottom of a very deep chain needs no recursion
        check("nodes at distance in a very deep chain", List.of(1),
                BinaryTreeAlgorithms.nodesAtDistance(chain(100_000), 100_000, 99_999));

        // isCousins: same level, different parents
        check("20 and 60 are cousins", true, BinaryTreeAlgorithms.isCousins(perfect, 20, 60));
        check("cousins in the other order", true, BinaryTreeAlgorithms.isCousins(perfect, 60, 20));
        check("40 and 60 are cousins", true, BinaryTreeAlgorithms.isCousins(perfect, 40, 60));
        check("siblings are not cousins", false, BinaryTreeAlgorithms.isCousins(perfect, 20, 40));
        check("different levels are not cousins", false, BinaryTreeAlgorithms.isCousins(perfect, 30, 20));
        check("the root has no cousins", false, BinaryTreeAlgorithms.isCousins(perfect, 50, 30));
        check("a value is not its own cousin", false, BinaryTreeAlgorithms.isCousins(perfect, 20, 20));
        check("a missing value has no cousins", false, BinaryTreeAlgorithms.isCousins(perfect, 20, 65));
        check("no cousins in null", false, BinaryTreeAlgorithms.isCousins(null, 1, 2));
        check("no cousins in empty tree", false, BinaryTreeAlgorithms.isCousins(new BinaryTree(), 1, 2));
        // In notSorted, 4 is one level below 3
        check("cousins in a tree that is not sorted", false, BinaryTreeAlgorithms.isCousins(notSorted, 4, 3));
        check("cousins in the outline tree", true, BinaryTreeAlgorithms.isCousins(outline, 4, 5));
        // Every level of deepFull holds two siblings only, so nothing there has a cousin
        check("siblings at the bottom of a very deep full tree", false,
                BinaryTreeAlgorithms.isCousins(deepFull, 99_997, 100_000));
        check("distance from top to bottom of a very deep tree", 100_000,
                BinaryTreeAlgorithms.distance(deep, 1, 100_001));

        // Balance: same values, smallest possible height
        BinaryTree sortedInput = build(1, 2, 3, 4, 5, 6, 7);
        BinaryTree balanced = BinaryTreeAlgorithms.balance(sortedInput);
        check("balance: seven values give a perfect tree", " 4 2 6 1 3 5 7", BinaryTreeAlgorithms.levelorder(balanced));
        check("balance does not change the original", 6, BinaryTreeAlgorithms.height(sortedInput));
        check("balance of empty tree", true, BinaryTreeAlgorithms.balance(null) == null);
        BinaryTree deepBalanced = BinaryTreeAlgorithms.balance(deep);
        check("balance a very deep tree: height", 16, BinaryTreeAlgorithms.height(deepBalanced));
        check("balance a very deep tree: balanced", true, BinaryTreeAlgorithms.isBalanced(deepBalanced));
        check("balance a very deep tree: search tree", true, BinaryTreeAlgorithms.isSearchTree(deepBalanced));
        check("balance a very deep tree: size", 100_001, BinaryTreeAlgorithms.size(deepBalanced));

        // Drawing: right subtree on top, four spaces per level
        check("draw", "    70\n50\n        40\n    30\n", BinaryTreeAlgorithms.draw(build(50, 30, 70, 40)));
        check("draw empty tree", "", BinaryTreeAlgorithms.draw(new BinaryTree()));

        // Mirror: left and right swap places at every node
        BinaryTree mirrored = build(50, 30, 70, 20, 40, 60, 80);
        BinaryTreeAlgorithms.mirror(mirrored);
        check("mirror: inorder is descending", " 80 70 60 50 40 30 20", BinaryTreeAlgorithms.inorder(mirrored));
        check("mirror: levelorder", " 50 70 30 80 60 40 20", BinaryTreeAlgorithms.levelorder(mirrored));
        check("mirror is no search tree", false, BinaryTreeAlgorithms.isSearchTree(mirrored));
        BinaryTreeAlgorithms.mirror(mirrored);
        check("mirror twice gives the original", true, BinaryTreeAlgorithms.sameTree(perfect, mirrored));
        BinaryTree mirroredLopsided = build(10, 5);
        BinaryTreeAlgorithms.mirror(mirroredLopsided);
        check("mirror moves a left child to the right", true,
                !mirroredLopsided.hasLeft() && mirroredLopsided.getRight().getItem() == 5);
        BinaryTree emptyMirror = new BinaryTree();
        BinaryTreeAlgorithms.mirror(emptyMirror);
        BinaryTreeAlgorithms.mirror(null);
        check("mirror of empty tree", false, emptyMirror.hasItem());
        BinaryTree deepMirror = chain(100_000);
        BinaryTreeAlgorithms.mirror(deepMirror);
        check("mirror a very deep tree", 100_000, BinaryTreeAlgorithms.toSortedList(deepMirror).get(0));

        // flatten: a chain to the right in preorder, without left children
        BinaryTree flat = build(50, 30, 70, 20, 40);
        BinaryTreeAlgorithms.flatten(flat);
        check("flatten keeps the preorder", " 50 30 20 40 70", BinaryTreeAlgorithms.preorder(flat));
        check("flatten leaves a chain to the right", true,
                BinaryTreeAlgorithms.sameTree(flat, BinaryTreeAlgorithms.deserialize("50 # 30 # 20 # 40 # 70")));
        BinaryTree flatNotSorted = BinaryTreeAlgorithms.copy(notSorted);
        BinaryTreeAlgorithms.flatten(flatNotSorted);
        check("flatten a tree that is not sorted", "1 # 2 # 4 # 3", BinaryTreeAlgorithms.serialize(flatNotSorted));
        check("flatten does not change the copied original", "1 2 3 4", BinaryTreeAlgorithms.serialize(notSorted));
        BinaryTree flatSingle = new BinaryTree(7);
        BinaryTreeAlgorithms.flatten(flatSingle);
        check("flatten a single node", "7", BinaryTreeAlgorithms.serialize(flatSingle));
        BinaryTree flatEmpty = new BinaryTree();
        BinaryTreeAlgorithms.flatten(flatEmpty);
        BinaryTreeAlgorithms.flatten(null);
        check("flatten an empty tree", false, flatEmpty.hasItem());
        // An empty tree object as a left child is no child, so nothing moves
        BinaryTree flatEmptyChild = new BinaryTree(1, new BinaryTree(), new BinaryTree(2));
        BinaryTreeAlgorithms.flatten(flatEmptyChild);
        check("flatten with an empty child object", "1 # 2", BinaryTreeAlgorithms.serialize(flatEmptyChild));
        // A chain to the left turns into a chain to the right, one step per node
        BinaryTree flatLeftChain = null;
        for (int value = 1; value <= 100_000; value++) {
            flatLeftChain = new BinaryTree(value, flatLeftChain, null);
        }
        BinaryTreeAlgorithms.flatten(flatLeftChain);
        // The root 100000 stays on top, and 1, the deepest node before, is now
        // the last node at the end of the chain
        check("flatten a very deep chain to the left", true, !flatLeftChain.hasLeft()
                && BinaryTreeAlgorithms.height(flatLeftChain) == 99_999
                && BinaryTreeAlgorithms.rightView(flatLeftChain).get(99_999) == 1);

        // Same tree: same shape and same values
        check("tree is the same as itself", true, BinaryTreeAlgorithms.sameTree(perfect, perfect));
        check("same values inserted in the same order", true,
                BinaryTreeAlgorithms.sameTree(perfect, build(50, 30, 70, 20, 40, 60, 80)));
        check("same values, other order, same shape", true,
                BinaryTreeAlgorithms.sameTree(perfect, build(50, 70, 30, 80, 60, 40, 20)));
        check("same values, other shape", false,
                BinaryTreeAlgorithms.sameTree(perfect, build(20, 30, 40, 50, 60, 70, 80)));
        check("same inorder, other shape", false, BinaryTreeAlgorithms.sameTree(build(1, 2), build(2, 1)));
        check("one value differs", false,
                BinaryTreeAlgorithms.sameTree(perfect, build(50, 30, 70, 20, 40, 60, 90)));
        check("one tree has an extra node", false,
                BinaryTreeAlgorithms.sameTree(perfect, build(50, 30, 70, 20, 40, 60, 80, 10)));
        check("two empty trees are the same", true, BinaryTreeAlgorithms.sameTree(null, new BinaryTree()));
        check("empty and non-empty tree", false, BinaryTreeAlgorithms.sameTree(null, perfect));
        check("two very deep chains are the same", true,
                BinaryTreeAlgorithms.sameTree(chain(100_000), chain(100_000)));

        // Symmetric: the left half is the mirror image of the right half
        //        1
        //       / \
        //      2   2
        //     / \ / \
        //    3  4 4  3
        BinaryTree symmetric = new BinaryTree(1,
                new BinaryTree(2, new BinaryTree(3), new BinaryTree(4)),
                new BinaryTree(2, new BinaryTree(4), new BinaryTree(3)));
        check("symmetric tree", true, BinaryTreeAlgorithms.isSymmetric(symmetric));
        // Same values on both sides, but both 3s hang on the right
        BinaryTree sameSideChildren = new BinaryTree(1,
                new BinaryTree(2, null, new BinaryTree(3)),
                new BinaryTree(2, null, new BinaryTree(3)));
        check("same values, but not mirrored", false, BinaryTreeAlgorithms.isSymmetric(sameSideChildren));
        check("other values on both sides", false,
                BinaryTreeAlgorithms.isSymmetric(new BinaryTree(1, new BinaryTree(2), new BinaryTree(3))));
        check("search tree with more than one value is not symmetric", false,
                BinaryTreeAlgorithms.isSymmetric(perfect));
        check("only one child is not symmetric", false, BinaryTreeAlgorithms.isSymmetric(build(10, 5)));
        check("single node is symmetric", true, BinaryTreeAlgorithms.isSymmetric(new BinaryTree(7)));
        check("empty tree is symmetric", true, BinaryTreeAlgorithms.isSymmetric(null));
        BinaryTree symmetricCopy = BinaryTreeAlgorithms.copy(symmetric);
        BinaryTreeAlgorithms.mirror(symmetricCopy);
        check("mirror does not change a symmetric tree", true,
                BinaryTreeAlgorithms.sameTree(symmetric, symmetricCopy));
        // Very deep "V": one long arm to the left, one to the right
        BinaryTree leftArm = null;
        BinaryTree rightArm = null;
        for (int value = 50_000; value >= 1; value--) {
            leftArm = new BinaryTree(value, leftArm, null);
            rightArm = new BinaryTree(value, null, rightArm);
        }
        BinaryTree deepV = new BinaryTree(0, leftArm, rightArm);
        check("very deep symmetric tree", true, BinaryTreeAlgorithms.isSymmetric(deepV));
        // Change only the last node at the bottom of the right arm
        BinaryTree bottom = rightArm;
        while (bottom.hasRight()) {
            bottom = bottom.getRight();
        }
        bottom.setItem(-1);
        check("very deep tree with one different value at the bottom", false,
                BinaryTreeAlgorithms.isSymmetric(deepV));

        // Copy: same tree, but new nodes
        BinaryTree original = build(50, 30, 70, 20, 40, 60, 80);
        BinaryTree copied = BinaryTreeAlgorithms.copy(original);
        check("copy is the same tree", true, BinaryTreeAlgorithms.sameTree(original, copied));
        check("copy has new nodes", true, copied != original && copied.getLeft() != original.getLeft());
        BinaryTreeAlgorithms.mirror(copied);
        BinaryTreeAlgorithms.insert(original, 65);
        check("mirroring the copy leaves the original alone", true, BinaryTreeAlgorithms.isSearchTree(original));
        check("inserting into the original leaves the copy alone", false, BinaryTreeAlgorithms.search(copied, 65));
        check("copy of a tree that is not sorted", true,
                BinaryTreeAlgorithms.sameTree(notSorted, BinaryTreeAlgorithms.copy(notSorted)));
        check("copy of empty tree", true, BinaryTreeAlgorithms.copy(new BinaryTree()) == null);
        check("copy of a very deep tree", true, BinaryTreeAlgorithms.sameTree(deep, BinaryTreeAlgorithms.copy(deep)));

        // Subtree: one node with everything below it must match exactly
        check("left half is a subtree", true, BinaryTreeAlgorithms.isSubtree(perfect, build(30, 20, 40)));
        check("a leaf is a subtree", true, BinaryTreeAlgorithms.isSubtree(perfect, new BinaryTree(80)));
        check("a tree is a subtree of itself", true, BinaryTreeAlgorithms.isSubtree(perfect, perfect));
        // 30 has two children in perfect, so 30 with only 20 below it is no match
        check("part of a subtree is not enough", false, BinaryTreeAlgorithms.isSubtree(perfect, build(30, 20)));
        check("other value at the bottom", false, BinaryTreeAlgorithms.isSubtree(perfect, build(30, 20, 45)));
        check("larger tree is no subtree", false, BinaryTreeAlgorithms.isSubtree(build(30, 20, 40), perfect));
        check("empty part is a subtree", true, BinaryTreeAlgorithms.isSubtree(perfect, null));
        check("empty tree object is a subtree", true, BinaryTreeAlgorithms.isSubtree(perfect, new BinaryTree()));
        check("empty tree has no subtree with values", false,
                BinaryTreeAlgorithms.isSubtree(null, new BinaryTree(1)));
        // In notSorted, 4 is the left child of 2. The same values with 4 on
        // the right have a different shape.
        check("subtree of a tree that is not sorted", true,
                BinaryTreeAlgorithms.isSubtree(notSorted, new BinaryTree(2, new BinaryTree(4), null)));
        check("same values, other shape", false,
                BinaryTreeAlgorithms.isSubtree(notSorted, new BinaryTree(2, null, new BinaryTree(4))));
        BinaryTree lastThree = new BinaryTree(99_998, null, new BinaryTree(99_999, null, new BinaryTree(100_000)));
        check("subtree at the bottom of a very deep chain", true,
                BinaryTreeAlgorithms.isSubtree(chain(100_000), lastThree));

        // Draw: the root is on the left, larger values above it, and every
        // level is indented by four more spaces
        check("draw a perfect tree",
                "        80\n    70\n        60\n50\n        40\n    30\n        20\n",
                BinaryTreeAlgorithms.draw(perfect));
        check("draw a single node", "7\n", BinaryTreeAlgorithms.draw(new BinaryTree(7)));
        check("draw an empty tree", "", BinaryTreeAlgorithms.draw(new BinaryTree()));
        check("draw null", "", BinaryTreeAlgorithms.draw(null));
        // Only right children: every value is one line higher and further in
        check("draw a chain to the right", "        3\n    2\n1\n", BinaryTreeAlgorithms.draw(chain(3)));
        // draw does not sort: in notSorted, 3 is the right child, so it is on top
        check("draw a tree that is not sorted", "    3\n1\n    2\n        4\n",
                BinaryTreeAlgorithms.draw(notSorted));
        // One line per node, so the drawing always has size lines
        check("draw has one line per node", 7,
                (int) BinaryTreeAlgorithms.draw(perfect).lines().count());

        // fromPreorderAndInorder: the two lists together fix the shape
        check("rebuild a tree that is not sorted", true, BinaryTreeAlgorithms.sameTree(notSorted,
                BinaryTreeAlgorithms.fromPreorderAndInorder(List.of(1, 2, 4, 3), List.of(4, 2, 1, 3))));
        check("rebuild the perfect tree", true, BinaryTreeAlgorithms.sameTree(perfect,
                BinaryTreeAlgorithms.fromPreorderAndInorder(
                        List.of(50, 30, 20, 40, 70, 60, 80), List.of(20, 30, 40, 50, 60, 70, 80))));
        // Same preorder, but 2 comes before 1 in inorder, so it is a left child
        check("rebuild a left child", " 2 1",
                BinaryTreeAlgorithms.inorder(BinaryTreeAlgorithms.fromPreorderAndInorder(List.of(1, 2), List.of(2, 1))));
        check("rebuild a right child", true, BinaryTreeAlgorithms.fromPreorderAndInorder(
                List.of(1, 2), List.of(1, 2)).hasRight());
        check("rebuild a single node", 7,
                BinaryTreeAlgorithms.fromPreorderAndInorder(List.of(7), List.of(7)).getItem());
        check("rebuild from empty lists", true,
                BinaryTreeAlgorithms.fromPreorderAndInorder(List.of(), List.of()) == null);
        check("lists of different length throw", true, throwsIllegalArgument(
                () -> BinaryTreeAlgorithms.fromPreorderAndInorder(List.of(1, 2), List.of(1))));
        check("repeated values throw", true, throwsIllegalArgument(
                () -> BinaryTreeAlgorithms.fromPreorderAndInorder(List.of(5, 5), List.of(5, 5))));
        // The inorder holds a value that is not in the preorder
        check("other values throw", true, throwsIllegalArgument(
                () -> BinaryTreeAlgorithms.fromPreorderAndInorder(List.of(1, 2, 3), List.of(1, 2, 4))));
        // In preorder 2 comes right after its parent 1, but in inorder 3
        // sits between them, which no tree can do
        check("lists of two different trees throw", true, throwsIllegalArgument(
                () -> BinaryTreeAlgorithms.fromPreorderAndInorder(List.of(1, 2, 3), List.of(3, 1, 2))));
        List<Integer> deepPreorder = new ArrayList<>();
        List<Integer> deepInorder = new ArrayList<>();
        for (int value = 1; value <= 100_000; value++) {
            deepPreorder.add(value);
            deepInorder.add(100_001 - value);
        }
        // Inorder backwards: every value is the left child of the one before
        BinaryTree leftFromOne = null;
        for (int value = 100_000; value >= 1; value--) {
            leftFromOne = new BinaryTree(value, leftFromOne, null);
        }
        check("rebuild a very deep chain to the left", true, BinaryTreeAlgorithms.sameTree(leftFromOne,
                BinaryTreeAlgorithms.fromPreorderAndInorder(deepPreorder, deepInorder)));
        check("rebuild a very deep chain to the right", true, BinaryTreeAlgorithms.sameTree(chain(100_000),
                BinaryTreeAlgorithms.fromPreorderAndInorder(deepPreorder, deepPreorder)));

        // fromPostorderAndInorder: the root comes last instead of first
        check("rebuild from postorder a tree that is not sorted", true, BinaryTreeAlgorithms.sameTree(notSorted,
                BinaryTreeAlgorithms.fromPostorderAndInorder(List.of(4, 2, 3, 1), List.of(4, 2, 1, 3))));
        check("rebuild the perfect tree from postorder", true, BinaryTreeAlgorithms.sameTree(perfect,
                BinaryTreeAlgorithms.fromPostorderAndInorder(
                        List.of(20, 40, 30, 60, 80, 70, 50), List.of(20, 30, 40, 50, 60, 70, 80))));
        // Postorder [2, 1] alone could be a left or a right child of 1
        check("rebuild a left child from postorder", true, BinaryTreeAlgorithms.fromPostorderAndInorder(
                List.of(2, 1), List.of(2, 1)).hasLeft());
        check("rebuild a right child from postorder", true, BinaryTreeAlgorithms.fromPostorderAndInorder(
                List.of(2, 1), List.of(1, 2)).hasRight());
        check("rebuild from empty postorder and inorder", true,
                BinaryTreeAlgorithms.fromPostorderAndInorder(List.of(), List.of()) == null);
        List<Integer> postorderInput = new ArrayList<>(List.of(4, 2, 3, 1));
        BinaryTreeAlgorithms.fromPostorderAndInorder(postorderInput, List.of(4, 2, 1, 3));
        check("the postorder list is not changed", List.of(4, 2, 3, 1), postorderInput);
        check("postorder lists of different length throw", true, throwsIllegalArgument(
                () -> BinaryTreeAlgorithms.fromPostorderAndInorder(List.of(1, 2), List.of(1))));
        check("repeated values in postorder throw", true, throwsIllegalArgument(
                () -> BinaryTreeAlgorithms.fromPostorderAndInorder(List.of(5, 5), List.of(5, 5))));
        // Inorder puts 3 on the left of the root 1 and 2 on its right, so
        // postorder would have to list 3 before 2
        check("postorder and inorder of two different trees throw", true, throwsIllegalArgument(
                () -> BinaryTreeAlgorithms.fromPostorderAndInorder(List.of(2, 3, 1), List.of(3, 1, 2))));
        // Postorder of the chain 1 -> 2 -> ... -> 100000 to the right
        List<Integer> deepPostorder = new ArrayList<>(deepPreorder);
        Collections.reverse(deepPostorder);
        check("rebuild a very deep chain from postorder", true, BinaryTreeAlgorithms.sameTree(chain(100_000),
                BinaryTreeAlgorithms.fromPostorderAndInorder(deepPostorder, deepPreorder)));

        // serialize: level order with "#" for a missing child, keeps the shape
        check("serialize the perfect tree", "50 30 70 20 40 60 80", BinaryTreeAlgorithms.serialize(perfect));
        check("serialize a tree with a gap", "50 30 70 # 40",
                BinaryTreeAlgorithms.serialize(build(50, 30, 70, 40)));
        check("serialize a tree that is not sorted", "1 2 3 4",
                BinaryTreeAlgorithms.serialize(notSorted));
        check("serialize a chain to the right", "1 # 2 # 3", BinaryTreeAlgorithms.serialize(chain(3)));
        // Same inorder as the chain above, but a different shape
        check("serialize a chain to the left", "3 2 # 1",
                BinaryTreeAlgorithms.serialize(new BinaryTree(3, new BinaryTree(2, new BinaryTree(1), null), null)));
        check("serialize repeated values", "5 5 5",
                BinaryTreeAlgorithms.serialize(new BinaryTree(5, new BinaryTree(5), new BinaryTree(5))));
        check("serialize negative values", "-1 -2",
                BinaryTreeAlgorithms.serialize(new BinaryTree(-1, new BinaryTree(-2), null)));
        check("serialize a single node", "7", BinaryTreeAlgorithms.serialize(new BinaryTree(7)));
        check("serialize an empty tree", "", BinaryTreeAlgorithms.serialize(new BinaryTree()));
        check("serialize null", "", BinaryTreeAlgorithms.serialize(null));
        // An empty tree object as a child counts as a missing child
        check("serialize an empty child object", "1 # 2",
                BinaryTreeAlgorithms.serialize(new BinaryTree(1, new BinaryTree(), new BinaryTree(2))));
        // 1 # 2 # 3 # ... # 100000: one value and one "#" per node, minus the last "#"
        check("serialize a very deep chain", 2 * 100_000 - 1,
                BinaryTreeAlgorithms.serialize(chain(100_000)).split(" ").length);

        // deserialize builds the same tree again
        check("deserialize the perfect tree", true, BinaryTreeAlgorithms.sameTree(perfect,
                BinaryTreeAlgorithms.deserialize("50 30 70 20 40 60 80")));
        check("deserialize a tree that is not sorted", true, BinaryTreeAlgorithms.sameTree(notSorted,
                BinaryTreeAlgorithms.deserialize("1 2 3 4")));
        check("deserialize a chain to the right", true, BinaryTreeAlgorithms.sameTree(chain(3),
                BinaryTreeAlgorithms.deserialize("1 # 2 # 3")));
        // The "#" at the end may be written out, too
        check("deserialize with the last # written out", true, BinaryTreeAlgorithms.sameTree(chain(3),
                BinaryTreeAlgorithms.deserialize("1 # 2 # 3 # #")));
        check("deserialize with extra spaces", true, BinaryTreeAlgorithms.sameTree(chain(3),
                BinaryTreeAlgorithms.deserialize("  1  #  2 # 3 ")));
        check("deserialize with tabs and line breaks", true, BinaryTreeAlgorithms.sameTree(perfect,
                BinaryTreeAlgorithms.deserialize("50\t30 70\n20 40\r\n60 80\n")));
        check("deserialize repeated values", " 5 5 5",
                BinaryTreeAlgorithms.preorder(BinaryTreeAlgorithms.deserialize("5 5 5")));
        check("deserialize a single node", 7, BinaryTreeAlgorithms.deserialize("7").getItem());
        check("deserialize an empty line", true, BinaryTreeAlgorithms.deserialize("") == null);
        check("deserialize a missing root throws", true,
                throwsIllegalArgument(() -> BinaryTreeAlgorithms.deserialize("# 1")));
        check("deserialize a word throws", true,
                throwsIllegalArgument(() -> BinaryTreeAlgorithms.deserialize("1 two 3")));
        // 1 has no children, so there is no place for 2 and 3
        check("deserialize too many values throws", true,
                throwsIllegalArgument(() -> BinaryTreeAlgorithms.deserialize("1 # # 2 3")));
        check("deserialize a very deep chain", true, BinaryTreeAlgorithms.sameTree(chain(100_000),
                BinaryTreeAlgorithms.deserialize(BinaryTreeAlgorithms.serialize(chain(100_000)))));

        // Inserting the preorder values of a search tree into an empty tree
        // builds exactly the same tree again: every value comes before all
        // values below it, so its parent is always there already. The inorder
        // values are sorted, so inserting them only gives a chain.
        check("preorder rebuilds the same search tree", true,
                BinaryTreeAlgorithms.sameTree(perfect, build(valuesOf(BinaryTreeAlgorithms.preorder(perfect)))));
        check("inorder does not rebuild the same tree", false,
                BinaryTreeAlgorithms.sameTree(perfect, build(valuesOf(BinaryTreeAlgorithms.inorder(perfect)))));
        Random random = new Random(7);
        boolean allRebuilt = true;
        for (int round = 0; round < 100; round++) {
            BinaryTree randomTree = null;
            for (int i = 0; i < 50; i++) {
                randomTree = BinaryTreeAlgorithms.insert(randomTree, random.nextInt(1000));
            }
            BinaryTree rebuilt = build(valuesOf(BinaryTreeAlgorithms.preorder(randomTree)));
            allRebuilt = allRebuilt && BinaryTreeAlgorithms.sameTree(randomTree, rebuilt);
        }
        check("preorder rebuilds 100 random search trees", true, allRebuilt);

        // trim must keep exactly the values that TreeSet.subSet keeps, and
        // the result must still follow the search tree rule
        boolean allTrimmed = true;
        for (int round = 0; round < 100; round++) {
            BinaryTree randomTree = null;
            TreeSet<Integer> expected = new TreeSet<>();
            for (int i = 0; i < 50; i++) {
                int value = random.nextInt(1000);
                randomTree = BinaryTreeAlgorithms.insert(randomTree, value);
                expected.add(value);
            }
            int from = random.nextInt(1000);
            int to = from + random.nextInt(500);
            BinaryTree trimmed = BinaryTreeAlgorithms.trim(randomTree, from, to);
            List<Integer> kept = new ArrayList<>(expected.subSet(from, true, to, true));
            allTrimmed = allTrimmed && kept.equals(BinaryTreeAlgorithms.toSortedList(trimmed))
                    && BinaryTreeAlgorithms.isSearchTree(trimmed);
        }
        check("trim matches TreeSet.subSet on 100 random trees", true, allTrimmed);

        // fromPreorderAndInorder must rebuild trees of any shape, not only
        // search trees. The values 1 to 50 are shuffled, so they are all
        // different.
        boolean allRebuiltFromTwo = true;
        int notSearchTrees = 0;
        for (int round = 0; round < 100; round++) {
            List<Integer> shuffled = new ArrayList<>();
            for (int value = 1; value <= 50; value++) {
                shuffled.add(value);
            }
            Collections.shuffle(shuffled, random);
            BinaryTree randomTree = randomShape(shuffled, random);
            if (!BinaryTreeAlgorithms.isSearchTree(randomTree)) {
                notSearchTrees++;
            }
            BinaryTree rebuilt = BinaryTreeAlgorithms.fromPreorderAndInorder(
                    listOf(BinaryTreeAlgorithms.preorder(randomTree)),
                    listOf(BinaryTreeAlgorithms.inorder(randomTree)));
            allRebuiltFromTwo = allRebuiltFromTwo && BinaryTreeAlgorithms.sameTree(randomTree, rebuilt);
        }
        check("preorder and inorder rebuild 100 random trees", true, allRebuiltFromTwo);

        // fromPostorderAndInorder on the same kind of random trees. The
        // rebuilt tree must also have the same preorder, which it never
        // got as input.
        boolean allRebuiltFromPostorder = true;
        for (int round = 0; round < 100; round++) {
            List<Integer> shuffled = new ArrayList<>();
            for (int value = 1; value <= 50; value++) {
                shuffled.add(value);
            }
            Collections.shuffle(shuffled, random);
            BinaryTree randomTree = randomShape(shuffled, random);
            BinaryTree rebuilt = BinaryTreeAlgorithms.fromPostorderAndInorder(
                    listOf(BinaryTreeAlgorithms.postorder(randomTree)),
                    listOf(BinaryTreeAlgorithms.inorder(randomTree)));
            allRebuiltFromPostorder = allRebuiltFromPostorder && BinaryTreeAlgorithms.sameTree(randomTree, rebuilt)
                    && BinaryTreeAlgorithms.preorder(rebuilt).equals(BinaryTreeAlgorithms.preorder(randomTree));
        }
        check("postorder and inorder rebuild 100 random trees", true, allRebuiltFromPostorder);
        // Makes sure the test above really used trees that are not sorted
        check("the random trees are not search trees", 100, notSearchTrees);

        // serialize and deserialize must keep the shape of any tree. The
        // values go from -5 to 4, so most trees hold repeated values, which
        // fromPreorderAndInorder could not handle. The line must also stay
        // the same when it is written a second time.
        boolean allRoundTrips = true;
        for (int round = 0; round < 100; round++) {
            List<Integer> randomValues = new ArrayList<>();
            int count = 1 + random.nextInt(50);
            for (int i = 0; i < count; i++) {
                randomValues.add(random.nextInt(10) - 5);
            }
            BinaryTree randomTree = randomShape(randomValues, random);
            String line = BinaryTreeAlgorithms.serialize(randomTree);
            BinaryTree rebuilt = BinaryTreeAlgorithms.deserialize(line);
            allRoundTrips = allRoundTrips && BinaryTreeAlgorithms.sameTree(randomTree, rebuilt)
                    && line.equals(BinaryTreeAlgorithms.serialize(rebuilt));
        }
        check("serialize and deserialize keep 100 random trees", true, allRoundTrips);

        // flatten must keep the preorder of any tree and leave a chain to the
        // right. A chain of n nodes has the height n - 1, and if every step
        // goes to the right, each node is in a column of its own, so there
        // are n columns. A single left child anywhere would break that.
        // Repeated values are fine here, because only the shape is checked.
        boolean allFlattened = true;
        for (int round = 0; round < 100; round++) {
            List<Integer> randomValues = new ArrayList<>();
            int count = 1 + random.nextInt(50);
            for (int i = 0; i < count; i++) {
                randomValues.add(random.nextInt(10) - 5);
            }
            BinaryTree randomTree = randomShape(randomValues, random);
            String preorderBefore = BinaryTreeAlgorithms.preorder(randomTree);
            BinaryTreeAlgorithms.flatten(randomTree);
            allFlattened = allFlattened && preorderBefore.equals(BinaryTreeAlgorithms.preorder(randomTree))
                    && BinaryTreeAlgorithms.height(randomTree) == count - 1
                    && BinaryTreeAlgorithms.verticalOrder(randomTree).size() == count;
        }
        check("flatten keeps the preorder of 100 random trees", true, allFlattened);

        // minDepth and the two views, checked against other methods that
        // work in a different way: the shortest and the longest path of
        // rootToLeafPaths have minDepth + 1 and height + 1 values, and the
        // views are the first and the last value of each list of levels.
        boolean allDepthsAndViews = true;
        for (int round = 0; round < 100; round++) {
            List<Integer> randomValues = new ArrayList<>();
            int count = 1 + random.nextInt(50);
            for (int i = 0; i < count; i++) {
                randomValues.add(random.nextInt(10) - 5);
            }
            BinaryTree randomTree = randomShape(randomValues, random);
            int shortest = Integer.MAX_VALUE;
            int longest = 0;
            for (List<Integer> path : BinaryTreeAlgorithms.rootToLeafPaths(randomTree)) {
                shortest = Math.min(shortest, path.size());
                longest = Math.max(longest, path.size());
            }
            List<Integer> firsts = new ArrayList<>();
            List<Integer> lasts = new ArrayList<>();
            for (List<Integer> level : BinaryTreeAlgorithms.levels(randomTree)) {
                firsts.add(level.get(0));
                lasts.add(level.get(level.size() - 1));
            }
            allDepthsAndViews = allDepthsAndViews
                    && BinaryTreeAlgorithms.minDepth(randomTree) == shortest - 1
                    && BinaryTreeAlgorithms.height(randomTree) == longest - 1
                    && BinaryTreeAlgorithms.leftView(randomTree).equals(firsts)
                    && BinaryTreeAlgorithms.rightView(randomTree).equals(lasts);
        }
        check("minDepth, height and the views match on 100 random trees", true, allDepthsAndViews);

        // nodesAtDistance, checked against distance, which works in a
        // different way: it compares the two paths from the root in a
        // search tree. For a random target, the values at distance k must be
        // exactly those whose distance to the target is k. Every value is at
        // one distance only, so counting over all k gives the size.
        boolean allAtDistance = true;
        for (int round = 0; round < 100; round++) {
            List<Integer> shuffled = new ArrayList<>();
            for (int value = 1; value <= 30; value++) {
                shuffled.add(value);
            }
            Collections.shuffle(shuffled, random);
            BinaryTree randomTree = null;
            for (int value : shuffled) {
                randomTree = BinaryTreeAlgorithms.insert(randomTree, value);
            }
            int target = 1 + random.nextInt(30);
            int counted = 0;
            for (int k = 0; k < 30; k++) {
                List<Integer> expected = new ArrayList<>();
                for (int value = 1; value <= 30; value++) {
                    if (BinaryTreeAlgorithms.distance(randomTree, target, value) == k) {
                        expected.add(value);
                    }
                }
                List<Integer> actual = BinaryTreeAlgorithms.nodesAtDistance(randomTree, target, k);
                allAtDistance = allAtDistance && expected.equals(actual);
                counted += actual.size();
            }
            allAtDistance = allAtDistance && counted == 30;
        }
        check("nodesAtDistance matches distance on 100 random search trees", true, allAtDistance);

        // boundary on 100 random trees with repeated values. Mirroring swaps
        // the left and the right edge and turns the order of the leaves
        // around, so going around the mirror against the clock is the same
        // as going around the original with the clock: after the root, the
        // values come in reverse. The leaves of rootToLeafPaths, which finds
        // them in a different way, must also appear as one piece in order.
        boolean allBoundaries = true;
        for (int round = 0; round < 100; round++) {
            List<Integer> randomValues = new ArrayList<>();
            int count = 1 + random.nextInt(50);
            for (int i = 0; i < count; i++) {
                randomValues.add(random.nextInt(10) - 5);
            }
            BinaryTree randomTree = randomShape(randomValues, random);
            List<Integer> outlineValues = BinaryTreeAlgorithms.boundary(randomTree);
            BinaryTree mirroredTree = BinaryTreeAlgorithms.copy(randomTree);
            BinaryTreeAlgorithms.mirror(mirroredTree);
            List<Integer> expected = new ArrayList<>(outlineValues.subList(1, outlineValues.size()));
            Collections.reverse(expected);
            expected.add(0, outlineValues.get(0));
            List<Integer> leafValues = new ArrayList<>();
            for (List<Integer> path : BinaryTreeAlgorithms.rootToLeafPaths(randomTree)) {
                leafValues.add(path.get(path.size() - 1));
            }
            // A single node is the root and a leaf at once, but listed once
            boolean leavesInside = count == 1 || Collections.indexOfSubList(outlineValues, leafValues) >= 0;
            allBoundaries = allBoundaries
                    && BinaryTreeAlgorithms.boundary(mirroredTree).equals(expected)
                    && leavesInside
                    && outlineValues.size() <= BinaryTreeAlgorithms.size(randomTree);
        }
        check("boundary matches its mirror and the leaves on 100 random trees", true, allBoundaries);

        // isCousins on 100 random search trees with the values 1 to 20,
        // checked with pathTo and distance for every pair. Two values are on
        // the same level if their paths from the root are equally long.
        // Siblings are then exactly 2 edges apart (up to the parent and down
        // again), so cousins are the pairs on the same level that are
        // further apart than that.
        boolean allCousins = true;
        for (int round = 0; round < 100; round++) {
            List<Integer> shuffled = new ArrayList<>();
            for (int value = 1; value <= 20; value++) {
                shuffled.add(value);
            }
            Collections.shuffle(shuffled, random);
            BinaryTree randomTree = null;
            for (int value : shuffled) {
                randomTree = BinaryTreeAlgorithms.insert(randomTree, value);
            }
            for (int a = 1; a <= 20; a++) {
                for (int b = 1; b <= 20; b++) {
                    boolean sameLevel = BinaryTreeAlgorithms.pathTo(randomTree, a).size()
                            == BinaryTreeAlgorithms.pathTo(randomTree, b).size();
                    boolean expected = sameLevel && BinaryTreeAlgorithms.distance(randomTree, a, b) > 2;
                    allCousins = allCousins && BinaryTreeAlgorithms.isCousins(randomTree, a, b) == expected;
                }
            }
        }
        check("isCousins matches pathTo and distance on 100 random search trees", true, allCousins);

        // countPathsWithSum on 100 random trees with small positive and
        // negative values, so many paths share the same sum. The slow way
        // starts at every node and walks every path down from it, adding up
        // the values on the way, without any prefix sums.
        boolean allPathCounts = true;
        for (int round = 0; round < 100; round++) {
            List<Integer> randomValues = new ArrayList<>();
            int count = 1 + random.nextInt(50);
            for (int i = 0; i < count; i++) {
                randomValues.add(random.nextInt(7) - 3);
            }
            BinaryTree randomTree = randomShape(randomValues, random);
            int target = random.nextInt(7) - 3;
            allPathCounts = allPathCounts
                    && BinaryTreeAlgorithms.countPathsWithSum(randomTree, target) == slowPathCount(randomTree, target);
        }
        check("countPathsWithSum matches walking every path on 100 random trees", true, allPathCounts);

        // maxSumWithoutNeighbors on 100 small random trees with positive and
        // negative values, checked by trying every choice of nodes. With at
        // most 12 nodes there are at most 2^12 = 4096 choices, so this is
        // still fast. Bit i of "choice" tells whether node i is picked.
        boolean allNeighborSums = true;
        for (int round = 0; round < 100; round++) {
            List<Integer> randomValues = new ArrayList<>();
            int count = 1 + random.nextInt(12);
            for (int i = 0; i < count; i++) {
                randomValues.add(random.nextInt(21) - 5);
            }
            BinaryTree randomTree = randomShape(randomValues, random);
            // All nodes, and for every node the position of its parent
            List<BinaryTree> allNodes = new ArrayList<>(List.of(randomTree));
            List<Integer> parentOf = new ArrayList<>(List.of(-1));
            for (int i = 0; i < allNodes.size(); i++) {
                BinaryTree node = allNodes.get(i);
                for (BinaryTree child : new BinaryTree[] {node.getLeft(), node.getRight()}) {
                    if (child != null && child.hasItem()) {
                        allNodes.add(child);
                        parentOf.add(i);
                    }
                }
            }
            long best = 0;
            for (int choice = 0; choice < (1 << count); choice++) {
                boolean allowed = true;
                long sum = 0;
                for (int i = 0; i < count; i++) {
                    if ((choice & (1 << i)) != 0) {
                        int parent = parentOf.get(i);
                        allowed = allowed && (parent < 0 || (choice & (1 << parent)) == 0);
                        sum += allNodes.get(i).getItem();
                    }
                }
                if (allowed) {
                    best = Math.max(best, sum);
                }
            }
            allNeighborSums = allNeighborSums && BinaryTreeAlgorithms.maxSumWithoutNeighbors(randomTree) == best;
        }
        check("maxSumWithoutNeighbors matches trying every choice on 100 random trees", true, allNeighborSums);

        // Random operations must give the same result as java.util.TreeSet
        check("random operations match TreeSet", "no difference", compareWithTreeSet(42, 10_000));

        System.out.println(passed + " tests passed, " + failed + " failed.");
        if (failed > 0) {
            System.exit(1);
        }
    }
}
