# What the benchmarks showed

Compile the project first. Each runner prints raw data. The saved files keep the full runs used for the charts.

## Search and sort

Run `java -cp out bikeshop.TicketPerformance`. The runner counts comparisons at 25, 100, 500, 1,000, and 5,000 tickets. It uses three shuffle seeds per size, calculated as 223 + 10 × size + trial. Search uses the same IDs for both methods and checks the first, middle, last, and missing positions. The sorts get the same shuffled, sorted, and reversed tickets, with dates repeated across seven days.

A missing ID at 5,000 tickets cost 5,000 sequential comparisons and 13 binary comparisons. Preparing the ID-sorted copy averaged 55,234 comparisons. A first-position hit took one sequential comparison. Merge sort did better on shuffled and reversed input. Insertion used fewer comparisons on sorted input. These counts exclude data setup and copying.

[Raw counts and averages](benchmarks/performance-results.txt) · [Search chart](benchmarks/search-comparison.png) · [Sort chart](benchmarks/sort-comparison.png)

## Ticket ID index

Run `java -cp out bikeshop.TicketLookupPerformance`. Both methods check the same eight IDs for each early, middle, late, and missing case. Ticket order is shuffled with seed 223 + size. At each of five sizes, the runner warms up both methods, alternates which method goes first, and times three batches of 20,000 lookups for each condition.

The scan was competitive near the front. At 5,000 tickets a missing ID averaged 5.33 μs by scan and 12.3 ns through the map. Batch timing can vary with Java optimization and allocation. The run timed retrieval only.

[Raw timings and averages](benchmarks/indexed-lookup-results.txt) · [Lookup chart](benchmarks/indexed-lookup-comparison.png)

## Tree shape

Run `java -cp out bikeshop.TicketTreePerformance`. Each of five sizes uses the same even IDs for ascending, descending and median-first insertion. The runner checks the lowest, middle and highest IDs plus a missing odd ID near the middle. Height counts levels and each visited node counts as one comparison.

With 1,000 tickets, the sorted orders reached 1,000 levels. Median-first insertion reached 10. The middle miss took 501 comparisons in either chain and 9 in the shorter tree. The direction of each chain determined which end was easy to find.

[Raw heights and search counts](benchmarks/tree-shape-results.txt) · [Tree chart](benchmarks/tree-shape-comparison.png)

## Urgent repair scheduling

Run `java -cp out bikeshop.RepairPriorityPerformance`. At 25, 100, 250, 500, and 1,000 tickets, both structures get the same priorities and dates. For each size, three seeds give shuffled, ascending and descending input. The runner inserts everything, peeks once, and drains both structures. It checks that they agree on the entire order and counts comparator calls by operation. It leaves data generation, array copies and list shifts out of the counts.

At 1,000 shuffled tickets the heap averaged 17,253 comparisons for the full workload. The list took 500,499. A list can append without comparing anything, but it scans to find the next repair every time. Heap insertion took more work when low priority came first, because more entries moved up. Peek needed no heap comparisons. The counts show ordering work and do not give wall-clock speed.

[Raw workloads and averages](benchmarks/priority-queue-results.txt) · [Priority chart](benchmarks/priority-queue-comparison.png)

## Repair dependencies

Run `java -cp out bikeshop.RepairGraphPerformance`. At 40, 80, 160, 320, and 640 steps, the sparse graph links each step to the next one. The denser graph links each step to up to the next quarter of the graph. Both searches start at step 1 and visit every step. After one warm-up batch per search and graph, the runner alternates which search goes first and records five batches of 60 traversals each. Graph creation stays outside the timed section.

At 640 steps the sparse graph had 639 links. BFS averaged 40.2 microseconds and DFS averaged 35.5. The denser graph had 89,520 links and the averages rose to 722.7 and 711.9 microseconds. Both algorithms had more neighbors to examine. Some sparse and mid-size trials varied, so the run gives a better picture of the effect of density than of which search is faster.

[Raw timings](benchmarks/repair-graph-results.txt) · [Traversal chart](benchmarks/repair-graph-comparison.png)
