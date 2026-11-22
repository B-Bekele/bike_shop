package bikeshop;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TicketTreeTest {
    @Test
    void startsEmptyWithNoBounds() {
        TicketTree tree = new TicketTree();

        assertTrue(tree.isEmpty());
        assertEquals(0, tree.size());
        assertEquals(0, tree.height());
        assertNull(tree.minimum());
        assertNull(tree.maximum());
        assertEquals(List.of(), tree.inorder());
    }

    @Test
    void firstTicketBecomesTheRoot() {
        TicketTree tree = new TicketTree();
        RepairTicket ticket = ticket(104);

        assertTrue(tree.insert(ticket));
        assertFalse(tree.isEmpty());
        assertEquals(1, tree.size());
        assertEquals(1, tree.height());
        assertSame(ticket, tree.search(104).ticket());
        assertEquals(1, tree.search(104).comparisons());
    }

    @Test
    void findsTicketsOnBothBranches() {
        TicketTree tree = treeOf(104, 102, 106);

        assertTrue(tree.contains(102));
        assertEquals(102, tree.search(102).ticket().id());
        assertEquals(106, tree.search(106).ticket().id());
        assertEquals(2, tree.search(106).comparisons());
    }

    @Test
    void searchesBeyondALeafAndReturnsNoMatch() {
        TicketTree tree = treeOf(104, 102, 106, 101);

        assertFalse(tree.contains(100));
        assertNull(tree.search(100).ticket());
        assertEquals(3, tree.search(100).comparisons());
    }

    @Test
    void duplicateIdKeepsTheOriginalTicketAndSize() {
        TicketTree tree = treeOf(104, 102, 106);
        RepairTicket original = tree.search(102).ticket();

        assertFalse(tree.insert(ticket(102)));
        assertSame(original, tree.search(102).ticket());
        assertEquals(3, tree.size());
        assertEquals(List.of(102, 104, 106), ids(tree.inorder()));
    }

    @Test
    void followsTheOnlyChildOfAnInternalNode() {
        TicketTree tree = treeOf(104, 106, 105);

        assertEquals(105, tree.search(105).ticket().id());
        assertEquals(3, tree.search(105).comparisons());
        assertEquals(List.of(104, 105, 106), ids(tree.inorder()));
    }

    @Test
    void verifiesAllThreeTraversalOrdersOnSevenTickets() {
        TicketTree tree = treeOf(104, 102, 106, 101, 103, 105, 107);

        assertEquals(List.of(104, 102, 101, 103, 106, 105, 107), ids(tree.preorder()));
        assertEquals(List.of(101, 102, 103, 104, 105, 106, 107), ids(tree.inorder()));
        assertEquals(List.of(101, 103, 102, 105, 107, 106, 104), ids(tree.postorder()));
    }

    @Test
    void ascendingInsertionCreatesARightChain() {
        TicketTree tree = treeOf(101, 102, 103, 104, 105);

        assertEquals(5, tree.height());
        assertEquals(5, tree.search(105).comparisons());
    }

    @Test
    void descendingInsertionCreatesALeftChain() {
        TicketTree tree = treeOf(105, 104, 103, 102, 101);

        assertEquals(5, tree.height());
        assertEquals(5, tree.search(101).comparisons());
    }

    @Test
    void medianFirstInsertionMakesAShorterTree() {
        TicketTree tree = treeOf(104, 102, 106, 101, 103, 105, 107);

        assertEquals(7, tree.size());
        assertEquals(3, tree.height());
        assertEquals(3, tree.search(107).comparisons());
    }

    @Test
    void findsTheMinimumAndMaximumTicketIds() {
        TicketTree tree = treeOf(104, 106, 102, 107, 101);

        assertEquals(101, tree.minimum().id());
        assertEquals(107, tree.maximum().id());
    }

    @Test
    void rejectsInvalidIdsAndNullTickets() {
        TicketTree tree = treeOf(104);

        assertThrows(IllegalArgumentException.class, () -> tree.search(0));
        assertThrows(IllegalArgumentException.class, () -> tree.remove(-1));
        assertThrows(IllegalArgumentException.class, () -> tree.insert(null));
        assertEquals(1, tree.size());
    }

    @Test
    void removesALeafWithoutReorderingTheRest() {
        TicketTree tree = treeOf(104, 102, 106, 101);

        assertEquals(101, tree.remove(101).id());
        assertFalse(tree.contains(101));
        assertEquals(3, tree.size());
        assertEquals(List.of(102, 104, 106), ids(tree.inorder()));
    }

    @Test
    void removalOfAOneChildRootPromotesItsChild() {
        TicketTree tree = treeOf(104, 106, 105);

        assertEquals(104, tree.remove(104).id());
        assertEquals(List.of(106, 105), ids(tree.preorder()));
        assertEquals(2, tree.height());
        assertEquals(2, tree.size());
    }

    @Test
    void removalOfATwoChildRootPreservesTheSuccessorsChild() {
        TicketTree tree = treeOf(104, 102, 108, 106, 107, 109);

        assertEquals(104, tree.remove(104).id());
        assertEquals(List.of(106, 102, 108, 107, 109), ids(tree.preorder()));
        assertEquals(List.of(102, 106, 107, 108, 109), ids(tree.inorder()));
        assertEquals(5, tree.size());
        assertFalse(tree.contains(104));
    }

    @Test
    void removingAnUnknownIdPreservesHeightAndOrder() {
        TicketTree tree = treeOf(104, 102, 106);

        assertNull(tree.remove(999));
        assertEquals(2, tree.height());
        assertEquals(3, tree.size());
        assertEquals(List.of(102, 104, 106), ids(tree.inorder()));
    }

    @Test
    void aFreshViewSharesTicketUpdatesAndReflectsCollectionChanges() {
        TicketCollection tickets = new TicketCollection();
        RepairTicket shared = ticket(102);
        tickets.add(ticket(104));
        tickets.add(shared);
        TicketTree existing = TicketTree.from(tickets);

        tickets.updateStatus(102, TicketStatus.IN_PROGRESS);
        tickets.remove(104);
        tickets.add(ticket(106));
        TicketTree refreshed = TicketTree.from(tickets);

        assertSame(shared, existing.search(102).ticket());
        assertEquals(TicketStatus.IN_PROGRESS, existing.search(102).ticket().status());
        assertFalse(refreshed.contains(104));
        assertSame(tickets.findById(106), refreshed.search(106).ticket());
        assertEquals(List.of(102, 106), ids(refreshed.inorder()));
    }

    private TicketTree treeOf(int... ids) {
        TicketTree tree = new TicketTree();
        for (int id : ids) {
            tree.insert(ticket(id));
        }
        return tree;
    }

    private RepairTicket ticket(int id) {
        return new RepairTicket(id, new Bike("B" + id, "Commuter"),
                "Adjust brake", LocalDate.of(2026, 11, 22), new ServiceCategory("Brakes"), false);
    }

    private List<Integer> ids(List<RepairTicket> tickets) {
        return tickets.stream().map(RepairTicket::id).toList();
    }
}
