package bikeshop;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

class BikeRepairShopTest {
    private final RepairTicket flat = ticket(101, "B17", "Flat rear tire");
    private final RepairTicket brakes = ticket(102, "B23", "Brake adjustment");
    private final RepairTicket chain = ticket(103, "B31", "Chain slipping");

    @Test
    void findsTicketById() {
        assertSame(brakes, collectionOf(flat, brakes, chain).findById(102));
    }

    @Test
    void findsTicketInUnsortedData() {
        RepairTicket target = ticket(207, "B40", "Loose pedal");
        RepairTicket wheel = ticket(305, "B51", "Bent wheel");
        RepairTicket shift = ticket(190, "B62", "Slow shifting");

        assertSame(target, collectionOf(target, wheel, shift).findById(207));
    }

    @Test
    void returnsNoMatchForEmptyList() {
        assertNull(collectionOf().findById(101));
    }

    @Test
    void findsOnlyTicket() {
        RepairTicket target = ticket(301, "B52", "Brake pads worn");

        assertSame(target, collectionOf(target).findById(301));
    }

    @Test
    void returnsNoMatchForUnknownId() {
        assertNull(collectionOf(flat, brakes).findById(999));
    }

    @Test
    void findsLastTicket() {
        assertSame(chain, collectionOf(flat, brakes, chain).findById(103));
    }

    @Test
    void acceptsSmallestValidId() {
        RepairTicket first = ticket(1, "B1", "Loose headset");
        RepairTicket second = ticket(2, "B2", "Worn chain");

        assertSame(first, collectionOf(second, first).findById(1));
    }

    @Test
    void rejectsNonpositiveId() {
        assertThrows(IllegalArgumentException.class,
                () -> collectionOf(flat).findById(0));
    }

    @Test
    void rejectsNullTicket() {
        assertThrows(IllegalArgumentException.class,
                () -> new TicketCollection().add(null));
    }

    private RepairTicket ticket(int id, String tag, String issue) {
        return new RepairTicket(id, new Bike(tag, "Sample bike"), issue,
                LocalDate.of(2026, 10, 14), new ServiceCategory("General"), false);
    }

    private TicketCollection collectionOf(RepairTicket... tickets) {
        TicketCollection collection = new TicketCollection();
        for (RepairTicket ticket : tickets) {
            collection.add(ticket);
        }
        return collection;
    }
}
