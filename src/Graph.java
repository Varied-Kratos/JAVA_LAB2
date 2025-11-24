
import queue.IntQueue;



public class Graph<T> implements Colors, graph_methods<T>{
    private int size;
    private boolean weighted;
    private int[] dist;
    private int capacity;
    private T[] vertices;
    private int[][] adjMatrix;
    private int[] colors;
    private int time = 0;
    private int[] parent;
    private int[] vTimeIn;
    private int[] vTimeOut;
    private boolean[] isVisited;
    private int[] topSorted;
    private int topSortedIdx;

    public Graph(int capacity, T[] vertices, int[][] adjMatrix, boolean weighted){
        this.weighted = weighted;
        this.capacity = capacity;
        this.size = 0;
        this.vertices = vertices;
        this.adjMatrix = adjMatrix;
    }

    public Graph(int capacity, boolean weighted){
        this.weighted = weighted;
        this.capacity = capacity;
        this.size = 0;
        adjMatrix = new int[capacity][capacity];
        vertices = (T[]) new Object[capacity];

    }

    private void reverseArray(int[] arr){
        int i = 0;
        int j = arr.length-1;
        while(i<j){
            int temp = arr[i];
            arr[i] = arr[j];
            arr[j] = temp;
            ++i;
            --j;
        }
    }

    private void resetColors() throws SizeNotDetermined{
        if(size == 0){
            throw new SizeNotDetermined("Размер графа не определен!");
        }else{
            colors = new int[size];
            for(int i = 0; i < size; ++i){
                colors[i] = WHITE;
            }
        }
    }

    private void initParent() throws SizeNotDetermined{
        if(size == 0) {
            throw new SizeNotDetermined("Размер графа не определен!");
        }else{
            parent = new int[size];
            for(int i = 0; i < size; ++i){
                parent[i] = -1;
            }
        }
    }

    private void initTime() throws SizeNotDetermined{
        if(size == 0){
            throw new SizeNotDetermined("Размер графа не определен!");
        }else{
            vTimeIn = new int[size];
            vTimeOut = new int[size];
            for(int i = 0 ; i < size ; ++i){
                vTimeIn[i] = -1;
                vTimeOut[i] = -1;
            }
            time = 0;
        }
    }

    private void initializeArrays(int capacity) {
        this.colors = new int[capacity];
        this.parent = new int[capacity];
        this.vTimeIn = new int[capacity];
        this.vTimeOut = new int[capacity];

        try {
            resetColors();
        } catch (SizeNotDetermined e) {
            System.out.println(e.getMessage());
            return;
        }
        try {
            initParent();
        } catch (SizeNotDetermined e) {
            System.out.println(e.getMessage());
            return;
        }
        try {
            initTime();
        } catch (SizeNotDetermined e) {
            System.out.println(e.getMessage());
            return;
        }
    }

    private void resizeArrays(int newCapacity){

        T[] newVertices = (T[]) new Object[newCapacity];
        System.arraycopy(vertices, 0, newVertices, 0, size);
        vertices = newVertices;


        int[][] newAdjMatrix = new int[newCapacity][newCapacity];


        for (int i = 0; i < newCapacity; i++) {
            for (int j = 0; j < newCapacity; j++) {
                newAdjMatrix[i][j] = 0;
            }
        }


        for (int i = 0; i < size; i++) {
            System.arraycopy(adjMatrix[i], 0, newAdjMatrix[i], 0, size);
        }

        adjMatrix = newAdjMatrix;


        this.capacity = newCapacity;


        initializeArrays(newCapacity);


    }


    private int get_id(T vertex){
        for(int i = 0; i < size; ++i) {
            if(vertices[i] != null && vertices[i].equals(vertex)) {
                return i;
            }
        }
        throw new VertexNotFound("Вершина не найдена");
    }


    @Override
    public void addVertex(T v){
        if(size >= vertices.length){
            resizeArrays(vertices.length * 2);
        }
        vertices[size] = v;

        for(int i = 0; i<=size; ++i){
            adjMatrix[size][i] = 0;
            adjMatrix[i][size] = 0;
        }
        ++size;
        System.out.println("Добавлена вершина '" + v + "' (всего: " + size + ")");
    }

    @Override
    public void addEdge(T from, T to, int weight){
        int from_id = -1;
        int to_id = -1;
        try{
            from_id = get_id(from);
            to_id = get_id(to);
        } catch (VertexNotFound e) {
            System.out.println(e.getMessage());
            return;
        }
        adjMatrix[from_id][to_id] = weight;
    }

    @Override
    public void removeVertex(T v) {

        int vertexIndex = -1;
        try{
            vertexIndex = get_id(v);
        }catch(VertexNotFound e){
            System.out.println(e.getMessage());
            return;
        }



        System.out.println("Удаляем вершину: " + v + " (индекс: " + vertexIndex + ")");


        for (int i = 0; i < size; i++) {
            adjMatrix[vertexIndex][i] = 0;
            adjMatrix[i][vertexIndex] = 0;
        }


        for (int i = vertexIndex; i < size - 1; i++) {
            vertices[i] = vertices[i + 1];
        }
        vertices[size - 1] = null;



        for (int i = vertexIndex; i < size - 1; i++) {
            for (int j = 0; j < size; j++) {
                adjMatrix[i][j] = adjMatrix[i + 1][j];
            }
        }


        for (int i = 0; i < size; i++) {
            for (int j = vertexIndex; j < size - 1; j++) {
                adjMatrix[i][j] = adjMatrix[i][j + 1];
            }
        }


        for (int i = 0; i < size; i++) {
            adjMatrix[size - 1][i] = 0;
            adjMatrix[i][size - 1] = 0;
        }



        size--;

        System.out.println("Вершина '" + v + "' успешно удалена. Осталось вершин: " + size);
    }
    @Override
    public void removeEdge(T from, T to){
        int from_id = -1;
        int to_id = -1;
        try{
            from_id = get_id(from);
            to_id = get_id(to);
        } catch (VertexNotFound e) {
            System.out.println(e.getMessage());
            return;
        }
        adjMatrix[from_id][to_id] = 0;
    }
    @Override
    public T[] getAdjacent(T v) {
        int v_id = -1;
        try {
            v_id = get_id(v);
        } catch (VertexNotFound e) {
            System.out.println(e.getMessage());
            return (T[]) new Object[0];
        }


        int count = 0;
        for (int i = 0; i < size; i++) {
            if (vertices[i] != null && adjMatrix[v_id][i] != 0) {
                count++;
            }
        }

        T[] adjacent = (T[]) new Object[count];
        int idx = 0;

        for (int i = 0; i < size; i++) {
            if (vertices[i] != null && adjMatrix[v_id][i] != 0) {
                adjacent[idx++] = vertices[i];
            }
        }

        return adjacent;
    }

    @Override
    public boolean hasCycle(){
        try{
            resetColors();
        } catch (SizeNotDetermined e) {
            System.out.println(e.getMessage());
            return false;
        }
        for(int i = 0; i < size; ++i){
            if(HasCycleDfs(i)){
                return true;
            }
        }
        return false;
    }

    boolean HasCycleDfs(int v){

        colors[v] = GREY;
        for(int u = 0; u < size; ++u){
            if(adjMatrix[v][u] != 0 && colors[u] == GREY){
                return true;
            }
            if(adjMatrix[v][u] != 0 && colors[u] == WHITE){
                if(HasCycleDfs(u)){
                    return true;
                }
            }
        }
        colors[v] = BLACK;
        return false;
    }

    @Override
    public void bfs(T start){
        int start_id = -1;
        try {
            start_id = get_id(start);
        } catch (VertexNotFound e) {
            System.out.println(e.getMessage());
            return;
        }



        try{
            initParent();
        } catch (SizeNotDetermined e) {
            System.out.println(e.getMessage());
            return;
        }

        dist = new int[size];


        for(int i = 0; i < size; ++i){
            dist[i] = Integer.MAX_VALUE;
        }

        dist[start_id] = 0;
        IntQueue q = new IntQueue();



        q.enqueue(start_id);
        System.out.println("\n=== BFS начинает с вершины '" + vertices[start_id] + "' ===");
        while(!q.isEmpty()){
            int v = q.dequeue();
            System.out.println("Обрабатываем вершину '" + vertices[v] + "' (ребер от старта: " + dist[v] + ")");
            for(int u = 0; u < size; ++u){
                if(adjMatrix[v][u]!=0 && dist[u] == Integer.MAX_VALUE){
                    dist[u] = dist[v] + 1;
                    parent[u] =v;
                    q.enqueue(u);
                    System.out.println("  Нашли соседа: '" + vertices[u] + "' -> ребер от старта: " + dist[u]);
                }
            }
        }
        printBFS(start_id);

    }


    private void printBFS(int startId) {
        System.out.println("\n=== РЕЗУЛЬТАТЫ BFS ===");


        int maxVertexWidth = "Вершина".length();
        int maxParentWidth = "Родитель".length();
        int maxHopsWidth = "Ребер от старта".length();

        for (int i = 0; i < size; i++) {
            maxVertexWidth = Math.max(maxVertexWidth, ("'" + vertices[i] + "'").length());
            String parentStr = (parent[i] == -1) ? "null" : "'" + vertices[parent[i]] + "'";
            maxParentWidth = Math.max(maxParentWidth, parentStr.length());
            maxHopsWidth = Math.max(maxHopsWidth, String.valueOf(dist[i]).length());
        }


        maxVertexWidth += 4;
        maxParentWidth += 4;
        maxHopsWidth += 4;

        String border = "+" + "-".repeat(maxVertexWidth) + "+" + "-".repeat(maxParentWidth) +
                "+" + "-".repeat(maxHopsWidth) + "+";


        System.out.println(border);
        System.out.printf("|%s|%s|%s|%n",
                centerText("Вершина", maxVertexWidth),
                centerText("Родитель", maxParentWidth),
                centerText("Ребер от старта", maxHopsWidth));
        System.out.println(border);


        for (int i = 0; i < size; i++) {
            String vertexStr = "'" + vertices[i] + "'";
            String parentStr = (parent[i] == -1) ? "null" : "'" + vertices[parent[i]] + "'";
            String hopsStr = (dist[i] == Integer.MAX_VALUE) ? "inf" : String.valueOf(dist[i]);

            System.out.printf("|%s|%s|%s|%n",
                    centerText(vertexStr, maxVertexWidth),
                    centerText(parentStr, maxParentWidth),
                    centerText(hopsStr, maxHopsWidth));
        }

        System.out.println(border);


        System.out.println("\nСтартовая вершина: '" + vertices[startId] + "'");
        System.out.println("inf - вершина недостижима из стартовой");
        System.out.println("Примечание: 'Ребер от старта' - минимальное количество ребер, не учитывает веса");
    }


    @Override
    public void topSort(){
        try{
            resetColors();
        } catch (SizeNotDetermined e) {
            System.out.println(e.getMessage());
            return;
        }
        topSorted = new int[size];
        topSortedIdx = 0;
        for(int v = 0; v < size; ++v){
            if(colors[v] == WHITE){
                if (!topSortDfs(v)){
                    System.out.println("Невозможно отсортировать!");
                    return;
                }
            }

        }

        reverseArray(topSorted);

        printTopSort();
    }

    boolean topSortDfs(int v_id){
        colors[v_id] = GREY;

        for(int u = 0; u < size; ++u){
            if(adjMatrix[v_id][u] != 0 && colors[u] == GREY){
                return false;
            }
            if(adjMatrix[v_id][u] != 0 && colors[u] == WHITE){
                if(!topSortDfs(u)){
                    return false;
                }
            }
        }
        colors[v_id] = BLACK;
        topSorted[topSortedIdx++] = v_id;
        return true;
    }

    private void printTopSort() {
        System.out.println("\n=== ТОПОЛОГИЧЕСКАЯ СОРТИРОВКА ===");
        System.out.print("Порядок: ");
        for (int i = 0; i < topSortedIdx; i++) {
            System.out.print(vertices[topSorted[i]]);
            if (i < topSortedIdx - 1) {
                System.out.print(" → ");
            }
        }
        System.out.println();
    }

    @Override
    public int getDist(T start, T end) {
        int start_id = -1;
        int end_id = -1;
        try {
            start_id = get_id(start);
            end_id = get_id(end);
        } catch (VertexNotFound e) {
            System.out.println(e.getMessage());
            return -1;
        }

        if (!weighted) {
            silent_bfs(start);
            int distance = dist[end_id];
            return (distance == Integer.MAX_VALUE) ? -1 : distance;
        }


        try {
            initParent();
        } catch (SizeNotDetermined e) {
            System.out.println(e.getMessage());
            return -1;
        }

        dist = new int[size];
        for (int i = 0; i < size; ++i) {
            dist[i] = Integer.MAX_VALUE;
        }
        dist[start_id] = 0;


        for (int i = 0; i < size - 1; i++) {
            for (int u = 0; u < size; u++) {
                if (dist[u] == Integer.MAX_VALUE) continue;
                for (int v = 0; v < size; v++) {
                    if (adjMatrix[u][v] != 0) {
                        Relax(u, v);
                    }
                }
            }
        }

        printShortestPath(start_id, end_id);
        return (dist[end_id] == Integer.MAX_VALUE) ? -1 : dist[end_id];
    }

    private void silent_bfs(T start) {
        int start_id = -1;
        try {
            start_id = get_id(start);
        } catch (VertexNotFound e) {
            return;
        }

        try {
            initParent();
        } catch (SizeNotDetermined e) {
            return;
        }

        dist = new int[size];
        for (int i = 0; i < size; ++i) {
            dist[i] = Integer.MAX_VALUE;
            parent[i] = -1;
        }
        dist[start_id] = 0;

        IntQueue q = new IntQueue();
        q.enqueue(start_id);

        while (!q.isEmpty()) {
            int v = q.dequeue();
            for (int u = 0; u < size; ++u) {
                if (adjMatrix[v][u] != 0 && dist[u] == Integer.MAX_VALUE) {
                    dist[u] = dist[v] + 1;
                    parent[u] = v;
                    q.enqueue(u);
                }
            }
        }
    }

    private void Relax(int u, int v) {
        if (dist[u] != Integer.MAX_VALUE) {
            int newDist = dist[u] + adjMatrix[u][v];
            if (newDist < dist[v]) {
                dist[v] = newDist;
                parent[v] = u;
            }
        }
    }
    private void printShortestPath(int startId, int endId) {
        System.out.println("\n=== ФОРД-БЕЛЛМАН: КРАТЧАЙШИЙ ПУТЬ ===");

        if (dist[endId] == Integer.MAX_VALUE) {
            System.out.println("Путь от '" + vertices[startId] + "' до '" + vertices[endId] + "' не существует");
            return;
        }


        System.out.println("Длина пути: " + dist[endId]);
        System.out.print("Путь: ");


        int pathLength = 0;
        int current = endId;
        while (current != -1) {
            pathLength++;
            current = parent[current];
        }


        int[] path = new int[pathLength];
        current = endId;
        for (int i = pathLength - 1; i >= 0; i--) {
            path[i] = current;
            current = parent[current];
        }


        for (int i = 0; i < pathLength; i++) {
            System.out.print(vertices[path[i]]);
            if (i < pathLength - 1) {
                System.out.print(" -> ");
            }
        }
        System.out.println();


        printDistancesTable(startId);
    }

    private void printDistancesTable(int startId) {
        System.out.println("\n=== РАССТОЯНИЯ ОТ '" + vertices[startId] + "' ===");

        int maxVertexWidth = "Вершина".length();
        int maxDistWidth = "Расстояние".length();
        int maxPathWidth = "Путь".length();

        for (int i = 0; i < size; i++) {
            maxVertexWidth = Math.max(maxVertexWidth, ("'" + vertices[i] + "'").length());
            maxDistWidth = Math.max(maxDistWidth, String.valueOf(dist[i]).length());

            String pathStr = getPathString(startId, i);
            maxPathWidth = Math.max(maxPathWidth, pathStr.length());
        }

        maxVertexWidth += 2;
        maxDistWidth += 2;
        maxPathWidth += 2;

        String border = "+" + "-".repeat(maxVertexWidth) + "+" + "-".repeat(maxDistWidth) + "+" + "-".repeat(maxPathWidth) + "+";

        System.out.println(border);
        System.out.printf("|%-" + maxVertexWidth + "s|%-" + maxDistWidth + "s|%-" + maxPathWidth + "s|%n",
                "Вершина", "Расстояние", "Путь");
        System.out.println(border);

        for (int i = 0; i < size; i++) {
            String vertexStr = "'" + vertices[i] + "'";
            String distStr = (dist[i] == Integer.MAX_VALUE) ? "inf" : String.valueOf(dist[i]);
            String pathStr = getPathString(startId, i);

            System.out.printf("|%-" + maxVertexWidth + "s|%-" + maxDistWidth + "s|%-" + maxPathWidth + "s|%n",
                    vertexStr, distStr, pathStr);
        }

        System.out.println(border);
    }

    private String getPathString(int startId, int targetId) {
        if (dist[targetId] == Integer.MAX_VALUE) {
            return "нет пути";
        }


        int pathLength = 0;
        int current = targetId;
        while (current != -1) {
            pathLength++;
            current = parent[current];
        }


        int[] path = new int[pathLength];
        current = targetId;
        for (int i = pathLength - 1; i >= 0; i--) {
            path[i] = current;
            current = parent[current];
        }


        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < pathLength; i++) {
            sb.append(vertices[path[i]]);
            if (i < pathLength - 1) {
                sb.append("->");
            }
        }
        return sb.toString();
    }



    @Override
    public void dfs(T v){
        try{
            resetColors();
            initParent();
            initTime();
        } catch (SizeNotDetermined e) {
            System.out.println(e.getMessage());
            return;
        }
        int v_id = -1;
        for(int i = 0; i < size; ++i){
            if (vertices[i].equals(v)){
                v_id = i;
            }
        }

        dfs_visit(v_id);
        printDfs();
    }

    void dfs_visit(int v_id){
        colors[v_id] = GREY;
        vTimeIn[v_id] = ++time;

        System.out.println("Вход в вершину '" + vertices[v_id] + "' в time = " + vTimeIn[v_id]);

        for(int u = 0; u < size; u++){
            if(adjMatrix[v_id][u] != 0 && colors[u] == WHITE){
                parent[u] = v_id;
                dfs_visit(u);
            }
        }

        colors[v_id] = BLACK;
        vTimeOut[v_id] = ++time;

        System.out.println("Выход из вершины '" + vertices[v_id] + "' в time = " + vTimeOut[v_id]);
    }

    private void printDfs(){
        System.out.println("\n=== РЕЗУЛЬТАТЫ DFS ===");


        int maxVertexWidth = "Вершина".length();
        int maxParentWidth = "Родитель".length();

        for(int i = 0; i < size; i++){
            maxVertexWidth = Math.max(maxVertexWidth, ("'" + vertices[i] + "'").length());
            String parentStr = (parent[i] == -1) ? "null" : "'" + vertices[parent[i]] + "'";
            maxParentWidth = Math.max(maxParentWidth, parentStr.length());
        }


        maxVertexWidth += 4;
        maxParentWidth += 4;
        int timeInWidth = 15;
        int timeOutWidth = 16;

        String border = "+" + "-".repeat(maxVertexWidth) + "+" + "-".repeat(maxParentWidth) +
                "+" + "-".repeat(timeInWidth) + "+" + "-".repeat(timeOutWidth) + "+";


        System.out.println(border);
        System.out.printf("|%s|%s|%s|%s|%n",
                centerText("Вершина", maxVertexWidth),
                centerText("Родитель", maxParentWidth),
                centerText("Время входа", timeInWidth),
                centerText("Время выхода", timeOutWidth));
        System.out.println(border);


        for(int i = 0; i < size; i++){
            String vertexStr = "'" + vertices[i] + "'";
            String parentStr = (parent[i] == -1) ? "null" : "'" + vertices[parent[i]] + "'";

            System.out.printf("|%s|%s|%s|%s|%n",
                    centerText(vertexStr, maxVertexWidth),
                    centerText(parentStr, maxParentWidth),
                    centerText(String.valueOf(vTimeIn[i]), timeInWidth),
                    centerText(String.valueOf(vTimeOut[i]), timeOutWidth));
        }

        System.out.println(border);
    }


    private String centerText(String text, int width) {
        if (text.length() >= width) {
            return text;
        }
        int padding = width - text.length();
        int left = padding / 2;
        int right = padding - left;
        return " ".repeat(left) + text + " ".repeat(right);
    }
}