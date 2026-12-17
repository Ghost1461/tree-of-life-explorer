# Tree of Life Explorer

A Java data structures project that reconstructs a general tree from node and
parent-child CSV records. Developed for Data Structures Assignment II at
Dokuz Eylül University (January 2025).

The program combines hash-based node indexing with an n-ary tree and parent
references to explore a hierarchical Tree of Life dataset.

## Features

- Load node metadata into a hash table and construct a rooted tree from links.
- Search for nodes by ID.
- Export a pre-order depth-first traversal.
- Print a subtree and the ancestor path of a selected node.
- Find the most recent common ancestor (MRCA) of two nodes.
- Calculate tree height, maximum degree and leaf counts.
- Find all longest root-to-leaf paths using depth-first search and backtracking.

## Data Structures and Algorithms

| Component | Method |
| --- | --- |
| Node indexing | Java Hashtable (integer ID to Node) |
| Tree representation | General tree with child lists and parent references |
| Traversal | Recursive depth-first search (pre-order) |
| Ancestor lookup | Follow parent references to the root |
| Common ancestor | Compare root-to-node ancestor paths |
| Longest paths | DFS and backtracking |

The root-to-node paths are based on the relationships encoded in the supplied
dataset, not on genetic sequence inference.

## Original Dataset

The supplied course CSV files were tested locally, with the following results:

| Metric | Value |
| --- | ---: |
| Nodes | 35,960 |
| Parent-child links | 35,959 |
| Root | Life on Earth (ID 1) |
| Tree height (counted in nodes) | 120 |
| Maximum node degree | 415 |
| Structural leaves (nodes with no children) | 27,825 |
| Dataset leaf flags | 13,592 |

The dataset leaf flag is metadata and is not identical to the structural
definition of a leaf. Neither count represents the maximum number of nodes
at any tree level. The application reports both leaf counts separately.

The original course CSV files are included unchanged in `data/` and loaded
by default. Their original redistribution terms were not supplied; confirm
permission before publishing the repository or redistributing the data. A
six-node fictional example is also available in `examples/` for quick tests.

## Getting Started

Requires JDK 11 or newer (tested with Java 21); no external dependencies.

From the repository root:

```bash
javac -encoding UTF-8 -d out src/treeoflife/*.java
java -cp out treeoflife.Main
```

Select menu option 1 to load the original dataset. Choose option 7 to see
its metrics. For instance, option 6 with IDs 1 and 2 returns Life on Earth
(ID 1) as their common ancestor. Option 3 writes `pre-order.txt` to the
current directory.

To run the fictional six-node example instead:

```bash
java -cp out treeoflife.Main examples
```

In this example, IDs 4 and 5 share Branch A (ID 2).

Required input files:

- `treeoflife_nodes.csv`: node_id, node_name, child_nodes, leaf_node,
  tolorg_link, extinct, confidence, phylesis
- `treeoflife_links.csv`: source_node_id, target_node_id

## Sample Tree

```mermaid
graph TD
    L["1: Demo life"] --> A["2: Branch A"]
    L --> B["3: Branch B"]
    A --> X["4: Example, alpha"]
    A --> Y["5: Example beta"]
    B --> Z["6: Example gamma"]
```

The sample has height 3, maximum degree 2, and three structural leaves.

## Verification

The reorganized source compiled with the Java 21 compiler API.
The sample was tested for loading, node lookup (including an unknown ID),
pre-order export, subtree, ancestor path, common ancestor, metrics and longest
paths. The original dataset was also loaded and checked: all 35,960 nodes
were reachable from its root, the traversal exported 35,960 lines, and the
metrics matched an independent CSV graph check. These are functional smoke
checks, not a comprehensive test suite.

## Repository Structure

```text
tree-of-life-explorer/
├── src/treeoflife/
│   ├── GeneralTree.java
│   ├── HashLoader.java
│   ├── Main.java
│   ├── Node.java
│   └── TreeInterface.java
├── data/
│   ├── treeoflife_nodes.csv
│   └── treeoflife_links.csv
├── examples/
│   ├── treeoflife_nodes.csv
│   └── treeoflife_links.csv
├── .gitignore
└── README.md
```

## Academic Context

Individual course project by **Taha Buğra Küçükenez**.

For the portfolio version, machine-specific paths were removed, the Java
package name was standardized, CSV parsing was repaired for quoted fields,
invalid tree structures and missing IDs were handled, and the structural leaf
count was added alongside the original dataset flag count. The original
tree traversal, ancestor and backtracking algorithms were retained.
