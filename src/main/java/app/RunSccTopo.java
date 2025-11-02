package app;

import com.fasterxml.jackson.databind.ObjectMapper;
import graph.scc.CondensationBuilder;
import graph.scc.TarjanSCC;
import graph.topo.KahnToposort;
import graph.util.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

public class RunSccTopo {
    private static void usage() {
        System.out.println("Usage: java -jar smart-city-graph-1.0.0-jar-with-dependencies.jar --input data/tasks.json --outDir out");
    }

    public static void main(String[] args) throws Exception {
        Map<String, String> cli = parseArgs(args);
        if (!cli.containsKey("input") || !cli.containsKey("outDir")) {
            usage();
            return;
        }
        Path input = Path.of(cli.get("input"));
        Path outDir = Path.of(cli.get("outDir"));
        Files.createDirectories(outDir);

        // Read tasks.json
        JsonGraphIO.TaskInput in = JsonGraphIO.readTaskInput(input.toFile());

        // Build graph (ignoring weights for SCC/Topo)
        Graph g = new Graph(in.n);
        for (JsonGraphIO.EdgeEntry e : in.edges) {
            g.addEdge(e.u, e.v);
        }

        Metrics metrics = new MetricsImpl();

        // Tarjan SCC
        metrics.timeStart("SCC");
        TarjanSCC tarjan = new TarjanSCC(g, metrics);
        tarjan.run();
        metrics.timeEnd("SCC");

        IdMaps maps = new IdMaps(tarjan.getCompId(), tarjan.getComponents());

        // Condensation
        metrics.timeStart("CONDENSATION");
        CondensationBuilder cond = new CondensationBuilder(g, maps);
        Graph dag = cond.build();
        metrics.timeEnd("CONDENSATION");

        // Topo sort
        metrics.timeStart("TOPO");
        List<Integer> topo = KahnToposort.sort(dag, metrics);
        metrics.timeEnd("TOPO");

        // Outputs
        ObjectMapper om = new ObjectMapper();

        // scc_list.json
        JsonGraphIO.SccList sccOut = new JsonGraphIO.SccList();
        for (int cid = 0; cid < maps.components().size(); cid++) {
            List<Integer> verts = maps.components().get(cid);
            sccOut.components.add(new JsonGraphIO.SccComponent(cid, verts, verts.size()));
        }
        om.writerWithDefaultPrettyPrinter().writeValue(outDir.resolve("scc_list.json").toFile(), sccOut);

        // scc_map.json
        Map<String, Integer> v2c = new LinkedHashMap<>();
        for (int v = 0; v < g.n(); v++) v2c.put(String.valueOf(v), maps.compId()[v]);
        om.writerWithDefaultPrettyPrinter().writeValue(outDir.resolve("scc_map.json").toFile(),
                Map.of("vertexToComp", v2c));

        // condensation.json
        JsonGraphIO.SimpleGraph cg = new JsonGraphIO.SimpleGraph();
        for (int i = 0; i < dag.n(); i++) cg.nodes.add(i);
        Set<String> uniq = new LinkedHashSet<>();
        for (int u = 0; u < dag.n(); u++) {
            for (int v : dag.adj(u)) {
                String key = u + "->" + v;
                if (uniq.add(key)) cg.edges.add(new JsonGraphIO.Pair(u, v));
            }
        }
        om.writerWithDefaultPrettyPrinter().writeValue(outDir.resolve("condensation.json").toFile(), cg);

        // topo_components.txt
        Files.writeString(outDir.resolve("topo_components.txt"), joinInts(topo));

        // topo_tasks.txt: groups by topo order
        StringBuilder sb = new StringBuilder();
        for (int cid : topo) {
            sb.append(maps.components().get(cid).size() == 1
                    ? "[" + maps.components().get(cid).get(0) + "]"
                    : "[" + joinInts(maps.components().get(cid)) + "]");
            sb.append(" ");
        }
        Files.writeString(outDir.resolve("topo_tasks.txt"), sb.toString().trim());

        // metrics.json
        om.writerWithDefaultPrettyPrinter().writeValue(outDir.resolve("metrics.json").toFile(),
                Map.of("counters", metrics.counters(), "timesNs", metrics.timesNs()));

        System.out.println("Done. Outputs at: " + outDir.toAbsolutePath());
    }

    private static Map<String, String> parseArgs(String[] args) {
        Map<String, String> m = new HashMap<>();
        for (int i = 0; i < args.length - 1; i++) {
            if (args[i].equals("--input")) m.put("input", args[i + 1]);
            if (args[i].equals("--outDir")) m.put("outDir", args[i + 1]);
        }
        return m;
    }

    private static String joinInts(Collection<Integer> a) {
        StringBuilder sb = new StringBuilder();
        boolean first = true;
        for (int x : a) {
            if (!first) sb.append(",");
            sb.append(x);
            first = false;
        }
        return sb.toString();
    }
}
