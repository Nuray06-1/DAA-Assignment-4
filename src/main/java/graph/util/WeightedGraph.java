package graph.util;

import java.util.ArrayList;
import java.util.List;

public class WeightedGraph {
    private final int n;
    private final List<List<WeightedEdge>> adj;

    public WeightedGraph(int n) {
        this.n = n;
        this.adj = new ArrayList<>(n);
        for (int i = 0; i < n; i++) {
            adj.add(new ArrayList<>());
        }
    }

    public int n() { return n; }
    public List<WeightedEdge> adj(int u) { return adj.get(u); }

    public void addEdge(int u, int v, int weight) {
        adj.get(u).add(new WeightedEdge(v, weight));
    }
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < n; i++) {
            sb.append(i).append(": ").append(adj.get(i)).append("\n");
        }
        return sb.toString();
    }
}