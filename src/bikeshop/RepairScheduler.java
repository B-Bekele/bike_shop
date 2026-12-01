package bikeshop;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

final class RepairScheduler {
    private final TicketCollection tickets;
    private final RoutineRepairQueue routine;
    private final RepairPriorityHeap urgent = new RepairPriorityHeap(PriorityEntry.ORDER);
    private long nextSequence;

    RepairScheduler(TicketCollection tickets) {
        this.tickets = tickets;
        routine = new RoutineRepairQueue(tickets);
    }

    void submitRoutine(int id) {
        routine.enqueue(id);
    }

    void submitUrgent(int id, PriorityEntry.Urgency urgency, LocalDate promisedBy) {
        RepairTicket ticket = tickets.findById(id);
        if (ticket == null || !ticket.urgent() || ticket.status() != TicketStatus.WAITING) {
            throw new IllegalArgumentException("Use a waiting urgent ticket.");
        }

        PriorityEntry entry = new PriorityEntry(ticket, urgency, promisedBy, nextSequence);
        PriorityEntry existing = urgent.find(id);
        if (existing != null) {
            if (existing.ticket() == ticket) {
                throw new IllegalArgumentException("Urgent ticket is already scheduled.");
            }
            urgent.remove(id);
        }
        urgent.offer(entry);
        nextSequence++;
    }

    boolean changePriority(int id, PriorityEntry.Urgency urgency, LocalDate promisedBy) {
        PriorityEntry existing = urgent.find(id);
        if (existing == null || !stillWaiting(existing)) {
            return false;
        }

        PriorityEntry updated = new PriorityEntry(existing.ticket(), urgency, promisedBy, existing.sequence());
        urgent.remove(id);
        urgent.offer(updated);
        return true;
    }

    boolean cancelUrgent(int id) {
        return urgent.remove(id) != null;
    }

    RepairTicket peekNext() {
        PriorityEntry next = peekUrgent();
        return next == null ? routine.peek() : next.ticket();
    }

    RepairTicket startNext() {
        PriorityEntry next = peekUrgent();
        if (next == null) {
            return routine.startNext();
        }

        urgent.poll();
        next.ticket().advanceTo(TicketStatus.IN_PROGRESS);
        return next.ticket();
    }

    List<PriorityEntry> pendingUrgent() {
        List<PriorityEntry> pending = new ArrayList<>();
        for (PriorityEntry entry : urgent.entries()) {
            if (stillWaiting(entry)) {
                pending.add(entry);
            }
        }
        return pending;
    }

    private PriorityEntry peekUrgent() {
        PriorityEntry next = urgent.peek();
        while (next != null && !stillWaiting(next)) {
            urgent.poll();
            next = urgent.peek();
        }
        return next;
    }

    private boolean stillWaiting(PriorityEntry entry) {
        RepairTicket ticket = entry.ticket();
        return tickets.findById(ticket.id()) == ticket && ticket.status() == TicketStatus.WAITING;
    }
}
