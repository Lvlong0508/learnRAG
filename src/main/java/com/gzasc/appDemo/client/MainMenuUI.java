package com.gzasc.appDemo.client;

import com.gzasc.appDemo.client.child.ChromaStatusUI;
import com.gzasc.appDemo.client.child.FilePickerUI;
import com.gzasc.appDemo.client.child.FileStatusUI;
import com.gzasc.appDemo.client.child.SettingsUI;
import com.gzasc.appDemo.service.ChromaService;
import com.gzasc.appDemo.service.FileService;
import com.gzasc.appDemo.task.FileProcessingTask;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import org.springframework.stereotype.Component;

@Component
public class MainMenuUI {

    private final FileService fileService;
    private final ChromaService chromaService;
    private final FileProcessingTask fileProcessingTask;
    private final Parent[] pages;

    public MainMenuUI(FileService fileService, ChromaService chromaService, FileProcessingTask fileProcessingTask) {
        this.fileService = fileService;
        this.chromaService = chromaService;
        this.fileProcessingTask = fileProcessingTask;
        this.pages = new Parent[5];
    }

    public Parent createContent() {
        BorderPane root = new BorderPane();
        contentArea = new BorderPane();
        root.setLeft(createSidebar());
        root.setPrefSize(1250, 900);
        contentArea.setPadding(new Insets(20));
        contentArea.getStyleClass().add("content-area");

        pages[0] = createWelcomePage();
        pages[1] = new FilePickerUI(fileService).createContent();
        pages[2] = new FileStatusUI(fileService).createContent();
        pages[3] = new ChromaStatusUI(chromaService).createContent();
        pages[4] = new SettingsUI(fileService, chromaService, fileProcessingTask).createContent();

        contentArea.setCenter(pages[0]);

        ScrollPane scrollPane = new ScrollPane(contentArea);
        scrollPane.setFitToWidth(true);
        scrollPane.setFitToHeight(true);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        root.setCenter(scrollPane);

        return root;
    }

    private VBox createSidebar() {
        VBox sidebar = new VBox(8);
        sidebar.setPadding(new Insets(15, 10, 15, 10));
        sidebar.setPrefWidth(170);
        sidebar.getStyleClass().add("sidebar");

        ToggleGroup group = new ToggleGroup();

        ToggleButton[] navButtons = {
            createNavButton("欢迎", group, 0),
            createNavButton("文件上传", group, 1),
            createNavButton("知识库", group, 2),
            createNavButton("向量数据库", group, 3),
            createNavButton("设置", group, 4)
        };

        sidebar.getChildren().addAll(navButtons);
        navButtons[0].setSelected(true);
        return sidebar;
    }

    private ToggleButton createNavButton(String text, ToggleGroup group, int index) {
        ToggleButton btn = new ToggleButton(text);
        btn.setToggleGroup(group);
        btn.setMaxWidth(Double.MAX_VALUE);
        btn.getStyleClass().setAll("nav-btn");

        btn.selectedProperty().addListener((obs, wasSelected, isSelected) -> {
            if (isSelected) {
                showPage(index);
            }
        });

        return btn;
    }

    private BorderPane contentArea;

    private void showPage(int index) {
        contentArea.setCenter(pages[index]);
    }

    private Parent createWelcomePage() {
        VBox welcome = new VBox(15);
        welcome.setAlignment(javafx.geometry.Pos.CENTER);
        welcome.setMaxWidth(Double.MAX_VALUE);
        welcome.setMaxHeight(Double.MAX_VALUE);

        Label title = new Label("欢迎使用 AppDemo");
        title.setFont(Font.font("System", FontWeight.BOLD, 24));
        title.setStyle("-fx-text-fill: #1e293b;");

        Label desc = new Label("一个基于 JavaFX + Spring Boot 的桌面应用程序");
        desc.setFont(Font.font("System", 14));
        desc.setStyle("-fx-text-fill: #64748b;");

        Label features = new Label(
            "功能列表:\n" +
            "  \u2022 文件上传 — 选择文件并存储到项目目录\n" +
            "  \u2022 知识库 — 查看未处理和已处理文件\n" +
            "  \u2022 向量数据库 — 查看 Chroma 中存储的向量数据\n" +
            "  \u2022 设置 — 查看和配置应用参数"
        );
        features.setFont(Font.font("System", 13));
        features.setStyle("-fx-text-fill: #475569; -fx-line-spacing: 5;");

        welcome.getChildren().addAll(title, desc, features);
        return welcome;
    }
}
