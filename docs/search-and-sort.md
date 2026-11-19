# Ticket searches and sorted views

FR-03 uses the ticket snapshot and a positive ticket ID. A match returns the original ticket object. Both searches return no ticket when the ID is absent. The collection rejects duplicate IDs. FR-04 uses a snapshot and a chosen comparator. Date order uses oldest drop-off first and ascending ticket IDs to break ties. ID order is ascending. Both sorts return copies so the primary collection and routine queue keep their order.

## Search pseudocode

```text
SEQUENTIAL SEARCH(tickets, target)
    FOR EACH ticket IN intake order
        COUNT one comparison
        IF ticket.id equals target, RETURN ticket
    RETURN no match

BINARY SEARCH(tickets, target)
    PREPARE a copy sorted by ID with merge sort
    low = 0, high = size - 1
    WHILE low <= high
        mid = low + floor((high - low) / 2)
        COUNT one comparison of sorted[mid].id with target
        IF equal, RETURN the middle ticket
        IF sorted[mid].id < target, move low to mid + 1
        OTHERWISE, move high to mid - 1
    RETURN no match
```

The search view owns the sorted copy, so the binary loop never receives an unchecked order. The benchmark prepares it once per dataset and records the preparation comparisons separately from each lookup.

## Sort pseudocode

```text
INSERTION SORT(tickets, order)
    COPY tickets
    FOR EACH index from 1 to size - 1
        HOLD the ticket at that index
        SHIFT earlier tickets right while they rank after the held ticket
        INSERT the held ticket into the gap
    RETURN the copy

MERGE SORT(tickets, order)
    COPY tickets and allocate one buffer
    RECURSIVELY split each range until ranges have fewer than two items
    MERGE sorted halves into the buffer, taking the left ticket on a tie
    COPY each merged range back and RETURN the sorted copy
```

## Expected costs

Here n is the number of tickets. The table excludes the shared snapshot used to obtain application input. The sort copy and merge buffer are included.

| Algorithm | Best | Average | Worst | Extra space |
| --- | --- | --- | --- | --- |
| Sequential search | O(1) | O(n) | O(n) | O(1) |
| Binary lookup on the prepared view | O(1) | O(log n) | O(log n) | O(1) per lookup |
| Insertion sort | O(n) | O(n²) | O(n²) | O(n) for the returned copy |
| Merge sort | O(n log n) | O(n log n) | O(n log n) | O(n) for copy and buffer, plus O(log n) call stack |

The sequential scan can stop immediately or visit every ticket. Binary search halves its remaining range. Its preparation takes O(n log n) time and O(n) space. Insertion sort shifts only greater items, so it is stable and needs no shifts on sorted data. Merge sort takes from the left on a tie and is stable. Its merge passes always run. Neither sort rearranges the original collection.

## Experiment and results

Run `java -cp out bikeshop.TicketPerformance` on Java 17 to reproduce the raw comparison counts. Use sizes 25, 100, 500, 1,000, and 5,000. Each size has three trials, with shuffle seed 223 + 10 × size + trial. Records have unique IDs and dates repeated across seven days. The searches use the same records and IDs for first, middle, last, and missing positions in intake order. The sorts each use copies of shuffled, already sorted, and reversed data. Record one comparison per key or comparator check. Generation, copying, and formatting are outside the comparison counts. No execution times were recorded.

- [Raw trials and averages](performance-results.txt)
- [Ticket ID search chart](search-comparison.png)
- [Drop-off date sort chart](sort-comparison.png)

At 5,000 tickets, a missing ID took 5,000 comparisons with sequential search and 13 with binary search. The binary view took an average of 55,234 comparisons to prepare. The first intake ticket was always found in one sequential comparison. On shuffled data, insertion sort averaged about 6.19 million comparisons and merge sort averaged about 55,204. Insertion sort used 4,999 on already sorted input, compared with 29,804 for merge sort. Reversing the input led to 12,497,500 insertion comparisons.

For a small shop with occasional lookups, keep the simple sequential lookup. Preparing a binary view makes more sense if staff reuse it for many lookups before the records change. Use merge sort for a general list view, and consider insertion sort when the view is already nearly sorted. An ID map could later handle frequent lookups without an ordered snapshot. The comparison counts show how the algorithms scale, but they do not measure latency, allocation costs, or real shop traffic.
