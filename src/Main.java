import java.io.*;
import java.util.Scanner;

public class Main {
    private static Graph<String> currentGraph;
    private static Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        System.out.println("=== КОНСОЛЬНЫЙ ИНТЕРФЕЙС ДЛЯ РАБОТЫ С ГРАФАМИ ===");

        while (true) {
            printMenu();
            String choice = scanner.nextLine();

            switch (choice) {
                case "1":
                    createNewGraph();
                    break;
                case "2":
                    loadGraphFromFile();
                    break;
                case "3":
                    saveGraphToFile();
                    break;
                case "4":
                    addVertex();
                    break;
                case "5":
                    addEdge();
                    break;
                case "6":
                    removeVertex();
                    break;
                case "7":
                    removeEdge();
                    break;
                case "8":
                    showAdjacent();
                    break;
                case "9":
                    runBFS();
                    break;
                case "10":
                    runDFS();
                    break;
                case "11":
                    runTopSort();
                    break;
                case "12":
                    findShortestPath();
                    break;
                case "13":
                    checkCycle();
                    break;
                case "14":
                    showGraphInfo();
                    break;
                case "15":
                    addMultipleEdges();
                    break;
                case "0":
                    System.out.println("Выход из программы...");
                    return;
                default:
                    System.out.println("Неверный выбор! Попробуйте снова.");
            }
        }
    }

    private static void printMenu() {
        System.out.println("\n=== ГЛАВНОЕ МЕНЮ ===");
        System.out.println("1. Создать новый граф");
        System.out.println("2. Загрузить граф из файла");
        System.out.println("3. Сохранить граф в файл");
        System.out.println("4. Добавить вершину");
        System.out.println("5. Добавить ребро");
        System.out.println("6. Удалить вершину");
        System.out.println("7. Удалить ребро");
        System.out.println("8. Показать смежные вершины");
        System.out.println("9. Выполнить BFS");
        System.out.println("10. Выполнить DFS");
        System.out.println("11. Топологическая сортировка");
        System.out.println("12. Найти кратчайший путь");
        System.out.println("13. Проверить на циклы");
        System.out.println("14. Показать информацию о графе");
        System.out.println("15. Добавить несколько ребер");
        System.out.println("0. Выход");
        System.out.print("Выберите действие: ");
    }

    private static void createNewGraph() {
        System.out.println("\n=== СОЗДАНИЕ НОВОГО ГРАФА ===");

        System.out.print("Введите начальную вместимость графа: ");
        int capacity = Integer.parseInt(scanner.nextLine());
        System.out.print("Граф взвешенный? (y/n): ");
        boolean weighted = scanner.nextLine().equalsIgnoreCase("y");

        currentGraph = new Graph<>(capacity, weighted);
        System.out.println("[SUCCESS] Новый граф создан!");
        System.out.println("[SUCCESS] Начальная вместимость: " + capacity);
        System.out.println("[SUCCESS] Тип: " + (weighted ? "ВЗВЕШЕННЫЙ" : "НЕВЗВЕШЕННЫЙ"));
        System.out.println("[SUCCESS] Граф автоматически расширяется при добавлении вершин");


        System.out.println("\n--- ДОБАВЛЕНИЕ ВЕРШИН ---");
        System.out.println("Вводите вершины (для завершения введите 'stop'):");

        int vertexCount = 0;
        while (true) {
            System.out.print("Вершина " + (vertexCount + 1) + ": ");
            String vertex = scanner.nextLine().trim();

            if (vertex.equalsIgnoreCase("stop")) {
                break;
            }
            if (!vertex.isEmpty()) {
                currentGraph.addVertex(vertex);
                vertexCount++;
            }
        }


        if (vertexCount > 0) {
            System.out.println("\n--- ДОБАВЛЕНИЕ РЕБЕР ---");
            addMultipleEdges();
        }

        System.out.println("[SUCCESS] Граф готов к работе! Вершин: " + vertexCount);
    }

    private static void addMultipleEdges() {
        if (currentGraph == null) {
            System.out.println("[FAIL] Сначала создайте граф!");
            return;
        }

        boolean isWeighted = isGraphWeighted();

        System.out.println("\n--- ДОБАВЛЕНИЕ РЕБЕР ---");
        if (isWeighted) {
            System.out.println("Граф ВЗВЕШЕННЫЙ - вводите ребра в формате: из_вершины в_вершину вес");
            System.out.println("Пример: A B 5");
        } else {
            System.out.println("Граф НЕВЗВЕШЕННЫЙ - вводите ребра в формате: из_вершины в_вершину");
            System.out.println("Пример: A B");
            System.out.println("(вес будет автоматически установлен в 1)");
        }
        System.out.println("Для завершения введите 'stop'");

        int edgeCount = 0;
        while (true) {
            System.out.print("Ребро " + (edgeCount + 1) + ": ");
            String input = scanner.nextLine().trim();

            if (input.equalsIgnoreCase("stop")) {
                break;
            }

            String[] parts = input.split("\\s+");

            if (isWeighted) {
                if (parts.length == 3) {
                    try {
                        String from = parts[0];
                        String to = parts[1];
                        int weight = Integer.parseInt(parts[2]);
                        currentGraph.addEdge(from, to, weight);
                        System.out.println("[SUCCESS] Добавлено: " + from + " → " + to + " (вес: " + weight + ")");
                        edgeCount++;
                    } catch (NumberFormatException e) {
                        System.out.println("[FAIL] Ошибка: вес должен быть числом!");
                    }
                } else {
                    System.out.println("[FAIL] Ошибка формата! Используйте: из_вершины в_вершину вес");
                    System.out.println("Пример: A B 5");
                }
            } else {
                if (parts.length == 2) {
                    String from = parts[0];
                    String to = parts[1];
                    currentGraph.addEdge(from, to, 1);
                    System.out.println("[SUCCESS] Добавлено: " + from + " → " + to);
                    edgeCount++;
                } else {
                    System.out.println("[FAIL] Ошибка формата! Используйте: из_вершины в_вершину");
                    System.out.println("Пример: A B");
                }
            }
        }
        System.out.println("[SUCCESS] Добавлено ребер: " + edgeCount);
    }

    private static void saveGraphToFile() {
        if (currentGraph == null) {
            System.out.println("[FAIL] Сначала создайте граф!");
            return;
        }

        System.out.print("Введите имя файла для сохранения: ");
        String filename = scanner.nextLine();

        try (PrintWriter writer = new PrintWriter(new FileWriter(filename))) {
            int size = getGraphSize();
            boolean weighted = isGraphWeighted();
            int capacity = getGraphCapacity();
            String[] vertices = getGraphVertices();
            int[][] adjMatrix = getGraphAdjMatrix();


            writer.println("GRAPH_DATA");
            writer.println(size);
            writer.println(weighted);
            writer.println(capacity);


            writer.println("VERTICES");
            for (int i = 0; i < size; i++) {
                writer.println(vertices[i] != null ? vertices[i] : "null");
            }


            writer.println("ADJACENCY_MATRIX");
            for (int i = 0; i < size; i++) {
                for (int j = 0; j < size; j++) {
                    writer.print(adjMatrix[i][j]);
                    if (j < size - 1) {
                        writer.print(" ");
                    }
                }
                writer.println();
            }

            System.out.println("[SUCCESS] Граф сохранен в файл: " + filename);
            System.out.println("  Вершин: " + size + ", Тип: " + (weighted ? "взвешенный" : "невзвешенный"));

        } catch (IOException e) {
            System.out.println("[FAIL] Ошибка при сохранении: " + e.getMessage());
        }
    }

    private static void loadGraphFromFile() {
        System.out.print("Введите имя файла для загрузки: ");
        String filename = scanner.nextLine();

        try (BufferedReader reader = new BufferedReader(new FileReader(filename))) {

            String header = reader.readLine();
            if (!"GRAPH_DATA".equals(header)) {
                System.out.println("[FAIL] Неверный формат файла!");
                return;
            }

            int size = Integer.parseInt(reader.readLine());
            boolean weighted = Boolean.parseBoolean(reader.readLine());
            int capacity = Integer.parseInt(reader.readLine());


            String verticesHeader = reader.readLine();
            if (!"VERTICES".equals(verticesHeader)) {
                System.out.println("[FAIL] Ошибка: ожидался раздел VERTICES");
                return;
            }


            String[] vertices = new String[capacity];
            for (int i = 0; i < size; i++) {
                String vertex = reader.readLine();
                vertices[i] = "null".equals(vertex) ? null : vertex;
            }


            String matrixHeader = reader.readLine();
            if (!"ADJACENCY_MATRIX".equals(matrixHeader)) {
                System.out.println("[FAIL] Ошибка: ожидался раздел ADJACENCY_MATRIX");
                return;
            }


            int[][] adjMatrix = new int[capacity][capacity];
            for (int i = 0; i < size; i++) {
                String[] weights = reader.readLine().split(" ");
                for (int j = 0; j < size; j++) {
                    adjMatrix[i][j] = Integer.parseInt(weights[j]);
                }
            }


            currentGraph = new Graph<>(capacity, weighted);


            for (int i = 0; i < size; i++) {
                if (vertices[i] != null) {
                    currentGraph.addVertex(vertices[i]);
                }
            }


            for (int i = 0; i < size; i++) {
                for (int j = 0; j < size; j++) {
                    if (adjMatrix[i][j] != 0 && vertices[i] != null && vertices[j] != null) {
                        currentGraph.addEdge(vertices[i], vertices[j], adjMatrix[i][j]);
                    }
                }
            }

            System.out.println("[SUCCESS] Граф загружен из файла: " + filename);
            System.out.println("  Вершин: " + size + ", Тип: " + (weighted ? "взвешенный" : "невзвешенный"));

        } catch (FileNotFoundException e) {
            System.out.println("[FAIL] Файл не найден: " + filename);
        } catch (IOException e) {
            System.out.println("[FAIL] Ошибка чтения файла: " + e.getMessage());
        } catch (NumberFormatException e) {
            System.out.println("[FAIL] Ошибка формата данных в файле");
        } catch (Exception e) {
            System.out.println("[FAIL] Ошибка при загрузке: " + e.getMessage());
        }
    }

    private static void addVertex() {
        if (currentGraph == null) {
            System.out.println("[FAIL] Сначала создайте граф!");
            return;
        }

        System.out.print("Введите имя вершины: ");
        String vertex = scanner.nextLine().trim();

        if (vertex.isEmpty()) {
            System.out.println("[FAIL] Имя вершины не может быть пустым!");
            return;
        }

        currentGraph.addVertex(vertex);
    }

    private static void addEdge() {
        if (currentGraph == null) {
            System.out.println("[FAIL] Сначала создайте граф!");
            return;
        }

        boolean isWeighted = isGraphWeighted();

        System.out.print("Введите начальную вершину: ");
        String from = scanner.nextLine();
        System.out.print("Введите конечную вершину: ");
        String to = scanner.nextLine();

        if (isWeighted) {
            System.out.print("Введите вес ребра: ");
            try {
                int weight = Integer.parseInt(scanner.nextLine());
                currentGraph.addEdge(from, to, weight);
                System.out.println("[SUCCESS] Добавлено взвешенное ребро: " + from + " → " + to + " (вес: " + weight + ")");
            } catch (NumberFormatException e) {
                System.out.println("[FAIL] Ошибка: вес должен быть числом!");
            }
        } else {
            currentGraph.addEdge(from, to, 1);
            System.out.println("[SUCCESS] Добавлено невзвешенное ребро: " + from + " → " + to);
        }
    }

    private static void removeVertex() {
        if (currentGraph == null) {
            System.out.println("[FAIL] Сначала создайте граф!");
            return;
        }

        System.out.print("Введите имя вершины для удаления: ");
        String vertex = scanner.nextLine();
        currentGraph.removeVertex(vertex);
    }

    private static void removeEdge() {
        if (currentGraph == null) {
            System.out.println("[FAIL] Сначала создайте граф!");
            return;
        }

        System.out.print("Введите начальную вершину: ");
        String from = scanner.nextLine();
        System.out.print("Введите конечную вершину: ");
        String to = scanner.nextLine();

        currentGraph.removeEdge(from, to);
        System.out.println("[SUCCESS] Ребро " + from + " → " + to + " удалено");
    }

    private static void showAdjacent() {
        if (currentGraph == null) {
            System.out.println("[FAIL] Сначала создайте граф!");
            return;
        }

        System.out.print("Введите вершину: ");
        String vertex = scanner.nextLine();

        Object[] adjacent = currentGraph.getAdjacent(vertex);
        if (adjacent.length == 0) {
            System.out.println("Нет смежных вершин");
        } else {
            System.out.print("Смежные вершины: ");
            for (int i = 0; i < adjacent.length; i++) {
                System.out.print(adjacent[i]);
                if (i < adjacent.length - 1) {
                    System.out.print(", ");
                }
            }
            System.out.println();
        }
    }

    private static void runBFS() {
        if (currentGraph == null) {
            System.out.println("[FAIL] Сначала создайте граф!");
            return;
        }

        System.out.print("Введите стартовую вершину: ");
        String start = scanner.nextLine();
        currentGraph.bfs(start);
    }

    private static void runDFS() {
        if (currentGraph == null) {
            System.out.println("[FAIL] Сначала создайте граф!");
            return;
        }

        System.out.print("Введите стартовую вершину: ");
        String start = scanner.nextLine();
        currentGraph.dfs(start);
    }

    private static void runTopSort() {
        if (currentGraph == null) {
            System.out.println("[FAIL] Сначала создайте граф!");
            return;
        }

        currentGraph.topSort();
    }

    private static void findShortestPath() {
        if (currentGraph == null) {
            System.out.println("[FAIL] Сначала создайте граф!");
            return;
        }

        System.out.print("Введите начальную вершину: ");
        String start = scanner.nextLine();
        System.out.print("Введите конечную вершину: ");
        String end = scanner.nextLine();

        int distance = currentGraph.getDist(start, end);
        if (distance == -1) {
            System.out.println("Путь не существует");
        } else {
            System.out.println("Кратчайшее расстояние: " + distance);
        }
    }

    private static void checkCycle() {
        if (currentGraph == null) {
            System.out.println("[FAIL] Сначала создайте граф!");
            return;
        }

        boolean hasCycle = currentGraph.hasCycle();
        System.out.println("Граф содержит цикл: " + hasCycle);
    }

    private static void showGraphInfo() {
        if (currentGraph == null) {
            System.out.println("[FAIL] Сначала создайте граф!");
            return;
        }

        System.out.println("\n=== ИНФОРМАЦИЯ О ГРАФЕ ===");
        System.out.println("Текущих вершин: " + getGraphSize());
        System.out.println("Текущая вместимость: " + getGraphCapacity());
        System.out.println("Тип: " + (isGraphWeighted() ? "ВЗВЕШЕННЫЙ" : "НЕВЗВЕШЕННЫЙ"));

        String[] vertices = getGraphVertices();
        System.out.print("Вершины: ");
        for (int i = 0; i < getGraphSize(); i++) {
            if (vertices[i] != null) {
                System.out.print(vertices[i]);
                if (i < getGraphSize() - 1) {
                    System.out.print(", ");
                }
            }
        }
        System.out.println();
    }


    private static int getGraphSize() {
        try {
            java.lang.reflect.Field sizeField = Graph.class.getDeclaredField("size");
            sizeField.setAccessible(true);
            return (int) sizeField.get(currentGraph);
        } catch (Exception e) {
            return 0;
        }
    }

    private static boolean isGraphWeighted() {
        try {
            java.lang.reflect.Field weightedField = Graph.class.getDeclaredField("weighted");
            weightedField.setAccessible(true);
            return (boolean) weightedField.get(currentGraph);
        } catch (Exception e) {
            return false;
        }
    }

    private static int getGraphCapacity() {
        try {
            java.lang.reflect.Field verticesField = Graph.class.getDeclaredField("vertices");
            verticesField.setAccessible(true);
            Object[] vertices = (Object[]) verticesField.get(currentGraph);
            return vertices.length;
        } catch (Exception e) {
            return 0;
        }
    }

    private static String[] getGraphVertices() {
        try {
            java.lang.reflect.Field verticesField = Graph.class.getDeclaredField("vertices");
            verticesField.setAccessible(true);
            Object[] objVertices = (Object[]) verticesField.get(currentGraph);
            String[] vertices = new String[objVertices.length];
            for (int i = 0; i < objVertices.length; i++) {
                vertices[i] = (String) objVertices[i];
            }
            return vertices;
        } catch (Exception e) {
            return new String[0];
        }
    }

    private static int[][] getGraphAdjMatrix() {
        try {
            java.lang.reflect.Field adjMatrixField = Graph.class.getDeclaredField("adjMatrix");
            adjMatrixField.setAccessible(true);
            return (int[][]) adjMatrixField.get(currentGraph);
        } catch (Exception e) {
            return new int[0][0];
        }
    }
}