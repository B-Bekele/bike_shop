package bikeshop;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TicketAlgorithmsTest {
    private final RepairTicket first = ticket(107, 20);
    private final RepairTicket middle = ticket(102, 18);
    private final RepairTicket last = ticket(104, 18);
    private final RepairTicket[] intake = {first, middle, last};

    @Test
    void findsFirstIntakeTicketWithOneLinearComparison() {
        assertFound(first, 1);
    }

    @Test
    void findsMiddleIntakeTicket() {
        assertFound(middle, 2);
    }

    @Test
    void findsLastIntakeTicket() {
        assertFound(last, 3);
    }

    @Test
    void bothSearchesReportAMissingId() {
        assertNull(TicketAlgorithms.sequentialSearch(intake, 999).ticket());
        assertEquals(3, TicketAlgorithms.sequentialSearch(intake, 999).comparisons());
        assertNull(new TicketAlgorithms.IdSearchView(intake).find(999).ticket());
    }

    @Test
    void searchesHandleEmptyData() {
        RepairTicket[] empty = {};
        assertEquals(new TicketAlgorithms.SearchResult(null, 0),
                TicketAlgorithms.sequentialSearch(empty, 102));
        assertEquals(new TicketAlgorithms.SearchResult(null, 0),
                new TicketAlgorithms.IdSearchView(empty).find(102));
    }

    @Test
    void searchesHandleASingleTicket() {
        RepairTicket[] one = {middle};
        assertSame(middle, TicketAlgorithms.sequentialSearch(one, 102).ticket());
        assertEquals(new TicketAlgorithms.SearchResult(middle, 1),
                new TicketAlgorithms.IdSearchView(one).find(102));
    }

    @Test
    void preparesBinarySearchFromUnorderedIntake() {
        TicketAlgorithms.IdSearchView view = new TicketAlgorithms.IdSearchView(intake);
        assertSame(last, view.find(104).ticket());
        assertEquals(1, view.find(104).comparisons());
        assertTrue(view.preparationComparisons() > 0);
        assertArrayEquals(new RepairTicket[] {first, middle, last}, intake);
    }

    @Test
    void storedIdsAreUniqueForBothSearches() {
        TicketCollection tickets = new TicketCollection();
        tickets.add(first);

        assertThrows(IllegalArgumentException.class, () -> tickets.add(ticket(107, 19)));
        assertSame(first, TicketAlgorithms.sequentialSearch(tickets.snapshot(), 107).ticket());
        assertSame(first, new TicketAlgorithms.IdSearchView(tickets.snapshot()).find(107).ticket());
    }

    @Test
    void rejectsInvalidSearchInputs() {
        assertThrows(IllegalArgumentException.class, () -> TicketAlgorithms.sequentialSearch(null, 1));
        assertThrows(IllegalArgumentException.class, () -> new TicketAlgorithms.IdSearchView(null));
        assertThrows(IllegalArgumentException.class, () -> TicketAlgorithms.sequentialSearch(intake, 0));
        assertThrows(IllegalArgumentException.class, () -> new TicketAlgorithms.IdSearchView(intake).find(-1));
    }

    @Test
    void bothSortsOrderUnsortedTicketsAndBreakDateTiesById() {
        assertSort(new RepairTicket[] {last, first, middle},
                new RepairTicket[] {middle, last, first}, TicketAlgorithms.BY_DATE);
    }

    @Test
    void keepsSortedInputOrderedWithOneInsertionComparisonPerAddedTicket() {
        RepairTicket[] sorted = {middle, last, first};
        assertSort(sorted, sorted, TicketAlgorithms.BY_DATE);
        assertEquals(2, TicketAlgorithms.insertionSort(sorted, TicketAlgorithms.BY_DATE).comparisons());
    }

    @Test
    void sortsReverseOrderedTickets() {
        assertSort(new RepairTicket[] {first, last, middle},
                new RepairTicket[] {middle, last, first}, TicketAlgorithms.BY_DATE);
    }

    @Test
    void sortsASingleTicket() {
        RepairTicket[] one = {first};
        assertSort(one, one, TicketAlgorithms.BY_ID);
    }

    @Test
    void sortsAnEmptyArray() {
        RepairTicket[] empty = {};
        assertSort(empty, empty, TicketAlgorithms.BY_DATE);
    }

    @Test
    void keepsTheRelativeOrderOfEqualKeys() {
        Comparator<RepairTicket> dateOnly = Comparator.comparing(RepairTicket::dropOffDate);
        assertSort(new RepairTicket[] {first, last, middle},
                new RepairTicket[] {last, middle, first}, dateOnly);
    }

    @Test
    void sortingViewsPreservesIntakeAndQueuedOrder() {
        TicketCollection tickets = new TicketCollection();
        RoutineRepairQueue queue = new RoutineRepairQueue(tickets);
        for (RepairTicket ticket : intake) {
            tickets.add(ticket);
            queue.enqueue(ticket.id());
        }
        assertSort(tickets.snapshot(), new RepairTicket[] {middle, last, first}, TicketAlgorithms.BY_ID);
        assertArrayEquals(intake, tickets.snapshot());
        assertEquals(List.of(107, 102, 104), queue.waitingIds());
    }

    private void assertFound(RepairTicket ticket, int expectedLinearComparisons) {
        TicketAlgorithms.SearchResult sequential = TicketAlgorithms.sequentialSearch(intake, ticket.id());
        assertSame(ticket, sequential.ticket());
        assertEquals(expectedLinearComparisons, sequential.comparisons());
        assertSame(ticket, new TicketAlgorithms.IdSearchView(intake).find(ticket.id()).ticket());
    }

    private void assertSort(RepairTicket[] input, RepairTicket[] expected, Comparator<RepairTicket> order) {
        RepairTicket[] before = input.clone();
        RepairTicket[] insertion = TicketAlgorithms.insertionSort(input, order).tickets();
        RepairTicket[] merge = TicketAlgorithms.mergeSort(input, order).tickets();

        assertArrayEquals(expected, insertion);
        assertArrayEquals(expected, merge);
        assertArrayEquals(before, input);
        for (int i = 0; i < expected.length; i++) {
            assertSame(expected[i], insertion[i]);
            assertSame(expected[i], merge[i]);
            if (i > 0) {
                assertTrue(order.compare(insertion[i - 1], insertion[i]) <= 0);
                assertTrue(order.compare(merge[i - 1], merge[i]) <= 0);
            }
        }
    }

    private RepairTicket ticket(int id, int day) {
        return new RepairTicket(id, new Bike("B" + id, "Commuter"), "Check brakes",
                LocalDate.of(2026, 11, day), new ServiceCategory("Brakes"), false);
    }
}
