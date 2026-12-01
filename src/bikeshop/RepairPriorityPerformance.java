package bikeshop;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Random;

public class RepairPriorityPerformance {
    public static void main(String[] args) {
        System.out.println("size input_order trial heap_insert list_insert heap_peek list_peek heap_remove list_remove");
        for (int size : new int[] {25, 100, 250, 500, 1000}) {
            for (int trial = 1; trial <= 3; trial++) {
                PriorityEntry[] sample = sample(size, trial);
                compare(sample, "shuffled", trial);
                Arrays.sort(sample, PriorityEntry.ORDER);
                compare(sample, "ascending", trial);
                Collections.reverse(Arrays.asList(sample));
                compare(sample, "descending", trial);
            }
        }
    }

    private static PriorityEntry[] sample(int size, int trial) {
        PriorityEntry[] entries = new PriorityEntry[size];
        Random random = new Random(223L + 10L * size + trial);
        LocalDate date = LocalDate.of(2026, 12, 1);
        ServiceCategory category = new ServiceCategory("Brakes");
        PriorityEntry.Urgency[] levels = PriorityEntry.Urgency.values();

        for (int i = 0; i < size; i++) {
            int id = i + 1;
            RepairTicket ticket = new RepairTicket(id, new Bike("B" + id, "Sample bike"),
                    "Check brakes", date, category, true);
            entries[i] = new PriorityEntry(ticket, levels[random.nextInt(levels.length)],
                    date.plusDays(random.nextInt(7)), i);
        }
        Collections.shuffle(Arrays.asList(entries), random);
        return entries;
    }

    private static void compare(PriorityEntry[] sample, String order, int trial) {
        CountingOrder heapOrder = new CountingOrder();
        RepairPriorityHeap heap = new RepairPriorityHeap(heapOrder);
        List<PriorityEntry> list = new ArrayList<>();
        CountingOrder listOrder = new CountingOrder();

        for (PriorityEntry entry : sample) {
            heap.offer(entry);
            list.add(entry);
        }
        long heapInsert = heapOrder.takeCount();
        long listInsert = listOrder.takeCount();
        if (heap.peek() != list.get(highestIndex(list, listOrder))) {
            throw new IllegalStateException("The next repairs disagree.");
        }
        long heapPeek = heapOrder.takeCount();
        long listPeek = listOrder.takeCount();

        PriorityEntry previous = null;
        while (!list.isEmpty()) {
            PriorityEntry fromList = list.remove(highestIndex(list, listOrder));
            PriorityEntry fromHeap = heap.poll();
            if (fromList != fromHeap
                    || (previous != null && PriorityEntry.ORDER.compare(previous, fromHeap) < 0)) {
                throw new IllegalStateException("The processing orders disagree.");
            }
            previous = fromHeap;
        }
        if (!heap.isEmpty()) {
            throw new IllegalStateException("The heap still has unprocessed entries.");
        }

        System.out.printf("%d %s %d %d %d %d %d %d %d%n", sample.length, order, trial,
                heapInsert, listInsert, heapPeek, listPeek, heapOrder.takeCount(), listOrder.takeCount());
    }

    private static int highestIndex(List<PriorityEntry> list, CountingOrder order) {
        int best = 0;
        for (int i = 1; i < list.size(); i++) {
            if (order.compare(list.get(i), list.get(best)) > 0) {
                best = i;
            }
        }
        return best;
    }

    private static class CountingOrder implements Comparator<PriorityEntry> {
        private long comparisons;

        @Override
        public int compare(PriorityEntry left, PriorityEntry right) {
            comparisons++;
            return PriorityEntry.ORDER.compare(left, right);
        }

        long takeCount() {
            long count = comparisons;
            comparisons = 0;
            return count;
        }
    }
}
