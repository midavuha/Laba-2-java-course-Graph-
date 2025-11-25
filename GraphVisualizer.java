package com.example.laba2withgui;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.Pane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;
import javafx.scene.shape.Polygon;
import javafx.scene.text.Text;
import javafx.scene.transform.Scale;
import javafx.scene.transform.Translate;
import javafx.stage.Stage;
import javafx.geometry.Insets;
import java.util.HashMap;
import java.util.Map;

public class GraphVisualizer extends Application {

    private Pane graphPane;
    private Pane viewport;
    private CheckBox directedCheckbox;
    private Button deleteButton;
    private Button clearAllButton;
    private Button resetViewButton;
    private Button dfsButton;
    private Button bfsButton;
    private TextArea infoTextArea;
    private TextArea algorithmOutput;

    private Graph<String> graph;
    private String selectedVertexName;
    private VisualVertex dragVertex;
    private double offsetX, offsetY;

    private Map<String, VisualVertex> vertexMap = new HashMap<>();

    private double lastMouseX, lastMouseY;
    private boolean isDraggingCanvas = false;
    private Translate translate = new Translate();
    private Scale scale = new Scale(1.0, 1.0);

    private static final double CANVAS_WIDTH = 2000;
    private static final double CANVAS_HEIGHT = 2000;

    @Override
    public void start(Stage primaryStage) {
        graph = new Graph<>(false);

        BorderPane root = new BorderPane();

        SplitPane splitPane = new SplitPane();
        splitPane.setDividerPositions(0.4);

        VBox controlPanel = createControlPanel();
        VBox canvasContainer = createCanvasContainer();

        splitPane.getItems().addAll(controlPanel, canvasContainer);
        root.setCenter(splitPane);

        Scene scene = new Scene(root, 1200, 800);
        primaryStage.setTitle("Graph Visualizer - Integrated with Graph<V>");
        primaryStage.setScene(scene);
        primaryStage.show();

        updateDeleteButtonState();
        centerView();
        updateInfoText();
    }

    private VBox createControlPanel() {
        VBox panel = new VBox(15);
        panel.setStyle("-fx-background-color: #f8f9fa; -fx-padding: 20;");
        panel.setPrefWidth(400);

        Label title = new Label("Редактор графов");
        title.setStyle("-fx-font-weight: bold; -fx-font-size: 18; -fx-text-fill: #2c3e50;");

        Label managementTitle = new Label("Управление графом");
        managementTitle.setStyle("-fx-font-weight: bold; -fx-font-size: 14; -fx-text-fill: #34495e;");

        directedCheckbox = new CheckBox("Ориентированный граф");
        directedCheckbox.setStyle("-fx-font-size: 12;");
        directedCheckbox.selectedProperty().addListener((obs, oldVal, newVal) -> {
            graph = new Graph<>(newVal);
            redrawGraph();
            updateInfoText();
        });

        HBox buttonPanel1 = new HBox(10);
        deleteButton = new Button("🗑️ Удалить");
        deleteButton.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-font-weight: bold;");
        deleteButton.setOnAction(e -> deleteSelectedVertex());

        clearAllButton = new Button("🧹 Очистить");
        clearAllButton.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; -fx-font-weight: bold;");
        clearAllButton.setOnAction(e -> clearAll());

        resetViewButton = new Button("🎯 Сброс вида");
        resetViewButton.setStyle("-fx-background-color: #2ecc71; -fx-text-fill: white; -fx-font-weight: bold;");
        resetViewButton.setOnAction(e -> resetView());

        buttonPanel1.getChildren().addAll(deleteButton, clearAllButton, resetViewButton);

        HBox algorithmPanel = new HBox(10);
        dfsButton = new Button("🔍 DFS");
        dfsButton.setStyle("-fx-background-color: #9b59b6; -fx-text-fill: white; -fx-font-weight: bold;");
        dfsButton.setOnAction(e -> runDFS());

        bfsButton = new Button("📊 BFS");
        bfsButton.setStyle("-fx-background-color: #f39c12; -fx-text-fill: white; -fx-font-weight: bold;");
        bfsButton.setOnAction(e -> runBFS());

        algorithmPanel.getChildren().addAll(dfsButton, bfsButton);

        Label instructionsTitle = new Label("Как использовать:");
        instructionsTitle.setStyle("-fx-font-weight: bold; -fx-font-size: 14; -fx-text-fill: #34495e;");

        TextArea instructions = new TextArea(
                "• ПКМ + ЛКМ - добавить вершину\n" +
                        "• Нажмите ПКМ + ЛКМ на вершину чтобы выбрать её\n" +
                        "• Нажмите на другую вершину чтобы соединить\n" +
                        "• Перетаскивание ЛКМ - перемещение вершин\n" +
                        "• Перетаскивание ПКМ - перемещение холста\n" +
                        "• Колесико мыши - масштабирование\n\n" +
                        "Алгоритмы:\n" +
                        "• Выберите вершину и нажмите DFS/BFS"
        );
        instructions.setEditable(false);
        instructions.setStyle("-fx-font-size: 11; -fx-background-color: white; -fx-border-color: #bdc3c7; -fx-text-fill: #2c3e50;");
        instructions.setPrefHeight(150);

        Label infoTitle = new Label("Информация о графе:");
        infoTitle.setStyle("-fx-font-weight: bold; -fx-font-size: 14; -fx-text-fill: #34495e;");

        infoTextArea = new TextArea();
        infoTextArea.setEditable(false);
        infoTextArea.setStyle("-fx-font-size: 11; -fx-font-family: 'Monospace'; -fx-background-color: white; -fx-text-fill: #2c3e50; -fx-border-color: #bdc3c7;");
        infoTextArea.setPrefHeight(100);

        Label outputTitle = new Label("Вывод алгоритмов:");
        outputTitle.setStyle("-fx-font-weight: bold; -fx-font-size: 14; -fx-text-fill: #34495e;");

        algorithmOutput = new TextArea();
        algorithmOutput.setEditable(false);
        algorithmOutput.setStyle("-fx-font-size: 11; -fx-font-family: 'Monospace'; -fx-background-color: white; -fx-text-fill: #2c3e50; -fx-border-color: #bdc3c7;");
        algorithmOutput.setPrefHeight(80);

        panel.getChildren().addAll(
                title,
                new Separator(),
                managementTitle,
                directedCheckbox,
                buttonPanel1,
                algorithmPanel,
                new Separator(),
                instructionsTitle,
                instructions,
                new Separator(),
                infoTitle,
                infoTextArea,
                outputTitle,
                algorithmOutput
        );

        return panel;
    }

    private VBox createCanvasContainer() {
        VBox container = new VBox();
        container.setStyle("-fx-background-color: #ecf0f1; -fx-padding: 10;");

        HBox canvasHeader = new HBox();
        canvasHeader.setStyle("-fx-padding: 0 0 10 0;");
        Label canvasTitle = new Label("Холст графа");
        canvasTitle.setStyle("-fx-font-weight: bold; -fx-font-size: 16; -fx-text-fill: #2c3e50;");
        canvasHeader.getChildren().add(canvasTitle);

        viewport = new Pane();
        viewport.setStyle("-fx-background-color: white; -fx-border-color: #bdc3c7; -fx-border-width: 2; -fx-border-radius: 5;");

        graphPane = new Pane();
        graphPane.setPrefSize(CANVAS_WIDTH, CANVAS_HEIGHT);
        graphPane.setStyle("-fx-background-color: white;");

        viewport.getTransforms().addAll(translate, scale);
        viewport.getChildren().add(graphPane);

        setupMouseHandlers();
        setupKeyboardHandlers();

        container.getChildren().addAll(canvasHeader, viewport);

        viewport.prefWidthProperty().bind(container.widthProperty().subtract(20));
        viewport.prefHeightProperty().bind(container.heightProperty().subtract(50));

        return container;
    }

    private void setupMouseHandlers() {
        viewport.setOnMousePressed(event -> {
            if (event.isSecondaryButtonDown() || (event.isPrimaryButtonDown() && event.isControlDown())) {
                isDraggingCanvas = true;
                lastMouseX = event.getSceneX();
                lastMouseY = event.getSceneY();
                viewport.setCursor(javafx.scene.Cursor.CLOSED_HAND);
                event.consume();
            }
        });

        viewport.setOnMouseReleased(event -> {
            if (isDraggingCanvas) {
                isDraggingCanvas = false;
                viewport.setCursor(javafx.scene.Cursor.DEFAULT);
                event.consume();
            }
        });

        viewport.setOnMouseDragged(event -> {
            if (isDraggingCanvas) {
                double deltaX = event.getSceneX() - lastMouseX;
                double deltaY = event.getSceneY() - lastMouseY;

                translate.setX(translate.getX() + deltaX);
                translate.setY(translate.getY() + deltaY);

                lastMouseX = event.getSceneX();
                lastMouseY = event.getSceneY();
                event.consume();
            }
        });

        viewport.setOnScroll(event -> {
            double zoomFactor = event.isControlDown() ? 1.02 : 1.05;
            double oldScale = scale.getX();
            double newScale;

            if (event.getDeltaY() < 0) {
                newScale = oldScale / zoomFactor;
            } else {
                newScale = oldScale * zoomFactor;
            }

            newScale = Math.max(0.1, Math.min(5.0, newScale));

            double mouseX = event.getX();
            double mouseY = event.getY();

            double scaleFactor = newScale / oldScale;
            translate.setX(mouseX - scaleFactor * (mouseX - translate.getX()));
            translate.setY(mouseY - scaleFactor * (mouseY - translate.getY()));

            scale.setX(newScale);
            scale.setY(newScale);

            event.consume();
        });

        graphPane.setOnMouseClicked(event -> {
            if (event.isPrimaryButtonDown() && !event.isControlDown() && !isDraggingCanvas) {
                double graphX = event.getX();
                double graphY = event.getY();

                VisualVertex clickedVertex = findVertexAt(graphX, graphY);
                if (clickedVertex != null) {
                    handleVertexClick(clickedVertex);
                } else {
                    addVertex(graphX, graphY);
                }
                event.consume();
            }
        });
    }

    private void setupKeyboardHandlers() {
        viewport.setOnKeyPressed(event -> {
            switch (event.getCode()) {
                case DELETE:
                    if (selectedVertexName != null) {
                        deleteSelectedVertex();
                    }
                    break;
                case ESCAPE:
                    resetSelectedVertex();
                    updateDeleteButtonState();
                    break;
            }
        });
        viewport.setFocusTraversable(true);
    }

    private void addVertex(double x, double y) {
        x = Math.max(20, Math.min(CANVAS_WIDTH - 20, x));
        y = Math.max(20, Math.min(CANVAS_HEIGHT - 20, y));

        String name = "V" + (graph.getVertices().size() + 1);

        // Добавляем в бэкенд
        graph.addVertex(name);

        // Создаем визуальную вершину
        VisualVertex vertex = new VisualVertex(x, y, name);
        vertexMap.put(name, vertex);

        // Создаем графические элементы
        Circle circle = new Circle(x, y, 20, Color.LIGHTGRAY);
        circle.setStroke(Color.BLACK);
        circle.setStrokeWidth(2);

        Text text = new Text(x - 8, y + 5, name);
        text.setStyle("-fx-font-weight: bold; -fx-font-size: 14; -fx-fill: #2c3e50;");

        setupVertexHandlers(circle, vertex);

        graphPane.getChildren().addAll(circle, text);
        vertex.setVisuals(circle, text);

        updateInfoText();
    }

    private void setupVertexHandlers(Circle circle, VisualVertex vertex) {
        circle.setOnMouseEntered(event -> {
            if (!vertex.getName().equals(selectedVertexName)) {
                circle.setStroke(Color.BLUE);
                circle.setStrokeWidth(3);
            }
        });

        circle.setOnMouseExited(event -> {
            if (!vertex.getName().equals(selectedVertexName)) {
                circle.setStroke(Color.BLACK);
                circle.setStrokeWidth(2);
            }
        });

        circle.setOnMouseClicked(event -> {
            if (event.isPrimaryButtonDown() && !event.isControlDown()) {
                handleVertexClick(vertex);
                event.consume();
            }
        });

        circle.setOnMousePressed(event -> {
            if (event.isPrimaryButtonDown() && !event.isControlDown()) {
                offsetX = event.getX() - vertex.getX();
                offsetY = event.getY() - vertex.getY();
                dragVertex = vertex;
                event.consume();
            }
        });

        circle.setOnMouseDragged(event -> {
            if (event.isPrimaryButtonDown() && !event.isControlDown() && dragVertex == vertex) {
                double newX = event.getX() - offsetX;
                double newY = event.getY() - offsetY;

                newX = Math.max(20, Math.min(CANVAS_WIDTH - 20, newX));
                newY = Math.max(20, Math.min(CANVAS_HEIGHT - 20, newY));

                vertex.setPosition(newX, newY);
                updateEdges();
                event.consume();
            }
        });

        circle.setOnMouseReleased(event -> {
            dragVertex = null;
        });
    }

    private void handleVertexClick(VisualVertex clickedVertex) {
        if (selectedVertexName == null) {
            // Выбираем вершину
            selectedVertexName = clickedVertex.getName();
            updateVertexSelection();
        } else {
            // Создаем ребро между выбранной и кликнутой вершиной
            if (!selectedVertexName.equals(clickedVertex.getName())) {
                graph.addEdge(selectedVertexName, clickedVertex.getName(), 1);
                // Вместо полной перерисовки просто добавляем новое ребро
                addSingleEdge(selectedVertexName, clickedVertex.getName());
            }
            resetSelectedVertex();
        }
        updateDeleteButtonState();
        updateInfoText();
    }

    private void addSingleEdge(String fromName, String toName) {
        VisualVertex fromVis = vertexMap.get(fromName);
        VisualVertex toVis = vertexMap.get(toName);

        if (fromVis != null && toVis != null) {
            addEdgeVisual(fromVis, toVis);
        }
    }

    private void updateVertexSelection() {
        // Сбрасываем подсветку у всех вершин
        for (VisualVertex vertex : vertexMap.values()) {
            if (vertex.getCircle() != null) {
                vertex.getCircle().setStroke(Color.BLACK);
                vertex.getCircle().setStrokeWidth(2);
            }
        }

        // Подсвечиваем выбранную вершину
        if (selectedVertexName != null) {
            VisualVertex selectedVertex = vertexMap.get(selectedVertexName);
            if (selectedVertex != null && selectedVertex.getCircle() != null) {
                selectedVertex.getCircle().setStroke(Color.RED);
                selectedVertex.getCircle().setStrokeWidth(4);
            }
        }
    }

    private void addEdgeVisual(VisualVertex from, VisualVertex to) {
        Line line = new Line();
        line.setStroke(Color.BLACK);
        line.setStrokeWidth(2);

        updateEdgePosition(from, to, line);
        graphPane.getChildren().add(0, line); // Добавляем под вершинами

        if (graph.isDirected()) {
            Polygon arrow = createArrow();
            updateArrowPosition(from, to, arrow);
            graphPane.getChildren().add(0, arrow);
        }
    }

    private void updateEdgePosition(VisualVertex from, VisualVertex to, Line line) {
        double dx = to.getX() - from.getX();
        double dy = to.getY() - from.getY();
        double length = Math.sqrt(dx * dx + dy * dy);

        if (length > 0) {
            dx /= length;
            dy /= length;

            int shorten = 20;
            double startX = from.getX() + dx * shorten;
            double startY = from.getY() + dy * shorten;
            double endX = to.getX() - dx * shorten;
            double endY = to.getY() - dy * shorten;

            line.setStartX(startX);
            line.setStartY(startY);
            line.setEndX(endX);
            line.setEndY(endY);
        }
    }

    private void updateArrowPosition(VisualVertex from, VisualVertex to, Polygon arrow) {
        Line line = new Line(from.getX(), from.getY(), to.getX(), to.getY());
        double startX = line.getStartX();
        double startY = line.getStartY();
        double endX = line.getEndX();
        double endY = line.getEndY();

        double dx = endX - startX;
        double dy = endY - startY;
        double length = Math.sqrt(dx * dx + dy * dy);

        if (length > 0) {
            dx /= length;
            dy /= length;

            int shorten = 20;
            double actualStartX = startX + dx * shorten;
            double actualStartY = startY + dy * shorten;
            double actualEndX = endX - dx * shorten;
            double actualEndY = endY - dy * shorten;

            double angle = Math.atan2(actualEndY - actualStartY, actualEndX - actualStartX);
            int arrowSize = 10;

            double x3 = actualEndX - arrowSize * Math.cos(angle - Math.PI / 6);
            double y3 = actualEndY - arrowSize * Math.sin(angle - Math.PI / 6);
            double x4 = actualEndX - arrowSize * Math.cos(angle + Math.PI / 6);
            double y4 = actualEndY - arrowSize * Math.sin(angle + Math.PI / 6);

            arrow.getPoints().clear();
            arrow.getPoints().addAll(actualEndX, actualEndY, x3, y3, x4, y4);
        }
    }

    private void updateEdges() {
        // При перемещении вершины перерисовываем все ребра
        redrawEdgesOnly();
    }

    private void redrawEdgesOnly() {
        // Удаляем только ребра и затем перерисовываем
        graphPane.getChildren().removeIf(node -> node instanceof Line || node instanceof Polygon);

        NewArrayList<Graph<String>.Edge<String>> edges = graph.getEdges();
        for (int i = 0; i < edges.size(); i++) {
            Graph<String>.Edge<String> edge = edges.get(i);
            VisualVertex fromVis = vertexMap.get(edge.getFrom());
            VisualVertex toVis = vertexMap.get(edge.getTo());

            if (fromVis != null && toVis != null) {
                addEdgeVisual(fromVis, toVis);
            }
        }
    }

    private void redrawGraph() {
        graphPane.getChildren().clear();

        // Сохраняем текущие позиции вершин
        Map<String, double[]> oldPositions = new HashMap<>();
        for (Map.Entry<String, VisualVertex> entry : vertexMap.entrySet()) {
            oldPositions.put(entry.getKey(), new double[]{entry.getValue().getX(), entry.getValue().getY()});
        }

        vertexMap.clear();

        // Восстанавливаем вершины с их старыми позициями
        NewArrayList<String> vertices = graph.getVertices();
        for (int i = 0; i < vertices.size(); i++) {
            String vertexName = vertices.get(i);
            double x, y;

            if (oldPositions.containsKey(vertexName)) {
                double[] pos = oldPositions.get(vertexName);
                x = pos[0];
                y = pos[1];
            } else {
                x = 100 + (i * 100) % (CANVAS_WIDTH - 200);
                y = 100 + (i * 80) % (CANVAS_HEIGHT - 200);
            }

            VisualVertex visualVertex = new VisualVertex(x, y, vertexName);
            vertexMap.put(vertexName, visualVertex);

            Circle circle = new Circle(x, y, 20, Color.LIGHTGRAY);
            circle.setStroke(Color.BLACK);
            circle.setStrokeWidth(2);

            Text text = new Text(x - 8, y + 5, vertexName);
            text.setStyle("-fx-font-weight: bold; -fx-font-size: 14; -fx-fill: #2c3e50;");

            setupVertexHandlers(circle, visualVertex);
            graphPane.getChildren().addAll(circle, text);
            visualVertex.setVisuals(circle, text);
        }

        redrawEdgesOnly();

        updateVertexSelection();
    }

    private void runDFS() {
        if (selectedVertexName != null) {
            StringBuilder result = new StringBuilder();
            // нужно чтобы написать результат dfs и берём из данные из буфера
            java.io.PrintStream originalOut = System.out;
            java.io.ByteArrayOutputStream baos = new java.io.ByteArrayOutputStream();
            System.setOut(new java.io.PrintStream(baos));

            graph.dfs(selectedVertexName);

            System.setOut(originalOut);
            result.append(baos.toString());

            algorithmOutput.setStyle("-fx-font-size: 11; -fx-font-family: 'Monospace'; -fx-background-color: white; -fx-text-fill: #2c3e50; -fx-border-color: #bdc3c7;");
            algorithmOutput.setText("DFS от " + selectedVertexName + ":\n" + result.toString());
        } else {
            algorithmOutput.setText("Выберите вершину для запуска DFS");
        }
    }

    private void runBFS() {
        if (selectedVertexName != null) {
            StringBuilder result = new StringBuilder();
            // Перехватываем вывод BFS
            java.io.PrintStream originalOut = System.out;
            java.io.ByteArrayOutputStream baos = new java.io.ByteArrayOutputStream();
            System.setOut(new java.io.PrintStream(baos));

            graph.bfs(selectedVertexName);

            System.setOut(originalOut);
            result.append(baos.toString());

            algorithmOutput.setStyle("-fx-font-size: 11; -fx-font-family: 'Monospace'; -fx-background-color: white; -fx-text-fill: #2c3e50; -fx-border-color: #bdc3c7;");
            algorithmOutput.setText("BFS от " + selectedVertexName + ":\n" + result.toString());
        } else {
            algorithmOutput.setText("Выберите вершину для запуска BFS");
        }
    }

    private void updateInfoText() {
        StringBuilder info = new StringBuilder();
        info.append("Вершин: ").append(graph.getVertices().size()).append("\n");
        info.append("Рёбер: ").append(graph.getEdges().size()).append("\n");
        info.append("Тип: ").append(graph.isDirected() ? "Ориентированный" : "Неориентированный").append("\n");

        if (selectedVertexName != null) {
            info.append("Выбрана: ").append(selectedVertexName).append("\n");
            info.append("Смежные: ");
            NewArrayList<String> adjacent = graph.getAdjacent(selectedVertexName);
            for (int i = 0; i < adjacent.size(); i++) {
                info.append(adjacent.get(i));
                if (i < adjacent.size() - 1) info.append(", ");
            }
        } else {
            info.append("Выбрана: нет");
        }

        infoTextArea.setText(info.toString());
    }

    private void centerView() {
        if (viewport.getWidth() > 0 && viewport.getHeight() > 0) {
            translate.setX(viewport.getWidth() / 2 - CANVAS_WIDTH / 2);
            translate.setY(viewport.getHeight() / 2 - CANVAS_HEIGHT / 2);
        }
    }

    private void deleteSelectedVertex() {
        if (selectedVertexName == null) return;

        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
        confirmation.setTitle("Подтверждение удаления");
        confirmation.setHeaderText("Удаление вершины " + selectedVertexName);
        confirmation.setContentText("Все связанные рёбра также будут удалены.");

        confirmation.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                graph.removeVertex(selectedVertexName);
                vertexMap.remove(selectedVertexName);
                redrawGraph();
                resetSelectedVertex();
                updateDeleteButtonState();
                updateInfoText();
            }
        });
    }

    private void clearAll() {
        if (graph.getVertices().isEmpty()) return;

        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
        confirmation.setTitle("Подтверждение очистки");
        confirmation.setHeaderText("Очистка всего графа");
        confirmation.setContentText("Будет удалено " + graph.getVertices().size() + " вершин и " + graph.getEdges().size() + " рёбер.");

        confirmation.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                graph = new Graph<>(graph.isDirected());
                vertexMap.clear();
                redrawGraph();
                resetSelectedVertex();
                updateDeleteButtonState();
                updateInfoText();
            }
        });
    }

    private void resetView() {
        translate.setX(0);
        translate.setY(0);
        scale.setX(1.0);
        scale.setY(1.0);
        centerView();
    }

    private void updateDeleteButtonState() {
        boolean hasSelection = selectedVertexName != null;
        deleteButton.setDisable(!hasSelection);
        dfsButton.setDisable(!hasSelection);
        bfsButton.setDisable(!hasSelection);
    }

    private Polygon createArrow() {
        Polygon arrow = new Polygon();
        arrow.setFill(Color.BLACK);
        return arrow;
    }

    private void resetSelectedVertex() {
        selectedVertexName = null;
        updateVertexSelection();
    }

    private VisualVertex findVertexAt(double x, double y) {
        for (VisualVertex vertex : vertexMap.values()) {
            double distance = Math.sqrt(Math.pow(vertex.getX() - x, 2) + Math.pow(vertex.getY() - y, 2));
            if (distance <= 20) {
                return vertex;
            }
        }
        return null;
    }

    // Внутренний класс для визуальной вершины
    class VisualVertex {
        private double x, y;
        private String name;
        private Circle circle;
        private Text text;

        public VisualVertex(double x, double y, String name) {
            this.x = x;
            this.y = y;
            this.name = name;
        }

        public void setVisuals(Circle circle, Text text) {
            this.circle = circle;
            this.text = text;
        }

        public void setPosition(double x, double y) {
            this.x = x;
            this.y = y;
            if (circle != null) {
                circle.setCenterX(x);
                circle.setCenterY(y);
            }
            if (text != null) {
                text.setX(x - 8);
                text.setY(y + 5);
            }
        }

        public double getX() { return x; }
        public double getY() { return y; }
        public String getName() { return name; }
        public Circle getCircle() { return circle; }
        public Text getText() { return text; }
    }

    public static void main(String[] args) {
        launch(args);
    }
}