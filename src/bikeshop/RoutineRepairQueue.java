package bikeshop;

import java.util.ArrayList;
import java.util.List;

final class RoutineRepairQueue {
    private final TicketCollection tickets;
    private Node front;
    private Node rear;
    private int size;

    RoutineRepairQueue(TicketCollection tickets) {
        this.tickets = tickets;
    }

    void enqueue(int id) {
        RepairTicket ticket = tickets.findById(id);
        if (!canStart(ticket)) {
            throw new IllegalArgumentException("Queue needs a waiting routine ticket.");
        }
        for (Node current = front; current != null; current = current.next) {
            if (current.ticket.id() == id) {
                throw new IllegalArgumentException("Ticket is already queued.");
            }
        }

        Node node = new Node(ticket);
        if (isEmpty()) {
            front = node;
        } else {
            rear.next = node;
        }
        rear = node;
        size++;
    }

    RepairTicket peek() {
        return isEmpty() ? null : front.ticket;
    }

    RepairTicket startNext() {
        while (!isEmpty()) {
            RepairTicket ticket = dequeue();
            // A removed ticket's ID may have been reused for a different record.
            if (tickets.findById(ticket.id()) == ticket && canStart(ticket)) {
                ticket.advanceTo(TicketStatus.IN_PROGRESS);
                return ticket;
            }
        }
        return null;
    }

    int size() {
        return size;
    }

    boolean isEmpty() {
        return size == 0;
    }

    List<Integer> waitingIds() {
        List<Integer> ids = new ArrayList<>(size);
        for (Node current = front; current != null; current = current.next) {
            ids.add(current.ticket.id());
        }
        return ids;
    }

    private RepairTicket dequeue() {
        RepairTicket ticket = front.ticket;
        front = front.next;
        size--;
        if (isEmpty()) {
            rear = null;
        }
        return ticket;
    }

    private boolean canStart(RepairTicket ticket) {
        return ticket != null && !ticket.urgent() && ticket.status() == TicketStatus.WAITING;
    }

    private static class Node {
        private final RepairTicket ticket;
        private Node next;

        Node(RepairTicket ticket) {
            this.ticket = ticket;
        }
    }
}
