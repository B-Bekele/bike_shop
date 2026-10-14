package bikeshop;

import java.util.Arrays;

final class TicketCollection {
    private RepairTicket[] tickets = new RepairTicket[2];
    private int size;

    void add(RepairTicket ticket) {
        if (ticket == null) {
            throw new IllegalArgumentException("Ticket is required.");
        }
        if (indexOfId(ticket.id()) >= 0) {
            throw new IllegalArgumentException("Ticket ID already exists.");
        }

        if (size == tickets.length) {
            tickets = Arrays.copyOf(tickets, tickets.length * 2);
        }
        tickets[size] = ticket;
        size++;
    }

    int size() {
        return size;
    }

    RepairTicket get(int index) {
        if (index < 0 || index >= size) {
            throw new IndexOutOfBoundsException("Ticket index out of range: " + index);
        }
        return tickets[index];
    }

    RepairTicket findById(int id) {
        int index = indexOfId(id);
        return index < 0 ? null : tickets[index];
    }

    boolean updateStatus(int id, TicketStatus next) {
        if (next == null) {
            throw new IllegalArgumentException("New status is required.");
        }

        RepairTicket ticket = findById(id);
        if (ticket == null) {
            return false;
        }

        ticket.advanceTo(next);
        return true;
    }

    RepairTicket remove(int id) {
        int index = indexOfId(id);
        if (index < 0) {
            return null;
        }

        RepairTicket removed = tickets[index];
        System.arraycopy(tickets, index + 1, tickets, index, size - index - 1);
        size--;
        tickets[size] = null;
        return removed;
    }

    int countByStatus(TicketStatus status) {
        if (status == null) {
            throw new IllegalArgumentException("Status is required.");
        }

        int count = 0;
        for (int i = 0; i < size; i++) {
            if (tickets[i].status() == status) {
                count++;
            }
        }
        return count;
    }

    private int indexOfId(int id) {
        if (id < 1) {
            throw new IllegalArgumentException("Ticket ID must be positive.");
        }

        for (int i = 0; i < size; i++) {
            if (tickets[i].id() == id) {
                return i;
            }
        }
        return -1;
    }
}
