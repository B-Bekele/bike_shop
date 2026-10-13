package bikeshop;

import java.util.List;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

class BikeRepairShopTest {
    private final RepairTicket flat = new RepairTicket(101, "B17", "Flat rear tire", "Waiting");
    private final RepairTicket brakes = new RepairTicket(102, "B23", "Brake adjustment", "Ready for pickup");
    private final RepairTicket chain = new RepairTicket(103, "B31", "Chain slipping", "In progress");

    @Test
    void findsTicketById() {
        assertSame(brakes, BikeRepairShop.findTicketById(List.of(flat, brakes, chain), 102));
    }

    @Test
    void findsTicketInUnsortedData() {
        RepairTicket target = new RepairTicket(207, "B40", "Loose pedal", "In progress");
        RepairTicket wheel = new RepairTicket(305, "B51", "Bent wheel", "Waiting");
        RepairTicket shift = new RepairTicket(190, "B62", "Slow shifting", "Waiting");

        assertSame(target, BikeRepairShop.findTicketById(List.of(target, wheel, shift), 207));
    }

    @Test
    void returnsNoMatchForEmptyList() {
        assertNull(BikeRepairShop.findTicketById(List.of(), 101));
    }

    @Test
    void findsOnlyTicket() {
        RepairTicket target = new RepairTicket(301, "B52", "Brake pads worn", "Waiting");

        assertSame(target, BikeRepairShop.findTicketById(List.of(target), 301));
    }

    @Test
    void returnsNoMatchForUnknownId() {
        assertNull(BikeRepairShop.findTicketById(List.of(flat, brakes), 999));
    }

    @Test
    void findsLastTicket() {
        assertSame(chain, BikeRepairShop.findTicketById(List.of(flat, brakes, chain), 103));
    }

    @Test
    void acceptsSmallestValidId() {
        RepairTicket first = new RepairTicket(1, "B1", "Loose headset", "Waiting");
        RepairTicket second = new RepairTicket(2, "B2", "Worn chain", "Waiting");

        assertSame(first, BikeRepairShop.findTicketById(List.of(second, first), 1));
    }

    @Test
    void rejectsNonpositiveId() {
        assertThrows(IllegalArgumentException.class,
                () -> BikeRepairShop.findTicketById(List.of(flat), 0));
    }

    @Test
    void rejectsMissingTicketList() {
        assertThrows(IllegalArgumentException.class,
                () -> BikeRepairShop.findTicketById(null, 101));
    }
}
