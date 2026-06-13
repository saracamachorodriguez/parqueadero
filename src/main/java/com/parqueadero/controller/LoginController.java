package com.parqueadero.controller;

// SOLID-S: este controlador solo gestiona los eventos de la vista login
// SOLID-D: depende de IAuthService, no de la implementación concreta
import com.parqueadero.model.Usuario;
import com.parqueadero.model.enums.RolUsuario;
import com.parqueadero.repository.impl.UsuarioRepositoryImpl;
import com.parqueadero.service.IAuthService;
import com.parqueadero.service.impl.AuthServiceImpl;
import com.parqueadero.util.SceneManager;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

import java.util.Optional;

/**
 * Controlador de la pantalla de login.
 * Autentica al usuario y redirige según su rol.
 */
public class LoginController {

    @FXML private TextField     txtUsuario;
    @FXML private PasswordField txtContrasena;
    @FXML private Label         lblError;

    private final IAuthService authService;

    public LoginController() {
        // Inyección manual de dependencias (SOLID-D)
        this.authService = new AuthServiceImpl(new UsuarioRepositoryImpl());
    }

    /** Maneja el evento del botón "Iniciar Sesión". */
    @FXML
    private void handleLogin() {
        lblError.setText("");
        String nombre    = txtUsuario.getText().trim();
        String contrasena = txtContrasena.getText();

        if (nombre.isEmpty() || contrasena.isEmpty()) {
            lblError.setText("Ingrese usuario y contraseña.");
            return;
        }

        Optional<Usuario> opt = authService.login(nombre, contrasena);

        if (opt.isEmpty()) {
            lblError.setText("Usuario o contraseña incorrectos, o usuario inactivo.");
            txtContrasena.clear();
            return;
        }

        Usuario usuario = opt.get();
        // Guardar referencia global de sesión
        SessionHolder.setUsuarioActual(usuario);

        SceneManager sm = SceneManager.getInstance();
        sm.getStage().setResizable(true);

        if (usuario.getRol() == RolUsuario.ADMIN) {
            sm.cambiarEscena("/fxml/menuAdmin.fxml", "Sistema de Parqueadero - Administrador", true);
        } else {
            sm.cambiarEscena("/fxml/menuCajero.fxml", "Sistema de Parqueadero - Cajero", true);
        }
    }
}
