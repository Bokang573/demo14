package com.example.demo14;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Button;
import javafx.scene.control.ColorPicker;
import javafx.scene.control.TextInputDialog;
import javafx.scene.control.ToolBar;
import javafx.scene.image.Image;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.scene.media.MediaView;
import javafx.scene.paint.Color;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Objects;

public class HelloApplication extends Application {
    private GraphicsContext gc;
    private Color currentColor = Color.BLACK;

    @Override
    public void start(Stage primaryStage) {
        BorderPane root = new BorderPane();
        Canvas canvas = new Canvas(800, 600);
        gc = canvas.getGraphicsContext2D();

        ToolBar toolBar = new ToolBar();

        ColorPicker colorPicker = new ColorPicker(Color.BLACK);
        colorPicker.setOnAction(e -> currentColor = colorPicker.getValue());

        Button clearBtn = new Button("Clear");
        clearBtn.setOnAction(e -> gc.clearRect(0, 0, canvas.getWidth(), canvas.getHeight()));

        Button addTextBtn = new Button("Add Text");
        addTextBtn.setOnAction(e -> {
            TextInputDialog dialog = new TextInputDialog("Enter text");
            dialog.setTitle("Add Text");
            dialog.setHeaderText(null);
            dialog.setContentText("Text:");
            dialog.showAndWait().ifPresent(text -> {
                gc.setFill(currentColor);
                gc.fillText(text, 100, 100);
            });
        });

        Button addImageBtn = new Button("Add Image");
        addImageBtn.setOnAction(e -> {
            FileChooser fileChooser = new FileChooser();
            File file = fileChooser.showOpenDialog(primaryStage);
            if (file != null) {
                Image image = new Image(file.toURI().toString());
                gc.drawImage(image, 150, 150, 200, 200);
            }
        });

        Button addVideoBtn = getButton(primaryStage, root);

        Button saveBtn = new Button("Save");
        saveBtn.setOnAction(e -> {
            FileChooser fileChooser = new FileChooser();
            fileChooser.setInitialFileName("whiteboard.txt");
            File file = fileChooser.showSaveDialog(primaryStage);
            if (file != null) {
                try (FileWriter writer = new FileWriter(file)) {
                    writer.write("Whiteboard session saved.");
                } catch (IOException ex) {
                    System.err.println("Error saving file: " + ex.getMessage());
                }

            }
        });

        toolBar.getItems().addAll(colorPicker, clearBtn, addTextBtn, addImageBtn, addVideoBtn, saveBtn);

        canvas.addEventHandler(MouseEvent.MOUSE_PRESSED, e -> {
            gc.beginPath();
            gc.moveTo(e.getX(), e.getY());
            gc.setStroke(currentColor);
            gc.setLineWidth(2);
        });

        canvas.addEventHandler(MouseEvent.MOUSE_DRAGGED, e -> {
            gc.lineTo(e.getX(), e.getY());
            gc.stroke();
        });

        VBox.setVgrow(canvas, Priority.ALWAYS);

        root.setTop(toolBar);
        root.setCenter(canvas);

        Scene scene = new Scene(root, 1000, 700);
        scene.getStylesheets().add(Objects.requireNonNull(getClass().getResource("styles.css")).toExternalForm());

        primaryStage.setTitle("Interactive Digital Whiteboard");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private static Button getButton(Stage primaryStage, BorderPane root) {
        Button addVideoBtn = new Button("Add Video");
        addVideoBtn.setOnAction(e -> {
            FileChooser fileChooser = new FileChooser();
            File file = fileChooser.showOpenDialog(primaryStage);
            if (file != null) {
                Media media = new Media(file.toURI().toString());
                MediaPlayer mediaPlayer = new MediaPlayer(media);
                MediaView mediaView = new MediaView(mediaPlayer);
                root.setCenter(mediaView);
                mediaPlayer.play();
            }
        });
        return addVideoBtn;
    }

    public static void main(String[] args) {
        launch(args);
    }
}