# Ticket lookup and performance plan

## Baseline

ID lookup supports FR-03. When someone calls and gives the front desk a ticket number, the app takes that positive ID and scans the ticket records in order.

The first record with a matching ID is returned. If the entire list has been checked and no ID matches, the method returns null and the console prints a message with the requested ID. The method rejects a null list or an ID below 1 with IllegalArgumentException. The list is expected to contain non-null records with unique IDs.

```text
FIND TICKET(tickets, targetId)
    IF tickets is missing OR targetId is less than 1
        REJECT the input
    FOR EACH ticket IN tickets
        IF ticket ID equals targetId
            RETURN ticket
    RETURN no match
```

## Complexity

Let n be the number of tickets and count each comparison between a ticket ID and the requested ID. A first-position match takes one comparison, so the best case for a nonempty list is O(1). A last-position match or a missing ID takes n comparisons, so the worst case is O(n).

If a successful match is equally likely to be at any position, the average is (n + 1) / 2 comparisons, which is O(n). The lookup keeps one iterator and a reference to the current ticket, so auxiliary space is O(1). The ticket list already exists before the search starts.

## Performance experiment

- **Question**. How does the number of ID comparisons grow as the shop’s ticket list gets bigger?
- **Input size**. Use n = 25, 100, 500, 1,000, and 5,000 tickets.
- **Test data**. Generate IDs 1 through n with fictional bike details. Shuffle the tickets with a Java Random seed of 223 + 10n + trial number. Use the same generated order when comparing a later algorithm.
- **Trials and measure**. Run five trials per size for each target position: first, middle (zero-based index n / 2, rounded down), last, and missing (ID n + 1). Count one comparison per ticket ID examined and reset the counter before each lookup.
- **Controls**. Use the same machine, JDK, input generation rules, and target cases for every version. Build the list before searching and keep setup and console printing out of the measurement.
- **Expected pattern**. First should stay at 1. Middle should be floor(n / 2) + 1. Last and missing should each be n.
- **Record results**. Use one row per size and target case, with five trial columns, the mean comparison count, and a notes column. These are planned measurements.
