# Routine repair queue

FR-05 covers waiting routine repairs. The front desk submits a ticket by ID after it is in the shop collection. The queue puts it at the rear. The mechanic can inspect the front and start the oldest eligible repair. Starting a repair removes the queue entry and sets the same ticket in the shop collection to In progress. An empty queue has no next repair.

A queue serves jobs in arrival order. A stack serves the newest job first. A deque exposes both ends, while this workflow has one entry end and one processing end. The queue has a linked node per ticket and no fixed capacity. When empty, both end references are null. Enqueue adds one node at the rear. Dequeue takes one from the front and clears the rear when the last entry leaves.

Each entry holds a reference to the existing ticket. Enrollment rejects invalid, unknown, urgent, already started, and duplicate tickets. If a separate collection operation removes or starts an enrolled ticket, its entry can still appear in the pending list until the next start reaches it. The start operation discards that entry and continues in order. An ID reused for a new ticket does not cause the replacement to start. The demo creates its own queue each run.

Let q be the number of queued entries and n the number of stored tickets.

| Operation | Time | Extra space |
| --- | --- | --- |
| Enqueue by ID | O(n + q) worst for lookup and duplicate checks. Linking at the rear is O(1). | O(1) for one node |
| Peek, size, or empty check | O(1) from the stored references and count | O(1) |
| Dequeue | O(1) to move the front pointer | O(1) |
| Start next repair | O(n) worst for one entry. If it checks k entries, worst time is O(k × (n + 1)). | O(1) |
| List waiting IDs | O(q) to walk the nodes | O(q) for the returned list |

The queue uses O(q) storage. It has no resize step. Looking up tickets and checking duplicates can get slower as the shop’s lists grow. An ID index could make those checks faster, and urgent jobs could use a separate priority structure.

Run the demo with `java -cp out bikeshop.BikeRepairShop --queue`. Run the full suite with the commands in the README. The suite has 13 queue tests and 28 domain and collection tests.
