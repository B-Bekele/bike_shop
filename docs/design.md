# How the app works

A bike can come back for more than one repair. The bike keeps its tag and each repair gets its own ticket. A service category gives repairs a shared label. The ticket checks its required fields and controls its status changes. The ticket list and ID map point to that same object, so the shop only changes the status once.



```mermaid
classDiagram
    class Bike {
        -String tag
        -String description
        +tag() String
        +description() String
        +equals(Object) boolean
    }
    class RepairTicket {
        -int id
        -Bike bike
        -String issue
        -LocalDate dropOffDate
        -ServiceCategory category
        -boolean urgent
        -TicketStatus status
        +id() int
        +status() TicketStatus
        +advanceTo(TicketStatus) void
        +toString() String
    }
    class ServiceCategory {
        -String name
        +name() String
        +equals(Object) boolean
    }
    class TicketCollection {
        -RepairTicket[] tickets
        -int size
        +add(RepairTicket) void
        +findById(int) RepairTicket
        +updateStatus(int, TicketStatus) boolean
        +remove(int) RepairTicket
        +get(int) RepairTicket
        +countByStatus(TicketStatus) int
    }
    TicketCollection "1" o-- "0..*" RepairTicket : stores
    RepairTicket "0..*" --> "1" Bike : concerns
    RepairTicket "0..*" --> "1" ServiceCategory : classified as
```


Bike and ServiceCategory support FR-01. RepairTicket and TicketCollection support FR-01 through FR-03. A ticket has one bike and one category. A bike or category can be shared by several tickets.

## Intake list and lookup

The intake list is a resizable array in arrival order. The same collection owns the ID map. It checks duplicate IDs and adds or removes the ticket in both places. An indexed lookup and status update are usually O(1). The map uses O(n + c) storage for n tickets and c buckets. A crowded bucket adds work and a resize redistributes entries. Map updates can resize, and removing from the intake list still takes O(n) to locate and shift records. Reading an array slot is O(1). Listing or counting tickets is O(n).

## Search and sort views

Sequential lookup follows intake order. Binary lookup needs an ID-sorted copy, so the app prepares that copy before searching. Insertion and merge sort both work on copies. They use drop-off date then ID for date order, or just ID for ID order.

```text
SEQUENTIAL SEARCH
    Visit tickets in intake order.
    Return the first matching ID, or return no match.

BINARY SEARCH
    Prepare a copy in ID order with merge sort.
    Compare the target with the middle ID of the remaining range.
    On a match, return it. Otherwise keep only the half that could match.
    Return no match when the range is empty.

INSERTION SORT
    Copy the tickets. Starting at index 1, hold the current ticket.
    Shift earlier tickets right while they rank after it.
    Put the held ticket into the gap and continue.

MERGE SORT
    Copy the tickets and use one temporary buffer.
    Split each range into halves until each has at most one ticket.
    Merge the sorted halves, taking from the left on ties.
```

Sequential search takes O(1) for the first match and O(n) for a late match or miss, with O(1) extra space. Binary lookup takes O(log n) in the worst case after O(n log n) setup and O(n) storage for the view. Insertion sort is O(n) when already sorted and O(n²) in the worst case. Merge sort is O(n log n). Both sorts are stable. The app copies the input for either sort, and merge also needs a buffer and O(log n) stack space.

## Routine and urgent repairs

The linked routine queue puts each waiting ticket at the back. The front gives the next repair. Linking and unlinking take O(1); the duplicate check walks the queue and takes O(q) for q entries. Both peeking and starting skip stale entries at the front.

The urgent scheduler uses an array heap. Its root is the next repair. Safety-critical goes first, then same-day, then time-sensitive. Within a level, the earlier promised date wins, then the earlier submission. A priority edit replaces the heap entry and keeps its arrival sequence. Cancel drops the entry while the ticket stays Waiting. Starting a repair marks the same shop ticket In progress. A deleted, replaced, or already started ticket is skipped. When no urgent job is waiting, the scheduler uses the routine queue.

A parent always ranks at least as high as its children. Insert moves a new entry up, and polling moves the last entry to the root and moves it down. The heap uses O(q) storage. Insert and poll are O(log q) in the worst case, aside from an occasional O(q) array resize on insert. Peek is O(1) at the root. Building by repeated insertion costs O(q log q). Finding any other ID is O(q), so cancel and reprioritize have a linear search plus heap adjustments. Showing pending entries visits the array. A heap layout is partly ordered, and a fully ordered report would need more work.

## Ticket tree

The tree is built from the intake list when the view opens. Each node holds a ticket. Lower IDs go left and higher IDs go right. Equal IDs leave the tree alone. The view shares ticket records, so status changes show through. Reopening picks up added and removed tickets.

Preorder visits the parent first, inorder lists tickets by ID, and postorder visits the parent after its branches. Insert, search, and remove follow paths of length at most h, the height. In a balanced tree h is O(log n), and in a chain it is O(n). Height and traversal visit every node with O(h) stack space. The tree uses O(n) nodes and a traversal can return O(n) tickets. To remove a node with two children, use the smallest ticket from its right branch. The map stays useful for individual lookups. The tree is for the ordered view.

## Repair step graph

[Diagram for ticket #101](repair-dependencies.svg)

Each ticket owns its plan, and the shop still looks up the ticket by its ticket ID. The graph maps permanent step IDs to names and lists of outgoing links. Each list is an insertion-ordered set. A name edit keeps the ID and links in place. Adding a step starts it with no links. Removing a step removes every link touching it. Removing a ticket drops its plan from shop lookup, and a replacement ticket starts with an empty plan. There is no second copy of the plan to keep in sync.

Edges point from prerequisite to dependent and carry no weights. Duplicates leave the graph unchanged. Missing endpoints and self-links raise an error. A ticket also refuses circular dependencies. The graph traversal still handles cycles safely, which the tests check directly. The edge count counts each directed link once. A path shows one chain of dependencies. Where two branches meet, the later step still needs all its prerequisites.

Both searches read neighbors in link insertion order.

```text
BFS(start)
    Record start as discovered with no parent and put it in the queue.
    While the queue has a step, take the front step.
    For each undiscovered neighbor, record its parent and put it in the queue.
    Return discovery order.

DFS(start)
    Mark the step visited and add it to the result.
    For each unvisited neighbor, repeat DFS on that neighbor.
    Return the accumulated order.

SHORTEST PATH(start, end)
    Run BFS to get the parents.
    If end has no entry, return no path.
    Follow the parents back from end, then reverse the list.
```

With V steps and E links, the adjacency list uses O(V + E) space. A matrix would reserve O(V²) space and scan an entire row for each visited step. Adding a step or checking, adding, or removing a raw graph link takes expected O(1) with the hash collections. Adding a ticket dependency also checks for a return path in O(V + E). Listing neighbors takes O(out-degree) to copy them. Removing a step takes expected O(V) because the graph checks every remaining neighbor set and drops the outgoing set at once.

BFS, DFS, and shortest path each take O(V + E) time in the worst case. They visit only the reachable part of the graph. The visited data, queue or recursion stack, and result each take up to O(V) space. The recursive DFS can run out of stack on a very long chain. Dense graphs increase edge work and storage. An undirected representation would store each edge at both ends and count it once.

The ticket tree gives an ID-sorted view and follows a single hierarchy. The graph adds a set of links per step and can lead to the same step through several branches. It belongs on the ticket for dependency questions. The tree remains useful for browsing the tickets in ID order.

[Benchmark runs and charts](benchmarks.md)
