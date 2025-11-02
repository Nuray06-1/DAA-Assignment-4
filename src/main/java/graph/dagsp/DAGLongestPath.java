package graph.dagsp;

import graph.util.WeightedGraph;
import graph.util.WeightedEdge;
import graph.util.Metrics;

import java.util.*;

public class DAGLongestPath {
    private final WeightedGraph dag;
    private final List<Integer> topoOrder;
    private final int[] dist;
    private final int[] parent;

    public DAGLongestPath(WeightedGraph dag, List<Integer> topoOrder) {
        this.dag = dag;
        this.topoOrder = topoOrder;
        this.dist = new int[dag.n()];
        this.parent = new int[dag.n()];
        Arrays.fill(dist, Integer.MIN_VALUE);
        Arrays.fill(parent, -1);
    }

    public void findLongestPaths(Metrics metrics) {
        for (int i = 0; i < dag.n(); i++) {
            dist[i] = 0;
        }

        // Проходим по топологическому порядку
        for (int u : topoOrder) {
            for (WeightedEdge edge : dag.adj(u)) {
                int v = edge.to();
                int newDist = dist[u] + edge.weight();
                if (newDist > dist[v]) {
                    dist[v] = newDist;
                    parent[v] = u;
                }
            }
        }
    }

    public int getCriticalPathLength() {
        int maxDist = Integer.MIN_VALUE;
        for (int d : dist) {
            if (d > maxDist) maxDist = d;
        }
        return maxDist;
    }

    public List<Integer> getCriticalPath() {
        int maxDist = Integer.MIN_VALUE;
        int endNode = -1;

        for (int i = 0; i < dist.length; i++) {
            if (dist[i] > maxDist) {
                maxDist = dist[i];
                endNode = i;
            }
        }

        if (endNode == -1) return Collections.emptyList();

        List<Integer> path = new ArrayList<>();
        for (int u = endNode; u != -1; u = parent[u]) {
            path.add(u);
        }
        Collections.reverse(path);
        return path;
    }

    public int[] getDistances() { return dist; }
}