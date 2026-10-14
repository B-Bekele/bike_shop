# Ticket storage and operation costs

The repair desk stores ticket references in a private array. The first size entries are active and stay in intake order. The array starts with room for two tickets, doubles when full, and retains its capacity after a removal. Keeping the array private lets the collection prevent duplicate IDs and keep the active entries together.

The ID search scans the active entries from the front. It now runs inside the collection so lookup, update, and removal can share the same search. A positive ID that is absent returns no ticket. Update returns false for an absent ID and remove returns no ticket. Invalid IDs, indexes, and status transitions are rejected.

Let n be the number of active tickets. Extra space in the table excludes the existing array and ticket objects.

| Operation | Best and worst time | Extra space | Reason |
| --- | --- | --- | --- |
| Add a new ticket | O(n) for a successful add | O(1) normally, O(n) on resize | Every existing ID is checked. When full, the array also copies its entries. |
| Access by index | O(1) | O(1) | A bounds check and one array access. |
| Find by ID | O(1) best, O(n) worst | O(1) | The first match stops the scan. A late match or miss can inspect all entries. |
| Update status by ID | O(1) best, O(n) worst | O(1) | Search first, then change the status in constant time if the next status is valid. |
| Remove by ID | O(n) for successful removal as n grows | O(1) | Entries before the match are checked, and entries after it shift left. The search and shift together touch a number of entries proportional to n. |
| List or count by status | O(n) | O(1) | The demo prints each entry in place. Each status count scans the active entries with a counter. |

Counting all four statuses still takes O(n) time because the number of statuses is fixed. A later ID index could speed up lookup and duplicate checks. The sequential array is useful now because it keeps the shop’s intake order easy to inspect.
