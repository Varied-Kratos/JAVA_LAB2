public interface graph_methods<V> {
    void addVertex(V v);
    void addEdge(V from, V to, int weight);
    void removeVertex(V v);
    void removeEdge(V from, V to);
    V[] getAdjacent(V v);
    void dfs(V start);
    void bfs(V start);
    void topSort();
    int getDist(V start, V end);
    boolean hasCycle();

}
