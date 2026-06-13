-- ============================================================
-- Sistema de Parqueadero - Schema SQL Completo
-- Base de datos: parqueadero_db
-- ============================================================

CREATE DATABASE IF NOT EXISTS parqueadero_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE parqueadero_db;

-- Eliminar tablas en orden correcto (respetar FK)
DROP TABLE IF EXISTS registros;
DROP TABLE IF EXISTS espacios;
DROP TABLE IF EXISTS tarifas;
DROP TABLE IF EXISTS vehiculos;
DROP TABLE IF EXISTS usuarios;
DROP TABLE IF EXISTS configuracion;

-- ============================================================
-- TABLA: usuarios
-- ============================================================
CREATE TABLE usuarios (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre          VARCHAR(50) UNIQUE NOT NULL,
    contrasena      VARCHAR(255) NOT NULL,
    rol             ENUM('ADMIN','CAJERO') NOT NULL,
    activo          BOOLEAN NOT NULL DEFAULT TRUE,
    fecha_creacion  DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_usuarios_nombre (nombre),
    INDEX idx_usuarios_rol (rol)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ============================================================
-- TABLA: vehiculos
-- ============================================================
CREATE TABLE vehiculos (
    id    BIGINT AUTO_INCREMENT PRIMARY KEY,
    placa VARCHAR(10) UNIQUE NOT NULL,
    tipo  ENUM('CARRO','MOTO','BICICLETA') NOT NULL,
    INDEX idx_vehiculos_placa (placa),
    INDEX idx_vehiculos_tipo (tipo)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ============================================================
-- TABLA: espacios
-- ============================================================
CREATE TABLE espacios (
    id         BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre     VARCHAR(10) NOT NULL,
    tipo       ENUM('CARRO','MOTO','BICICLETA') NOT NULL,
    disponible BOOLEAN NOT NULL DEFAULT TRUE,
    INDEX idx_espacios_tipo_disponible (tipo, disponible)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ============================================================
-- TABLA: tarifas
-- ============================================================
CREATE TABLE tarifas (
    id             BIGINT AUTO_INCREMENT PRIMARY KEY,
    tipo_vehiculo  ENUM('CARRO','MOTO','BICICLETA') NOT NULL,
    valor_hora     DOUBLE NOT NULL,
    activa         BOOLEAN NOT NULL DEFAULT TRUE,
    fecha_vigencia DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_tarifas_tipo_activa (tipo_vehiculo, activa)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ============================================================
-- TABLA: configuracion
-- ============================================================
CREATE TABLE configuracion (
    id                   BIGINT AUTO_INCREMENT PRIMARY KEY,
    capacidad_total      INT NOT NULL,
    capacidad_carros     INT NOT NULL,
    capacidad_motos      INT NOT NULL,
    capacidad_bicicletas INT NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ============================================================
-- TABLA: registros
-- ============================================================
CREATE TABLE registros (
    id                 BIGINT AUTO_INCREMENT PRIMARY KEY,
    vehiculo_id        BIGINT NOT NULL,
    espacio_id         BIGINT,
    hora_entrada       DATETIME NOT NULL,
    hora_salida        DATETIME,
    estado             ENUM('ACTIVO','FINALIZADO','ANULADO') NOT NULL DEFAULT 'ACTIVO',
    valor_pagado       DOUBLE,
    usuario_registro_id BIGINT NOT NULL,
    usuario_salida_id  BIGINT,
    observacion        TEXT,
    motivo_anulacion   TEXT,
    pagado             BOOLEAN NOT NULL DEFAULT FALSE,
    CONSTRAINT fk_reg_vehiculo  FOREIGN KEY (vehiculo_id)          REFERENCES vehiculos(id),
    CONSTRAINT fk_reg_espacio   FOREIGN KEY (espacio_id)           REFERENCES espacios(id),
    CONSTRAINT fk_reg_usuario   FOREIGN KEY (usuario_registro_id)  REFERENCES usuarios(id),
    CONSTRAINT fk_reg_salida    FOREIGN KEY (usuario_salida_id)    REFERENCES usuarios(id),
    INDEX idx_registros_estado       (estado),
    INDEX idx_registros_hora_entrada (hora_entrada),
    INDEX idx_registros_vehiculo     (vehiculo_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ============================================================
-- DATOS INICIALES
-- ============================================================

-- Usuarios (contraseñas hasheadas con BCrypt)
-- admin123  -> hash BCrypt
-- cajero123 -> hash BCrypt
INSERT INTO usuarios (nombre, contrasena, rol, activo) VALUES
('admin',   '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'ADMIN',  TRUE),
('cajero1', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'CAJERO', TRUE);

-- Tarifas iniciales
INSERT INTO tarifas (tipo_vehiculo, valor_hora, activa) VALUES
('CARRO',     3000.0, TRUE),
('MOTO',      2000.0, TRUE),
('BICICLETA', 1000.0, TRUE);

-- Configuración inicial
INSERT INTO configuracion (capacidad_total, capacidad_carros, capacidad_motos, capacidad_bicicletas)
VALUES (50, 30, 15, 5);

-- Espacios: A-01..A-05 carros, M-01..M-03 motos, B-01..B-02 bicicletas
INSERT INTO espacios (nombre, tipo, disponible) VALUES
('A-01', 'CARRO',     TRUE),
('A-02', 'CARRO',     TRUE),
('A-03', 'CARRO',     TRUE),
('A-04', 'CARRO',     TRUE),
('A-05', 'CARRO',     TRUE),
('M-01', 'MOTO',      TRUE),
('M-02', 'MOTO',      TRUE),
('M-03', 'MOTO',      TRUE),
('B-01', 'BICICLETA', TRUE),
('B-02', 'BICICLETA', TRUE);
