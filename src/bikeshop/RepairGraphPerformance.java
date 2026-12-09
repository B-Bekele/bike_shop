package bikeshop;

import java.util.List;
import java.util.Locale;

public class RepairGraphPerformance {
    private static final int RUNS_PER_TRIAL = 60;
    private static final int TRIALS = 5;

    public static void main(String[] args) {
        System.out.println("Average microseconds per traversal, " + RUNS_PER_TRIAL + " runs per trial.");
        System.out.println("Vertices,Edges,Graph,Traversal,Trial 1,Trial 2,Trial 3,Trial 4,Trial 5,Average");
        for (int size : new int[] {40, 80, 160, 320, 640}) {
            compare(makeGraph(size, 1), "Sparse");
            compare(makeGraph(size, size / 4), "Denser");
        }
    }

    private static RepairStepGraph makeGraph(int size, int span) {
        RepairStepGraph graph = new RepairStepGraph();
        for (int id = 1; id <= size; id++) {
            graph.addStep(id, "Step " + id);
        }
        for (int from = 1; from < size; from++) {
            for (int to = from + 1; to <= Math.min(from + span, size); to++) {
                graph.addEdge(from, to);
            }
        }
        return graph;
    }

    private static void compare(RepairStepGraph graph, String label) {
        time(graph, true);
        time(graph, false);
        double[] bfs = new double[TRIALS];
        double[] dfs = new double[TRIALS];
        for (int trial = 0; trial < TRIALS; trial++) {
            if (trial % 2 == 0) {
                bfs[trial] = time(graph, true);
                dfs[trial] = time(graph, false);
            } else {
                dfs[trial] = time(graph, false);
                bfs[trial] = time(graph, true);
            }
        }
        printRow(graph, label, "BFS", bfs);
        printRow(graph, label, "DFS", dfs);
    }

    private static double time(RepairStepGraph graph, boolean breadthFirst) {
        int visited = 0;
        long start = System.nanoTime();
        for (int run = 0; run < RUNS_PER_TRIAL; run++) {
            List<Integer> order = breadthFirst ? graph.breadthFirst(1) : graph.depthFirst(1);
            visited += order.size();
        }
        long elapsed = System.nanoTime() - start;
        if (visited != graph.stepCount() * RUNS_PER_TRIAL) {
            throw new IllegalStateException("Trial did not visit every vertex.");
        }
        return elapsed / (1000.0 * RUNS_PER_TRIAL);
    }

    private static void printRow(RepairStepGraph graph, String label, String algorithm, double[] trials) {
        System.out.printf(Locale.ROOT, "%d,%d,%s,%s", graph.stepCount(), graph.edgeCount(), label, algorithm);
        double total = 0;
        for (double trial : trials) {
            System.out.printf(Locale.ROOT, ",%.3f", trial);
            total += trial;
        }
        System.out.printf(Locale.ROOT, ",%.3f%n", total / trials.length);
    }
}
