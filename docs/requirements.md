# Project requirements

The project covers the repair workflow at one bike shop. Milestone 2 puts ticket lookup by ID into the app so it can be tested before the rest of the workflow is built.

## Functional requirements

### FR-01 Create a repair ticket

- Reason: The front desk needs a record for each check-in.
- Input: Enter an unused positive ticket ID, a bike tag, an issue, a drop-off date, a service category, and a priority.
- Expected result: The ticket is available with those details and starts in Waiting.
- Verification: Check in a bike and look up its record. Try the same ticket ID again and verify that the original survives.
- Status: Verified with sample tickets

### FR-02 Update a ticket’s status

- Reason: Staff need to know whether the bike is ready for pickup.
- Input: Use an existing ticket ID and the next valid status.
- Expected result: The ticket advances from Waiting to In progress to Ready for pickup to Picked up.
- Verification: Run all three transitions and verify that each new status is shown on lookup.
- Status: Verified

### FR-03 Find a repair ticket

- Reason: The front desk needs a reliable way to answer status questions by ticket number.
- Input: Use a positive, permanent ticket ID. The index maps each ID to the existing ticket in the intake collection.
- Expected result: An ID returns one ticket or a clear not-found result. An add with an existing ID is rejected without replacing the record. A removed ID is absent from the index and the intake list. Status changes are visible through both views.
- Verification: Check hits, misses, invalid and duplicate IDs, status updates, and removals against the intake list. Compare indexed and sequential lookup using the same IDs.
- Status: Indexed ID lookup verified. Tag lookup planned.

### FR-04 Sort tickets for display

- Reason: Staff can find older repairs first or view the list in ticket ID order.
- Input: Choose oldest drop-off date first or ascending ticket ID. Equal dates are ordered by ascending ticket ID.
- Expected result: Insertion sort and merge sort produce the same ordering. The stored intake list and queue keep their order.
- Verification: Compare both algorithms on shuffled, sorted, reversed, and tied-date data, then check the original ticket and queue order.
- Status: Verified with sample tickets.

### FR-05 Start the next routine repair

- Reason: Routine repairs should keep their intake order.
- Input: Submit the ID of an existing waiting routine repair. Unknown or invalid IDs, urgent repairs, started jobs, and duplicate entries are rejected.
- Expected result: The ticket joins the rear. Inspecting the front leaves it waiting. Starting removes the oldest eligible ticket and sets its shop record to In progress. With no eligible ticket, the workflow returns no result.
- Verification: Submit four tickets and check their exact start order, status changes, and the empty result.
- Status: Verified with sample tickets
### FR-06 Start urgent repairs before routine work

- Reason: The shop should start the most urgent jobs first and give tied jobs a fair turn.
- Input: Submit a waiting urgent ticket with an urgency and promised date. The order is safety-critical, same-day, then time-sensitive. Earlier promised dates win within a level. Earlier submissions win an exact tie.
- Expected result: Peek leaves the job waiting. Start takes the next urgent job or the oldest routine job if there is no urgent work. The original ticket changes to In progress. A priority change removes and reinserts the entry with its original place among ties. Cancel removes the entry and leaves the ticket waiting. If both queues are empty, there is no next repair.
- Verification: Use seven tickets with mixed and equal priorities, then check reprioritization, cancellation, shared status, routine fallback, and the empty result.
- Status: Verified with sample tickets.

### FR-07 Browse the ordered ticket tree

- Reason: The shop can inspect tickets by ID and see how the records are organized.
- Input: Open the tree view to insert the current intake records by their positive, permanent IDs. Smaller IDs go left and larger IDs go right.
- Expected result: Duplicate IDs leave the tree unchanged. A missing ID returns no record. Inorder lists IDs from lowest to highest. The view shows all three traversals, node count, height, and ID bounds. A reopened view includes additions and excludes removals from the intake collection.
- Verification: Check a seven-ticket tree, all traversal orders, height, duplicate and missing IDs, the three removal cases, and consistency with live ticket status and the reopened view.
- Status: Verified with sample tickets.

## Quality and technical requirements

### QR-01 Reject invalid lookup inputs

- Reason: A typo should have a clear outcome for staff.
- Input: Pass a ticket ID below 1 to the collection lookup or type a nonnumeric ID at the console.
- Expected result: The lookup rejects the invalid argument. The console shows a short explanation for an invalid ID.
- Verification: Run the invalid ID test and try a nonnumeric console argument.
- Status: Verified for ID lookup

### QR-02 Keep baseline lookup work proportional to the number of tickets

- Reason: Later versions need a fair baseline for comparison.
- Input: Search a list of n valid tickets for an ID that is absent.
- Expected result: The scan compares at most n ticket IDs and uses constant auxiliary space.
- Verification: Trace the loop and count comparisons for the target positions in the performance plan.
- Status: Analyzed. experiment planned

### QR-03 Run on the course Java environment

- Reason: The instructor needs to be able to build and run the project.
- Input: Use JDK 17 and the JUnit 5 console launcher.
- Expected result: The sources compile and the app and automated tests execute.
- Verification: Use the compile, launch, and test commands in the README.
- Status: Verified on JDK 17

### QR-04 Make console results easy to read

- Reason: The front desk should be able to answer a status question from the output.
- Input: Run one lookup for an existing ID and one for a missing ID.
- Expected result: A hit displays the ID, bike tag, issue, and status. A miss names the requested ID.
- Verification: Compare both console results with the expected output fields.
- Status: Verified for ID lookup

## Assumptions and constraints

- One shop uses a console app with fictional ticket data. The baseline demonstration uses three records stored in memory. The later performance plan uses 25 to 5,000 generated tickets.
- Ticket IDs are positive integers and unique. The search receives a list of non-null tickets. The full check-in workflow will enforce uniqueness when tickets are created.
- The project uses JDK 17 and JUnit 5 with the JUnit Platform Console Standalone 1.11.4 launcher. The starter can be built directly with javac.
- The project keeps the one-shop scope from Milestone 1. Account login, payments, text notifications, external services, and customer contact details are outside that scope.
