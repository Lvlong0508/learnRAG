package com.gzasc.appDemo;

import com.gzasc.appDemo.client.MainMenuUI;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@SpringBootApplication
public class ClientMainApplication extends Application {

    private ConfigurableApplicationContext context;

    @Override
    public void init() {
        context = SpringApplication.run(ClientMainApplication.class);
    }

    @Override
    public void start(Stage primaryStage) {
        MainMenuUI mainMenuUI = context.getBean(MainMenuUI.class);
        Scene scene = new Scene(mainMenuUI.createContent(), 1250, 900);
        scene.getStylesheets().add("/css/styles.css");

        primaryStage.setTitle("客户端主界面");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
