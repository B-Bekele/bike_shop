package bikeshop;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RepairStepGraphTest {
    @Test
    void newGraphIsEmpty() {
        RepairStepGraph graph = new RepairStepGraph();
        assertTrue(graph.isEmpty());
        assertEquals(0, graph.stepCount());
        assertEquals(0, graph.edgeCount());
    }

    @Test
    void addsStepsInOrderAndKeepsOriginalNameForDuplicateId() {
        RepairStepGraph graph = new RepairStepGraph();
        assertTrue(graph.addStep(4, "Adjust brakes"));
        assertTrue(graph.addStep(1, "Inspect wheel"));
        assertFalse(graph.addStep(4, "Different name"));
        assertTrue(graph.containsStep(4));
        assertEquals("Adjust brakes", graph.stepName(4));
        assertEquals(List.of(4, 1), graph.stepIds());
        assertEquals(2, graph.stepCount());
    }

    @Test
    void rejectsInvalidStepIdAndBlankName() {
        RepairStepGraph graph = new RepairStepGraph();
        assertThrows(IllegalArgumentException.class, () -> graph.addStep(0, "Inspect wheel"));
        assertThrows(IllegalArgumentException.class, () -> graph.addStep(1, " "));
        assertTrue(graph.isEmpty());
    }

    @Test
    void linksAreDirectedAndDuplicateLinksDoNotChangeCounts() {
        RepairStepGraph graph = wheelGraph();
        assertTrue(graph.containsEdge(3, 5));
        assertFalse(graph.containsEdge(5, 3));
        assertFalse(graph.addEdge(3, 5));
        assertEquals(List.of(4, 5), graph.neighbors(3));
        assertEquals(6, graph.edgeCount());
    }

    @Test
    void rejectsLinksWithMissingEndpointsOrSelfLinks() {
        RepairStepGraph graph = wheelGraph();
        assertThrows(IllegalArgumentException.class, () -> graph.addEdge(0, 1));
        assertThrows(IllegalArgumentException.class, () -> graph.addEdge(1, 0));
        assertThrows(IllegalArgumentException.class, () -> graph.addEdge(1, 1));
        assertEquals(6, graph.edgeCount());
    }

    @Test
    void callerCannotEditNeighborList() {
        RepairStepGraph graph = wheelGraph();
        assertThrows(UnsupportedOperationException.class, () -> graph.neighbors(3).clear());
        assertTrue(graph.containsEdge(3, 5));
    }

    @Test
    void removingALinkChangesReachability() {
        RepairStepGraph graph = wheelGraph();
        assertTrue(graph.removeEdge(2, 3));
        assertFalse(graph.removeEdge(2, 3));
        assertTrue(graph.shortestPath(1, 6).isEmpty());
        assertEquals(5, graph.edgeCount());
    }

    @Test
    void removingAStepClearsIncomingAndOutgoingLinks() {
        RepairStepGraph graph = wheelGraph();
        assertTrue(graph.removeStep(4));
        assertFalse(graph.containsStep(4));
        assertEquals(List.of(5), graph.neighbors(3));
        assertEquals(List.of(1, 2, 3, 5, 6), graph.shortestPath(1, 6));
        assertEquals(6, graph.stepCount());
        assertEquals(4, graph.edgeCount());
    }

    @Test
    void breadthFirstVisitsWheelGraphByDistance() {
        assertEquals(List.of(1, 2, 3, 4, 5, 6), wheelGraph().breadthFirst(1));
    }

    @Test
    void depthFirstFollowsOneBranchFirst() {
        assertEquals(List.of(1, 2, 3, 4, 6, 5), wheelGraph().depthFirst(1));
    }

    @Test
    void isolatedStartVisitsOnlyItself() {
        RepairStepGraph graph = wheelGraph();
        assertEquals(List.of(7), graph.breadthFirst(7));
        assertEquals(List.of(7), graph.depthFirst(7));
        assertEquals(List.of(7), graph.shortestPath(7, 7));
    }

    @Test
    void missingStartOrDestinationGetsAnError() {
        RepairStepGraph graph = wheelGraph();
        assertThrows(IllegalArgumentException.class, () -> graph.breadthFirst(99));
        assertThrows(IllegalArgumentException.class, () -> graph.depthFirst(99));
        assertThrows(IllegalArgumentException.class, () -> graph.shortestPath(99, 1));
        assertThrows(IllegalArgumentException.class, () -> graph.shortestPath(1, 99));
    }

    @Test
    void shortestPathUsesRealEdgesAndChoosesFewerLinks() {
        RepairStepGraph graph = wheelGraph();
        graph.addEdge(2, 5);
        List<Integer> path = graph.shortestPath(1, 6);
        assertEquals(List.of(1, 2, 5, 6), path);
        for (int i = 1; i < path.size(); i++) {
            assertTrue(graph.containsEdge(path.get(i - 1), path.get(i)));
        }
    }

    @Test
    void noPathAcrossComponentsOrAgainstEdgeDirection() {
        RepairStepGraph graph = wheelGraph();
        assertTrue(graph.shortestPath(1, 7).isEmpty());
        assertTrue(graph.shortestPath(6, 1).isEmpty());
    }

    @Test
    void traversalsAndPathVisitEachStepOnceWithCycle() {
        RepairStepGraph graph = wheelGraph();
        graph.addEdge(6, 3);
        assertEquals(List.of(1, 2, 3, 4, 5, 6), graph.breadthFirst(1));
        assertEquals(List.of(1, 2, 3, 4, 6, 5), graph.depthFirst(1));
        assertEquals(List.of(6, 3, 5), graph.shortestPath(6, 5));
    }

    @Test
    void ticketRejectsCircularDependencyWithoutChangingPlan() {
        RepairTicket ticket = ticket(11);
        RepairStepGraph graph = ticket.repairSteps();
        graph.addStep(1, "Inspect wheel");
        graph.addStep(2, "Replace tube");
        assertTrue(ticket.addDependency(1, 2));
        assertFalse(ticket.addDependency(1, 2));
        assertThrows(IllegalArgumentException.class, () -> ticket.addDependency(2, 1));
        assertEquals(1, graph.edgeCount());
    }

    @Test
    void shopLookupSeesRenamedStepAndRemovalLeavesNoPlanBehind() {
        RepairTicket ticket = ticket(11);
        TicketCollection shop = new TicketCollection();
        shop.add(ticket);
        ticket.repairSteps().addStep(1, "Inspect wheel");
        ticket.repairSteps().addStep(2, "Replace tube");
        ticket.addDependency(1, 2);
        RepairStepGraph plan = shop.findById(11).repairSteps();
        plan.renameStep(2, "Replace rear tube");
        assertEquals("Replace rear tube", ticket.repairSteps().stepName(2));
        assertEquals(List.of(1, 2), plan.shortestPath(1, 2));

        shop.remove(11);
        assertNull(shop.findById(11));
        shop.add(ticket(11));
        assertTrue(shop.findById(11).repairSteps().isEmpty());
    }

    @Test
    void graphCommandShowsTraversalPathAndChanges() {
        PrintStream previous = System.out;
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        try (PrintStream capture = new PrintStream(output)) {
            System.setOut(capture);
            BikeRepairShop.main(new String[] {"--graph", "3", "6"});
        } finally {
            System.setOut(previous);
        }

        String text = output.toString();
        assertTrue(text.contains("Repair steps for ticket #101"));
        assertTrue(text.contains("BFS from 3: [3, 4, 5, 6]"));
        assertTrue(text.contains("DFS from 3: [3, 4, 6, 5]"));
        assertTrue(text.contains("Shortest path from 3 to 6: [3, 4, 6]"));
        assertTrue(text.contains("No path from 1 to 7."));
        assertTrue(text.contains("After removing step 4: 6 steps, 4 dependencies."));
    }

    private RepairTicket ticket(int id) {
        return new RepairTicket(id, new Bike("B17", "Blue commuter"), "Flat rear tire",
                LocalDate.of(2026, 10, 14), new ServiceCategory("Tires"), false);
    }

    private RepairStepGraph wheelGraph() {
        RepairStepGraph graph = new RepairStepGraph();
        String[] names = {"Inspect wheel", "Replace tube", "Reinstall wheel",
            "Adjust brakes", "Check gears", "Test ride", "Clean frame"};
        for (int i = 0; i < names.length; i++) {
            graph.addStep(i + 1, names[i]);
        }
        graph.addEdge(1, 2);
        graph.addEdge(2, 3);
        graph.addEdge(3, 4);
        graph.addEdge(3, 5);
        graph.addEdge(4, 6);
        graph.addEdge(5, 6);
        return graph;
    }
}
