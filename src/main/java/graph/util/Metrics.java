package graph.util;

import java.util.Map;

public interface Metrics {
    void incDfsCalls();
    void incDfsEdge();
    void incQueuePush();
    void incQueuePop();
    void incRelaxations();

    void timeStart(String phase);
    void timeEnd(String phase);

    Map<String, Long> counters();
    Map<String, Long> timesNs();
}
