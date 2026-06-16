package com.gzasc.appDemo.client.child;

import com.gzasc.appDemo.service.ChromaService;
import com.gzasc.appDemo.service.FileService;
import com.gzasc.appDemo.task.FileProcessingTask;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.DirectoryChooser;

import java.io.File;

public class SettingsUI {

    private final FileService fileService;
    private final ChromaService chromaService;
    private final FileProcessingTask fileProcessingTask;
    private final TextField uploadDirField = new TextField();
    private final TextField finishDirField = new TextField();
    private final Label uploadFeedbackLabel = new Label();
    private final Label finishFeedbackLabel = new Label();
    private final Label chromaFeedbackLabel = new Label();
    private final TextField maxResultsField = new TextField();
    private final TextField maxDisplayField = new TextField();
    private final Label chromaSearchFeedbackLabel = new Label();
    private final TextField fixedDelayField = new TextField();
    private final Label taskFeedbackLabel = new Label();

    public SettingsUI(FileService fileService, ChromaService chromaService, FileProcessingTask fileProcessingTask) {
        this.fileService = fileService;
        this.chromaService = chromaService;
        this.fileProcessingTask = fileProcessingTask;
    }

    public Parent createContent() {
        VBox root = new VBox(15);
        root.setAlignment(Pos.TOP_LEFT);
        root.setPadding(new Insets(25));
        root.setMaxWidth(Double.MAX_VALUE);
        root.setMaxHeight(Double.MAX_VALUE);

        Label title = new Label("设置");
        title.setFont(Font.font("System", FontWeight.BOLD, 20));
        title.setStyle("-fx-text-fill: #1e293b;");

        Label uploadDirLabel = new Label("文件上传目录:");
        uploadDirLabel.getStyleClass().add("form-label");

        uploadDirField.setText(fileService.getUploadDir());
        uploadDirField.getStyleClass().add("input-field");
        HBox.setHgrow(uploadDirField, Priority.ALWAYS);

        Button uploadBrowseBtn = new Button("浏览...");
        uploadBrowseBtn.getStyleClass().add("btn-outline");
        uploadBrowseBtn.setOnAction(e -> chooseDirectory("选择上传目录", uploadDirField));

        Button uploadSaveBtn = new Button("保存上传目录");
        uploadSaveBtn.getStyleClass().add("btn-primary");
        uploadSaveBtn.setOnAction(e -> handleUploadSave());

        uploadFeedbackLabel.setFont(Font.font("System", 12));

        HBox uploadInputRow = new HBox(10, uploadDirField, uploadBrowseBtn, uploadSaveBtn);
        uploadInputRow.setAlignment(Pos.CENTER_LEFT);

        Label finishDirLabel = new Label("文件完成目录:");
        finishDirLabel.getStyleClass().add("form-label");

        finishDirField.setText(fileService.getFinishDir());
        finishDirField.getStyleClass().add("input-field");
        HBox.setHgrow(finishDirField, Priority.ALWAYS);

        Button finishBrowseBtn = new Button("浏览...");
        finishBrowseBtn.getStyleClass().add("btn-outline");
        finishBrowseBtn.setOnAction(e -> chooseDirectory("选择完成目录", finishDirField));

        Button finishSaveBtn = new Button("保存完成目录");
        finishSaveBtn.getStyleClass().add("btn-primary");
        finishSaveBtn.setOnAction(e -> handleFinishSave());

        finishFeedbackLabel.setFont(Font.font("System", 12));

        HBox finishInputRow = new HBox(10, finishDirField, finishBrowseBtn, finishSaveBtn);
        finishInputRow.setAlignment(Pos.CENTER_LEFT);

        root.getChildren().addAll(
            title,
            uploadDirLabel,
            uploadInputRow,
            uploadFeedbackLabel,
            finishDirLabel,
            finishInputRow,
            finishFeedbackLabel,
            createTaskSection(),
            createChromaSection()
        );
        return root;
    }

    private VBox createTaskSection() {
        VBox section = new VBox(8);
        section.setPadding(new Insets(15, 0, 0, 0));

        Label taskLabel = new Label("定时任务:");
        taskLabel.getStyleClass().add("form-label");

        Label fixedDelayLabel = new Label("处理间隔(毫秒):");
        fixedDelayLabel.getStyleClass().add("form-label");
        fixedDelayField.setText(String.valueOf(fileProcessingTask.getFixedDelay()));
        fixedDelayField.getStyleClass().add("input-field");
        fixedDelayField.setPrefWidth(100);

        Button taskSaveBtn = new Button("保存");
        taskSaveBtn.getStyleClass().add("btn-primary");
        taskSaveBtn.setOnAction(e -> handleTaskSave());

        taskFeedbackLabel.setFont(Font.font("System", 12));

        HBox row = new HBox(10, fixedDelayLabel, fixedDelayField, taskSaveBtn);
        row.setAlignment(Pos.CENTER_LEFT);

        section.getChildren().addAll(taskLabel, row, taskFeedbackLabel);
        return section;
    }

    private void handleTaskSave() {
        try {
            int delay = Integer.parseInt(fixedDelayField.getText().trim());
            if (delay < 1000) {
                taskFeedbackLabel.setTextFill(Color.RED);
                taskFeedbackLabel.setText("间隔不能小于 1000 毫秒");
                return;
            }
            fileProcessingTask.reschedule(delay);
            taskFeedbackLabel.setTextFill(Color.GREEN);
            taskFeedbackLabel.setText("定时任务间隔已更新为 " + delay + " 毫秒");
        } catch (NumberFormatException e) {
            taskFeedbackLabel.setTextFill(Color.RED);
            taskFeedbackLabel.setText("请输入有效数字");
        }
    }

    private VBox createChromaSection() {
        VBox section = new VBox(8);
        section.setPadding(new Insets(15, 0, 0, 0));

        Label chromaLabel = new Label("向量数据库:");
        chromaLabel.getStyleClass().add("form-label");

        Label maxResultsLabel = new Label("搜索最大返回数:");
        maxResultsLabel.getStyleClass().add("form-label");
        maxResultsField.setText(String.valueOf(chromaService.getMaxResults()));
        maxResultsField.getStyleClass().add("input-field");
        maxResultsField.setPrefWidth(100);
        Label maxDisplayLabel = new Label("显示全部最大条数:");
        maxDisplayLabel.getStyleClass().add("form-label");
        maxDisplayField.setText(String.valueOf(chromaService.getMaxDisplay()));
        maxDisplayField.getStyleClass().add("input-field");
        maxDisplayField.setPrefWidth(100);
        Button chromaSearchSaveBtn = new Button("保存搜索设置");
        chromaSearchSaveBtn.getStyleClass().add("btn-primary");
        chromaSearchSaveBtn.setOnAction(e -> handleChromaSearchSave());

        HBox maxResultsRow = new HBox(10, maxResultsLabel, maxResultsField, maxDisplayLabel, maxDisplayField, chromaSearchSaveBtn);
        maxResultsRow.setAlignment(Pos.CENTER_LEFT);

        Button clearChromaBtn = new Button("清除向量数据库");
        clearChromaBtn.getStyleClass().add("btn-outline");
        clearChromaBtn.setOnAction(e -> handleClearChroma());

        chromaFeedbackLabel.setFont(Font.font("System", 12));
        chromaSearchFeedbackLabel.setFont(Font.font("System", 12));

        section.getChildren().addAll(chromaLabel, maxResultsRow, chromaSearchFeedbackLabel, clearChromaBtn, chromaFeedbackLabel);
        return section;
    }

    private void handleChromaSearchSave() {
        try {
            int maxResults = Integer.parseInt(maxResultsField.getText().trim());
            int maxDisplay = Integer.parseInt(maxDisplayField.getText().trim());
            if (maxResults < 1 || maxDisplay < 1) {
                chromaSearchFeedbackLabel.setTextFill(Color.RED);
                chromaSearchFeedbackLabel.setText("数值必须大于 0");
                return;
            }
            chromaService.setMaxResults(maxResults);
            chromaService.setMaxDisplay(maxDisplay);
            chromaSearchFeedbackLabel.setTextFill(Color.GREEN);
            chromaSearchFeedbackLabel.setText("搜索设置已保存");
        } catch (NumberFormatException e) {
            chromaSearchFeedbackLabel.setTextFill(Color.RED);
            chromaSearchFeedbackLabel.setText("请输入有效数字");
        }
    }

    private void handleClearChroma() {
        Task<Void> task = new Task<>() {
            @Override
            protected Void call() {
                chromaService.removeAll();
                return null;
            }
        };
        task.setOnSucceeded(e -> {
            chromaFeedbackLabel.setTextFill(Color.GREEN);
            chromaFeedbackLabel.setText("向量数据库已清空");
        });
        task.setOnFailed(e -> {
            chromaFeedbackLabel.setTextFill(Color.RED);
            chromaFeedbackLabel.setText("清空失败: " + task.getException().getMessage());
        });
        chromaFeedbackLabel.setText("清空中...");
        new Thread(task).start();
    }

    private void chooseDirectory(String title, TextField targetField) {
        DirectoryChooser dc = new DirectoryChooser();
        dc.setTitle(title);
        File dir = dc.showDialog(null);
        if (dir != null) {
            targetField.setText(dir.getAbsolutePath());
        }
    }

    private void handleUploadSave() {
        String path = uploadDirField.getText().trim();
        if (!validatePath(path, uploadFeedbackLabel)) {
            return;
        }
        fileService.setUploadDir(path);
        uploadFeedbackLabel.setTextFill(Color.GREEN);
        uploadFeedbackLabel.setText("上传目录保存成功");
    }

    private void handleFinishSave() {
        String path = finishDirField.getText().trim();
        if (!validatePath(path, finishFeedbackLabel)) {
            return;
        }
        fileService.setFinishDir(path);
        finishFeedbackLabel.setTextFill(Color.GREEN);
        finishFeedbackLabel.setText("完成目录保存成功");
    }

    private boolean validatePath(String path, Label feedbackLabel) {
        if (path.isEmpty()) {
            feedbackLabel.setTextFill(Color.RED);
            feedbackLabel.setText("路径不能为空");
            return false;
        }

        if (path.contains("..")) {
            feedbackLabel.setTextFill(Color.RED);
            feedbackLabel.setText("路径不能包含 \"..\"");
            return false;
        }

        for (char c : path.toCharArray()) {
            if (c < 32 || "\"*:<>?|".indexOf(c) >= 0) {
                feedbackLabel.setTextFill(Color.RED);
                feedbackLabel.setText("路径包含非法字符");
                return false;
            }
        }
        return true;
    }
}
