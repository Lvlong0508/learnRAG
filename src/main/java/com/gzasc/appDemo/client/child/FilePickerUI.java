package com.gzasc.appDemo.client.child;

import com.gzasc.appDemo.service.FileService;
import com.gzasc.appDemo.util.FileTypeUtils;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.Separator;
import javafx.scene.input.TransferMode;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.FileChooser;

import java.io.File;
import java.util.List;

public class FilePickerUI {

    private static final int MAX_FILES = 5;
    private static final String SUPPORTED_EXTENSIONS = FileTypeUtils.SUPPORTED_EXTENSIONS_DISPLAY;

    private final FileService fileService;
    private final ObservableList<String> fileItems = FXCollections.observableArrayList();
    private final ListView<String> fileListView = new ListView<>(fileItems);
    private final Label statusLabel = new Label("尚未添加文件");

    public FilePickerUI(FileService fileService) {
        this.fileService = fileService;
    }

    private VBox buildRoot() {
        VBox root = new VBox(20);
        root.setAlignment(Pos.TOP_LEFT);
        root.setPadding(new Insets(30));
        root.setMaxWidth(Double.MAX_VALUE);
        root.setMaxHeight(Double.MAX_VALUE);

        Label title = new Label("文件上传");
        title.setFont(Font.font("System", FontWeight.BOLD, 20));
        title.setStyle("-fx-text-fill: #1e293b;");

        Label hint = new Label("支持格式: " + SUPPORTED_EXTENSIONS);
        hint.setStyle("-fx-text-fill: #64748b; -fx-font-size: 12;");

        Label addSectionLabel = new Label("添加文件");
        addSectionLabel.setFont(Font.font("System", FontWeight.BOLD, 14));
        addSectionLabel.setStyle("-fx-text-fill: #334155;");

        Button chooseBtn = new Button("选择文件");
        chooseBtn.getStyleClass().add("btn-outline");
        chooseBtn.setOnAction(e -> {
            FileChooser fileChooser = new FileChooser();
            fileChooser.setTitle("选择要上传的文件");
            fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Office 文件", "*.doc", "*.docx", "*.xls", "*.xlsx", "*.ppt", "*.pptx"));
            List<File> files = fileChooser.showOpenMultipleDialog(null);
            if (files != null) {
                addFiles(files);
            }
        });

        VBox dropZone = new VBox(15);
        dropZone.setMaxWidth(Double.MAX_VALUE);
        dropZone.setMaxHeight(Double.MAX_VALUE);
        dropZone.setPrefHeight(280);
        dropZone.setAlignment(Pos.CENTER);
        dropZone.getStyleClass().add("drop-zone");

        Label dropHint = new Label("将文件拖放到此处");
        dropHint.setFont(Font.font("System", FontWeight.BOLD, 16));
        dropHint.setStyle("-fx-text-fill: #64748b;");

        Label dropSubHint = new Label("或点击下方按钮选择文件");
        dropSubHint.setStyle("-fx-text-fill: #94a3b8; -fx-font-size: 13;");

        dropZone.getChildren().addAll(dropHint, dropSubHint, chooseBtn);

        dropZone.setOnDragOver(e -> {
            if (e.getDragboard().hasFiles()) {
                e.acceptTransferModes(TransferMode.COPY);
            }
            e.consume();
        });
        dropZone.setOnDragDropped(e -> {
            List<File> files = e.getDragboard().getFiles();
            if (!files.isEmpty()) {
                addFiles(files);
            }
            e.setDropCompleted(true);
            e.consume();
        });

        VBox addSection = new VBox(dropZone);
        addSection.setPadding(new Insets(15));
        addSection.getStyleClass().add("card");

        Separator separator = new Separator();

        Label listSectionLabel = new Label("待上传文件列表（最多 " + MAX_FILES + " 个）");
        listSectionLabel.setFont(Font.font("System", FontWeight.BOLD, 14));
        listSectionLabel.setStyle("-fx-text-fill: #334155;");

        fileListView.setPlaceholder(new Label("暂无文件，请通过上方按钮或拖放添加"));
        VBox.setVgrow(fileListView, Priority.ALWAYS);

        Button removeBtn = new Button("删除选中");
        removeBtn.getStyleClass().add("btn-outline");
        removeBtn.setOnAction(e -> {
            String selected = fileListView.getSelectionModel().getSelectedItem();
            if (selected != null) {
                fileItems.remove(selected);
                statusLabel.setText("文件列表已更新");
                statusLabel.setStyle("-fx-text-fill: #475569; -fx-font-weight: normal;");
            }
        });

        Button clearBtn = new Button("清除全部");
        clearBtn.getStyleClass().add("btn-outline");
        clearBtn.setOnAction(e -> {
            fileItems.clear();
            statusLabel.setText("文件列表已清除");
            statusLabel.setStyle("-fx-text-fill: #475569; -fx-font-weight: normal;");
        });

        Button uploadBtn = new Button("保存全部");
        uploadBtn.getStyleClass().add("btn-primary");
        uploadBtn.setMinWidth(100);
        uploadBtn.setOnAction(e -> uploadAll());

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox btnRow = new HBox(10, removeBtn, clearBtn, spacer, uploadBtn);
        btnRow.setAlignment(Pos.CENTER_LEFT);

        statusLabel.setWrapText(true);
        statusLabel.setStyle("-fx-text-fill: #475569;");

        root.getChildren().addAll(title, hint, addSectionLabel, addSection, separator, listSectionLabel, fileListView, btnRow, statusLabel);
        return root;
    }

    private void addFiles(List<File> files) {
        if (fileItems.size() >= MAX_FILES) {
            statusLabel.setText("已达上限 " + MAX_FILES + " 个文件，请先上传或清除后再添加");
            statusLabel.setStyle("-fx-text-fill: #dc2626; -fx-font-weight: bold;");
            return;
        }
        int added = 0;
        int skipped = 0;
        for (File file : files) {
            if (fileItems.size() + added >= MAX_FILES) break;
            if (!isSupportedFile(file)) {
                skipped++;
                continue;
            }
            String path = file.getAbsolutePath();
            if (!fileItems.contains(path)) {
                fileItems.add(path);
                added++;
            }
        }
        if (added > 0) {
            statusLabel.setText("已添加 " + added + " 个文件" + (skipped > 0 ? "，跳过 " + skipped + " 个不支持的文件" : ""));
            statusLabel.setStyle("-fx-text-fill: #16a34a; -fx-font-weight: bold;");
        } else if (skipped > 0) {
            statusLabel.setText("所选文件类型均不支持，仅支持 " + SUPPORTED_EXTENSIONS);
            statusLabel.setStyle("-fx-text-fill: #dc2626; -fx-font-weight: bold;");
        }
    }

    private void uploadAll() {
        if (fileItems.isEmpty()) {
            statusLabel.setText("请先添加文件！");
            statusLabel.setStyle("-fx-text-fill: #dc2626; -fx-font-weight: bold;");
            return;
        }

        int success = 0;
        int fail = 0;
        StringBuilder detail = new StringBuilder();

        for (String path : List.copyOf(fileItems)) {
            File file = new File(path);
            if (fileService.storeFile(file)) {
                success++;
                fileItems.remove(path);
            } else {
                fail++;
            }
        }

        if (fail == 0) {
            statusLabel.setText("全部上传成功！共 " + success + " 个文件");
            statusLabel.setStyle("-fx-text-fill: #16a34a; -fx-font-weight: bold;");
        } else {
            statusLabel.setText("成功 " + success + " 个，失败 " + fail + " 个");
            statusLabel.setStyle("-fx-text-fill: #dc2626; -fx-font-weight: bold;");
        }
    }

    public Parent createContent() {
        return buildRoot();
    }

    private boolean isSupportedFile(File file) {
        return FileTypeUtils.isSupported(file.getName());
    }
}
