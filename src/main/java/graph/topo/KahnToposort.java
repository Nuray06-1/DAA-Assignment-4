package graph.topo;

import graph.util.Graph;
import graph.util.Metrics;

import java.util.*;

public class KahnToposort {
    public static List<Integer> sort(Graph dag, Metrics m) {
        int n = dag.n();
        int[] in = new int[n];
        for (int u = 0; u < n; u++) for (int v : dag.adj(u)) in[v]++;

        ArrayDeque<Integer> q = new ArrayDeque<>();
        for (int i = 0; i < n; i++) if (in[i] == 0) { q.add(i); m.incQueuePush(); }

        List<Integer> order = new ArrayList<>(n);
        while (!q.isEmpty()) {
            int u = q.removeFirst(); m.incQueuePop();
            order.add(u);
            for (int v : dag.adj(u)) {
                if (--in[v] == 0) { q.addLast(v); m.incQueuePush(); }
            }
        }
        if (order.size() != n) throw new IllegalStateException("Graph is not a DAG");
        return order;
    }
}
