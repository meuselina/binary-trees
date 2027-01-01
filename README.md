<div align="center">

# Binary Trees

Classic binary tree algorithms in Java: recursive where that is easiest to read, with loops where very deep trees need it.

![Java](https://img.shields.io/badge/Java-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
[![Build and test](https://github.com/meuselina/binary-trees/actions/workflows/build.yml/badge.svg)](https://github.com/meuselina/binary-trees/actions/workflows/build.yml)
![Tests](https://img.shields.io/badge/tests-486%20passing-22c55e?style=for-the-badge)
![No dependencies](https://img.shields.io/badge/dependencies-none-8b5cf6?style=for-the-badge)
![License](https://img.shields.io/badge/license-MIT-0ea5e9?style=for-the-badge)

<img src="media/demo.gif" width="720" alt="Running the demo and the tests in the terminal" />

<sub>Recorded with an earlier version. The current output is shown below.</sub>

</div>

## What's inside

| Method | What it does |
|---|---|
| `preorder` | Traversal: root, left, right |
| `inorder` | Traversal: left, root, right |
| `postorder` | Traversal: left, right, root |
| `levelorder` | Traversal: level by level, using a queue (breadth-first search) |
| `levels` | The values grouped by level, one list per level |
| `zigzagLevels` | Like `levels`, but every second level is read from right to left |
| `leftView`, `rightView` | The first and the last value of every level, what you see when looking from the left and from the right |
| `verticalOrder` | The values grouped by column (left child one column left, right child one column right), from left to right |
| `topView`, `bottomView` | The first and the last value of every column, what you see from above and from below |
| `boundary` | The outline of the tree against the clock: the root, the left edge, all leaves from left to right, and the right edge from the bottom up |
| `draw` | Draws the tree as text, turned 90 degrees to the left |
| `mirror` | Swaps the left and right subtree at every node (in place) |
| `flatten` | Turns the tree into a chain to the right that holds the values in preorder (in place) |
| `copy` | Deep copy with new nodes, so changing it leaves the original alone |
| `sameTree` | Checks if two trees have the same shape and the same values |
| `isSubtree` | Checks if one tree appears in another as a whole subtree (a node and everything below it) |
| `isSymmetric` | Checks if the left half is the mirror image of the right half |
| `isFull` | Checks if every node has either 0 or 2 children (full binary tree) |
| `isPerfect` | Checks if the tree is perfect (all leaves on the same level) |
| `isComplete` | Checks if the tree is filled level by level from the left, without gaps |
| `isBalanced` | Checks if the subtree heights differ by at most 1 at every node |
| `height` | Height of the tree |
| `minDepth` | Number of edges on the shortest path from the root down to a leaf, stopping at the first leaf in level order |
| `size` | Number of nodes |
| `leaves` | Number of nodes without children |
| `width` | Largest number of nodes on one level |
| `diameter` | Number of edges on the longest path between any two nodes, which does not have to go through the root |
| `maxPathSum` | Largest sum of the values on a path between any two nodes, leaving out parts that would only lower it |
| `maxSumWithoutNeighbors` | Largest sum of values that can be picked when no parent is picked together with its child (the "house robber" problem on a tree) |
| `hasPathSum` | Checks if the values on some path from the root down to a leaf add up to a target |
| `countPathsWithSum` | Counts the paths going down that add up to a target, starting and ending at any node, using prefix sums |
| `rootToLeafPaths` | Every path from the root down to a leaf, from left to right |
| `isSearchTree` | Checks if the whole tree follows the search tree rule (left smaller, right larger) by testing that the inorder values are strictly ascending, stopping at the first one that is not |
| `search` | Searches for a value in a binary search tree |
| `pathTo` | The values on the way from the root to a value, as `search` visits them |
| `insert` | Inserts a value into a binary search tree |
| `delete` | Deletes a value from a binary search tree (leaf, one child, or two children via the inorder successor) |
| `min`, `max` | Smallest and largest value in a binary search tree |
| `floor`, `ceiling` | Closest value below or above a target (or `null`), like `TreeSet.floor` and `TreeSet.ceiling` |
| `lower`, `higher` | Closest value strictly below or above a target (or `null`), like `TreeSet.lower` and `TreeSet.higher` |
| `closest` | The value nearest to a target (the smaller one on a tie), found in one walk down |
| `toSortedList` | All values of a binary search tree in ascending order |
| `kthSmallest` | The value at position k in sorted order, stopping as soon as it is found |
| `rank` | How many values are smaller than a target, the opposite of `kthSmallest` |
| `valuesBetween` | All values in a range, skipping subtrees that cannot match |
| `trim` | Removes every value outside a range from a search tree (in place) |
| `lowestCommonAncestor` | Deepest node that has both given values in its subtree |
| `distance` | Number of edges between two values, up to their common ancestor and down again |
| `nodesAtDistance` | All values exactly k edges away from a node, going up to the parent as well as down, in any tree |
| `isCousins` | Checks if two values are on the same level but have different parents, in any tree |
| `balance` | Builds a new balanced search tree with the same values |
| `fromPreorderAndInorder` | Rebuilds any binary tree (not only a search tree) from its preorder and inorder values |
| `fromPostorderAndInorder` | The same from postorder and inorder: builds the mirror image from both lists read backwards and mirrors it |
| `serialize`, `deserialize` | Writes any tree as one line in level order with `#` for a missing child, and builds the same tree back from it, also with repeated values |

## Why balancing matters

Inserting values in sorted order is the worst case for a search tree: every value goes to the right, and the tree becomes a long chain. Searching it is then as slow as searching a list. `balance` fixes this by taking the sorted values and always using the middle one as the next root. A chain of 100,001 nodes then has a height of only 16.

All methods except `draw` use loops (with a queue or an own stack) and work on such a chain. `postorder` uses a small trick: read backwards, postorder is root, right, left, which is a preorder with the sides swapped. `isBalanced` is still recursive, but it first compares the size with the smallest number of nodes a balanced tree of that height needs (1, 2, 4, 7, 12, ..., growing like the Fibonacci numbers). A chain fails that check right away, and every tree that passes is at most about 45 levels high. `diameter` needs the heights of both children before their parent, so it lists the nodes in level order and handles them from the back, storing each height in a map. `maxPathSum` works the same way with sums instead of heights. `maxSumWithoutNeighbors` also goes through the nodes from the back, but keeps two sums for every node: the best one with the node picked, where its children must be left out, and the best one without it, where each child is free. `countPathsWithSum` uses prefix sums: it stores how often each sum from the root down appears on the current way down, so a path ending at a node reaches the target exactly when the sum at the node minus the target appeared above it. Every node is on its stack twice, once to add its sum and once, after its subtree, to take the sum out again. `fromPreorderAndInorder` places each preorder value with a stack: as long as inorder has not reached the node on top, the new value is its left child; otherwise nodes come off the stack while inorder visits them, and the new value is the right child of the last one. `fromPostorderAndInorder` reuses it: postorder read backwards is the preorder of the mirror image, and inorder read backwards is its inorder, so it builds the mirror and turns it around with `mirror`. `nodesAtDistance` also stores the parent of every node, so it can walk through the tree like through a network of roads: one step per round to the children and the parent, with a set of visited nodes so it never goes back. `rootToLeafPaths` stores the parent of every node in a map and walks back up from each leaf, so it never copies a path while going down. `deserialize` reads the line of `serialize` with a queue of the nodes that still wait for their children: each one takes the next two parts, first for its left and then for its right child. `flatten` needs no stack at all: in preorder the left subtree comes right after its node and ends at its rightmost node, so the right subtree is hung below that node and the left subtree moves to the right. `boundary` walks down each edge with a simple loop and finds the leaves with the same stack as `preorder`, which meets them from left to right. `isCousins` uses the level loop of `rightView` and lets every node look at its own children, so it knows the parent of a value without storing a map. `draw` stays recursive, because a drawing of a tree that deep would not be readable anyway.

## Testing against TreeSet

Tests with fixed examples only cover the cases they were written for. One extra test therefore runs 10,000 random inserts and deletes on this tree and on Java's own `TreeSet`, and compares the sorted values, the size, a search, a range, `floor`, `ceiling`, `lower`, `higher`, `closest`, `rank`, `kthSmallest`, `min` and `max` after every step. The random numbers use a fixed seed, so a failure happens again at the same step and can be debugged.

A second property test builds 100 random search trees, takes the preorder of each one and inserts those values into an empty tree again. The result must be exactly the same tree, because in preorder every value comes before all the values below it, so its parent is always inserted first. The inorder values would not work: they are sorted, so inserting them only gives a chain.

A third one trims 100 random search trees to a random range and checks that exactly the values of `TreeSet.subSet` are left, and that the result is still a search tree.

A fourth one builds 100 random trees of any shape, which are not search trees, from the shuffled values 1 to 50. For each one, `fromPreorderAndInorder` must rebuild exactly the same tree from its preorder and inorder values. For a search tree the preorder alone would be enough, but for other trees the inorder is needed to know which values are on the left.

The same random trees are rebuilt with `fromPostorderAndInorder`, which must give the same tree and therefore also the same preorder, even though it never saw the preorder.

A fifth one checks `nodesAtDistance` against `distance` on 100 random search trees with the values 1 to 30: for a random target and every k, the values it returns must be exactly the ones whose `distance` to the target is k. `distance` works in a completely different way, by comparing the two paths from the root, so a mistake in one of them would show up.

`boundary` is checked on 100 random trees with repeated values: the boundary of the mirror image must be the root followed by the rest of the original boundary in reverse, because mirroring turns going around against the clock into going around with the clock. The leaves that `rootToLeafPaths` finds must also appear in it as one piece, in the same order.

`countPathsWithSum` is checked on 100 random trees with the values -3 to 3, where many paths share a sum, against a slow count that starts at every node and walks every path down from it. `maxSumWithoutNeighbors` is checked on 100 random trees with at most 12 nodes by trying every choice of nodes (at most 4096) and keeping the best one that never picks a parent together with its child.

`isCousins` is checked for every pair of values on 100 random search trees with the values 1 to 20. Two values are on the same level if `pathTo` gives paths of the same length, and siblings are exactly 2 edges apart, so the cousins must be exactly the pairs on the same level with a `distance` larger than 2.

## Quick start

You only need a JDK (tested with Java 21). No build tool, no external libraries.

```bash
git clone https://github.com/meuselina/binary-trees.git
cd binary-trees

javac *.java
java Main                       # demo
java BinaryTreeAlgorithmsTest   # 486 tests
```

## Example output

```
Inserted: [50, 30, 70, 20, 40, 60, 80]

The tree, turned to the left (root on the left, larger values on top):
        80
    70
        60
50
        40
    30
        20

Preorder:   50 30 20 40 70 60 80
Inorder:    20 30 40 50 60 70 80   (sorted!)
Postorder:  20 40 30 60 80 70 50
Levelorder: 50 30 70 20 40 60 80
Levels:     [[50], [30, 70], [20, 40, 60, 80]]
Zigzag:     [[50], [70, 30], [20, 40, 60, 80]]   (second level from the right)

Size:           7
Height:         2
Min depth:      2   (shortest path down to a leaf)
Leaves:         4
Width:          4   (nodes on the widest level)
Diameter:       4   (edges on the longest path)
Max path sum:   270   (40 + 30 + 50 + 70 + 80)
No neighbors:   250   (50 + 20 + 40 + 60 + 80, no parent with its child)
Left view:      [50, 30, 20]
Right view:     [50, 70, 80]
Columns:        [[20], [30], [50, 40, 60], [70], [80]]   (40 and 60 are under the root)
Top view:       [20, 30, 50, 70, 80]   (40 and 60 hidden by the root)
Bottom view:    [20, 30, 60, 70, 80]   (60 is the last one under the root)
Boundary:       [50, 30, 20, 40, 60, 80, 70]   (around the outside, against the clock)
Full:           true
Perfect:        true
Complete:       true
Symmetric:      false
Search tree:    true
Min / max:      20 / 80
Search 60:      true
Search 65:      false
From 35 to 65:  [40, 50, 60]
Floor of 45:    40
Ceiling of 45:  50
Lower of 40:    30   (strictly smaller)
Higher of 50:   60   (strictly larger)
Closest to 57:  60
Closest to 45:  40   (as close as 50, the smaller one wins)
3rd smallest:   40
Rank of 45:     3   (values smaller than 45)
Path to 40:     [50, 30, 40]
Common ancestor of 20 and 40: 30
Distance from 20 to 70: 3
2 steps from 30: [70]   (up to 50, down to 70)
3 steps from 30: [60, 80]
20 and 60 cousins: true   (same level, different parents)
20 and 40 cousins: false   (siblings, same parent 30)
Path sum 100:   true   (50 + 30 + 20)
Path sum 80:    false   (50 + 30 does not end at a leaf)
Paths down with sum 70: 2   (70 alone, and 30 + 40)
Root to leaf paths: [[50, 30, 20], [50, 30, 40], [50, 70, 60], [50, 70, 80]]
Contains 30 20 40 as a subtree: true

Mirrored copy (left and right swapped at every node):
Inorder:    80 70 60 50 40 30 20   (now descending)
Search tree:    false
Same as original: false
Mirrored twice, same as original: true

Trimmed copy, only the values from 35 to 65:
    60
50
    40
Search tree:    true

Flattened copy (a chain to the right in preorder):
Serialized:     "50 # 30 # 20 # 40 # 70 # 60 # 80"
Preorder:   50 30 20 40 70 60 80   (the same as before)
Height:         6

A symmetric tree:
        3
    2
        4
1
        4
    2
        3
Levels:     [[1], [2, 2], [3, 4, 4, 3]]
Symmetric:      true

Rebuilt from preorder [1, 2, 4, 3] and inorder [4, 2, 1, 3]:
    3
1
    2
        4
Postorder:  4 2 3 1
Rebuilt from postorder [4, 2, 3, 1] and the same inorder, same tree: true

Built from the line "1 2 3 # 4" (2 has no left child):
    3
1
        4
    2
Serialized again: "1 2 3 # 4"

After inserting 65:
Height:         3
Leaves:         4
Diameter:       5
Right view:     [50, 70, 80, 65]   (65 is a left child, but alone on its level)
Min depth:      2   (still 2, the leaves 20 and 40 did not move)
Full:           false
Perfect:        false
Complete:       false

After deleting 50 (the root):
Root:           60
Inorder:    20 30 40 60 65 70 80
        80
    70
        65
60
        40
    30
        20

Inserted in sorted order: 1 2 3 4 5 6 7
Height:         6
Min depth:      6   (the only leaf is at the bottom)
Balanced:       false

After balancing:
Height:         2
Balanced:       true
        7
    6
        5
4
        3
    2
        1
```

```
$ java BinaryTreeAlgorithmsTest
457 tests passed, 0 failed.
```

## Files

| File | Purpose |
|---|---|
| `BinaryTreeAlgorithms.java` | The algorithms |
| `BinaryTree.java` | The binary tree data structure |
| `Main.java` | Demo that builds a search tree and runs the algorithms |
| `BinaryTreeAlgorithmsTest.java` | 457 automated tests, including edge cases (empty tree, single node, duplicates, deleting the root or the last value, trees that break the search tree rule, traversals of trees that are not sorted, chains of 100,000 nodes to the left and to the right, a full tree 50,000 levels deep, mirroring a tree twice and changing a copy, symmetric trees that differ only at the bottom, a longest path that bends below the root, path sums larger than an int, a subtree at the bottom of a deep chain, rebuilding random search trees from their preorder, rebuilding random trees of any shape from their preorder and inorder and from their postorder and inorder, comparing `nodesAtDistance` with `distance` on random search trees, comparing `boundary` with its mirror image and `isCousins` with `pathTo` and `distance` on random trees, a boundary edge that turns when a child is missing, serializing random trees with repeated values and reading them back, flattening random trees with repeated values, comparing `minDepth`, `height` and both views with `rootToLeafPaths` and `levels` on random trees, a leaf right below the root of a very deep tree, lines with tabs and line breaks, lines that are not a tree, traversals that belong to no tree, path sums with only negative values, the closest value at the int limits, trimming a search tree where a removed node still has values in the range below it) and a random comparison with `java.util.TreeSet` |

## Built with

Java, standard library only.

## License

[MIT](LICENSE) © 2026 Selina Meusel
