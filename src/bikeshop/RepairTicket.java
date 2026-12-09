package bikeshop;

import java.time.LocalDate;

final class RepairTicket {
    private final int id;
    private final Bike bike;
    private final String issue;
    private final LocalDate dropOffDate;
    private final ServiceCategory category;
    private final boolean urgent;
    private TicketStatus status;
    private RepairStepGraph repairSteps;

    RepairTicket(int id, Bike bike, String issue, LocalDate dropOffDate,
            ServiceCategory category, boolean urgent) {
        if (id < 1) {
            throw new IllegalArgumentException("Ticket ID must be positive.");
        }
        if (bike == null || category == null || dropOffDate == null) {
            throw new IllegalArgumentException("Bike, service category, and drop-off date are required.");
        }
        if (issue == null || issue.isBlank()) {
            throw new IllegalArgumentException("Repair issue is required.");
        }

        this.id = id;
        this.bike = bike;
        this.issue = issue.strip();
        this.dropOffDate = dropOffDate;
        this.category = category;
        this.urgent = urgent;
        this.status = TicketStatus.WAITING;
    }

    int id() {
        return id;
    }

    Bike bike() {
        return bike;
    }

    String issue() {
        return issue;
    }

    LocalDate dropOffDate() {
        return dropOffDate;
    }

    ServiceCategory category() {
        return category;
    }

    boolean urgent() {
        return urgent;
    }

    TicketStatus status() {
        return status;
    }

    RepairStepGraph repairSteps() {
        if (repairSteps == null) {
            repairSteps = new RepairStepGraph();
        }
        return repairSteps;
    }

    boolean addDependency(int prerequisite, int dependent) {
        RepairStepGraph steps = repairSteps();
        if (steps.containsEdge(prerequisite, dependent)) {
            return false;
        }
        if (!steps.shortestPath(dependent, prerequisite).isEmpty()) {
            throw new IllegalArgumentException("A repair dependency cannot form a cycle.");
        }
        return steps.addEdge(prerequisite, dependent);
    }

    void advanceTo(TicketStatus next) {
        TicketStatus allowed = switch (status) {
            case WAITING -> TicketStatus.IN_PROGRESS;
            case IN_PROGRESS -> TicketStatus.READY_FOR_PICKUP;
            case READY_FOR_PICKUP -> TicketStatus.PICKED_UP;
            case PICKED_UP -> null;
        };

        if (allowed == null || next != allowed) {
            throw new IllegalArgumentException("Cannot move from " + status + " to " + next + ".");
        }
        status = next;
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof RepairTicket ticket && id == ticket.id;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }

    @Override
    public String toString() {
        return "#" + id + " | " + bike.tag() + " | " + issue + " | " + status;
    }
}
