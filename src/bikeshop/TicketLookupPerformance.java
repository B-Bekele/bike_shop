package bikeshop;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Random;

public class TicketLookupPerformance {
    private static final int LOOKUPS = 20000;
    private static volatile long checksum;

    public static void main(String[] args) {
        System.out.println("size condition trial lookups sequential_ns_per_lookup indexed_ns_per_lookup");

        for (int size : new int[] {25, 100, 500, 1000, 5000}) {
            TicketCollection tickets = sampleTickets(size);
            int[][] targets = targets(tickets);
            String[] conditions = {"early", "middle", "late", "missing"};

            for (int condition = 0; condition < conditions.length; condition++) {
                int[] ids = targets[condition];
                for (int id : ids) {
                    if (tickets.findByIdSequential(id) != tickets.findById(id)) {
                        throw new IllegalStateException("Lookup results disagree for ticket " + id);
                    }
                }

                for (int warmup = 0; warmup < 2; warmup++) {
                    timeLookups(tickets, ids, false);
                    timeLookups(tickets, ids, true);
                }
                for (int trial = 1; trial <= 3; trial++) {
                    long sequential;
                    long indexed;
                    if ((trial + condition) % 2 == 0) {
                        sequential = timeLookups(tickets, ids, false);
                        indexed = timeLookups(tickets, ids, true);
                    } else {
                        indexed = timeLookups(tickets, ids, true);
                        sequential = timeLookups(tickets, ids, false);
                    }
                    System.out.printf(Locale.ROOT, "%d %s %d %d %.4f %.4f%n", size,
                            conditions[condition], trial, LOOKUPS,
                            (double) sequential / LOOKUPS, (double) indexed / LOOKUPS);
                }
            }
        }
    }

    private static TicketCollection sampleTickets(int size) {
        List<Integer> ids = new ArrayList<>();
        for (int id = 1; id <= size; id++) {
            ids.add(id);
        }
        Collections.shuffle(ids, new Random(223L + size));
        TicketCollection tickets = new TicketCollection();
        ServiceCategory category = new ServiceCategory("Brakes");
        LocalDate date = LocalDate.of(2026, 11, 21);
        for (int id : ids) {
            tickets.add(new RepairTicket(id, new Bike("B" + id, "Sample bike"),
                    "Adjust brake", date, category, false));
        }
        return tickets;
    }

    private static int[][] targets(TicketCollection tickets) {
        int[][] ids = new int[4][8];
        int size = tickets.size();
        for (int i = 0; i < ids[0].length; i++) {
            ids[0][i] = tickets.get(i).id();
            ids[1][i] = tickets.get(size / 2 - 4 + i).id();
            ids[2][i] = tickets.get(size - 8 + i).id();
            ids[3][i] = size + 1 + i;
        }
        return ids;
    }

    private static long timeLookups(TicketCollection tickets, int[] ids, boolean useIndex) {
        long sum = 0;
        long start = System.nanoTime();
        for (int i = 0; i < LOOKUPS; i++) {
            int id = ids[i % ids.length];
            RepairTicket ticket = useIndex ? tickets.findById(id) : tickets.findByIdSequential(id);
            if (ticket != null) {
                sum += ticket.id();
            }
        }
        long elapsed = System.nanoTime() - start;
        checksum = sum;
        return elapsed;
    }
}
