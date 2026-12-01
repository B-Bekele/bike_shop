package bikeshop;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.Test;

import static bikeshop.PriorityEntry.Urgency.SAFETY_CRITICAL;
import static bikeshop.PriorityEntry.Urgency.SAME_DAY;
import static bikeshop.PriorityEntry.Urgency.TIME_SENSITIVE;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RepairPriorityTest {
    private static final LocalDate DATE = LocalDate.of(2026, 12, 1);
    private final RepairPriorityHeap heap = new RepairPriorityHeap(PriorityEntry.ORDER);
    private final TicketCollection tickets = new TicketCollection();
    private final RepairScheduler scheduler = new RepairScheduler(tickets);

    @Test
    void emptyHeapHasNoRoot() {
        assertTrue(heap.isEmpty());
        assertNull(heap.peek());
        assertNull(heap.poll());
        assertEquals(0, heap.size());
    }

    @Test
    void firstEntryBecomesTheRootAndPeekKeepsItThere() {
        PriorityEntry first = entry(201, SAME_DAY, 0, 0);
        heap.offer(first);

        assertSame(first, heap.peek());
        assertSame(first, heap.peek());
        assertEquals(1, heap.size());
        assertSame(first, heap.poll());
        assertTrue(heap.isEmpty());
        assertHeapOrder();
    }

    @Test
    void sevenTicketsLeaveByUrgencyThenDateThenArrival() {
        addToHeap(entry(201, TIME_SENSITIVE, 0, 0));
        addToHeap(entry(202, SAME_DAY, 1, 1));
        addToHeap(entry(203, SAFETY_CRITICAL, 3, 2));
        addToHeap(entry(204, SAFETY_CRITICAL, 1, 3));
        addToHeap(entry(205, SAME_DAY, 1, 4));
        addToHeap(entry(206, TIME_SENSITIVE, 1, 5));
        addToHeap(entry(207, SAFETY_CRITICAL, 1, 6));

        assertEquals(List.of(204, 207, 203, 202, 205, 201, 206), drainIds());
    }

    @Test
    void ascendingPriorityMovesNewEntriesTowardTheRoot() {
        for (int i = 0; i < 6; i++) {
            PriorityEntry next = entry(201 + i, SAME_DAY, 6 - i, i);
            addToHeap(next);
            assertSame(next, heap.peek());
        }
        assertEquals(List.of(206, 205, 204, 203, 202, 201), drainIds());
    }

    @Test
    void descendingPriorityKeepsTheFirstItemAtTheRoot() {
        for (int i = 0; i < 6; i++) {
            addToHeap(entry(201 + i, SAME_DAY, i, i));
            assertEquals(201, heap.peek().ticket().id());
        }
        assertEquals(List.of(201, 202, 203, 204, 205, 206), drainIds());
    }

    @Test
    void mixedPrioritiesSurviveMultipleResizes() {
        int[] dates = {4, 1, 8, 6, 3, 2, 11, 5, 10, 7, 0, 9};
        for (int id = 0; id < dates.length; id++) {
            addToHeap(entry(201 + id, SAME_DAY, dates[id], id));
            assertEquals(id + 1, heap.size());
        }
        assertEquals(List.of(211, 202, 206, 205, 201, 208, 204, 210, 203, 212, 209, 207),
                drainIds());
    }

    @Test
    void arbitraryRemovalKeepsTheOtherEntriesOrdered() {
        for (int day : new int[] {0, 2, 1, 5, 4, 3}) {
            addToHeap(entry(201 + day, SAME_DAY, day, day));
        }

        assertEquals(205, heap.remove(205).ticket().id());
        assertNull(heap.remove(999));
        assertNull(heap.find(205));
        assertHeapOrder();
        assertEquals(List.of(201, 202, 203, 204, 206), drainIds());
    }

    @Test
    void rejectsNullEntriesAndInvalidIds() {
        assertThrows(IllegalArgumentException.class, () -> heap.offer(null));
        assertThrows(IllegalArgumentException.class, () -> heap.remove(0));
        assertTrue(heap.isEmpty());
    }

    @Test
    void urgentWorkGoesAheadOfAnOlderRoutineTicket() {
        addShopTicket(101, false);
        addShopTicket(201, true);
        scheduler.submitRoutine(101);
        scheduler.submitUrgent(201, TIME_SENSITIVE, DATE);

        assertEquals(201, scheduler.peekNext().id());
        assertEquals(201, scheduler.startNext().id());
        assertEquals(101, scheduler.peekNext().id());
        assertEquals(101, scheduler.startNext().id());
        assertNull(scheduler.peekNext());
        assertNull(scheduler.startNext());
    }

    @Test
    void raisingUrgencyRestoresOrder() {
        submit(201, SAME_DAY, 0);
        submit(202, TIME_SENSITIVE, 1);
        submit(203, TIME_SENSITIVE, 2);

        assertTrue(scheduler.changePriority(203, SAFETY_CRITICAL, DATE));
        assertSchedulerOrder();
        assertEquals(203, scheduler.peekNext().id());
        assertEquals(203, scheduler.startNext().id());
        assertEquals(201, scheduler.peekNext().id());
    }

    @Test
    void changedPriorityKeepsOriginalArrivalForATie() {
        submit(201, TIME_SENSITIVE, 0);
        submit(202, SAME_DAY, 0);

        assertTrue(scheduler.changePriority(201, SAME_DAY, DATE));
        assertSchedulerOrder();
        assertEquals(201, scheduler.startNext().id());
        assertEquals(202, scheduler.startNext().id());
    }

    @Test
    void badPriorityChangeLeavesTheOriginalEntry() {
        submit(201, SAME_DAY, 0);

        assertThrows(IllegalArgumentException.class, () -> scheduler.changePriority(201, null, DATE));
        assertFalse(scheduler.changePriority(999, SAME_DAY, DATE));
        assertEquals(1, scheduler.pendingUrgent().size());
        assertEquals(SAME_DAY, scheduler.pendingUrgent().get(0).urgency());
        assertEquals(201, scheduler.peekNext().id());
    }

    @Test
    void cancellingDropsTheEntryButKeepsTheTicketWaiting() {
        RepairTicket cancelled = submit(201, SAFETY_CRITICAL, 0);
        submit(202, SAME_DAY, 0);

        assertTrue(scheduler.cancelUrgent(201));
        assertFalse(scheduler.cancelUrgent(201));
        assertEquals(1, scheduler.pendingUrgent().size());
        assertSame(cancelled, tickets.findById(201));
        assertEquals(TicketStatus.WAITING, cancelled.status());
        assertEquals(202, scheduler.peekNext().id());
    }

    @Test
    void rejectsDuplicateAndIneligibleSubmissions() {
        submit(201, SAME_DAY, 0);
        addShopTicket(101, false);
        addShopTicket(202, true);
        tickets.updateStatus(202, TicketStatus.IN_PROGRESS);

        assertThrows(IllegalArgumentException.class, () -> scheduler.submitUrgent(201, SAME_DAY, DATE));
        assertThrows(IllegalArgumentException.class, () -> scheduler.submitUrgent(101, SAME_DAY, DATE));
        assertThrows(IllegalArgumentException.class, () -> scheduler.submitUrgent(202, SAME_DAY, DATE));
        assertThrows(IllegalArgumentException.class, () -> scheduler.submitUrgent(999, SAME_DAY, DATE));
        assertEquals(1, scheduler.pendingUrgent().size());
    }

    @Test
    void processingUpdatesTheSharedTicketInTheShopIndex() {
        RepairTicket ticket = submit(201, SAME_DAY, 0);

        assertSame(ticket, scheduler.startNext());
        assertEquals(TicketStatus.IN_PROGRESS, ticket.status());
        assertSame(ticket, tickets.findById(201));
        assertTrue(scheduler.pendingUrgent().isEmpty());
    }

    @Test
    void removedOrReplacedTicketsAreSkippedByTheScheduler() {
        RepairTicket old = submit(201, SAFETY_CRITICAL, 0);
        submit(202, SAME_DAY, 0);
        tickets.remove(201);
        RepairTicket replacement = addShopTicket(201, true);

        assertEquals(1, scheduler.pendingUrgent().size());
        assertEquals(202, scheduler.startNext().id());
        assertNull(scheduler.startNext());
        assertEquals(TicketStatus.WAITING, old.status());
        assertEquals(TicketStatus.WAITING, replacement.status());
    }

    @Test
    void peekingSkipsAStaleRoutineTicketBeforeFallback() {
        addShopTicket(101, false);
        addShopTicket(102, false);
        scheduler.submitRoutine(101);
        scheduler.submitRoutine(102);
        tickets.remove(101);

        assertEquals(102, scheduler.peekNext().id());
        assertEquals(102, scheduler.startNext().id());
        assertNull(scheduler.peekNext());
    }

    private void addToHeap(PriorityEntry entry) {
        heap.offer(entry);
        assertHeapOrder();
    }

    private List<Integer> drainIds() {
        List<Integer> ids = new ArrayList<>();
        while (!heap.isEmpty()) {
            int before = heap.size();
            ids.add(heap.poll().ticket().id());
            assertEquals(before - 1, heap.size());
            assertHeapOrder();
        }
        return ids;
    }

    private void assertHeapOrder() {
        assertParents(Arrays.asList(heap.entries()));
    }

    private void assertSchedulerOrder() {
        assertParents(scheduler.pendingUrgent());
    }

    private void assertParents(List<PriorityEntry> entries) {
        for (int child = 1; child < entries.size(); child++) {
            int parent = (child - 1) / 2;
            assertTrue(PriorityEntry.ORDER.compare(entries.get(parent), entries.get(child)) >= 0);
        }
    }

    private RepairTicket submit(int id, PriorityEntry.Urgency urgency, int day) {
        RepairTicket ticket = addShopTicket(id, true);
        scheduler.submitUrgent(id, urgency, DATE.plusDays(day));
        return ticket;
    }

    private RepairTicket addShopTicket(int id, boolean urgent) {
        RepairTicket ticket = ticket(id, urgent);
        tickets.add(ticket);
        return ticket;
    }

    private PriorityEntry entry(int id, PriorityEntry.Urgency urgency, int day, long sequence) {
        return new PriorityEntry(ticket(id, true), urgency, DATE.plusDays(day), sequence);
    }

    private RepairTicket ticket(int id, boolean urgent) {
        return new RepairTicket(id, new Bike("B" + id, "Commuter"), "Check repair",
                DATE, new ServiceCategory("General"), urgent);
    }
}
