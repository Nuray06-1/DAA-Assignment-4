package graph.util;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Graph {
    private final int n;
    private final List<List<Integer>> adj;

    public Graph(int n) {
        this.n = n;
        this.adj = new ArrayList<>(n);
        for (int i = 0; i < n; i++) adj.add(new ArrayList<>());
    }

    public int n() { return n; }
    public List<Integer> adj(int u) { return adj.get(u); }

    public void addEdge(int u, int v) {
        adj.get(u).add(v);
    }

    public List<Integer> vertices() {
        List<Integer> v = new ArrayList<>(n);
        for (int i = 0; i < n; i++) v.add(i);
        return Collections.unmodifiableList(v);
    }
}
