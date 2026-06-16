package com.gzasc.appDemo.client.child;

import com.gzasc.appDemo.dao.FileStorage;
import com.gzasc.appDemo.service.FileService;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.SelectionMode;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.util.List;

public class FileStatusUI {

    private final FileService fileService;
    private final TableView<FileStorage.FileRecord> fileTable = new TableView<>();
    private final Label countLabel = new Label();
    private final Button deleteBtn = new Button("删除选中");
    private final Button selectAllBtn = new Button("全选");
    private boolean viewingFinished = false;

    public FileStatusUI(FileService fileService) {
        this.fileService = fileService;
    }

    public Parent createContent() {
        VBox root = new VBox(15);
        root.setAlignment(Pos.TOP_LEFT);
        root.setPadding(new Insets(25));
        root.setMaxWidth(Double.MAX_VALUE);
        root.setMaxHeight(Double.MAX_VALUE);

        Label title = new Label("知识库");
        title.setFont(Font.font("System", FontWeight.BOLD, 20));
        title.setStyle("-fx-text-fill: #1e293b;");

        ToggleGroup statusGroup = new ToggleGroup();
        ToggleButton pendingButton = createStatusButton("未处理文件", statusGroup);
        ToggleButton finishedButton = createStatusButton("已处理文件", statusGroup);
        pendingButton.setOnAction(e -> showPendingFiles());
        finishedButton.setOnAction(e -> showFinishedFiles());
        pendingButton.setSelected(true);

        HBox statusButtons = new HBox(10, pendingButton, finishedButton);
        statusButtons.setAlignment(Pos.CENTER_LEFT);

        selectAllBtn.getStyleClass().add("btn-outline");
        selectAllBtn.setDisable(true);
        selectAllBtn.setOnAction(e -> selectAll());

        deleteBtn.getStyleClass().add("btn-outline");
        deleteBtn.setDisable(true);
        deleteBtn.setOnAction(e -> deleteSelected());

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox actionBar = new HBox(10, selectAllBtn, deleteBtn, spacer);
        actionBar.setAlignment(Pos.CENTER_LEFT);

        configureTable();

        root.getChildren().addAll(title, statusButtons, countLabel, fileTable, actionBar);
        showPendingFiles();
        return root;
    }

    private ToggleButton createStatusButton(String text, ToggleGroup group) {
        ToggleButton button = new ToggleButton(text);
        button.setToggleGroup(group);
        button.getStyleClass().add("btn-outline");
        return button;
    }

    private void configureTable() {
        fileTable.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);

        TableColumn<FileStorage.FileRecord, String> fileNameColumn = new TableColumn<>("文件名");
        fileNameColumn.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().fileName()));
        fileNameColumn.setPrefWidth(240);

        TableColumn<FileStorage.FileRecord, String> timeColumn = new TableColumn<>("时间");
        timeColumn.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().time()));
        timeColumn.setPrefWidth(240);

        fileTable.getColumns().add(fileNameColumn);
        fileTable.getColumns().add(timeColumn);
        VBox.setVgrow(fileTable, Priority.ALWAYS);
        fileTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);
    }

    private void showPendingFiles() {
        viewingFinished = false;
        selectAllBtn.setDisable(true);
        deleteBtn.setDisable(true);
        fileTable.getSelectionModel().clearSelection();
        fileTable.setItems(FXCollections.observableArrayList(fileService.getPendingFiles()));
        countLabel.setText("共 " + fileTable.getItems().size() + " 个文件");
    }

    private void showFinishedFiles() {
        viewingFinished = true;
        selectAllBtn.setDisable(false);
        deleteBtn.setDisable(false);
        fileTable.getSelectionModel().clearSelection();
        fileTable.setItems(FXCollections.observableArrayList(fileService.getFinishedFiles()));
        countLabel.setText("共 " + fileTable.getItems().size() + " 个文件");
    }

    private void selectAll() {
        ObservableList<FileStorage.FileRecord> items = fileTable.getItems();
        if (!items.isEmpty()) {
            fileTable.getSelectionModel().selectAll();
            countLabel.setText("已全选 " + items.size() + " 个文件");
        }
    }

    private void deleteSelected() {
        ObservableList<FileStorage.FileRecord> selected = fileTable.getSelectionModel().getSelectedItems();
        if (selected.isEmpty()) return;
        int count = 0;
        for (FileStorage.FileRecord record : List.copyOf(selected)) {
            if (fileService.deleteFromFinish(record.fileName())) {
                count++;
            }
        }
        countLabel.setText("已删除 " + count + " 个文件");
        showFinishedFiles();
    }
}
