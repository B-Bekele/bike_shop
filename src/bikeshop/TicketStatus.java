package bikeshop;

enum TicketStatus {
    WAITING("Waiting"),
    IN_PROGRESS("In progress"),
    READY_FOR_PICKUP("Ready for pickup"),
    PICKED_UP("Picked up");

    private final String label;

    TicketStatus(String label) {
        this.label = label;
    }

    @Override
    public String toString() {
        return label;
    }
}
