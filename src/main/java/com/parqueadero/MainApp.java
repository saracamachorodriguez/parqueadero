package com.parqueadero;

// SOLID-S: esta clase solo inicia la aplicación JavaFX y gestiona el ciclo de vida del Stage
import com.parqueadero.config.HibernateUtil;
import com.parqueadero.util.SceneManager;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.net.URL;

/**
 * Punto de entrada principal del Sistema de Parqueadero.
 * Extiende Application para integración con JavaFX.
 */
public class MainApp extends Application {

    @Override
    public void start(Stage primaryStage) throws Exception {
        SceneManager sm = SceneManager.getInstance();
        sm.setStage(primaryStage);

        primaryStage.setTitle("Sistema de Parqueadero - Iniciar Sesión");
        primaryStage.setMinWidth(900);
        primaryStage.setMinHeight(600);
        primaryStage.setResizable(false);

        // Cargar login directamente para ver errores reales en la consola
        URL fxmlUrl = getClass().getResource("/fxml/login.fxml");
        if (fxmlUrl == null) {
            fxmlUrl = Thread.currentThread()
                    .getContextClassLoader().getResource("fxml/login.fxml");
        }
        if (fxmlUrl == null) {
            throw new IllegalStateException("No se encontró fxml/login.fxml en el classpath");
        }

        System.out.println("Cargando login desde: " + fxmlUrl);

        Parent root = FXMLLoader.load(fxmlUrl);
        Scene scene = new Scene(root);

        URL cssUrl = getClass().getResource("/css/styles.css");
        if (cssUrl == null) {
            cssUrl = Thread.currentThread()
                    .getContextClassLoader().getResource("css/styles.css");
        }
        if (cssUrl != null) {
            scene.getStylesheets().add(cssUrl.toExternalForm());
            System.out.println("CSS cargado desde: " + cssUrl);
        } else {
            System.out.println("ADVERTENCIA: no se encontró css/styles.css");
        }

        primaryStage.setScene(scene);
        primaryStage.centerOnScreen();
        primaryStage.show();
    }

    @Override
    public void stop() {
        HibernateUtil.shutdown();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
