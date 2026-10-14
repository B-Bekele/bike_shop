package bikeshop;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.IntStream;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TicketCollectionTest {
    @Test
    void addsToEmptyCollection() {
        TicketCollection tickets = new TicketCollection();
        RepairTicket first = ticket(101);
        tickets.add(first);

        assertEquals(1, tickets.size());
        assertSame(first, tickets.get(0));
        assertSame(first, tickets.findById(101));
    }

    @Test
    void keepsIntakeOrderAcrossResizes() {
        TicketCollection tickets = new TicketCollection();
        for (int id : List.of(103, 101, 105, 102, 104)) {
            tickets.add(ticket(id));
        }

        assertEquals(List.of(103, 101, 105, 102, 104), ids(tickets));
        assertEquals(102, tickets.findById(102).id());
    }

    @Test
    void rejectsDuplicateIdWithoutChangingTheOriginal() {
        TicketCollection tickets = threeTickets();
        RepairTicket original = tickets.findById(102);

        assertThrows(IllegalArgumentException.class, () -> tickets.add(ticket(102)));
        assertEquals(List.of(101, 102, 103), ids(tickets));
        assertSame(original, tickets.findById(102));
    }

    @Test
    void updatesOneTicketAndReportsMissingId() {
        TicketCollection tickets = threeTickets();

        assertTrue(tickets.updateStatus(102, TicketStatus.IN_PROGRESS));
        assertFalse(tickets.updateStatus(999, TicketStatus.IN_PROGRESS));
        assertEquals(TicketStatus.IN_PROGRESS, tickets.findById(102).status());
        assertEquals(TicketStatus.WAITING, tickets.findById(101).status());
        assertEquals(List.of(101, 102, 103), ids(tickets));
    }

    @Test
    void rejectsInvalidUpdateWithoutChangingStatus() {
        TicketCollection tickets = threeTickets();

        assertThrows(IllegalArgumentException.class,
                () -> tickets.updateStatus(101, TicketStatus.READY_FOR_PICKUP));
        assertThrows(IllegalArgumentException.class, () -> tickets.updateStatus(101, null));
        assertEquals(TicketStatus.WAITING, tickets.findById(101).status());
    }

    @Test
    void removesFirstTicketAndKeepsRemainingOrder() {
        TicketCollection tickets = threeTickets();
        RepairTicket first = tickets.get(0);

        assertSame(first, tickets.remove(101));
        assertEquals(2, tickets.size());
        assertEquals(List.of(102, 103), ids(tickets));
        assertNull(tickets.findById(101));
    }

    @Test
    void removesMiddleTicketAndKeepsRemainingOrder() {
        TicketCollection tickets = threeTickets();
        RepairTicket middle = tickets.get(1);

        assertSame(middle, tickets.remove(102));
        assertEquals(2, tickets.size());
        assertEquals(List.of(101, 103), ids(tickets));
        assertNull(tickets.findById(102));
    }

    @Test
    void removesLastTicketAndKeepsRemainingOrder() {
        TicketCollection tickets = threeTickets();
        RepairTicket last = tickets.get(2);

        assertSame(last, tickets.remove(103));
        assertEquals(2, tickets.size());
        assertEquals(List.of(101, 102), ids(tickets));
        assertNull(tickets.findById(103));
    }

    @Test
    void handlesEmptyCollectionsAndCanAddAfterRemovingOnlyTicket() {
        TicketCollection tickets = new TicketCollection();
        assertNull(tickets.findById(101));
        assertNull(tickets.remove(101));
        assertEquals(0, tickets.countByStatus(TicketStatus.WAITING));

        tickets.add(ticket(101));
        tickets.remove(101);
        assertEquals(0, tickets.size());
        assertNull(tickets.findById(101));

        tickets.add(ticket(102));
        assertEquals(List.of(102), ids(tickets));
    }

    @Test
    void rejectsInvalidIndexesAndIdsAndKeepsTickets() {
        TicketCollection tickets = threeTickets();

        assertThrows(IndexOutOfBoundsException.class, () -> tickets.get(-1));
        assertThrows(IndexOutOfBoundsException.class, () -> tickets.get(tickets.size()));
        assertThrows(IllegalArgumentException.class, () -> tickets.remove(0));
        assertNull(tickets.remove(999));
        assertEquals(List.of(101, 102, 103), ids(tickets));
    }

    @Test
    void countsOnlyTicketsWithTheRequestedStatus() {
        TicketCollection tickets = threeTickets();
        tickets.updateStatus(101, TicketStatus.IN_PROGRESS);
        tickets.updateStatus(102, TicketStatus.IN_PROGRESS);
        tickets.updateStatus(102, TicketStatus.READY_FOR_PICKUP);
        tickets.remove(103);

        assertEquals(0, tickets.countByStatus(TicketStatus.WAITING));
        assertEquals(1, tickets.countByStatus(TicketStatus.IN_PROGRESS));
        assertEquals(1, tickets.countByStatus(TicketStatus.READY_FOR_PICKUP));
        assertEquals(0, tickets.countByStatus(TicketStatus.PICKED_UP));
    }

    private TicketCollection threeTickets() {
        TicketCollection tickets = new TicketCollection();
        tickets.add(ticket(101));
        tickets.add(ticket(102));
        tickets.add(ticket(103));
        return tickets;
    }

    private RepairTicket ticket(int id) {
        return new RepairTicket(id, new Bike("B17", "Blue commuter"), "Check bike",
                LocalDate.of(2026, 10, 14), new ServiceCategory("General"), false);
    }

    private List<Integer> ids(TicketCollection tickets) {
        return IntStream.range(0, tickets.size()).mapToObj(i -> tickets.get(i).id()).toList();
    }
}
