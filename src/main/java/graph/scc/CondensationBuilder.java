package graph.scc;

import graph.util.Graph;
import graph.util.IdMaps;

import java.util.HashSet;
import java.util.Set;

public class CondensationBuilder {
    private final Graph g;
    private final IdMaps maps;

    public CondensationBuilder(Graph g, IdMaps maps) {
        this.g = g; this.maps = maps;
    }

    public Graph build() {
        int comps = maps.components().size();
        Graph dag = new Graph(comps);
        Set<Long> seen = new HashSet<>();
        for (int u = 0; u < g.n(); u++) {
            int cu = maps.compId()[u];
            for (int v : g.adj(u)) {
                int cv = maps.compId()[v];
                if (cu != cv) {
                    long key = (((long)cu) << 32) ^ (cv & 0xffffffffL);
                    if (seen.add(key)) dag.addEdge(cu, cv);
                }
            }
        }
        return dag;
    }
}
