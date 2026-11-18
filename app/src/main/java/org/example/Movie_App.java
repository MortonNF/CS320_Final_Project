package org.example;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.geometry.Pos;
import javafx.stage.Stage;

public class Movie_App extends Application {

    public void start(Stage stage) {
        stage.setTitle("Movie Database Viewer");

        Label title = new Label("Welcome to the Movie Database!");
        title.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");

        Label subtitle = new Label("What would you like to do?");

        Button createButton = new Button("CREATE");
        Button readButton = new Button("READ");
        Button updateButton = new Button("UPDATE");
        Button deleteButton = new Button("DELETE");
        Button exitAppButton = new Button("Exit");

        createButton.setOnAction(e -> {
            System.out.println("CREATE button pressed");
        });

        readButton.setOnAction(e -> {
            System.out.println("READ button pressed");
        });

        updateButton.setOnAction(e -> {
            System.out.println("UPDATE button pressed");
        });

        deleteButton.setOnAction(e -> {
            System.out.println("DELETE button pressed");
        });

        exitAppButton.setOnAction(e -> {
            stage.close();
        });


        VBox layout = new VBox(15);

        layout.getChildren().addAll(
            title,
            subtitle,
            createButton,
            readButton,
            updateButton,
            deleteButton,
            exitAppButton
        );

        layout.setAlignment(Pos.CENTER);
        layout.setStyle("-fx-padding: 30; -fx-background-color: #f0f0f0;");

        Scene scene = new Scene(layout, 500, 400);

        stage.setScene(scene);
        stage.show();


    }
    
}
