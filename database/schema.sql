-- =====================================================
--  Base de datos: tutorias  (MySQL 8)
--  El backend crea estas tablas automáticamente al arrancar (Exposed SchemaUtils.create),
--  este script sirve como documentación o para crearlas a mano en MySQL Workbench.
-- =====================================================

CREATE DATABASE IF NOT EXISTS tutorias CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE tutorias;

CREATE TABLE IF NOT EXISTS usuarios (
    id            INT AUTO_INCREMENT PRIMARY KEY,
    nombre        VARCHAR(100) NOT NULL,
    correo        VARCHAR(120) NOT NULL UNIQUE,
    password_hash VARCHAR(100) NOT NULL,
    matricula     VARCHAR(20)  NULL,
    carrera       VARCHAR(100) NULL
);

CREATE TABLE IF NOT EXISTS materias (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    nombre      VARCHAR(80)  NOT NULL,
    descripcion VARCHAR(255) NOT NULL,
    color       VARCHAR(9)   NOT NULL
);

CREATE TABLE IF NOT EXISTS tutores (
    id           INT AUTO_INCREMENT PRIMARY KEY,
    nombre       VARCHAR(100) NOT NULL,
    correo       VARCHAR(120) NOT NULL,
    especialidad VARCHAR(150) NOT NULL,
    cubiculo     VARCHAR(50)  NOT NULL,
    calificacion DOUBLE       NOT NULL DEFAULT 5.0,
    materia_id   INT          NOT NULL,
    CONSTRAINT fk_tutores_materia FOREIGN KEY (materia_id) REFERENCES materias(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS sesiones (
    id        INT AUTO_INCREMENT PRIMARY KEY,
    alumno_id INT          NOT NULL,
    tutor_id  INT          NOT NULL,
    fecha     VARCHAR(10)  NOT NULL,  -- yyyy-MM-dd
    hora      VARCHAR(5)   NOT NULL,  -- HH:mm
    tema      VARCHAR(200) NOT NULL,
    modalidad VARCHAR(20)  NOT NULL,  -- PRESENCIAL | EN_LINEA
    estado    VARCHAR(20)  NOT NULL DEFAULT 'PENDIENTE', -- PENDIENTE | CONFIRMADA | COMPLETADA | CANCELADA
    CONSTRAINT fk_sesiones_alumno FOREIGN KEY (alumno_id) REFERENCES usuarios(id) ON DELETE CASCADE,
    CONSTRAINT fk_sesiones_tutor  FOREIGN KEY (tutor_id)  REFERENCES tutores(id)  ON DELETE CASCADE
);

-- Consulta de ejemplo (la misma que hace GET /api/sesiones?alumnoId=1):
-- SELECT s.*, t.nombre AS tutor, m.nombre AS materia
-- FROM sesiones s
-- JOIN tutores t  ON t.id = s.tutor_id
-- JOIN materias m ON m.id = t.materia_id
-- WHERE s.alumno_id = 1
-- ORDER BY s.fecha, s.hora;
