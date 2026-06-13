package com.parqueadero.util;

// SOLID-S: esta clase solo gestiona la navegación entre escenas JavaFX
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.net.URL;
import java.util.HashMap;
import java.util.Map;

/**
 * Singleton utilitario para gestionar la navegación entre escenas JavaFX.
 */
public class SceneManager {

    private static SceneManager instancia;
    private Stage stagePrincipal;
    private final Map<String, Scene> cacheEscenas = new HashMap<>();

    private SceneManager() {}

    public static SceneManager getInstance() {
        if (instancia == null) {
            instancia = new SceneManager();
        }
        return instancia;
    }

    public void setStage(Stage stage) { this.stagePrincipal = stage; }
    public Stage getStage()           { return stagePrincipal; }

    /**
     * Resuelve una ruta de recurso usando primero getClass().getResource()
     * y luego el ClassLoader, para mayor compatibilidad con Java 9+.
     */
    private URL resolverRecurso(String path) {
        // Intento 1: ruta absoluta desde el classpath
        URL url = getClass().getResource(path);
        if (url != null) return url;

        // Intento 2: sin la barra inicial, via ClassLoader
        String sinBarra = path.startsWith("/") ? path.substring(1) : path;
        url = Thread.currentThread().getContextClassLoader().getResource(sinBarra);
        if (url != null) return url;

        // Intento 3: ClassLoader del módulo/clase
        url = SceneManager.class.getClassLoader().getResource(sinBarra);
        return url;
    }

    /**
     * Cambia la escena del Stage principal cargando el FXML indicado.
     */
    public void cambiarEscena(String fxmlPath, String titulo, boolean resizable) {
        try {
            URL fxmlUrl = resolverRecurso(fxmlPath);
            if (fxmlUrl == null) {
                mostrarAlerta("Error", "No se encontró el archivo: " + fxmlPath, AlertType.ERROR);
                return;
            }

            Parent root = FXMLLoader.load(fxmlUrl);
            Scene scene = new Scene(root);

            // CSS opcional — si no se encuentra, continúa sin estilos
            URL cssUrl = resolverRecurso("/css/styles.css");
            if (cssUrl != null) {
                scene.getStylesheets().add(cssUrl.toExternalForm());
            }

            stagePrincipal.setScene(scene);
            stagePrincipal.setTitle(titulo);
            stagePrincipal.setResizable(resizable);
            stagePrincipal.centerOnScreen();

        } catch (Exception e) {
            e.printStackTrace();
            mostrarAlerta("Error de navegación",
                    "No se pudo cargar: " + fxmlPath + "\n" + e.getMessage(),
                    AlertType.ERROR);
        }
    }

    /**
     * Abre un FXML en una ventana modal independiente.
     */
    public void mostrarVentanaModal(String fxmlPath, String titulo) {
        try {
            URL fxmlUrl = resolverRecurso(fxmlPath);
            if (fxmlUrl == null) {
                mostrarAlerta("Error", "No se encontró: " + fxmlPath, AlertType.ERROR);
                return;
            }
            FXMLLoader loader = new FXMLLoader(fxmlUrl);
            Parent root = loader.load();
            Stage modal = new Stage();
            modal.setTitle(titulo);
            modal.initModality(Modality.APPLICATION_MODAL);
            modal.initOwner(stagePrincipal);
            Scene scene = new Scene(root);
            URL cssUrl = resolverRecurso("/css/styles.css");
            if (cssUrl != null) scene.getStylesheets().add(cssUrl.toExternalForm());
            modal.setScene(scene);
            modal.setResizable(false);
            modal.showAndWait();
        } catch (Exception e) {
            mostrarAlerta("Error", "No se pudo abrir: " + fxmlPath + "\n" + e.getMessage(), AlertType.ERROR);
        }
    }

    /**
     * Abre un FXML en ventana modal y retorna el FXMLLoader.
     */
    public FXMLLoader mostrarVentanaModalConLoader(String fxmlPath, String titulo) {
        FXMLLoader loader = null;
        try {
            URL fxmlUrl = resolverRecurso(fxmlPath);
            if (fxmlUrl == null) {
                mostrarAlerta("Error", "No se encontró: " + fxmlPath, AlertType.ERROR);
                return new FXMLLoader();
            }
            loader = new FXMLLoader(fxmlUrl);
            Parent root = loader.load();
            Stage modal = new Stage();
            modal.setTitle(titulo);
            modal.initModality(Modality.APPLICATION_MODAL);
            modal.initOwner(stagePrincipal);
            Scene scene = new Scene(root);
            URL cssUrl = resolverRecurso("/css/styles.css");
            if (cssUrl != null) scene.getStylesheets().add(cssUrl.toExternalForm());
            modal.setScene(scene);
            modal.setResizable(false);
            modal.showAndWait();
        } catch (Exception e) {
            mostrarAlerta("Error", "No se pudo abrir: " + fxmlPath + "\n" + e.getMessage(), AlertType.ERROR);
        }
        return loader != null ? loader : new FXMLLoader();
    }

    /**
     * Muestra un diálogo de alerta estándar.
     */
    public void mostrarAlerta(String titulo, String mensaje, AlertType tipo) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }

    public void limpiarCache() { cacheEscenas.clear(); }
}
