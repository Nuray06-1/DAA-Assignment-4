package graph.util;

import java.util.ArrayList;
import java.util.List;

public class IdMaps {
    private final int[] compId;
    private final List<List<Integer>> components;

    public IdMaps(int[] compId, List<List<Integer>> components) {
        this.compId = compId;
        this.components = new ArrayList<>(components);
    }
    public int[] compId() { return compId; }
    public List<List<Integer>> components() { return components; }
}
