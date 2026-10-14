package bikeshop;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RepairTicketTest {
    private final Bike bike = new Bike(" b17 ", "Blue commuter");
    private final ServiceCategory brakes = new ServiceCategory(" Brakes ");
    private final LocalDate date = LocalDate.of(2026, 10, 14);

    @Test
    void createsTicketWithValidDetailsAndWaitingStatus() {
        RepairTicket ticket = new RepairTicket(101, bike, " Adjust brake ", date, brakes, true);

        assertEquals(101, ticket.id());
        assertSame(bike, ticket.bike());
        assertEquals("Adjust brake", ticket.issue());
        assertEquals(date, ticket.dropOffDate());
        assertSame(brakes, ticket.category());
        assertTrue(ticket.urgent());
        assertEquals(TicketStatus.WAITING, ticket.status());
    }

    @Test
    void bikeTagsIdentifyTheSameBikeAcrossRepairs() {
        Bike sameBike = new Bike("B17", "Updated description");

        assertEquals("B17", bike.tag());
        assertEquals("Blue commuter", bike.description());
        assertEquals(bike, sameBike);
        assertEquals(bike.hashCode(), sameBike.hashCode());
    }

    @Test
    void rejectsBlankBikeDetailsAndCategoryNames() {
        assertThrows(IllegalArgumentException.class, () -> new Bike(" ", "Bike"));
        assertThrows(IllegalArgumentException.class, () -> new Bike("B17", " "));
        assertThrows(IllegalArgumentException.class, () -> new ServiceCategory(" "));
    }

    @Test
    void rejectsInvalidTicketDetails() {
        assertThrows(IllegalArgumentException.class,
                () -> new RepairTicket(0, bike, "Brakes", date, brakes, false));
        assertThrows(IllegalArgumentException.class,
                () -> new RepairTicket(101, bike, " ", date, brakes, false));
        assertThrows(IllegalArgumentException.class,
                () -> new RepairTicket(101, bike, "Brakes", null, brakes, false));
    }

    @Test
    void comparesCategoriesByNameRegardlessOfCase() {
        ServiceCategory sameCategory = new ServiceCategory("brakes");

        assertEquals("Brakes", brakes.name());
        assertEquals(brakes, sameCategory);
        assertEquals(brakes.hashCode(), sameCategory.hashCode());
    }

    @Test
    void advancesThroughEveryStatus() {
        RepairTicket ticket = new RepairTicket(101, bike, "Adjust brake", date, brakes, false);

        ticket.advanceTo(TicketStatus.IN_PROGRESS);
        assertEquals(TicketStatus.IN_PROGRESS, ticket.status());
        ticket.advanceTo(TicketStatus.READY_FOR_PICKUP);
        assertEquals(TicketStatus.READY_FOR_PICKUP, ticket.status());
        ticket.advanceTo(TicketStatus.PICKED_UP);
        assertEquals(TicketStatus.PICKED_UP, ticket.status());
    }

    @Test
    void rejectsSkippedAndBackwardStatusChanges() {
        RepairTicket ticket = new RepairTicket(101, bike, "Adjust brake", date, brakes, false);

        assertThrows(IllegalArgumentException.class, () -> ticket.advanceTo(TicketStatus.READY_FOR_PICKUP));
        assertEquals(TicketStatus.WAITING, ticket.status());
        ticket.advanceTo(TicketStatus.IN_PROGRESS);
        assertThrows(IllegalArgumentException.class, () -> ticket.advanceTo(TicketStatus.WAITING));
        assertEquals(TicketStatus.IN_PROGRESS, ticket.status());
    }

    @Test
    void distinguishesSeparateTicketsForTheSameBike() {
        RepairTicket first = new RepairTicket(101, bike, "Adjust brake", date, brakes, false);
        RepairTicket later = new RepairTicket(102, bike, "Replace pads", date.plusDays(1), brakes, true);
        RepairTicket copy = new RepairTicket(101, bike, "Adjust brake", date, brakes, false);

        assertSame(first.bike(), later.bike());
        assertFalse(first.equals(later));
        assertEquals(first, copy);
        assertEquals(first.hashCode(), copy.hashCode());
        assertEquals("#101 | B17 | Adjust brake | Waiting", first.toString());
    }
}
