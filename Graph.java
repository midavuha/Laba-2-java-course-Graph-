package com.example.laba2withgui;

public class Graph<V> {
    private boolean directed;
    private NewArrayList<V> vertices;
    private NewArrayList<Edge<V>> edges;

    public Graph(boolean directed) {
        this.directed = directed;
        this.vertices = new NewArrayList<>();
        this.edges = new NewArrayList<>();
    }

    public class Edge<V> {
        private V from;
        private V to;
        private int weight;

        public Edge(V from, V to, int weight) {
            this.from = from;
            this.to = to;
            this.weight = weight;
        }

        public boolean connects(V from, V to) {
            return this.from.equals(from) && this.to.equals(to);
        }

        public V getFrom() { return from; }
        public V getTo() { return to; }
        public int getWeight() { return weight; }
    }

    // удаление/добавление ребёр и вершин
    public void addVertex(V v) {
        if (!vertices.contains(v)) {
            vertices.add(v);
        }
    }

    public void addEdge(V from, V to, int weight) {
        addVertex(from);
        addVertex(to);

        for (int i = 0; i < edges.size(); i++) {
            Edge<V> edge = edges.get(i);
            if (edge.connects(from, to)) {
                return;
            }
            if (!directed && edge.connects(to, from)) {
                return;
            }
        }

        edges.add(new Edge<>(from, to, weight));

        if (!directed) {
            edges.add(new Edge<>(to, from, weight));
        }
    }

    public void removeVertex(V v) {
        for (int i = edges.size() - 1; i >= 0; i--) {
            Edge<V> edge = edges.get(i);
            if (edge.getFrom().equals(v) || edge.getTo().equals(v)) {
                edges.remove(i);
            }
        }

        for (int i = 0; i < vertices.size(); i++) {
            if (vertices.get(i).equals(v)) {
                vertices.remove(i);
                break;
            }
        }
    }

    public void removeEdge(V from, V to) {
        for (int i = edges.size() - 1; i >= 0; i--) {
            Edge<V> edge = edges.get(i);
            if (edge.connects(from, to)) {
                edges.remove(i);
            }
            if (!directed && edge.connects(to, from)) {
                edges.remove(i);
            }
        }
    }

    public NewArrayList<V> getAdjacent(V v) {
        NewArrayList<V> adjacent = new NewArrayList<>();

        for (int i = 0; i < edges.size(); i++) {
            Edge<V> edge = edges.get(i);
            if (edge.getFrom().equals(v)) {
                adjacent.add(edge.getTo());
            }
            if (!directed && edge.getTo().equals(v)) {
                adjacent.add(edge.getFrom());
            }
        }

        return adjacent;
    }
    // обход в глубину
    public void dfs(V start) {
        NewArrayList<V> visited = new NewArrayList<>();
        dfsRecursive(start, visited);
        System.out.println();
    }

    private void dfsRecursive(V current, NewArrayList<V> visited) {
        if (visited.contains(current)) {
            return;
        }

        System.out.print(current + " ");
        visited.add(current);

        NewArrayList<V> neighbors = getAdjacent(current);
        for (int i = 0; i < neighbors.size(); i++) {
            dfsRecursive(neighbors.get(i), visited);
        }
    }
    //обход в ширину
    public void bfs(V start) {
        NewArrayList<V> visited = new NewArrayList<>();
        NewQueue<V> queue = new NewQueue<>();

        visited.add(start);
        queue.enqueue(start);

        while (!queue.isEmpty()) {
            V current = queue.dequeue();
            System.out.print(current + " ");

            NewArrayList<V> neighbors = getAdjacent(current);
            for (int i = 0; i < neighbors.size(); i++) {
                V neighbor = neighbors.get(i);
                if (!visited.contains(neighbor)) {
                    visited.add(neighbor);
                    queue.enqueue(neighbor);
                }
            }
        }
        System.out.println();
    }
    // писал для отладки, но пускай будет
    public void printGraph() {
        System.out.println("Вершины: " + vertices);
        System.out.println("Рёбра:");
        for (int i = 0; i < edges.size(); i++) {
            Edge<V> edge = edges.get(i);
            System.out.println(edge.getFrom() + " -> " + edge.getTo() + " (вес: " + edge.getWeight() + ")");
        }
    }

    public NewArrayList<V> getVertices() {
        return vertices;
    }

    public NewArrayList<Edge<V>> getEdges() {
        return edges;
    }

    public boolean isDirected() {
        return directed;
    }
}