package bikeshop;

import java.util.Comparator;

final class TicketAlgorithms {
    static final Comparator<RepairTicket> BY_ID = Comparator.comparingInt(RepairTicket::id);
    static final Comparator<RepairTicket> BY_DATE =
            Comparator.comparing(RepairTicket::dropOffDate).thenComparingInt(RepairTicket::id);

    record SearchResult(RepairTicket ticket, int comparisons) {
    }

    record SortResult(RepairTicket[] tickets, long comparisons) {
    }

    static int indexOfId(RepairTicket[] tickets, int size, int id) {
        if (id < 1) {
            throw new IllegalArgumentException("Ticket ID must be positive.");
        }
        for (int i = 0; i < size; i++) {
            if (tickets[i].id() == id) {
                return i;
            }
        }
        return -1;
    }

    static SearchResult sequentialSearch(RepairTicket[] tickets, int id) {
        requireTickets(tickets);
        int index = indexOfId(tickets, tickets.length, id);
        if (index < 0) {
            return new SearchResult(null, tickets.length);
        }
        return new SearchResult(tickets[index], index + 1);
    }

    static final class IdSearchView {
        private final RepairTicket[] sorted;
        private final long preparationComparisons;

        IdSearchView(RepairTicket[] tickets) {
            SortResult result = mergeSort(tickets, BY_ID);
            sorted = result.tickets();
            preparationComparisons = result.comparisons();
        }

        long preparationComparisons() {
            return preparationComparisons;
        }

        SearchResult find(int id) {
            if (id < 1) {
                throw new IllegalArgumentException("Ticket ID must be positive.");
            }

            int low = 0;
            int high = sorted.length - 1;
            int comparisons = 0;
            while (low <= high) {
                int middle = low + (high - low) / 2;
                int comparison = Integer.compare(sorted[middle].id(), id);
                comparisons++;
                if (comparison == 0) {
                    return new SearchResult(sorted[middle], comparisons);
                }
                if (comparison < 0) {
                    low = middle + 1;
                } else {
                    high = middle - 1;
                }
            }
            return new SearchResult(null, comparisons);
        }
    }

    static SortResult insertionSort(RepairTicket[] tickets, Comparator<RepairTicket> order) {
        requireTickets(tickets);
        RepairTicket[] sorted = tickets.clone();
        long comparisons = 0;
        for (int i = 1; i < sorted.length; i++) {
            RepairTicket ticket = sorted[i];
            int j = i - 1;
            while (j >= 0) {
                comparisons++;
                if (order.compare(sorted[j], ticket) <= 0) {
                    break;
                }
                sorted[j + 1] = sorted[j];
                j--;
            }
            sorted[j + 1] = ticket;
        }
        return new SortResult(sorted, comparisons);
    }

    static SortResult mergeSort(RepairTicket[] tickets, Comparator<RepairTicket> order) {
        requireTickets(tickets);
        RepairTicket[] sorted = tickets.clone();
        RepairTicket[] buffer = new RepairTicket[sorted.length];
        long comparisons = mergeSort(sorted, buffer, 0, sorted.length, order);
        return new SortResult(sorted, comparisons);
    }

    private static long mergeSort(RepairTicket[] sorted, RepairTicket[] buffer,
            int begin, int end, Comparator<RepairTicket> order) {
        if (end - begin < 2) {
            return 0;
        }
        int middle = begin + (end - begin) / 2;
        long comparisons = mergeSort(sorted, buffer, begin, middle, order)
                + mergeSort(sorted, buffer, middle, end, order);

        int left = begin;
        int right = middle;
        int output = begin;
        while (left < middle && right < end) {
            comparisons++;
            if (order.compare(sorted[left], sorted[right]) <= 0) {
                buffer[output++] = sorted[left++];
            } else {
                buffer[output++] = sorted[right++];
            }
        }
        while (left < middle) {
            buffer[output++] = sorted[left++];
        }
        while (right < end) {
            buffer[output++] = sorted[right++];
        }
        System.arraycopy(buffer, begin, sorted, begin, end - begin);
        return comparisons;
    }

    private static void requireTickets(RepairTicket[] tickets) {
        if (tickets == null) {
            throw new IllegalArgumentException("Ticket data is required.");
        }
    }
}
