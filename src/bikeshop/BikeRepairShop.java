package bikeshop;

import java.time.LocalDate;

public class BikeRepairShop {
    public static void main(String[] args) {
        System.out.println("Bike Repair Shop Manager");

        if (args.length > 1) {
            System.out.println("Enter one positive ticket ID.");
            return;
        }

        TicketCollection tickets = sampleTickets();
        if (args.length == 0) {
            runDemo(tickets);
            return;
        }

        try {
            printTicket(tickets, Integer.parseInt(args[0]));
        } catch (NumberFormatException exception) {
            System.out.println("Enter a positive whole-number ticket ID.");
        } catch (IllegalArgumentException exception) {
            System.out.println(exception.getMessage());
        }
    }

    private static TicketCollection sampleTickets() {
        Bike blueBike = new Bike("B17", "Blue commuter");
        Bike cityBike = new Bike("B23", "Gray city bike");
        LocalDate date = LocalDate.of(2026, 10, 14);
        TicketCollection tickets = new TicketCollection();

        tickets.add(new RepairTicket(101, blueBike, "Flat rear tire", date,
                new ServiceCategory("Tires"), false));
        tickets.add(new RepairTicket(102, cityBike, "Brake adjustment", date,
                new ServiceCategory("Brakes"), true));
        tickets.add(new RepairTicket(103, blueBike, "Chain slipping", date.plusDays(1),
                new ServiceCategory("Drivetrain"), false));
        tickets.updateStatus(102, TicketStatus.IN_PROGRESS);
        tickets.updateStatus(102, TicketStatus.READY_FOR_PICKUP);
        return tickets;
    }

    private static void runDemo(TicketCollection tickets) {
        System.out.println("Added " + tickets.size() + " sample tickets.");
        printTicket(tickets, 102);

        tickets.updateStatus(101, TicketStatus.IN_PROGRESS);
        System.out.println("Updated ticket #101 to " + tickets.findById(101).status() + ".");
        RepairTicket removed = tickets.remove(102);
        System.out.println("Removed ticket #" + removed.id() + ".");

        System.out.println("Remaining tickets in intake order:");
        for (int i = 0; i < tickets.size(); i++) {
            System.out.println(tickets.get(i));
        }

        System.out.println("Count by status:");
        for (TicketStatus status : TicketStatus.values()) {
            System.out.println(status + ": " + tickets.countByStatus(status));
        }

        printTicket(tickets, 102);
    }

    private static void printTicket(TicketCollection tickets, int id) {
        RepairTicket ticket = tickets.findById(id);
        if (ticket == null) {
            System.out.println("No ticket found for ID " + id + ".");
            return;
        }

        System.out.println("Ticket #" + ticket.id());
        System.out.println("Bike tag: " + ticket.bike().tag());
        System.out.println("Issue: " + ticket.issue());
        System.out.println("Status: " + ticket.status());
    }
}
