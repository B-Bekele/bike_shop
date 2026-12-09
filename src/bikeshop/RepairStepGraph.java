package bikeshop;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

final class RepairStepGraph {
    private static class Step {
        private String name;
        private final Set<Integer> dependents = new LinkedHashSet<>();

        Step(String name) {
            this.name = name;
        }
    }

    private final Map<Integer, Step> steps = new LinkedHashMap<>();
    private int edgeCount;

    boolean addStep(int id, String name) {
        if (id < 1) {
            throw new IllegalArgumentException("Step ID must be positive.");
        }
        return steps.putIfAbsent(id, new Step(validName(name))) == null;
    }

    boolean containsStep(int id) {
        return steps.containsKey(id);
    }

    String stepName(int id) {
        return requireStep(id).name;
    }

    List<Integer> stepIds() {
        return List.copyOf(steps.keySet());
    }

    void renameStep(int id, String name) {
        requireStep(id).name = validName(name);
    }

    boolean removeStep(int id) {
        Step removed = steps.remove(id);
        if (removed == null) {
            return false;
        }
        edgeCount -= removed.dependents.size();
        for (Step step : steps.values()) {
            if (step.dependents.remove(id)) {
                edgeCount--;
            }
        }
        return true;
    }

    // Links point from the prerequisite to the step that needs it.
    boolean addEdge(int from, int to) {
        Step source = requireStep(from);
        requireStep(to);
        if (from == to) {
            throw new IllegalArgumentException("A step cannot depend on itself.");
        }
        if (!source.dependents.add(to)) {
            return false;
        }
        edgeCount++;
        return true;
    }

    boolean containsEdge(int from, int to) {
        Step source = requireStep(from);
        requireStep(to);
        return source.dependents.contains(to);
    }

    boolean removeEdge(int from, int to) {
        Step source = requireStep(from);
        requireStep(to);
        if (!source.dependents.remove(to)) {
            return false;
        }
        edgeCount--;
        return true;
    }

    List<Integer> neighbors(int id) {
        return List.copyOf(requireStep(id).dependents);
    }

    int stepCount() {
        return steps.size();
    }

    int edgeCount() {
        return edgeCount;
    }

    boolean isEmpty() {
        return steps.isEmpty();
    }

    List<Integer> breadthFirst(int start) {
        return new ArrayList<>(breadthFirstParents(start).keySet());
    }

    // A step enters the map when queued so a second branch cannot queue it again.
    private Map<Integer, Integer> breadthFirstParents(int start) {
        requireStep(start);
        Map<Integer, Integer> parents = new LinkedHashMap<>();
        ArrayDeque<Integer> waiting = new ArrayDeque<>();
        parents.put(start, null);
        waiting.addLast(start);
        while (!waiting.isEmpty()) {
            int current = waiting.removeFirst();
            for (int next : steps.get(current).dependents) {
                if (!parents.containsKey(next)) {
                    parents.put(next, current);
                    waiting.addLast(next);
                }
            }
        }
        return parents;
    }

    List<Integer> depthFirst(int start) {
        requireStep(start);
        List<Integer> order = new ArrayList<>();
        depthFirst(start, new HashSet<>(), order);
        return order;
    }

    private void depthFirst(int current, Set<Integer> visited, List<Integer> order) {
        visited.add(current);
        order.add(current);
        for (int next : steps.get(current).dependents) {
            if (!visited.contains(next)) {
                depthFirst(next, visited, order);
            }
        }
    }

    // Empty means there is no directed path between two existing steps.
    List<Integer> shortestPath(int start, int end) {
        requireStep(end);
        Map<Integer, Integer> parents = breadthFirstParents(start);
        if (!parents.containsKey(end)) {
            return List.of();
        }
        List<Integer> path = new ArrayList<>();
        for (Integer id = end; id != null; id = parents.get(id)) {
            path.add(id);
        }
        Collections.reverse(path);
        return path;
    }

    private Step requireStep(int id) {
        Step step = steps.get(id);
        if (step == null) {
            throw new IllegalArgumentException("Unknown step ID " + id + ".");
        }
        return step;
    }

    private static String validName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Step name is required.");
        }
        return name.strip();
    }
}
