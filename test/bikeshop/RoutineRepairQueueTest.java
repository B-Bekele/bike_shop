package bikeshop;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RoutineRepairQueueTest {
    private final TicketCollection tickets = new TicketCollection();
    private final RoutineRepairQueue queue = new RoutineRepairQueue(tickets);

    @Test
    void startsEmpty() {
        assertTrue(queue.isEmpty());
        assertEquals(0, queue.size());
        assertEquals(List.of(), queue.waitingIds());
    }

    @Test
    void handlesEmptyInspectionAndProcessing() {
        assertNull(queue.peek());
        assertNull(queue.startNext());
        assertTrue(queue.isEmpty());
    }

    @Test
    void acceptsOneWaitingRoutineTicket() {
        RepairTicket ticket = addTicket(101, false);

        queue.enqueue(101);

        assertFalse(queue.isEmpty());
        assertEquals(1, queue.size());
        assertSame(ticket, queue.peek());
        assertEquals(TicketStatus.WAITING, ticket.status());
    }

    @Test
    void listsWaitingIdsWithoutChangingTheQueue() {
        for (int id : new int[] {103, 101, 102}) {
            addTicket(id, false);
            queue.enqueue(id);
        }
        List<Integer> display = queue.waitingIds();
        assertEquals(List.of(103, 101, 102), display);
        display.clear();

        assertEquals(List.of(103, 101, 102), queue.waitingIds());
        assertEquals(3, queue.size());
    }

    @Test
    void peeksAtTheOldestTicketWithoutRemovingIt() {
        RepairTicket first = addTicket(103, false);
        addTicket(101, false);
        queue.enqueue(103);
        queue.enqueue(101);

        assertSame(first, queue.peek());
        assertSame(first, queue.peek());
        assertEquals(2, queue.size());
    }

    @Test
    void processesFourDistinctTicketsInArrivalOrder() {
        int[] ids = {103, 101, 107, 104};
        for (int id : ids) {
            addTicket(id, false);
            queue.enqueue(id);
        }

        for (int i = 0; i < ids.length; i++) {
            assertEquals(ids[i], queue.startNext().id());
            assertEquals(ids.length - i - 1, queue.size());
        }
        assertTrue(queue.isEmpty());
        assertNull(queue.peek());
    }

    @Test
    void acceptsANewTicketAfterDrainingTheQueue() {
        addTicket(101, false);
        queue.enqueue(101);
        queue.startNext();
        RepairTicket next = addTicket(102, false);

        queue.enqueue(102);

        assertSame(next, queue.peek());
        assertSame(next, queue.startNext());
        assertTrue(queue.isEmpty());
    }

    @Test
    void rejectsDuplicateWaitingIds() {
        addTicket(101, false);
        queue.enqueue(101);

        assertThrows(IllegalArgumentException.class, () -> queue.enqueue(101));
        assertEquals(List.of(101), queue.waitingIds());
    }

    @Test
    void rejectsMissingAndInvalidIds() {
        assertThrows(IllegalArgumentException.class, () -> queue.enqueue(999));
        assertThrows(IllegalArgumentException.class, () -> queue.enqueue(0));
        assertTrue(queue.isEmpty());
    }

    @Test
    void rejectsUrgentTickets() {
        addTicket(101, true);

        assertThrows(IllegalArgumentException.class, () -> queue.enqueue(101));
        assertTrue(queue.isEmpty());
    }

    @Test
    void rejectsTicketsAlreadyInProgress() {
        addTicket(101, false);
        tickets.updateStatus(101, TicketStatus.IN_PROGRESS);

        assertThrows(IllegalArgumentException.class, () -> queue.enqueue(101));
        assertTrue(queue.isEmpty());
    }

    @Test
    void changesTheTicketInTheMainCollection() {
        RepairTicket ticket = addTicket(101, false);
        queue.enqueue(101);

        assertSame(ticket, queue.startNext());
        assertSame(ticket, tickets.findById(101));
        assertEquals(TicketStatus.IN_PROGRESS, tickets.findById(101).status());
        assertEquals(1, tickets.size());
    }

    @Test
    void skipsRemovedOrAlreadyStartedTickets() {
        RepairTicket removed = addTicket(101, false);
        addTicket(102, false);
        RepairTicket waiting = addTicket(103, false);
        for (int id : new int[] {101, 102, 103}) {
            queue.enqueue(id);
        }
        tickets.remove(101);
        RepairTicket replacement = addTicket(101, false);
        tickets.updateStatus(102, TicketStatus.IN_PROGRESS);

        assertSame(waiting, queue.startNext());
        assertEquals(TicketStatus.WAITING, removed.status());
        assertEquals(TicketStatus.WAITING, replacement.status());
        assertTrue(queue.isEmpty());
    }

    private RepairTicket addTicket(int id, boolean urgent) {
        RepairTicket ticket = new RepairTicket(id, new Bike("B" + id, "Commuter"),
                "Adjust brake", LocalDate.of(2026, 10, 18), new ServiceCategory("Brakes"), urgent);
        tickets.add(ticket);
        return ticket;
    }
}
