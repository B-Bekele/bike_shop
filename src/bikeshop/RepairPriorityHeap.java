package bikeshop;

import java.util.Arrays;
import java.util.Comparator;

final class RepairPriorityHeap {
    private final Comparator<PriorityEntry> order;
    private PriorityEntry[] entries = new PriorityEntry[4];
    private int size;

    RepairPriorityHeap(Comparator<PriorityEntry> order) {
        this.order = order;
    }

    void offer(PriorityEntry entry) {
        if (entry == null) {
            throw new IllegalArgumentException("Priority entry is required.");
        }
        if (size == entries.length) {
            entries = Arrays.copyOf(entries, entries.length * 2);
        }
        entries[size] = entry;
        size++;
        moveUp(size - 1);
    }

    PriorityEntry peek() {
        return isEmpty() ? null : entries[0];
    }

    PriorityEntry poll() {
        return isEmpty() ? null : removeAt(0);
    }

    PriorityEntry find(int id) {
        int index = indexOf(id);
        return index < 0 ? null : entries[index];
    }

    PriorityEntry remove(int id) {
        int index = indexOf(id);
        return index < 0 ? null : removeAt(index);
    }

    int size() {
        return size;
    }

    boolean isEmpty() {
        return size == 0;
    }

    PriorityEntry[] entries() {
        return Arrays.copyOf(entries, size);
    }

    private int indexOf(int id) {
        if (id < 1) {
            throw new IllegalArgumentException("Ticket ID must be positive.");
        }
        for (int i = 0; i < size; i++) {
            if (entries[i].ticket().id() == id) {
                return i;
            }
        }
        return -1;
    }

    private PriorityEntry removeAt(int index) {
        PriorityEntry removed = entries[index];
        size--;
        entries[index] = entries[size];
        entries[size] = null;

        if (index < size) {
            int parent = (index - 1) / 2;
            if (index > 0 && order.compare(entries[index], entries[parent]) > 0) {
                moveUp(index);
            } else {
                moveDown(index);
            }
        }
        return removed;
    }

    private void moveUp(int index) {
        while (index > 0) {
            int parent = (index - 1) / 2;
            if (order.compare(entries[index], entries[parent]) <= 0) {
                return;
            }
            swap(index, parent);
            index = parent;
        }
    }

    private void moveDown(int index) {
        while (index < size / 2) {
            int child = 2 * index + 1;
            int right = child + 1;
            if (right < size && order.compare(entries[right], entries[child]) > 0) {
                child = right;
            }
            if (order.compare(entries[index], entries[child]) >= 0) {
                return;
            }
            swap(index, child);
            index = child;
        }
    }

    private void swap(int first, int second) {
        PriorityEntry saved = entries[first];
        entries[first] = entries[second];
        entries[second] = saved;
    }
}
