package com.parqueadero.controller;

// SOLID-S: este controlador solo gestiona la vista de gestión de usuarios (solo ADMIN)
// SOLID-D: depende de IAdminService
import com.parqueadero.model.Usuario;
import com.parqueadero.model.enums.RolUsuario;
import com.parqueadero.repository.impl.*;
import com.parqueadero.service.IAdminService;
import com.parqueadero.service.impl.AdminServiceImpl;
import com.parqueadero.util.SceneManager;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;

import java.net.URL;
import java.util.ResourceBundle;

/**
 * Controlador de la pantalla de gestión de usuarios (solo ADMIN).
 */
public class GestionUsuariosController implements Initializable {

    @FXML private TableView<Usuario>              tablaUsuarios;
    @FXML private TableColumn<Usuario, String>    colNombre;
    @FXML private TableColumn<Usuario, String>    colRol;
    @FXML private TableColumn<Usuario, String>    colActivo;
    @FXML private Label                           lblFormTitulo;
    @FXML private TextField                       txtNombre;
    @FXML private PasswordField                   txtContrasena;
    @FXML private ComboBox<RolUsuario>            cmbRol;
    @FXML private CheckBox                        chkActivo;
    @FXML private Label                           lblMsg;

    private final IAdminService adminService;
    private Usuario usuarioEditando = null;

    public GestionUsuariosController() {
        adminService = new AdminServiceImpl(
                new UsuarioRepositoryImpl(),
                new ConfiguracionRepositoryImpl(),
                new RegistroRepositoryImpl());
    }

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        colNombre.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNombre()));
        colRol.setCellValueFactory(c    -> new SimpleStringProperty(c.getValue().getRol().name()));
        colActivo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().isActivo() ? "Sí" : "No"));
        cmbRol.setItems(FXCollections.observableArrayList(RolUsuario.values()));
        cargarUsuarios();
    }

    private void cargarUsuarios() {
        tablaUsuarios.setItems(FXCollections.observableArrayList(adminService.getUsuarios()));
    }

    @FXML
    private void handleEditar() {
        Usuario sel = tablaUsuarios.getSelectionModel().getSelectedItem();
        if (sel == null) { mostrarMsg("Seleccione un usuario para editar.", false); return; }
        usuarioEditando = sel;
        lblFormTitulo.setText("Editar Usuario");
        txtNombre.setText(sel.getNombre());
        txtContrasena.clear();
        cmbRol.setValue(sel.getRol());
        chkActivo.setSelected(sel.isActivo());
    }

    @FXML
    private void handleToggleActivo() {
        Usuario sel = tablaUsuarios.getSelectionModel().getSelectedItem();
        if (sel == null) { mostrarMsg("Seleccione un usuario.", false); return; }
        sel.setActivo(!sel.isActivo());
        adminService.actualizarUsuario(sel);
        cargarUsuarios();
        mostrarMsg("Estado actualizado para: " + sel.getNombre(), true);
    }

    @FXML
    private void handleGuardar() {
        lblMsg.setText("");
        String nombre = txtNombre.getText().trim();
        String pass   = txtContrasena.getText();
        RolUsuario rol = cmbRol.getValue();

        if (nombre.isEmpty()) { mostrarMsg("El nombre es obligatorio.", false); return; }
        if (rol == null)       { mostrarMsg("Seleccione un rol.", false); return; }

        try {
            if (usuarioEditando == null) {
                if (pass.isEmpty()) { mostrarMsg("La contraseña es obligatoria.", false); return; }
                Usuario nuevo = Usuario.builder()
                        .nombre(nombre).contrasena(pass).rol(rol).activo(chkActivo.isSelected()).build();
                adminService.crearUsuario(nuevo);
                mostrarMsg("Usuario creado: " + nombre, true);
            } else {
                usuarioEditando.setNombre(nombre);
                if (!pass.isEmpty()) usuarioEditando.setContrasena(pass);
                usuarioEditando.setRol(rol);
                usuarioEditando.setActivo(chkActivo.isSelected());
                adminService.actualizarUsuario(usuarioEditando);
                mostrarMsg("Usuario actualizado: " + nombre, true);
            }
            handleLimpiar();
            cargarUsuarios();
        } catch (Exception e) {
            mostrarMsg(e.getMessage(), false);
        }
    }

    @FXML
    private void handleLimpiar() {
        usuarioEditando = null;
        lblFormTitulo.setText("Nuevo Usuario");
        txtNombre.clear();
        txtContrasena.clear();
        cmbRol.setValue(null);
        chkActivo.setSelected(true);
        lblMsg.setText("");
    }

    @FXML
    private void handleVolver() {
        SceneManager.getInstance().cambiarEscena("/fxml/menuAdmin.fxml", "Administrador", true);
    }

    private void mostrarMsg(String msg, boolean exito) {
        lblMsg.setStyle(exito ? "-fx-text-fill:#2e7d32;-fx-font-weight:bold;"
                               : "-fx-text-fill:#c62828;-fx-font-weight:bold;");
        lblMsg.setText(msg);
    }
}
