package bikeshop;

import java.util.ArrayList;
import java.util.List;

final class TicketTree {
    private Node root;
    private int size;

    record SearchResult(RepairTicket ticket, int comparisons) {
    }

    private enum Order {
        PREORDER, INORDER, POSTORDER
    }

    static TicketTree from(TicketCollection tickets) {
        TicketTree tree = new TicketTree();
        for (int i = 0; i < tickets.size(); i++) {
            tree.insert(tickets.get(i));
        }
        return tree;
    }

    boolean insert(RepairTicket ticket) {
        if (ticket == null) {
            throw new IllegalArgumentException("Ticket is required.");
        }
        if (root == null) {
            root = new Node(ticket);
            size++;
            return true;
        }

        Node current = root;
        while (true) {
            int comparison = Integer.compare(ticket.id(), current.ticket.id());
            if (comparison == 0) {
                return false;
            }
            if (comparison < 0) {
                if (current.left == null) {
                    current.left = new Node(ticket);
                    break;
                }
                current = current.left;
            } else {
                if (current.right == null) {
                    current.right = new Node(ticket);
                    break;
                }
                current = current.right;
            }
        }
        size++;
        return true;
    }

    SearchResult search(int id) {
        if (id < 1) {
            throw new IllegalArgumentException("Ticket ID must be positive.");
        }

        Node current = root;
        int comparisons = 0;
        while (current != null) {
            int comparison = Integer.compare(id, current.ticket.id());
            comparisons++;
            if (comparison == 0) {
                return new SearchResult(current.ticket, comparisons);
            }
            current = comparison < 0 ? current.left : current.right;
        }
        return new SearchResult(null, comparisons);
    }

    boolean contains(int id) {
        return search(id).ticket() != null;
    }

    RepairTicket remove(int id) {
        RepairTicket removed = search(id).ticket();
        if (removed == null) {
            return null;
        }
        root = removeNode(root, id);
        size--;
        return removed;
    }

    private Node removeNode(Node node, int id) {
        if (id < node.ticket.id()) {
            node.left = removeNode(node.left, id);
        } else if (id > node.ticket.id()) {
            node.right = removeNode(node.right, id);
        } else {
            if (node.left == null) {
                return node.right;
            }
            if (node.right == null) {
                return node.left;
            }

            // The smallest ticket on the right fits between the two branches.
            node.ticket = minimumNode(node.right).ticket;
            node.right = removeNode(node.right, node.ticket.id());
        }
        return node;
    }

    int size() {
        return size;
    }

    boolean isEmpty() {
        return root == null;
    }

    int height() {
        return height(root);
    }

    RepairTicket minimum() {
        return isEmpty() ? null : minimumNode(root).ticket;
    }

    RepairTicket maximum() {
        if (isEmpty()) {
            return null;
        }
        Node current = root;
        while (current.right != null) {
            current = current.right;
        }
        return current.ticket;
    }

    List<RepairTicket> preorder() {
        return traverse(Order.PREORDER);
    }

    List<RepairTicket> inorder() {
        return traverse(Order.INORDER);
    }

    List<RepairTicket> postorder() {
        return traverse(Order.POSTORDER);
    }

    private Node minimumNode(Node node) {
        while (node.left != null) {
            node = node.left;
        }
        return node;
    }

    private int height(Node node) {
        if (node == null) {
            return 0;
        }
        return 1 + Math.max(height(node.left), height(node.right));
    }

    private List<RepairTicket> traverse(Order order) {
        List<RepairTicket> result = new ArrayList<>(size);
        traverse(root, order, result);
        return result;
    }

    private void traverse(Node node, Order order, List<RepairTicket> result) {
        if (node == null) {
            return;
        }
        if (order == Order.PREORDER) {
            result.add(node.ticket);
        }
        traverse(node.left, order, result);
        if (order == Order.INORDER) {
            result.add(node.ticket);
        }
        traverse(node.right, order, result);
        if (order == Order.POSTORDER) {
            result.add(node.ticket);
        }
    }

    private static class Node {
        private RepairTicket ticket;
        private Node left;
        private Node right;

        Node(RepairTicket ticket) {
            this.ticket = ticket;
        }
    }
}
