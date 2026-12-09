package bikeshop;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

public class BikeRepairShop {
    public static void main(String[] args) {
        System.out.println("Bike Repair Shop Manager");

        if (args.length > 0 && args[0].equals("--graph")) {
            runGraphDemo(sampleTickets().findById(101), args);
            return;
        }

        if (args.length == 2 && (args[0].equals("--search") || args[0].equals("--sort"))) {
            try {
                RepairTicket[] tickets = comparisonTickets().snapshot();
                if (args[0].equals("--search")) {
                    runSearchDemo(tickets, Integer.parseInt(args[1]));
                } else {
                    runSortDemo(tickets, args[1]);
                }
            } catch (NumberFormatException exception) {
                System.out.println("Enter a positive whole-number ticket ID.");
            } catch (IllegalArgumentException exception) {
                System.out.println(exception.getMessage());
            }
            return;
        }

        if (args.length > 1) {
            System.out.println("Enter one positive ticket ID.");
            return;
        }

        TicketCollection tickets = sampleTickets();
        if (args.length == 1 && args[0].equals("--queue")) {
            runQueueDemo(tickets);
            return;
        }
        if (args.length == 1 && args[0].equals("--index")) {
            runIndexDemo(tickets);
            return;
        }
        if (args.length == 1 && args[0].equals("--tree")) {
            runTreeDemo(tickets);
            return;
        }
        if (args.length == 1 && args[0].equals("--priority")) {
            runPriorityDemo(tickets);
            return;
        }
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

    private static void runGraphDemo(RepairTicket ticket, String[] args) {
        if (args.length != 1 && args.length != 3) {
            System.out.println("Use --graph or --graph followed by two step IDs.");
            return;
        }

        RepairStepGraph steps = ticket.repairSteps();
        String[] names = {"Inspect wheel", "Replace tube", "Reinstall wheel", "Adjust brakes",
            "Check gears", "Test ride", "Clean frame"};
        for (int i = 0; i < names.length; i++) {
            steps.addStep(i + 1, names[i]);
        }
        int[][] links = {{1, 2}, {2, 3}, {3, 4}, {3, 5}, {4, 6}, {5, 6}};
        for (int[] link : links) {
            ticket.addDependency(link[0], link[1]);
        }

        System.out.println("Repair steps for ticket #" + ticket.id() + " | " + ticket.issue());
        System.out.println(steps.stepCount() + " steps, " + steps.edgeCount() + " dependencies.");
        for (int id : steps.stepIds()) {
            System.out.println(id + ". " + steps.stepName(id) + " -> " + steps.neighbors(id));
        }

        try {
            int start = args.length == 3 ? Integer.parseInt(args[1]) : 1;
            int end = args.length == 3 ? Integer.parseInt(args[2]) : 6;
            List<Integer> path = steps.shortestPath(start, end);
            System.out.println("Neighbors of " + start + ": " + steps.neighbors(start));
            System.out.println("BFS from " + start + ": " + steps.breadthFirst(start));
            System.out.println("DFS from " + start + ": " + steps.depthFirst(start));
            printPath(start, end, path);
        } catch (NumberFormatException exception) {
            System.out.println("Use whole-number step IDs.");
            return;
        } catch (IllegalArgumentException exception) {
            System.out.println(exception.getMessage());
            return;
        }

        printPath(1, 7, steps.shortestPath(1, 7));
        steps.renameStep(3, "Reinstall rear wheel");
        System.out.println("Renamed step 3 to " + steps.stepName(3) + ". Links: " + steps.neighbors(3));
        steps.removeStep(4);
        System.out.println("After removing step 4: " + steps.stepCount() + " steps, "
                + steps.edgeCount() + " dependencies.");
        printPath(1, 6, steps.shortestPath(1, 6));
    }

    private static void printPath(int start, int end, List<Integer> path) {
        if (path.isEmpty()) {
            System.out.println("No path from " + start + " to " + end + ".");
        } else {
            System.out.println("Shortest path from " + start + " to " + end + ": " + path);
        }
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

    private static void runQueueDemo(TicketCollection tickets) {
        Bike bike = tickets.findById(101).bike();
        LocalDate date = LocalDate.of(2026, 10, 18);
        ServiceCategory category = new ServiceCategory("Brakes");
        tickets.add(new RepairTicket(107, bike, "Replace brake pads", date, category, false));
        tickets.add(new RepairTicket(104, bike, "Tighten brake lever", date, category, false));

        RoutineRepairQueue queue = new RoutineRepairQueue(tickets);
        for (int id : new int[] {101, 103, 107, 104}) {
            queue.enqueue(id);
            System.out.println("Queued ticket #" + id);
        }

        System.out.println("Waiting in order: " + queue.waitingIds());
        System.out.println("Waiting count: " + queue.size());
        System.out.println("Next ticket: #" + queue.peek().id());

        RepairTicket started;
        while ((started = queue.startNext()) != null) {
            RepairTicket record = tickets.findById(started.id());
            System.out.println("Started ticket #" + record.id() + " | " + record.status());
        }
        System.out.println("No routine repairs waiting. Waiting count: " + queue.size());
    }

    private static void runPriorityDemo(TicketCollection tickets) {
        RepairScheduler scheduler = new RepairScheduler(tickets);
        scheduler.submitRoutine(101);

        LocalDate date = LocalDate.of(2026, 12, 1);
        PriorityEntry.Urgency sooner = PriorityEntry.Urgency.TIME_SENSITIVE;
        PriorityEntry.Urgency today = PriorityEntry.Urgency.SAME_DAY;
        PriorityEntry.Urgency safety = PriorityEntry.Urgency.SAFETY_CRITICAL;
        submitPriorityTicket(tickets, scheduler, 201, sooner, date);
        System.out.println("First root: #" + scheduler.peekNext().id());
        submitPriorityTicket(tickets, scheduler, 202, today, date.plusDays(1));
        submitPriorityTicket(tickets, scheduler, 203, safety, date.plusDays(3));
        System.out.println("Root after safety-critical insertion: #" + scheduler.peekNext().id());
        submitPriorityTicket(tickets, scheduler, 204, safety, date.plusDays(1));
        submitPriorityTicket(tickets, scheduler, 205, today, date.plusDays(1));
        submitPriorityTicket(tickets, scheduler, 206, sooner, date.plusDays(1));
        submitPriorityTicket(tickets, scheduler, 207, safety, date.plusDays(1));
        submitPriorityTicket(tickets, scheduler, 208, sooner, date.plusDays(2));

        System.out.println("Canceled #208: " + scheduler.cancelUrgent(208));
        scheduler.changePriority(206, safety, date);
        System.out.println("Next after reprioritizing #206: #" + scheduler.peekNext().id());
        System.out.println("Urgent pending: " + scheduler.pendingUrgent().size());
        System.out.println("Heap before starting: " + urgentHeapIds(scheduler));
        System.out.println("Started #" + scheduler.startNext().id() + " | " + tickets.findById(206).status());
        System.out.println("Heap after root removal: " + urgentHeapIds(scheduler));

        RepairTicket started;
        while ((started = scheduler.startNext()) != null) {
            System.out.println("Started #" + started.id() + " | " + started.status());
        }
        System.out.println("Urgent pending: " + scheduler.pendingUrgent().size());
        System.out.println("No repair waiting: " + (scheduler.peekNext() == null));
    }

    private static void submitPriorityTicket(TicketCollection tickets, RepairScheduler scheduler,
            int id, PriorityEntry.Urgency urgency, LocalDate promisedBy) {
        Bike bike = tickets.findById(101).bike();
        tickets.add(new RepairTicket(id, bike, "Check repair", LocalDate.of(2026, 12, 1),
                new ServiceCategory("General"), true));
        scheduler.submitUrgent(id, urgency, promisedBy);
        System.out.println("Submitted #" + id + " | " + urgency + " | promised " + promisedBy);
    }

    private static List<Integer> urgentHeapIds(RepairScheduler scheduler) {
        return scheduler.pendingUrgent().stream().map(entry -> entry.ticket().id()).toList();
    }

    private static void runTreeDemo(TicketCollection tickets) {
        Bike bike = tickets.findById(101).bike();
        ServiceCategory category = new ServiceCategory("Brakes");
        LocalDate date = LocalDate.of(2026, 11, 22);
        for (int id : new int[] {105, 107, 104, 106}) {
            tickets.add(new RepairTicket(id, bike, "Check brakes", date, category, false));
        }

        TicketTree tree = TicketTree.from(tickets);
        System.out.println("Inserted tickets from intake: " + ticketIds(Arrays.asList(tickets.snapshot())));
        System.out.println("Nodes: " + tree.size() + ", height: " + tree.height());
        printTicket(tree.search(104).ticket(), 104);
        printTicket(tree.search(999).ticket(), 999);
        System.out.println("Duplicate #104 accepted: " + tree.insert(tickets.findById(104)));

        System.out.println("Preorder: " + ticketIds(tree.preorder()));
        System.out.println("Inorder: " + ticketIds(tree.inorder()));
        System.out.println("Postorder: " + ticketIds(tree.postorder()));
        System.out.println("Lowest and highest IDs: " + tree.minimum().id() + ", " + tree.maximum().id());

        tickets.remove(105);
        tree.remove(105);
        TicketTree reopened = TicketTree.from(tickets);
        System.out.println("After removing #105: " + ticketIds(tree.inorder()));
        System.out.println("Removed from tree and shop index: "
                + (!tree.contains(105) && !tickets.containsId(105)));
        System.out.println("Reopened view agrees: " + tree.inorder().equals(reopened.inorder()));
    }

    private static List<Integer> ticketIds(List<RepairTicket> tickets) {
        return tickets.stream().map(RepairTicket::id).toList();
    }

    private static void runIndexDemo(TicketCollection tickets) {
        System.out.println("Indexed " + tickets.size() + " sample tickets.");
        RepairTicket ticket = new RepairTicket(110, new Bike("B44", "City bike"),
                "Adjust gears", LocalDate.of(2026, 11, 21), new ServiceCategory("Drivetrain"), false);

        tickets.add(ticket);
        System.out.println("Added ticket #110. Entries: " + tickets.size());
        System.out.println("Contains #110: " + tickets.containsId(110));
        printTicket(tickets, 110);

        try {
            tickets.add(ticket);
        } catch (IllegalArgumentException exception) {
            System.out.println("Duplicate #110 rejected. " + exception.getMessage());
        }
        printTicket(tickets, 999);

        tickets.updateStatus(110, TicketStatus.IN_PROGRESS);
        System.out.println("Updated #110 in both views: " + tickets.findById(110).status());
        System.out.println("Same ticket through both lookups: "
                + (tickets.findById(110) == tickets.findByIdSequential(110)));

        tickets.remove(110);
        System.out.println("Removed #110. Entries: " + tickets.size());
        System.out.println("Contains #110 after removal: " + tickets.containsId(110));
        System.out.println("Missing from both views: "
                + (tickets.findById(110) == null && tickets.findByIdSequential(110) == null));
        System.out.println("Intake order: " + displayOrder(tickets.snapshot()));
    }

    private static TicketCollection comparisonTickets() {
        TicketCollection tickets = sampleTickets();
        Bike bike = tickets.findById(101).bike();
        ServiceCategory category = new ServiceCategory("Brakes");
        tickets.add(new RepairTicket(107, bike, "Replace brake pads", LocalDate.of(2026, 11, 19),
                category, false));
        tickets.add(new RepairTicket(104, bike, "Adjust cable", LocalDate.of(2026, 10, 14),
                category, false));
        return tickets;
    }

    private static void runSearchDemo(RepairTicket[] tickets, int id) {
        TicketAlgorithms.SearchResult sequential = TicketAlgorithms.sequentialSearch(tickets, id);
        TicketAlgorithms.IdSearchView sorted = new TicketAlgorithms.IdSearchView(tickets);
        TicketAlgorithms.SearchResult binary = sorted.find(id);

        System.out.println("Binary search uses a copy sorted by ticket ID.");
        System.out.println("Sequential search (" + sequential.comparisons() + " comparisons):");
        printTicket(sequential.ticket(), id);
        System.out.println("Binary search (" + binary.comparisons() + " comparisons):");
        printTicket(binary.ticket(), id);
        System.out.println("Sorted-copy preparation: " + sorted.preparationComparisons() + " comparisons.");
        System.out.println("Results agree: " + (sequential.ticket() == binary.ticket()));
    }

    private static void runSortDemo(RepairTicket[] tickets, String criterion) {
        Comparator<RepairTicket> order = switch (criterion) {
            case "date" -> TicketAlgorithms.BY_DATE;
            case "id" -> TicketAlgorithms.BY_ID;
            default -> throw new IllegalArgumentException("Choose date or id for sorting.");
        };
        TicketAlgorithms.SortResult insertion = TicketAlgorithms.insertionSort(tickets, order);
        TicketAlgorithms.SortResult merge = TicketAlgorithms.mergeSort(tickets, order);

        System.out.println("Sort criterion: " + criterion);
        System.out.println("Before: " + displayOrder(tickets));
        System.out.println("Insertion sort: " + displayOrder(insertion.tickets()));
        System.out.println("Merge sort: " + displayOrder(merge.tickets()));
        System.out.println("Both sorts agree: " + Arrays.equals(insertion.tickets(), merge.tickets()));
        System.out.println("Intake order after sorting: " + displayOrder(tickets));
    }

    private static List<String> displayOrder(RepairTicket[] tickets) {
        List<String> labels = new ArrayList<>();
        for (RepairTicket ticket : tickets) {
            labels.add("#" + ticket.id() + " (" + ticket.dropOffDate() + ")");
        }
        return labels;
    }

    private static void printTicket(TicketCollection tickets, int id) {
        printTicket(tickets.findById(id), id);
    }

    private static void printTicket(RepairTicket ticket, int id) {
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
