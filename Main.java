import java.util.Arrays;
import java.util.List;

/**
 * Small demo: builds a binary search tree and runs every algorithm.
 *
 * Run with:
 *   javac *.java
 *   java Main
 */
public class Main {

    public static void main(String[] args) {
        int[] values = {50, 30, 70, 20, 40, 60, 80};

        BinaryTree tree = null;
        for (int value : values) {
            tree = BinaryTreeAlgorithms.insert(tree, value);
        }

        System.out.println("Inserted: " + Arrays.toString(values));
        System.out.println();
        System.out.println("The tree, turned to the left (root on the left, larger values on top):");
        System.out.print(BinaryTreeAlgorithms.draw(tree));
        System.out.println();
        System.out.println("Preorder:  " + BinaryTreeAlgorithms.preorder(tree));
        System.out.println("Inorder:   " + BinaryTreeAlgorithms.inorder(tree) + "   (sorted!)");
        System.out.println("Postorder: " + BinaryTreeAlgorithms.postorder(tree));
        System.out.println("Levelorder:" + BinaryTreeAlgorithms.levelorder(tree));
        System.out.println("Levels:     " + BinaryTreeAlgorithms.levels(tree));
        System.out.println("Zigzag:     " + BinaryTreeAlgorithms.zigzagLevels(tree) + "   (second level from the right)");
        System.out.println();
        System.out.println("Size:           " + BinaryTreeAlgorithms.size(tree));
        System.out.println("Height:         " + BinaryTreeAlgorithms.height(tree));
        System.out.println("Min depth:      " + BinaryTreeAlgorithms.minDepth(tree) + "   (shortest path down to a leaf)");
        System.out.println("Leaves:         " + BinaryTreeAlgorithms.leaves(tree));
        System.out.println("Width:          " + BinaryTreeAlgorithms.width(tree) + "   (nodes on the widest level)");
        System.out.println("Diameter:       " + BinaryTreeAlgorithms.diameter(tree) + "   (edges on the longest path)");
        System.out.println("Max path sum:   " + BinaryTreeAlgorithms.maxPathSum(tree) + "   (40 + 30 + 50 + 70 + 80)");
        System.out.println("No neighbors:   " + BinaryTreeAlgorithms.maxSumWithoutNeighbors(tree) + "   (50 + 20 + 40 + 60 + 80, no parent with its child)");
        System.out.println("Left view:      " + BinaryTreeAlgorithms.leftView(tree));
        System.out.println("Right view:     " + BinaryTreeAlgorithms.rightView(tree));
        System.out.println("Columns:        " + BinaryTreeAlgorithms.verticalOrder(tree) + "   (40 and 60 are under the root)");
        System.out.println("Top view:       " + BinaryTreeAlgorithms.topView(tree) + "   (40 and 60 hidden by the root)");
        System.out.println("Bottom view:    " + BinaryTreeAlgorithms.bottomView(tree) + "   (60 is the last one under the root)");
        System.out.println("Boundary:       " + BinaryTreeAlgorithms.boundary(tree) + "   (around the outside, against the clock)");
        System.out.println("Full:           " + BinaryTreeAlgorithms.isFull(tree));
        System.out.println("Perfect:        " + BinaryTreeAlgorithms.isPerfect(tree));
        System.out.println("Complete:       " + BinaryTreeAlgorithms.isComplete(tree));
        System.out.println("Symmetric:      " + BinaryTreeAlgorithms.isSymmetric(tree));
        System.out.println("Search tree:    " + BinaryTreeAlgorithms.isSearchTree(tree));
        System.out.println("Min / max:      " + BinaryTreeAlgorithms.min(tree) + " / " + BinaryTreeAlgorithms.max(tree));
        System.out.println("Search 60:      " + BinaryTreeAlgorithms.search(tree, 60));
        System.out.println("Search 65:      " + BinaryTreeAlgorithms.search(tree, 65));
        System.out.println("From 35 to 65:  " + BinaryTreeAlgorithms.valuesBetween(tree, 35, 65));
        System.out.println("Floor of 45:    " + BinaryTreeAlgorithms.floor(tree, 45));
        System.out.println("Ceiling of 45:  " + BinaryTreeAlgorithms.ceiling(tree, 45));
        System.out.println("Lower of 40:    " + BinaryTreeAlgorithms.lower(tree, 40) + "   (strictly smaller)");
        System.out.println("Higher of 50:   " + BinaryTreeAlgorithms.higher(tree, 50) + "   (strictly larger)");
        System.out.println("Closest to 57:  " + BinaryTreeAlgorithms.closest(tree, 57));
        System.out.println("Closest to 45:  " + BinaryTreeAlgorithms.closest(tree, 45) + "   (as close as 50, the smaller one wins)");
        System.out.println("3rd smallest:   " + BinaryTreeAlgorithms.kthSmallest(tree, 3));
        System.out.println("Rank of 45:     " + BinaryTreeAlgorithms.rank(tree, 45) + "   (values smaller than 45)");
        System.out.println("Path to 40:     " + BinaryTreeAlgorithms.pathTo(tree, 40));
        System.out.println("Common ancestor of 20 and 40: " + BinaryTreeAlgorithms.lowestCommonAncestor(tree, 20, 40));
        System.out.println("Distance from 20 to 70: " + BinaryTreeAlgorithms.distance(tree, 20, 70));
        System.out.println("2 steps from 30: " + BinaryTreeAlgorithms.nodesAtDistance(tree, 30, 2) + "   (up to 50, down to 70)");
        System.out.println("3 steps from 30: " + BinaryTreeAlgorithms.nodesAtDistance(tree, 30, 3));
        System.out.println("20 and 60 cousins: " + BinaryTreeAlgorithms.isCousins(tree, 20, 60) + "   (same level, different parents)");
        System.out.println("20 and 40 cousins: " + BinaryTreeAlgorithms.isCousins(tree, 20, 40) + "   (siblings, same parent 30)");
        System.out.println("Path sum 100:   " + BinaryTreeAlgorithms.hasPathSum(tree, 100) + "   (50 + 30 + 20)");
        System.out.println("Path sum 80:    " + BinaryTreeAlgorithms.hasPathSum(tree, 80) + "   (50 + 30 does not end at a leaf)");
        System.out.println("Paths down with sum 70: " + BinaryTreeAlgorithms.countPathsWithSum(tree, 70) + "   (70 alone, and 30 + 40)");
        System.out.println("Root to leaf paths: " + BinaryTreeAlgorithms.rootToLeafPaths(tree));
        BinaryTree leftHalf = new BinaryTree(30, new BinaryTree(20), new BinaryTree(40));
        System.out.println("Contains 30 20 40 as a subtree: " + BinaryTreeAlgorithms.isSubtree(tree, leftHalf));

        // Mirror a copy, so the original stays a search tree for the next steps
        BinaryTree mirrored = BinaryTreeAlgorithms.copy(tree);
        BinaryTreeAlgorithms.mirror(mirrored);
        System.out.println();
        System.out.println("Mirrored copy (left and right swapped at every node):");
        System.out.println("Inorder:   " + BinaryTreeAlgorithms.inorder(mirrored) + "   (now descending)");
        System.out.println("Search tree:    " + BinaryTreeAlgorithms.isSearchTree(mirrored));
        System.out.println("Same as original: " + BinaryTreeAlgorithms.sameTree(tree, mirrored));
        BinaryTreeAlgorithms.mirror(mirrored);
        System.out.println("Mirrored twice, same as original: " + BinaryTreeAlgorithms.sameTree(tree, mirrored));

        // trim changes the tree in place, so it also works on a copy
        BinaryTree trimmed = BinaryTreeAlgorithms.trim(BinaryTreeAlgorithms.copy(tree), 35, 65);
        System.out.println();
        System.out.println("Trimmed copy, only the values from 35 to 65:");
        System.out.print(BinaryTreeAlgorithms.draw(trimmed));
        System.out.println("Search tree:    " + BinaryTreeAlgorithms.isSearchTree(trimmed));

        // flatten also changes the tree in place
        BinaryTree flat = BinaryTreeAlgorithms.copy(tree);
        BinaryTreeAlgorithms.flatten(flat);
        System.out.println();
        System.out.println("Flattened copy (a chain to the right in preorder):");
        System.out.println("Serialized:     \"" + BinaryTreeAlgorithms.serialize(flat) + "\"");
        System.out.println("Preorder:  " + BinaryTreeAlgorithms.preorder(flat) + "   (the same as before)");
        System.out.println("Height:         " + BinaryTreeAlgorithms.height(flat));

        // A tree whose left half is the mirror image of its right half
        BinaryTree symmetric = new BinaryTree(1,
                new BinaryTree(2, new BinaryTree(3), new BinaryTree(4)),
                new BinaryTree(2, new BinaryTree(4), new BinaryTree(3)));
        System.out.println();
        System.out.println("A symmetric tree:");
        System.out.print(BinaryTreeAlgorithms.draw(symmetric));
        System.out.println("Levels:     " + BinaryTreeAlgorithms.levels(symmetric));
        System.out.println("Symmetric:      " + BinaryTreeAlgorithms.isSymmetric(symmetric));

        // Rebuild a tree that is not a search tree from two of its traversals
        BinaryTree rebuilt = BinaryTreeAlgorithms.fromPreorderAndInorder(
                List.of(1, 2, 4, 3), List.of(4, 2, 1, 3));
        System.out.println();
        System.out.println("Rebuilt from preorder [1, 2, 4, 3] and inorder [4, 2, 1, 3]:");
        System.out.print(BinaryTreeAlgorithms.draw(rebuilt));
        System.out.println("Postorder: " + BinaryTreeAlgorithms.postorder(rebuilt));
        BinaryTree rebuiltFromPostorder = BinaryTreeAlgorithms.fromPostorderAndInorder(
                List.of(4, 2, 3, 1), List.of(4, 2, 1, 3));
        System.out.println("Rebuilt from postorder [4, 2, 3, 1] and the same inorder, same tree: "
                + BinaryTreeAlgorithms.sameTree(rebuilt, rebuiltFromPostorder));

        // A tree saved as one line: level order, # marks a missing child
        BinaryTree fromLine = BinaryTreeAlgorithms.deserialize("1 2 3 # 4");
        System.out.println();
        System.out.println("Built from the line \"1 2 3 # 4\" (2 has no left child):");
        System.out.print(BinaryTreeAlgorithms.draw(fromLine));
        System.out.println("Serialized again: \"" + BinaryTreeAlgorithms.serialize(fromLine) + "\"");

        BinaryTreeAlgorithms.insert(tree, 65);
        System.out.println();
        System.out.println("After inserting 65:");
        System.out.println("Height:         " + BinaryTreeAlgorithms.height(tree));
        System.out.println("Leaves:         " + BinaryTreeAlgorithms.leaves(tree));
        System.out.println("Diameter:       " + BinaryTreeAlgorithms.diameter(tree));
        System.out.println("Right view:     " + BinaryTreeAlgorithms.rightView(tree)
                + "   (65 is a left child, but alone on its level)");
        System.out.println("Min depth:      " + BinaryTreeAlgorithms.minDepth(tree)
                + "   (still 2, the leaves 20 and 40 did not move)");
        System.out.println("Full:           " + BinaryTreeAlgorithms.isFull(tree));
        System.out.println("Perfect:        " + BinaryTreeAlgorithms.isPerfect(tree));
        System.out.println("Complete:       " + BinaryTreeAlgorithms.isComplete(tree));

        tree = BinaryTreeAlgorithms.delete(tree, 50);
        System.out.println();
        System.out.println("After deleting 50 (the root):");
        System.out.println("Root:           " + tree.getItem());
        System.out.println("Inorder:   " + BinaryTreeAlgorithms.inorder(tree));
        System.out.print(BinaryTreeAlgorithms.draw(tree));

        // Sorted input is the worst case: every value goes to the right
        BinaryTree chain = null;
        for (int value = 1; value <= 7; value++) {
            chain = BinaryTreeAlgorithms.insert(chain, value);
        }
        System.out.println();
        System.out.println("Inserted in sorted order: 1 2 3 4 5 6 7");
        System.out.println("Height:         " + BinaryTreeAlgorithms.height(chain));
        System.out.println("Min depth:      " + BinaryTreeAlgorithms.minDepth(chain) + "   (the only leaf is at the bottom)");
        System.out.println("Balanced:       " + BinaryTreeAlgorithms.isBalanced(chain));

        BinaryTree balanced = BinaryTreeAlgorithms.balance(chain);
        System.out.println();
        System.out.println("After balancing:");
        System.out.println("Height:         " + BinaryTreeAlgorithms.height(balanced));
        System.out.println("Balanced:       " + BinaryTreeAlgorithms.isBalanced(balanced));
        System.out.print(BinaryTreeAlgorithms.draw(balanced));
    }
}
