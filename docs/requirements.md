# Shop requirements

The app is a console demo for one shop. It uses sample records in memory. Accounts, payments, notifications, and customer contact details are out of scope.

## What the app should do

### FR-01 Check in a bike

Give the repair an unused positive ticket ID, a bike tag, an issue, a drop-off date, a category, and a routine or urgent flag. A new ticket starts in Waiting so the front desk can look it up later.

Check with a sample ticket and an attempted duplicate add. Verified in the demos and tests.

### FR-02 Change repair status

Find the ticket by ID and advance one step at a time from Waiting to In progress, Ready for pickup, and Picked up. The status should stay the same if staff try to skip a step.

Check all valid transitions and one invalid transition. Verified.

### FR-03 Find a repair

A positive, permanent ticket ID finds one ticket through the map or shows a not-found message. Duplicate IDs are rejected. Removing an ID takes it out of the intake list and map. Both views show updates to the same ticket, so the desk can answer calls.

Check a hit, a miss, a duplicate, an update, and a removal in both views. ID lookup is verified. Finding all repairs by bike tag is planned.

### FR-04 Sort for display

Show the oldest drop-off first and use the lower ticket ID to break ties. The desk can also choose ascending ID order. Both sorts use copies and agree on the result. The intake list and queue keep their order.

Check tied dates and both sort choices, then check the original order. Verified.

### FR-05 Start routine repairs in arrival order

Submit a waiting routine ticket by ID. It joins the back of the queue. Peek leaves it waiting. Start takes the oldest eligible ticket and marks it In progress. Unknown IDs, duplicates, and urgent or already started tickets are rejected. An empty queue returns no ticket.

Queue four tickets and check the order, shared status, and empty result. Verified.

### FR-06 Start urgent repairs first

Submit a waiting urgent ticket with an urgency and promised date. Safety-critical goes ahead of same-day, which goes ahead of time-sensitive. Within a level, earlier promised dates win. An exact tie goes to the earlier submission. The next routine repair starts once no urgent repair is waiting. Cancel leaves the shop ticket waiting. A priority change keeps the original arrival sequence. Starting a job marks it In progress. If neither queue has work, no ticket is returned.

Check seven mixed and tied tickets, a priority change, cancellation, routine fallback, and the empty result. Verified.

### FR-07 Browse the ticket tree

Open the tree from the current shop records. The tree uses stable ticket IDs, ignores duplicate IDs, and returns no record for a miss. It shows height, node count, and three traversals. Inorder lists the tickets by increasing ID. Reopening after a shop add or removal refreshes the view.

Check a seven-ticket tree, all traversal orders, removal cases, and one refreshed view. Verified.

### FR-08 Trace repair dependencies

A ticket can show which steps depend on one another and trace the shortest dependency chain by number of links. Each step has a permanent positive ID and an editable name. An arrow goes from a prerequisite to its dependent. Links have no weights. Reject missing endpoints, self-links, and circular dependencies on a ticket. Repeating a step ID or a link leaves the plan unchanged. Show a clear message when no path exists.

Check the seven-step repair demo, both traversal orders, a path and a miss, and the results after renaming or removing a step.

## Technical checks

- **QR-01 Invalid input.** Invalid IDs and nonnumeric console input should produce a clear error without changing a ticket. Check both cases. Verified for lookup.
- **QR-02 Lookup work.** A missing ID takes at most one sequential comparison per stored ticket with constant working space. Check the count and compare it with indexed lookup. Verified in the benchmark and analysis.
- **QR-03 Java compatibility.** The project should compile and tests should run with the JDK and JUnit setup in the README. Verified on Java 17.
- **QR-04 Readable output.** A hit shows the ticket ID, bike tag, issue, and status. A miss names the requested ID. Check both console paths. Verified.
