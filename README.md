<div align="center">

# Binary Trees

Classic binary tree algorithms in Java, mostly written recursively.

![Java](https://img.shields.io/badge/Java-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
[![Build and test](https://github.com/meuselina/binary-trees/actions/workflows/build.yml/badge.svg)](https://github.com/meuselina/binary-trees/actions/workflows/build.yml)
![Tests](https://img.shields.io/badge/tests-66%20passing-22c55e?style=for-the-badge)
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
| `draw` | Draws the tree as text, turned 90 degrees to the left |
| `isFull` | Checks if every node has either 0 or 2 children (full binary tree) |
| `isPerfect` | Checks if the tree is perfect (all leaves on the same level) |
| `isBalanced` | Checks if the subtree heights differ by at most 1 at every node |
| `height` | Height of the tree |
| `size` | Number of nodes |
| `isSearchTree` | Checks if the whole tree follows the search tree rule (left smaller, right larger) |
| `search` | Searches for a value in a binary search tree |
| `insert` | Inserts a value into a binary search tree |
| `delete` | Deletes a value from a binary search tree (leaf, one child, or two children via the inorder successor) |
| `min`, `max` | Smallest and largest value in a binary search tree |
| `toSortedList` | All values of a binary search tree in ascending order |
| `balance` | Builds a new balanced search tree with the same values |

## Why balancing matters

Inserting values in sorted order is the worst case for a search tree: every value goes to the right, and the tree becomes a long chain. Searching it is then as slow as searching a list. `balance` fixes this by taking the sorted values and always using the middle one as the next root. A chain of 100,001 nodes then has a height of only 16.

`search`, `insert`, `min`, `max`, `levelorder`, `toSortedList` and `balance` work on such a chain. The other methods are recursive and need one call per level, so a chain that deep can cause a `StackOverflowError`. Call `balance` first in that case.

## Quick start

You only need a JDK (tested with Java 21). No build tool, no external libraries.

```bash
git clone https://github.com/meuselina/binary-trees.git
cd binary-trees

javac *.java
java Main                       # demo
java BinaryTreeAlgorithmsTest   # 66 tests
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

Size:           7
Height:         2
Full:           true
Perfect:        true
Search tree:    true
Min / max:      20 / 80
Search 60:      true
Search 65:      false

After inserting 65:
Height:         3
Full:           false
Perfect:        false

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
66 tests passed, 0 failed.
```

## Files

| File | Purpose |
|---|---|
| `BinaryTreeAlgorithms.java` | The algorithms |
| `BinaryTree.java` | The binary tree data structure |
| `Main.java` | Demo that builds a search tree and runs every algorithm |
| `BinaryTreeAlgorithmsTest.java` | 66 automated tests, including edge cases (empty tree, single node, duplicates, deleting the root or the last value, trees that break the search tree rule, a chain of 100,000 nodes) |

## Built with

Java, standard library only.

## License

[MIT](LICENSE) © 2026 Selina Meusel
