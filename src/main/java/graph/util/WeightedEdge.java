package graph.util;

public record WeightedEdge(int to, int weight) {
    @Override
    public String toString() {
        return "->" + to + "(" + weight + ")";
    }
}