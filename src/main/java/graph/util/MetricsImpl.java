package graph.util;

import java.util.HashMap;
import java.util.Map;

public class MetricsImpl implements Metrics {
    private final Map<String, Long> cnt = new HashMap<>();
    private final Map<String, Long> tStart = new HashMap<>();
    private final Map<String, Long> tElapsed = new HashMap<>();

    private void inc(String k) { cnt.put(k, cnt.getOrDefault(k, 0L) + 1); }

    @Override public void incDfsCalls() { inc("dfsCalls"); }
    @Override public void incDfsEdge()  { inc("dfsEdges"); }
    @Override public void incQueuePush(){ inc("queuePush"); }
    @Override public void incQueuePop() { inc("queuePop"); }
    @Override public void incRelaxations() { inc("relaxations");
    }

    @Override public void timeStart(String phase) { tStart.put(phase, System.nanoTime()); }

    @Override public void timeEnd(String phase) {
        Long st = tStart.get(phase);
        if (st != null) tElapsed.put(phase, System.nanoTime() - st);
    }

    @Override public Map<String, Long> counters() { return cnt; }
    @Override public Map<String, Long> timesNs()  { return tElapsed; }
}
