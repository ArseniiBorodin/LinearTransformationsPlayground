package app;

import app.ui.PlaygroundView;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

public final class MainApp extends Application {
    @Override
    public void start(Stage stage) {
        PlaygroundView root = new PlaygroundView();
        Scene scene = new Scene(root, 1200, 720);
        stage.setTitle("Universal Matrix Playground");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
