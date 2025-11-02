package graph.dagsp;

import graph.util.WeightedGraph;
import graph.util.WeightedEdge;
import graph.util.Metrics;
import java.util.*;

public class DAGShortestPath {
    private final WeightedGraph dag;
    private final List<Integer> topoOrder;
    private final int[] dist;
    private final int[] parent;

    public DAGShortestPath(WeightedGraph dag, List<Integer> topoOrder) {
        this.dag = dag;
        this.topoOrder = topoOrder;
        this.dist = new int[dag.n()];
        this.parent = new int[dag.n()];
        Arrays.fill(dist, Integer.MAX_VALUE);
        Arrays.fill(parent, -1);
    }

    public void findShortestPaths(int source, Metrics metrics) {
        dist[source] = 0;

        for (int u : topoOrder) {
            if (dist[u] != Integer.MAX_VALUE) {
                for (WeightedEdge edge : dag.adj(u)) {
                    int v = edge.to();
                    int newDist = dist[u] + edge.weight();
                    if (newDist < dist[v]) {
                        dist[v] = newDist;
                        parent[v] = u;
                    }
                }
            }
        }
    }

    public int[] getDistances() { return dist; }
    public int[] getParents() { return parent; }

    public List<Integer> reconstructPath(int target) {
        if (dist[target] == Integer.MAX_VALUE) return Collections.emptyList();

        List<Integer> path = new ArrayList<>();
        for (int u = target; u != -1; u = parent[u]) {
            path.add(u);
        }
        Collections.reverse(path);
        return path;
    }
}