package com.parqueadero.dto;

// SOLID-S: esta clase solo transporta los datos de autenticación desde la vista al servicio
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO con las credenciales de autenticación del usuario.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class LoginDTO {
    private String nombre;
    private String contrasena;
}
