package bikeshop;

import java.util.List;

public class BikeRepairShop {
    public static void main(String[] args) {
        System.out.println("Bike Repair Shop Manager");

        if (args.length > 1) {
            System.out.println("Enter one positive ticket ID.");
            return;
        }

        List<RepairTicket> tickets = List.of(
                new RepairTicket(101, "B17", "Flat rear tire", "Waiting"),
                new RepairTicket(102, "B23", "Brake adjustment", "Ready for pickup"),
                new RepairTicket(103, "B31", "Chain slipping", "In progress"));

        int targetId = 102;
        if (args.length == 1) {
            try {
                targetId = Integer.parseInt(args[0]);
            } catch (NumberFormatException exception) {
                System.out.println("Enter a positive whole-number ticket ID.");
                return;
            }
        }

        RepairTicket match;
        try {
            match = findTicketById(tickets, targetId);
        } catch (IllegalArgumentException exception) {
            System.out.println(exception.getMessage());
            return;
        }

        if (match == null) {
            System.out.println("No ticket found for ID " + targetId + ".");
            return;
        }

        System.out.println("Ticket #" + match.id());
        System.out.println("Bike tag: " + match.bikeTag());
        System.out.println("Issue: " + match.issue());
        System.out.println("Status: " + match.status());
    }

    static RepairTicket findTicketById(List<RepairTicket> tickets, int targetId) {
        if (tickets == null) {
            throw new IllegalArgumentException("A ticket list is required.");
        }
        if (targetId < 1) {
            throw new IllegalArgumentException("Ticket ID must be positive.");
        }

        for (RepairTicket ticket : tickets) {
            if (ticket.id() == targetId) {
                return ticket;
            }
        }

        return null;
    }
}
