package bikeshop;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;
import java.util.Locale;
import java.util.Random;

public class TicketPerformance {
    public static void main(String[] args) {
        System.out.println("kind size condition trial algorithm_a algorithm_b id_sort_preparation");
        for (int size : new int[] {25, 100, 500, 1000, 5000}) {
            for (int trial = 1; trial <= 3; trial++) {
                RepairTicket[] shuffled = makeTickets(size, trial);
                compareSearches(shuffled, trial);

                compareSorts(shuffled, "shuffled", trial);
                RepairTicket[] sorted = shuffled.clone();
                Arrays.sort(sorted, TicketAlgorithms.BY_DATE);
                compareSorts(sorted, "sorted", trial);
                RepairTicket[] reversed = sorted.clone();
                Collections.reverse(Arrays.asList(reversed));
                compareSorts(reversed, "reversed", trial);
            }
        }
    }

    private static RepairTicket[] makeTickets(int size, int trial) {
        RepairTicket[] tickets = new RepairTicket[size];
        LocalDate firstDate = LocalDate.of(2026, 11, 19);
        ServiceCategory category = new ServiceCategory("Brakes");
        for (int i = 0; i < size; i++) {
            int id = i + 1;
            tickets[i] = new RepairTicket(id, new Bike("B" + id, "Sample bike"),
                    "Adjust brake", firstDate.plusDays(i % 7), category, false);
        }
        Collections.shuffle(Arrays.asList(tickets), new Random(223L + 10L * size + trial));
        return tickets;
    }

    private static void compareSearches(RepairTicket[] tickets, int trial) {
        TicketAlgorithms.IdSearchView sorted = new TicketAlgorithms.IdSearchView(tickets);
        int size = tickets.length;
        String[] conditions = {"first", "middle", "last", "missing"};
        int[] targets = {tickets[0].id(), tickets[size / 2].id(), tickets[size - 1].id(), size + 1};

        for (int i = 0; i < targets.length; i++) {
            TicketAlgorithms.SearchResult sequential = TicketAlgorithms.sequentialSearch(tickets, targets[i]);
            TicketAlgorithms.SearchResult binary = sorted.find(targets[i]);
            if (sequential.ticket() != binary.ticket()) {
                throw new IllegalStateException("Search results disagree.");
            }
            printRow("search", size, conditions[i], trial,
                    sequential.comparisons(), binary.comparisons(), sorted.preparationComparisons());
        }
    }

    private static void compareSorts(RepairTicket[] tickets, String condition, int trial) {
        TicketAlgorithms.SortResult insertion = TicketAlgorithms.insertionSort(tickets, TicketAlgorithms.BY_DATE);
        TicketAlgorithms.SortResult merge = TicketAlgorithms.mergeSort(tickets, TicketAlgorithms.BY_DATE);
        if (!Arrays.equals(insertion.tickets(), merge.tickets())) {
            throw new IllegalStateException("Sort results disagree.");
        }
        printRow("sort", tickets.length, condition, trial, insertion.comparisons(), merge.comparisons(), 0);
    }

    private static void printRow(String kind, int size, String condition, int trial,
            long first, long second, long preparation) {
        System.out.printf(Locale.ROOT, "%s %d %s %d %d %d %d%n",
                kind, size, condition, trial, first, second, preparation);
    }
}
