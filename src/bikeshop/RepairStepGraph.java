package bikeshop;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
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
        return requireStep(from).dependents.contains(to);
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
