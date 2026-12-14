package com.duoc.veterinaria;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class MascotasApplication extends Application {
    private static final double ANCHO = 1180;
    private static final double ALTO = 800;
    private static final double ANCHO_MINIMO = 1000;
    private static final double ALTO_MINIMO = 680;

    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(MascotasApplication.class.getResource("mascotas-view.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), ANCHO, ALTO);
        scene.getStylesheets().add(MascotasApplication.class.getResource("styles.css").toExternalForm());

        stage.setTitle("clínica veterinaria · gestión de fichas de mascotas");
        stage.setScene(scene);
        stage.setMinWidth(ANCHO_MINIMO);
        stage.setMinHeight(ALTO_MINIMO);
        stage.centerOnScreen();
        stage.show();
    }
}
