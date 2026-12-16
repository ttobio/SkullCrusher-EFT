package com.example.skullcrusher;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;

public class HelloApplication extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        URL rutaFxml = HelloApplication.class.getResource("/com/example/skullcrusher/view/main-view.fxml");
        if (rutaFxml == null) {
            throw new IllegalStateException("No se encontró main-view.fxml en /com/example/skullcrusher/view/");
        }
        FXMLLoader fxmlLoader = new FXMLLoader(rutaFxml);
        Scene scene = new Scene(fxmlLoader.load(), 1280, 720);
        stage.setTitle("Skull Crusher Motos — Gestión de Inventario y Ventas");
        stage.setMinWidth(1150);
        stage.setMinHeight(650);
        stage.setScene(scene);
        stage.show();
    }
}