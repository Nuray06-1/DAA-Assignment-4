package graph.scc;

import graph.util.Graph;
import graph.util.Metrics;

import java.util.ArrayList;
import java.util.List;
import java.util.Stack;

public class TarjanSCC {
    private final Graph g;
    private final Metrics m;

    private int timer = 0, compCount = 0;
    private final int[] disc, low, compId;
    private final boolean[] onStack;
    private final Stack<Integer> st = new Stack<>();
    private final List<List<Integer>> comps = new ArrayList<>();

    public TarjanSCC(Graph g, Metrics m) {
        this.g = g; this.m = m;
        int n = g.n();
        disc = new int[n];
        low  = new int[n];
        compId = new int[n];
        onStack = new boolean[n];
        for (int i = 0; i < n; i++) { disc[i] = -1; compId[i] = -1; }
    }

    public void run() {
        for (int v = 0; v < g.n(); v++) if (disc[v] == -1) dfs(v);
    }

    private void dfs(int v) {
        m.incDfsCalls();
        disc[v] = low[v] = timer++;
        st.push(v); onStack[v] = true;

        for (int w : g.adj(v)) {
            m.incDfsEdge();
            if (disc[w] == -1) {
                dfs(w);
                low[v] = Math.min(low[v], low[w]);
            } else if (onStack[w]) {
                low[v] = Math.min(low[v], disc[w]);
            }
        }
        if (low[v] == disc[v]) {
            List<Integer> comp = new ArrayList<>();
            while (true) {
                int x = st.pop();
                onStack[x] = false;
                compId[x] = compCount;
                comp.add(x);
                if (x == v) break;
            }
            comps.add(comp);
            compCount++;
        }
    }

    public int[] getCompId() { return compId; }
    public List<List<Integer>> getComponents() { return comps; }
    public int componentsCount() { return compCount; }
}
