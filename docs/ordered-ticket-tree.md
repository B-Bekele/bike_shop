# Ordered ticket tree

FR-07 opens a binary search tree view of the current repair tickets. Each node holds a reference to a shop ticket and up to two child links. The permanent numeric ticket ID is the key. Every ID in a left branch is smaller than its parent, and every ID in a right branch is larger. Duplicate IDs leave the original node and size alone. An invalid ID raises an error, and a missing positive ID returns no ticket. Size counts reachable nodes. Height counts levels, with zero for an empty tree.

The intake collection is authoritative. The tree is built from it when the view opens and shares the ticket objects, so a status change is immediately visible. A fresh view reflects added or removed tickets. When the demo removes a ticket while the view is open, it removes it from the collection and tree and then checks against a freshly built view. IDs cannot change while stored. Removing a node reconnects its only child if there is one. A two-child removal uses the smallest ticket from the right branch as the successor.

A binary search tree gives ordered output and lets a search choose one branch at each step. A plain binary tree can show a hierarchy but does not provide that numeric ordering rule. Run `java -cp out bikeshop.BikeRepairShop --tree` to see insertion, a hit and miss, duplicate rejection, all three traversals, ID bounds, and removal.

## Traversals and costs

The tree uses recursive traversals.

- Preorder visits the node, then the left and right branches. It shows the root and parent records first.
- Inorder visits the left branch, then the node and right branch. It lists repair tickets by ascending ID.
- Postorder visits both branches before their parent. It shows how the branches finish from leaves back up to the root.

Let n be the number of nodes and h the height in levels.

| Operation | Time | Extra space |
| --- | --- | --- |
| Insert, search, or find an ID bound | O(h), with O(log n) paths when balanced and O(n) when skewed | O(1) working space; insertion allocates one node |
| Remove | O(h) to find the record and relink children or its successor | O(h) for the recursive removal |
| Compute height | O(n) because every node is visited | O(h) for recursive calls |
| Full traversal | O(n) regardless of shape | O(h) recursive stack and O(n) for the returned list |

The nodes use O(n) storage. Building a view by inserting each ticket costs O(n log n) with balanced insertion and O(n²) when the IDs arrive sorted. The tree does not rebalance itself. Deep chains also increase the recursive stack used for traversal, height, and removal.

## Experiment

Run `java -cp out bikeshop.TicketTreePerformance` to reproduce the comparison counts. At each size (25, 100, 250, 500, and 1,000), all three trees use the same even IDs. Insert in increasing order, decreasing order, or recursively insert the median of each remaining range. Measure height and count the nodes visited for the lowest, middle, and highest IDs and a missing odd ID near the middle. A second run reproduced all 60 rows.

- [Raw heights and comparison counts](tree-shape-results.txt)
- [Tree shape and search chart](tree-shape-comparison.png)

At 1,000 tickets both sorted insertion orders gave height 1,000. Median-first insertion gave height 10. The middle miss took 501 comparisons in both chains and 9 in the shorter tree. Chain direction mattered for the endpoints: ascending made the lowest ID easy to find and descending made the highest ID easy to find. This uses controlled shapes and comparison counts, so it does not measure timing or typical intake order.

Use the tree for the ordered view and keep the map for routine exact-ID lookup. The map normally finds and inserts by ID in expected constant time, with a resize cost and extra bucket storage. It leaves ordering to the intake list. The tree produces sorted output directly once built, with extra node links and rebuilding cost. Removing from the intake array still shifts records. A self-balancing tree would be a better fit if the shop also needed a permanent ordered index.
