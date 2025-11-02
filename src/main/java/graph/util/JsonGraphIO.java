package graph.util;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class JsonGraphIO {
    public static TaskInput readTaskInput(File f) throws Exception {
        ObjectMapper om = new ObjectMapper();
        return om.readValue(f, TaskInput.class);
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class TaskInput {
        public boolean directed;
        public int n;
        public List<EdgeEntry> edges = new ArrayList<>();
        public Integer source;
        public String weight_model;
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class EdgeEntry {
        public int u;
        public int v;
        public Integer w;
    }

    public static class SccList {
        public List<SccComponent> components = new ArrayList<>();
    }
    public static class SccComponent {
        public int id; public List<Integer> vertices; public int size;
        public SccComponent() {}
        public SccComponent(int id, List<Integer> vertices, int size) {
            this.id = id; this.vertices = vertices; this.size = size;
        }
    }

    public static class SimpleGraph {
        public List<Integer> nodes = new ArrayList<>();
        public List<Pair> edges = new ArrayList<>();
    }
    public static class Pair {
        public int from, to;
        public Pair() {}
        public Pair(int from, int to) { this.from = from; this.to = to; }
    }
}
