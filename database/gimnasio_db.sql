-- =============================================================
-- GymFlow - Base de datos del gimnasio
-- Motor: MySQL (XAMPP) - compatible con MySQL 8 y superiores
-- Importar desde phpMyAdmin o con: SOURCE ruta/gimnasio_db.sql
-- =============================================================

DROP DATABASE IF EXISTS gimnasio_db;
CREATE DATABASE gimnasio_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;
USE gimnasio_db;

-- -------------------------------------------------------------
-- Tabla: membresias
-- El tipo determina el comportamiento polimórfico en Java:
-- MENSUAL dura 30 días y ANUAL dura 365 días con 10% de descuento.
-- No se almacena la duración porque se deriva del tipo (3FN).
-- -------------------------------------------------------------
CREATE TABLE membresias (
    id_membresia INT AUTO_INCREMENT PRIMARY KEY,
    tipo VARCHAR(10) NOT NULL,
    nombre VARCHAR(80) NOT NULL,
    precio_base DECIMAL(10, 2) NOT NULL,
    descripcion VARCHAR(255),
    CONSTRAINT chk_membresia_tipo CHECK (tipo IN ('MENSUAL', 'ANUAL')),
    CONSTRAINT chk_membresia_precio CHECK (precio_base > 0)
);

-- -------------------------------------------------------------
-- Tabla: socios
-- -------------------------------------------------------------
CREATE TABLE socios (
    id_socio INT AUTO_INCREMENT PRIMARY KEY,
    rut VARCHAR(12) NOT NULL UNIQUE,
    nombres VARCHAR(60) NOT NULL,
    apellidos VARCHAR(60) NOT NULL,
    email VARCHAR(100),
    telefono VARCHAR(20),
    fecha_nacimiento DATE,
    id_membresia INT NOT NULL,
    fecha_inicio DATE NOT NULL,
    estado VARCHAR(15) NOT NULL DEFAULT 'ACTIVO',
    CONSTRAINT fk_socio_membresia FOREIGN KEY (id_membresia)
        REFERENCES membresias (id_membresia)
        ON UPDATE CASCADE
        ON DELETE RESTRICT,
    CONSTRAINT chk_socio_estado CHECK (estado IN ('ACTIVO', 'INACTIVO', 'SUSPENDIDO'))
);

-- -------------------------------------------------------------
-- Tabla: entrenadores
-- -------------------------------------------------------------
CREATE TABLE entrenadores (
    id_entrenador INT AUTO_INCREMENT PRIMARY KEY,
    rut VARCHAR(12) NOT NULL UNIQUE,
    nombres VARCHAR(60) NOT NULL,
    apellidos VARCHAR(60) NOT NULL,
    especialidad VARCHAR(80),
    email VARCHAR(100),
    telefono VARCHAR(20)
);

-- -------------------------------------------------------------
-- Tabla: pagos
-- -------------------------------------------------------------
CREATE TABLE pagos (
    id_pago INT AUTO_INCREMENT PRIMARY KEY,
    id_socio INT NOT NULL,
    monto DECIMAL(10, 2) NOT NULL,
    fecha_pago DATE NOT NULL,
    metodo_pago VARCHAR(15) NOT NULL,
    estado VARCHAR(15) NOT NULL DEFAULT 'PAGADO',
    CONSTRAINT fk_pago_socio FOREIGN KEY (id_socio)
        REFERENCES socios (id_socio)
        ON UPDATE CASCADE
        ON DELETE CASCADE,
    CONSTRAINT chk_pago_monto CHECK (monto > 0),
    CONSTRAINT chk_pago_metodo CHECK (metodo_pago IN ('EFECTIVO', 'TARJETA', 'TRANSFERENCIA')),
    CONSTRAINT chk_pago_estado CHECK (estado IN ('PAGADO', 'PENDIENTE', 'ANULADO'))
);

-- -------------------------------------------------------------
-- Tabla: asistencias
-- -------------------------------------------------------------
CREATE TABLE asistencias (
    id_asistencia INT AUTO_INCREMENT PRIMARY KEY,
    id_socio INT NOT NULL,
    fecha DATE NOT NULL,
    hora_entrada TIME NOT NULL,
    CONSTRAINT fk_asistencia_socio FOREIGN KEY (id_socio)
        REFERENCES socios (id_socio)
        ON UPDATE CASCADE
        ON DELETE CASCADE
);

CREATE INDEX idx_socios_apellidos ON socios (apellidos, nombres);
CREATE INDEX idx_pagos_fecha ON pagos (fecha_pago);
CREATE INDEX idx_pagos_estado ON pagos (estado);
CREATE INDEX idx_asistencias_fecha ON asistencias (fecha);

-- =============================================================
-- Datos de prueba
-- =============================================================

INSERT INTO membresias (tipo, nombre, precio_base, descripcion) VALUES
('MENSUAL', 'Plan Full', 34990, 'Acceso a musculación, clases grupales y sauna'),
('MENSUAL', 'Plan Estudiante', 19990, 'Acceso a musculación y clases grupales en horario de mañana'),
('MENSUAL', 'Plan Libre', 29990, 'Acceso a musculación y clases grupales'),
('ANUAL', 'Plan Anual Premium', 29990, 'Acceso total + 10% de descuento + 2 invitados'),
('ANUAL', 'Plan Corporativo', 39990, 'Acceso total para empresas + evaluación física semestral');

INSERT INTO entrenadores (rut, nombres, apellidos, especialidad, email, telefono) VALUES
('9876543-3', 'María José', 'González Rivas', 'Entrenamiento funcional', 'maria.gonzalez@gymflow.cl', '+56 9 8765 4321'),
('15678432-K', 'Diego', 'Hernández Soto', 'Musculación y fuerza', 'diego.hernandez@gymflow.cl', '+56 9 7654 3210'),
('18765432-7', 'Camila', 'Rojas Pérez', 'Yoga y movilidad', 'camila.rojas@gymflow.cl', '+56 9 6543 2109'),
('20111222-2', 'Felipe', 'Muñoz Silva', 'Cardio y HIIT', 'felipe.munoz@gymflow.cl', '+56 9 5432 1098');

INSERT INTO socios
(rut, nombres, apellidos, email, telefono, fecha_nacimiento, id_membresia, fecha_inicio, estado) VALUES
('12345678-5', 'Juan Pablo', 'Pérez Soto', 'juan.perez@example.cl', '+56 9 1234 5678', '1990-05-14', 1, DATE_SUB(CURDATE(), INTERVAL 25 DAY), 'ACTIVO'),
('13456789-9', 'María Fernanda', 'López Díaz', 'maria.lopez@example.cl', '+56 9 2345 6789', '1994-08-22', 4, DATE_SUB(CURDATE(), INTERVAL 340 DAY), 'ACTIVO'),
('14789123-7', 'Carlos', 'Ramírez Vega', 'carlos.ramirez@example.cl', '+56 9 3456 7890', '1988-02-10', 2, DATE_SUB(CURDATE(), INTERVAL 12 DAY), 'ACTIVO'),
('16543210-K', 'Ana', 'Martínez Fuentes', 'ana.martinez@example.cl', '+56 9 4567 8901', '1996-11-03', 3, DATE_SUB(CURDATE(), INTERVAL 45 DAY), 'INACTIVO'),
('17654321-3', 'Sebastián', 'Contreras Bravo', 'sebastian.contreras@example.cl', '+56 9 5678 9012', '1992-07-19', 5, DATE_SUB(CURDATE(), INTERVAL 120 DAY), 'ACTIVO'),
('19876543-0', 'Valentina', 'Sánchez Mora', 'valentina.sanchez@example.cl', '+56 9 6789 0123', '1998-04-27', 1, DATE_SUB(CURDATE(), INTERVAL 5 DAY), 'ACTIVO'),
('21345678-4', 'Diego', 'Torres Aguilar', 'diego.torres@example.cl', '+56 9 7890 1234', '1991-09-08', 2, DATE_SUB(CURDATE(), INTERVAL 35 DAY), 'SUSPENDIDO'),
('22333444-K', 'Javiera', 'Flores Castro', 'javiera.flores@example.cl', '+56 9 8901 2345', '1995-01-30', 4, DATE_SUB(CURDATE(), INTERVAL 200 DAY), 'ACTIVO'),
('23456789-6', 'Matías', 'Rivera Espinoza', 'matias.rivera@example.cl', '+56 9 9012 3456', '1987-12-12', 3, DATE_SUB(CURDATE(), INTERVAL 10 DAY), 'ACTIVO'),
('24567890-8', 'Constanza', 'Vargas Rojas', 'constanza.vargas@example.cl', '+56 9 0123 4567', '2000-06-05', 1, DATE_SUB(CURDATE(), INTERVAL 50 DAY), 'INACTIVO');

INSERT INTO pagos (id_socio, monto, fecha_pago, metodo_pago, estado) VALUES
(1, 34990, DATE_SUB(CURDATE(), INTERVAL 25 DAY), 'TARJETA', 'PAGADO'),
(1, 34990, DATE_SUB(CURDATE(), INTERVAL 5 DAY), 'TARJETA', 'PAGADO'),
(2, 323892, DATE_SUB(CURDATE(), INTERVAL 340 DAY), 'TRANSFERENCIA', 'PAGADO'),
(3, 19990, DATE_SUB(CURDATE(), INTERVAL 12 DAY), 'EFECTIVO', 'PAGADO'),
(3, 19990, DATE_SUB(CURDATE(), INTERVAL 2 DAY), 'EFECTIVO', 'PAGADO'),
(4, 29990, DATE_SUB(CURDATE(), INTERVAL 45 DAY), 'TARJETA', 'PAGADO'),
(4, 29990, DATE_SUB(CURDATE(), INTERVAL 20 DAY), 'TARJETA', 'ANULADO'),
(5, 431892, DATE_SUB(CURDATE(), INTERVAL 120 DAY), 'TRANSFERENCIA', 'PAGADO'),
(6, 34990, DATE_SUB(CURDATE(), INTERVAL 5 DAY), 'EFECTIVO', 'PAGADO'),
(7, 19990, DATE_SUB(CURDATE(), INTERVAL 35 DAY), 'TARJETA', 'PAGADO'),
(8, 323892, DATE_SUB(CURDATE(), INTERVAL 200 DAY), 'TRANSFERENCIA', 'PAGADO'),
(9, 29990, DATE_SUB(CURDATE(), INTERVAL 10 DAY), 'EFECTIVO', 'PAGADO'),
(9, 29990, DATE_SUB(CURDATE(), INTERVAL 1 DAY), 'TRANSFERENCIA', 'PAGADO'),
(10, 34990, DATE_SUB(CURDATE(), INTERVAL 50 DAY), 'TARJETA', 'PAGADO'),
(10, 34990, CURDATE(), 'EFECTIVO', 'PENDIENTE');

INSERT INTO asistencias (id_socio, fecha, hora_entrada) VALUES
(1, DATE_SUB(CURDATE(), INTERVAL 1 DAY), '08:15:00'),
(1, DATE_SUB(CURDATE(), INTERVAL 3 DAY), '18:30:00'),
(2, DATE_SUB(CURDATE(), INTERVAL 1 DAY), '09:00:00'),
(2, DATE_SUB(CURDATE(), INTERVAL 4 DAY), '19:00:00'),
(3, CURDATE(), '07:45:00'),
(3, DATE_SUB(CURDATE(), INTERVAL 2 DAY), '08:00:00'),
(5, DATE_SUB(CURDATE(), INTERVAL 2 DAY), '17:30:00'),
(6, CURDATE(), '10:15:00'),
(6, DATE_SUB(CURDATE(), INTERVAL 3 DAY), '10:00:00'),
(8, DATE_SUB(CURDATE(), INTERVAL 1 DAY), '12:00:00'),
(9, CURDATE(), '18:45:00'),
(9, DATE_SUB(CURDATE(), INTERVAL 5 DAY), '19:15:00');

SELECT 'Base de datos gimnasio_db creada correctamente.' AS resultado;
