package bikeshop;

import java.time.LocalDate;
import java.util.Comparator;

record PriorityEntry(RepairTicket ticket, Urgency urgency, LocalDate promisedBy, long sequence) {
    enum Urgency {
        TIME_SENSITIVE, SAME_DAY, SAFETY_CRITICAL
    }

    static final Comparator<PriorityEntry> ORDER = Comparator.comparing(PriorityEntry::urgency)
            .thenComparing(PriorityEntry::promisedBy, Comparator.reverseOrder())
            .thenComparing(Comparator.comparingLong(PriorityEntry::sequence).reversed());

    PriorityEntry {
        if (ticket == null || urgency == null || promisedBy == null) {
            throw new IllegalArgumentException("Ticket, urgency, and promised date are required.");
        }
        if (sequence < 0) {
            throw new IllegalArgumentException("Arrival sequence must be nonnegative.");
        }
    }
}
