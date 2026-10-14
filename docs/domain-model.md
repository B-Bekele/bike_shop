# Bike shop domain model

A bike can return to the shop several times. Its tag identifies the bike, while each repair gets a separate ticket ID and its own status. The demo reuses the same Bike object for two tickets.

```mermaid
classDiagram
    class Bike {
        -String tag
        -String description
        +tag() String
        +description() String
        +equals(Object) boolean
    }
    class RepairTicket {
        -int id
        -Bike bike
        -String issue
        -LocalDate dropOffDate
        -ServiceCategory category
        -boolean urgent
        -TicketStatus status
        +id() int
        +status() TicketStatus
        +advanceTo(TicketStatus) void
        +toString() String
    }
    class ServiceCategory {
        -String name
        +name() String
        +equals(Object) boolean
    }
    class TicketCollection {
        -RepairTicket[] tickets
        -int size
        +add(RepairTicket) void
        +findById(int) RepairTicket
        +updateStatus(int, TicketStatus) boolean
        +remove(int) RepairTicket
        +get(int) RepairTicket
        +countByStatus(TicketStatus) int
    }
    TicketCollection "1" o-- "0..*" RepairTicket : stores
    RepairTicket "0..*" --> "1" Bike : concerns
    RepairTicket "0..*" --> "1" ServiceCategory : classified as
```

| Class | Responsibility and rules | Requirements |
| --- | --- | --- |
| Bike | Holds a tag and description. Both are required. Tags are trimmed and stored in uppercase, and equality uses the tag. | FR-01, FR-03 |
| RepairTicket | Holds one repair and links it to a bike and category. It requires a positive ID, a nonblank issue, and a drop-off date. It starts in Waiting and can move one step at a time through In progress, Ready for pickup, and Picked up. | FR-01, FR-02, FR-03 |
| ServiceCategory | Gives related repairs a common label. The name is required and trimmed. Category equality ignores case. | FR-01 |
| TicketCollection | Stores tickets in intake order, rejects duplicate IDs in the collection, and handles lookup, status updates, removal, and status counts. | FR-01, FR-02, FR-03 |

Bike tag lookup, sorting, and repair scheduling are planned. The console demonstration shows storage and status operations using fictional repair tickets.
