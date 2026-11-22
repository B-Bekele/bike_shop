package bikeshop;

import java.time.LocalDate;

public class TicketTreePerformance {
    public static void main(String[] args) {
        System.out.println("size insertion_order height search target found comparisons");
        for (int size : new int[] {25, 100, 250, 500, 1000}) {
            RepairTicket[] tickets = sampleTickets(size);
            TicketTree ascending = new TicketTree();
            TicketTree descending = new TicketTree();
            TicketTree balanced = new TicketTree();

            for (int i = 0; i < size; i++) {
                ascending.insert(tickets[i]);
                descending.insert(tickets[size - 1 - i]);
            }
            insertMedians(balanced, tickets, 0, size);

            compareSearches(ascending, "ascending", tickets);
            compareSearches(descending, "descending", tickets);
            compareSearches(balanced, "balanced", tickets);
        }
    }

    private static RepairTicket[] sampleTickets(int size) {
        RepairTicket[] tickets = new RepairTicket[size];
        ServiceCategory category = new ServiceCategory("Brakes");
        LocalDate date = LocalDate.of(2026, 11, 22);
        for (int i = 0; i < size; i++) {
            int id = 2 * (i + 1);
            tickets[i] = new RepairTicket(id, new Bike("B" + id, "Sample bike"),
                    "Adjust brake", date, category, false);
        }
        return tickets;
    }

    private static void insertMedians(TicketTree tree, RepairTicket[] tickets, int start, int end) {
        if (start >= end) {
            return;
        }

        int middle = start + (end - start) / 2;
        tree.insert(tickets[middle]);
        insertMedians(tree, tickets, start, middle);
        insertMedians(tree, tickets, middle + 1, end);
    }

    private static void compareSearches(TicketTree tree, String order, RepairTicket[] tickets) {
        int size = tickets.length;
        int height = tree.height();
        String[] conditions = {"lowest", "middle", "highest", "missing"};
        int[] targets = {tickets[0].id(), tickets[size / 2].id(), tickets[size - 1].id(),
                tickets[size / 2].id() - 1};

        for (int i = 0; i < targets.length; i++) {
            TicketTree.SearchResult result = tree.search(targets[i]);
            boolean found = result.ticket() != null;
            if (found != (i < 3) || result.comparisons() > height) {
                throw new IllegalStateException("Unexpected tree search result.");
            }
            System.out.printf("%d %s %d %s %d %b %d%n",
                    size, order, height, conditions[i], targets[i], found, result.comparisons());
        }
    }
}
