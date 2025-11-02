package data;

import com.fasterxml.jackson.databind.ObjectMapper;
import graph.util.JsonGraphIO;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

public class GraphGenerator {
    private static final Random random = new Random(42); // для воспроизводимости

    public static void main(String[] args) throws Exception {
        generateAllDatasets();
        System.out.println("All datasets generated in data/ folder");
    }

    public static void generateAllDatasets() throws Exception {
        // Small graphs (6-10 nodes)
        generateDataset("small_1", 6, 8, true);
        generateDataset("small_2", 8, 12, false);
        generateDataset("small_3", 10, 15, true);

        // Medium graphs (10-20 nodes)
        generateDataset("medium_1", 12, 20, true);
        generateDataset("medium_2", 16, 25, false);
        generateDataset("medium_3", 20, 35, true);

        // Large graphs (20-50 nodes)
        generateDataset("large_1", 25, 40, false);
        generateDataset("large_2", 35, 60, true);
        generateDataset("large_3", 50, 80, true);
    }

    private static void generateDataset(String name, int nodes, int edges, boolean includeCycles) throws Exception {
        JsonGraphIO.TaskInput taskInput = new JsonGraphIO.TaskInput();
        taskInput.directed = true;
        taskInput.n = nodes;
        taskInput.source = 0; // источник для shortest path
        taskInput.weight_model = "edge_weights"; // или "node_durations"

        Set<String> edgeSet = new HashSet<>();

        // Добавляем ребра
        for (int i = 0; i < edges; i++) {
            int u = random.nextInt(nodes);
            int v = random.nextInt(nodes);

            // Избегаем петель
            if (u == v) continue;

            String edgeKey = u + "," + v;
            if (edgeSet.add(edgeKey)) {
                JsonGraphIO.EdgeEntry edge = new JsonGraphIO.EdgeEntry();
                edge.u = u;
                edge.v = v;
                edge.w = random.nextInt(10) + 1; // вес от 1 до 10
                taskInput.edges.add(edge);
            }
        }

        // Если нужны циклы, добавляем несколько обратных ребер
        if (includeCycles && !taskInput.edges.isEmpty()) {
            int cyclesToAdd = Math.min(3, taskInput.edges.size() / 4);
            for (int i = 0; i < cyclesToAdd; i++) {
                JsonGraphIO.EdgeEntry forwardEdge = taskInput.edges.get(random.nextInt(taskInput.edges.size()));
                JsonGraphIO.EdgeEntry backwardEdge = new JsonGraphIO.EdgeEntry();
                backwardEdge.u = forwardEdge.v;
                backwardEdge.v = forwardEdge.u;
                backwardEdge.w = random.nextInt(10) + 1;

                String backwardKey = backwardEdge.u + "," + backwardEdge.v;
                if (edgeSet.add(backwardKey)) {
                    taskInput.edges.add(backwardEdge);
                }
            }
        }

        // Сохраняем в файл
        ObjectMapper om = new ObjectMapper();
        Path dataDir = Path.of("data");
        Files.createDirectories(dataDir);
        om.writerWithDefaultPrettyPrinter().writeValue(dataDir.resolve(name + ".json").toFile(), taskInput);
    }
}