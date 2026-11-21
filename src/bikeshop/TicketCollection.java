package bikeshop;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

final class TicketCollection {
    private RepairTicket[] tickets = new RepairTicket[2];
    private final Map<Integer, RepairTicket> byId = new HashMap<>();
    private int size;

    void add(RepairTicket ticket) {
        if (ticket == null) {
            throw new IllegalArgumentException("Ticket is required.");
        }
        if (byId.containsKey(ticket.id())) {
            throw new IllegalArgumentException("Ticket ID already exists.");
        }

        if (size == tickets.length) {
            tickets = Arrays.copyOf(tickets, tickets.length * 2);
        }
        byId.put(ticket.id(), ticket);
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

    boolean isEmpty() {
        return byId.isEmpty();
    }

    boolean containsId(int id) {
        requirePositiveId(id);
        return byId.containsKey(id);
    }

    RepairTicket findById(int id) {
        requirePositiveId(id);
        return byId.get(id);
    }

    RepairTicket findByIdSequential(int id) {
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
        byId.remove(id);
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

    RepairTicket[] snapshot() {
        return Arrays.copyOf(tickets, size);
    }

    private void requirePositiveId(int id) {
        if (id < 1) {
            throw new IllegalArgumentException("Ticket ID must be positive.");
        }
    }

    private int indexOfId(int id) {
        return TicketAlgorithms.indexOfId(tickets, size, id);
    }
}
