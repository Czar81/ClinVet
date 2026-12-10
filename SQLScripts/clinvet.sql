-- Proyecto programado: clinvet
-- Script de creacion de la base de datos y las tablas

-- Crear base de datos
CREATE DATABASE IF NOT EXISTS clinvet;
USE clinvet;

-- Crear la tabla de usuarios (login, registro y recuperacion)
CREATE TABLE IF NOT EXISTS usuarios (
    id_usuario     INT AUTO_INCREMENT PRIMARY KEY,
    nombre         VARCHAR(100) NOT NULL,
    telefono       VARCHAR(20)  NOT NULL,
    correo         VARCHAR(100) NOT NULL UNIQUE, -- UNIQUE evita correos repetidos
    contrasena     VARCHAR(64)  NOT NULL,
    fecha_registro TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Crear la tabla del mantenimiento 1: mascotas
CREATE TABLE IF NOT EXISTS mascotas (
    id_mascota     INT AUTO_INCREMENT PRIMARY KEY,
    nombre         VARCHAR(50)  NOT NULL,
    especie        VARCHAR(30)  NOT NULL,
    raza           VARCHAR(50)  NOT NULL,
    edad           INT          NOT NULL,
    nombre_dueno   VARCHAR(100) NOT NULL,
    telefono_dueno VARCHAR(20)  NOT NULL
);

-- Crear la tabla del mantenimiento 2: citas (cada cita pertenece a una mascota)
CREATE TABLE IF NOT EXISTS citas (
    id_cita     INT AUTO_INCREMENT PRIMARY KEY,
    id_mascota  INT          NOT NULL,
    fecha       DATE         NOT NULL,
    hora        VARCHAR(5)   NOT NULL,       -- se guarda como texto hh:mm (ejemplo 09:00)
    motivo      VARCHAR(150) NOT NULL,
    veterinario VARCHAR(100) NOT NULL,
    estado      VARCHAR(20)  NOT NULL,
    FOREIGN KEY (id_mascota) REFERENCES mascotas(id_mascota)
);

-- Crear la tabla de servicios (lista de precios que se muestra en el inicio)
CREATE TABLE IF NOT EXISTS servicios (
    id_servicio INT AUTO_INCREMENT PRIMARY KEY,
    nombre      VARCHAR(100)  NOT NULL,
    precio      DECIMAL(10,2) NOT NULL
);

-- Datos de prueba
-- Usuario de prueba: correo admin@clinvet.com  contrasena Admin123
INSERT INTO usuarios (nombre, telefono, correo, contrasena) VALUES
('Administrador', '88881234', 'admin@clinvet.com', 'Admin123');

INSERT INTO mascotas (nombre, especie, raza, edad, nombre_dueno, telefono_dueno) VALUES
('Firulais', 'Perro', 'Labrador', 4, 'Ana Rojas',     '88112233'),
('Mishi',    'Gato',  'Siames',   2, 'Carlos Vargas', '87224455'),
('Rocky',    'Perro', 'Pug',      6, 'Maria Solano',  '86336677');

INSERT INTO citas (id_mascota, fecha, hora, motivo, veterinario, estado) VALUES
(1, '2026-12-10', '09:00', 'Vacuna anual',    'Dra. Laura Mora',    'Pendiente'),
(2, '2026-12-11', '14:30', 'Control de peso', 'Dr. Andres Quesada', 'Pendiente'),
(3, '2026-12-01', '10:15', 'Limpieza dental', 'Dra. Laura Mora',    'Atendida');

INSERT INTO servicios (nombre, precio) VALUES
('Consulta general',        12000),
('Vacuna anual',            15000),
('Desparasitacion',          6500),
('Limpieza dental',         35000),
('Bano y corte de pelo',    12000),
('Esterilizacion',          45000);
