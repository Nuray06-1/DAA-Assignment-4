package app;

import com.fasterxml.jackson.databind.ObjectMapper;
import graph.dagsp.DAGLongestPath;
import graph.dagsp.DAGShortestPath;
import graph.util.*;
import graph.util.JsonGraphIO.SimpleGraph;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

public class RunDAGSP {
    private static void usage() {
        System.out.println("Usage: java -jar smart-city-graph-1.0.0-jar-with-dependencies.jar --input data/tasks.json --outDir out --runName run2");
    }

    public static void main(String[] args) throws Exception {
        Map<String, String> cli = parseArgs(args);
        if (!cli.containsKey("input") || !cli.containsKey("outDir")) {
            usage();
            return;
        }

        Path outDir = Path.of(cli.get("outDir"));
        String runName = cli.getOrDefault("runName", "run2");
        Path runDir = outDir.resolve(runName);
        Files.createDirectories(runDir);

        SimpleGraph condensation = readCondensationGraph(Path.of("out/run1/condensation.json"));
        List<Integer> topoOrder = readTopoOrder(Path.of("out/run1/topo_components.txt"));

        System.out.println("DAG nodes: " + condensation.nodes);
        System.out.println("DAG edges: " + condensation.edges.size());
        System.out.println("Topo order: " + topoOrder);

        WeightedGraph weightedDAG = createWeightedDAG(condensation);

        Metrics metrics = new MetricsImpl();

        metrics.timeStart("SHORTEST_PATH");
        DAGShortestPath shortestPath = new DAGShortestPath(weightedDAG, topoOrder);
        int source = 0; // источник - первая компонента в топологическом порядке
        shortestPath.findShortestPaths(source, metrics);
        metrics.timeEnd("SHORTEST_PATH");

        metrics.timeStart("LONGEST_PATH");
        DAGLongestPath longestPath = new DAGLongestPath(weightedDAG, topoOrder);
        longestPath.findLongestPaths(metrics);
        metrics.timeEnd("LONGEST_PATH");

        ObjectMapper om = new ObjectMapper();

        int[] shortestDistances = shortestPath.getDistances();
        Map<String, Object> spResults = new LinkedHashMap<>();
        spResults.put("source", source);
        spResults.put("distances", createDistanceMap(shortestDistances));
        spResults.put("sample_path", shortestPath.reconstructPath(findReachableTarget(shortestDistances)));
        om.writerWithDefaultPrettyPrinter().writeValue(runDir.resolve("shortest_path.json").toFile(), spResults);

        Map<String, Object> lpResults = new LinkedHashMap<>();
        lpResults.put("critical_path_length", longestPath.getCriticalPathLength());
        lpResults.put("critical_path", longestPath.getCriticalPath());
        lpResults.put("distances", createDistanceMap(longestPath.getDistances()));
        om.writerWithDefaultPrettyPrinter().writeValue(runDir.resolve("longest_path.json").toFile(), lpResults);

        om.writerWithDefaultPrettyPrinter().writeValue(runDir.resolve("metrics_dagsp.json").toFile(),
                Map.of("counters", metrics.counters(), "timesNs", metrics.timesNs()));

        om.writerWithDefaultPrettyPrinter().writeValue(runDir.resolve("weighted_dag.json").toFile(),
                createWeightedGraphOutput(weightedDAG));

        System.out.println("DAG SP/LP Done. Outputs at: " + runDir.toAbsolutePath());
        System.out.println("Critical path length: " + longestPath.getCriticalPathLength());
        System.out.println("Critical path: " + longestPath.getCriticalPath());
    }

    private static SimpleGraph readCondensationGraph(Path path) throws Exception {
        ObjectMapper om = new ObjectMapper();
        return om.readValue(path.toFile(), SimpleGraph.class);
    }

    private static List<Integer> readTopoOrder(Path path) throws Exception {
        String content = Files.readString(path).trim();
        String[] parts = content.split(",");
        List<Integer> order = new ArrayList<>();
        for (String part : parts) {
            order.add(Integer.parseInt(part.trim()));
        }
        return order;
    }

    private static WeightedGraph createWeightedDAG(SimpleGraph condensation) {
        WeightedGraph dag = new WeightedGraph(condensation.nodes.size());
        Random random = new Random(42);

        for (JsonGraphIO.Pair edge : condensation.edges) {
            int weight = random.nextInt(10) + 1;
            dag.addEdge(edge.from, edge.to, weight);
        }
        return dag;
    }

    private static Map<String, Integer> createDistanceMap(int[] distances) {
        Map<String, Integer> map = new LinkedHashMap<>();
        for (int i = 0; i < distances.length; i++) {
            if (distances[i] != Integer.MAX_VALUE && distances[i] != Integer.MIN_VALUE) {
                map.put(String.valueOf(i), distances[i]);
            }
        }
        return map;
    }

    private static int findReachableTarget(int[] distances) {
        for (int i = 0; i < distances.length; i++) {
            if (distances[i] != Integer.MAX_VALUE && distances[i] != 0) {
                return i;
            }
        }
        return 0;
    }

    private static Map<String, Object> createWeightedGraphOutput(WeightedGraph dag) {
        Map<String, Object> output = new LinkedHashMap<>();
        output.put("nodes", List.of(0, 1, 2, 3, 4, 5)); // компоненты 0-5

        List<Map<String, Object>> edges = new ArrayList<>();
        for (int u = 0; u < dag.n(); u++) {
            for (WeightedEdge edge : dag.adj(u)) {
                Map<String, Object> edgeMap = new LinkedHashMap<>();
                edgeMap.put("from", u);
                edgeMap.put("to", edge.to());
                edgeMap.put("weight", edge.weight());
                edges.add(edgeMap);
            }
        }
        output.put("edges", edges);
        return output;
    }

    private static Map<String, String> parseArgs(String[] args) {
        Map<String, String> m = new HashMap<>();
        for (int i = 0; i < args.length - 1; i++) {
            if (args[i].equals("--input")) m.put("input", args[i + 1]);
            if (args[i].equals("--outDir")) m.put("outDir", args[i + 1]);
            if (args[i].equals("--runName")) m.put("runName", args[i + 1]);
        }
        return m;
    }
}