package bikeshop;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TicketIndexTest {
    private final TicketCollection tickets = new TicketCollection();

    @Test
    void startsWithAnEmptyIndex() {
        assertTrue(tickets.isEmpty());
        assertEquals(0, tickets.size());
        assertFalse(tickets.containsId(101));
        assertNull(tickets.findById(101));
    }

    @Test
    void indexesTheFirstTicketAsTheSameObject() {
        RepairTicket ticket = addTicket(101);

        assertFalse(tickets.isEmpty());
        assertEquals(1, tickets.size());
        assertTrue(tickets.containsId(101));
        assertSame(ticket, tickets.findById(101));
        assertSame(ticket, tickets.get(0));
    }

    @Test
    void indexesSeveralTicketsWithoutReorderingIntake() {
        RepairTicket first = addTicket(103);
        RepairTicket second = addTicket(101);
        RepairTicket third = addTicket(102);

        assertEquals(3, tickets.size());
        assertSame(first, tickets.get(0));
        assertSame(second, tickets.get(1));
        assertSame(third, tickets.get(2));
        assertSame(second, tickets.findById(101));
    }

    @Test
    void bothLookupsReturnNoMatchForAMissingId() {
        addTicket(101);
        addTicket(102);

        assertNull(tickets.findById(999));
        assertNull(tickets.findByIdSequential(999));
        assertFalse(tickets.containsId(999));
    }

    @Test
    void rejectsDuplicateIdWithoutReplacingEitherEntry() {
        RepairTicket original = addTicket(101);

        assertThrows(IllegalArgumentException.class, () -> addTicket(101));
        assertEquals(1, tickets.size());
        assertSame(original, tickets.findById(101));
        assertSame(original, tickets.findByIdSequential(101));
    }

    @Test
    void bothLookupsSeeTheStatusUpdateOnTheSameTicket() {
        RepairTicket original = addTicket(101);

        assertTrue(tickets.updateStatus(101, TicketStatus.IN_PROGRESS));
        assertSame(original, tickets.findById(101));
        assertSame(original, tickets.findByIdSequential(101));
        assertEquals(TicketStatus.IN_PROGRESS, tickets.get(0).status());
        assertEquals(1, tickets.size());
    }

    @Test
    void invalidStatusUpdateLeavesTheTicketIndexedAndUnchanged() {
        RepairTicket original = addTicket(101);

        assertThrows(IllegalArgumentException.class,
                () -> tickets.updateStatus(101, TicketStatus.PICKED_UP));
        assertSame(original, tickets.findById(101));
        assertEquals(TicketStatus.WAITING, tickets.get(0).status());
    }

    @Test
    void removalUnindexesTheTicketAndClosesTheIntakeGap() {
        RepairTicket first = addTicket(101);
        RepairTicket removed = addTicket(102);
        RepairTicket last = addTicket(103);

        assertSame(removed, tickets.remove(102));
        assertNull(tickets.findById(102));
        assertNull(tickets.findByIdSequential(102));
        assertFalse(tickets.containsId(102));
        assertEquals(2, tickets.size());
        assertSame(first, tickets.get(0));
        assertSame(last, tickets.get(1));
        assertSame(last, tickets.findById(103));
    }

    @Test
    void removingOrUpdatingAnUnknownIdLeavesOtherTicketsAlone() {
        RepairTicket original = addTicket(101);

        assertNull(tickets.remove(999));
        assertFalse(tickets.updateStatus(999, TicketStatus.IN_PROGRESS));
        assertEquals(1, tickets.size());
        assertSame(original, tickets.findById(101));
    }

    @Test
    void canReuseAnIdAfterTheOnlyEntryIsRemoved() {
        RepairTicket old = addTicket(101);
        assertSame(old, tickets.remove(101));
        assertTrue(tickets.isEmpty());
        assertEquals(0, tickets.size());

        RepairTicket replacement = addTicket(101);
        assertSame(replacement, tickets.findById(101));
        assertSame(replacement, tickets.get(0));
        assertFalse(old == replacement);
    }

    @Test
    void rejectsInvalidIdsAndNullTickets() {
        addTicket(101);

        assertThrows(IllegalArgumentException.class, () -> tickets.findById(0));
        assertThrows(IllegalArgumentException.class, () -> tickets.containsId(-1));
        assertThrows(IllegalArgumentException.class, () -> tickets.remove(0));
        assertThrows(IllegalArgumentException.class, () -> tickets.add(null));
        assertEquals(1, tickets.size());
    }

    @Test
    void retrievesCollidingBucketKeysIndependently() {
        // With 16 buckets, IDs 1 and 17 start in the same bucket.
        RepairTicket first = addTicket(1);
        RepairTicket second = addTicket(17);

        assertSame(first, tickets.findById(1));
        assertSame(second, tickets.findById(17));
        tickets.remove(1);
        assertNull(tickets.findById(1));
        assertSame(second, tickets.findById(17));
    }

    @Test
    void preservesEveryIndexEntryWhenTheMapGrows() {
        for (int i = 0; i < 128; i++) {
            addTicket(16 * i + 1);
        }
        for (int i = 0; i < 128; i++) {
            assertSame(tickets.get(i), tickets.findById(16 * i + 1));
        }
        assertEquals(128, tickets.size());
    }

    @Test
    void startingAQueuedTicketUpdatesTheIndexedTicket() {
        RepairTicket ticket = addTicket(101);
        RoutineRepairQueue queue = new RoutineRepairQueue(tickets);
        queue.enqueue(101);

        assertSame(ticket, queue.startNext());
        assertEquals(TicketStatus.IN_PROGRESS, tickets.findById(101).status());
        assertSame(ticket, tickets.get(0));
    }

    private RepairTicket addTicket(int id) {
        RepairTicket ticket = new RepairTicket(id, new Bike("B" + id, "Commuter"),
                "Adjust brake", LocalDate.of(2026, 11, 21), new ServiceCategory("Brakes"), false);
        tickets.add(ticket);
        return ticket;
    }
}
