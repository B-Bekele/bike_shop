# Ticket ID index

FR-03 uses a `HashMap<Integer, RepairTicket>` to find a ticket by its positive, permanent ID. A set could answer membership, but the front desk needs the ticket attached to the key. The standard map handles hashing and resizing without a custom table. IDs compare by integer value and never change. Duplicate IDs and null tickets are rejected, a nonpositive ID is invalid, and a missing ID returns no ticket. Updates change the existing ticket's status. The index has no required iteration order.

The intake list is the source for display and ordering. Both structures hold the same ticket object. The collection checks the ID before adding to either structure, indexes the ticket on add, and drops the index entry when a removal shifts the intake list. The queue receives the same object, so a status change is visible through the index. Use `java -cp out bikeshop.BikeRepairShop --index` to see add, membership, find, duplicate, missing, update, removal, and the intake summary.

## Costs

Here n is the number of tickets and c is the number of hash buckets. HashMap starts with a default capacity of 16 buckets on first use and a default load-factor threshold of 0.75. Load factor is the ratio of entries to buckets. Distinct IDs can land in one bucket. The Java 17 implementation keeps them separate by key and can use tree bins for crowded buckets. The automated tests use IDs 1 and 17 to exercise a collision at the initial capacity and also verify that entries survive growth.

| Operation | Expected time | Worst-case considerations |
| --- | --- | --- |
| Add | Amortized O(1) | Resizing either structure can move O(n) entries. |
| Find, membership, or status update | O(1) with well-distributed keys | Crowded buckets add work. O(n) is a conservative bound for a chained bucket. Java can use a tree with O(log n) access in a crowded bin for integer keys. |
| Remove by ID | O(n) for the collection | The map step is expected O(1), but the intake array may need a scan and a shift. |
| Traverse | O(n) in intake order | Traversing the map directly would cost O(n + c) and would not preserve intake order. |

The index needs O(n + c) extra storage for the extra references, entries, and buckets. It points to existing records. Resizing redistributes index entries among more buckets, with temporary extra bucket storage.

## Experiment

Run `java -cp out bikeshop.TicketLookupPerformance` to repeat the experiment. It uses 25, 100, 500, 1,000, and 5,000 records, shuffled with seed 223 + size. For each size, both lookups use the same eight IDs per condition. The conditions are early, middle, late, and missing. The runner discards two warm-up batches per method and condition, then measures three paired trials of 20,000 lookups per method. It alternates which method goes first and checks both methods return the same ticket before timing. Ticket generation, insertion, and printing happen outside the timer.

- [Raw batches and means](indexed-lookup-results.txt)
- [Lookup comparison chart](indexed-lookup-comparison.png)

The scan did well near the front, where it stopped after a few checks. It took much longer for late and missing keys as the list grew. Indexed lookup varied across trials but did not show the same growth in this run. JVM optimization, memory allocation, and noise matter at nanosecond scale. The benchmark timed retrieval only, so it cannot isolate collisions or measure the cost of building and maintaining the index.

Keep the map for everyday ID lookup, where the desk often has a ticket number but has no idea where it appears in the list. Keep the intake list for display and keep the sequential lookup as a simple comparison. The map adds memory and makes add/remove responsible for two structures; the shared-ticket tests protect that bookkeeping.
