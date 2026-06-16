package com.gzasc.appDemo.client.child;

import com.gzasc.appDemo.dao.ChromaEmbeddingStorage;
import com.gzasc.appDemo.service.ChromaService;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.util.List;

public class ChromaStatusUI {

    private final ChromaService chromaService;
    private final TableView<ChromaEmbeddingStorage.ChromaEntry> entryTable = new TableView<>();
    private final Label countLabel = new Label();
    private final TextField searchField = new TextField();
    private final Button showAllButton = new Button("显示全部");

    public ChromaStatusUI(ChromaService chromaService) {
        this.chromaService = chromaService;
    }

    public Parent createContent() {
        VBox root = new VBox(15);
        root.setAlignment(Pos.TOP_LEFT);
        root.setPadding(new Insets(25));
        root.setMaxWidth(Double.MAX_VALUE);
        root.setMaxHeight(Double.MAX_VALUE);

        Label title = new Label("向量数据库");
        title.setFont(Font.font("System", FontWeight.BOLD, 20));
        title.setStyle("-fx-text-fill: #1e293b;");

        searchField.setPromptText("输入搜索内容...");
        searchField.getStyleClass().add("input-field");
        HBox.setHgrow(searchField, Priority.ALWAYS);

        Button searchButton = new Button("搜索");
        searchButton.getStyleClass().add("btn-primary");
        searchButton.setOnAction(e -> doSearch());

        showAllButton.getStyleClass().add("btn-outline");
        showAllButton.setOnAction(e -> showAll());

        Button deleteSelectedButton = new Button("删除所选");
        deleteSelectedButton.getStyleClass().add("btn-outline");
        deleteSelectedButton.setOnAction(e -> deleteSelected());

        HBox searchBox = new HBox(10, searchField, searchButton, showAllButton, deleteSelectedButton);
        searchBox.setAlignment(Pos.CENTER_LEFT);

        configureTable();

        root.getChildren().addAll(title, searchBox, countLabel, entryTable);
        showAll();
        return root;
    }

    private void configureTable() {
        entryTable.getSelectionModel().setSelectionMode(javafx.scene.control.SelectionMode.MULTIPLE);
        TableColumn<ChromaEmbeddingStorage.ChromaEntry, String> docColumn = new TableColumn<>("文档内容");
        docColumn.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().document()));
        docColumn.setPrefWidth(600);
        docColumn.setMinWidth(200);

        TableColumn<ChromaEmbeddingStorage.ChromaEntry, String> metaColumn = new TableColumn<>("元数据");
        metaColumn.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().metadata()));
        metaColumn.setPrefWidth(200);
        metaColumn.setMinWidth(100);

        TableColumn<ChromaEmbeddingStorage.ChromaEntry, String> scoreColumn = new TableColumn<>("相似度");
        scoreColumn.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().score()));
        scoreColumn.setPrefWidth(80);
        scoreColumn.setMaxWidth(100);

        entryTable.getColumns().add(docColumn);
        entryTable.getColumns().add(metaColumn);
        entryTable.getColumns().add(scoreColumn);
        VBox.setVgrow(entryTable, Priority.ALWAYS);
        entryTable.setMinHeight(200);
    }

    private void doSearch() {
        String query = searchField.getText().trim();
        if (query.isEmpty()) {
            showAll();
            return;
        }
        showAllButton.setDisable(true);
        Task<List<ChromaEmbeddingStorage.ChromaEntry>> task = new Task<>() {
            @Override
            protected List<ChromaEmbeddingStorage.ChromaEntry> call() {
                return chromaService.searchSimilar(query);
            }
        };
        task.setOnSucceeded(e -> {
            showAllButton.setDisable(false);
            entryTable.setItems(FXCollections.observableArrayList(task.getValue()));
            countLabel.setText("搜索结果: 共 " + task.getValue().size() + " 条");
        });
        task.setOnFailed(e -> {
            showAllButton.setDisable(false);
            countLabel.setText("搜索失败: " + task.getException().getMessage());
        });
        countLabel.setText("搜索中...");
        new Thread(task).start();
    }

    private void showAll() {
        showAllButton.setDisable(true);
        searchField.clear();
        Task<List<ChromaEmbeddingStorage.ChromaEntry>> task = new Task<>() {
            @Override
            protected List<ChromaEmbeddingStorage.ChromaEntry> call() {
                return chromaService.getAll();
            }
        };
        task.setOnSucceeded(e -> {
            showAllButton.setDisable(false);
            entryTable.setItems(FXCollections.observableArrayList(task.getValue()));
            countLabel.setText("共 " + task.getValue().size() + " 条记录");
        });
        task.setOnFailed(e -> {
            showAllButton.setDisable(false);
            countLabel.setText("读取失败: " + task.getException().getMessage());
        });
        countLabel.setText("加载中...");
        new Thread(task).start();
    }

    private void deleteSelected() {
        List<ChromaEmbeddingStorage.ChromaEntry> selected = List.copyOf(entryTable.getSelectionModel().getSelectedItems());
        if (selected.isEmpty()) {
            countLabel.setText("请先选择要删除的条目");
            return;
        }
        List<String> ids = selected.stream().map(ChromaEmbeddingStorage.ChromaEntry::id).toList();
        Task<Void> task = new Task<>() {
            @Override
            protected Void call() {
                chromaService.removeByIds(ids);
                return null;
            }
        };
        task.setOnSucceeded(e -> {
            countLabel.setText("已删除 " + ids.size() + " 条");
            showAll();
        });
        task.setOnFailed(e -> {
            countLabel.setText("删除失败: " + task.getException().getMessage());
        });
        countLabel.setText("删除中...");
        new Thread(task).start();
    }
}
