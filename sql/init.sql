CREATE DATABASE IF NOT EXISTS nutrigest CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE nutrigest;

CREATE TABLE usuario (
  id INT AUTO_INCREMENT PRIMARY KEY,
  username VARCHAR(50) NOT NULL UNIQUE,
  password_hash VARCHAR(255) NOT NULL,
  rol ENUM('NUTRICIONISTA','ASISTENTE') NOT NULL,
  nombre VARCHAR(100),
  creado_en TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

CREATE TABLE paciente (
  id INT AUTO_INCREMENT PRIMARY KEY,
  documento VARCHAR(20) UNIQUE,
  nombre VARCHAR(100) NOT NULL,
  apellido VARCHAR(100) NOT NULL,
  fecha_nacimiento DATE,
  sexo ENUM('M','F','O') DEFAULT 'O',
  contacto VARCHAR(100),
  email VARCHAR(100),
  direccion VARCHAR(200),
  antecedentes TEXT,
  alergias TEXT,
  activo BOOLEAN DEFAULT TRUE,
  creado_en TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

CREATE TABLE turno (
  id INT AUTO_INCREMENT PRIMARY KEY,
  paciente_id INT NOT NULL,
  profesional_id INT NOT NULL,
  fecha_hora DATETIME NOT NULL,
  duracion_min INT DEFAULT 30,
  estado ENUM('AGENDADO','CANCELADO','ASISTIDO') DEFAULT 'AGENDADO',
  creado_en TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (paciente_id) REFERENCES paciente(id),
  FOREIGN KEY (profesional_id) REFERENCES usuario(id),
  UNIQUE KEY ux_prof_fecha (profesional_id, fecha_hora)
) ENGINE=InnoDB;

CREATE TABLE evaluacion (
  id INT AUTO_INCREMENT PRIMARY KEY,
  paciente_id INT NOT NULL,
  fecha DATETIME NOT NULL,
  peso_kg DECIMAL(5,2) NOT NULL,
  talla_m DECIMAL(3,2) NOT NULL,
  imc DECIMAL(4,2) NOT NULL,
  categoria_imc VARCHAR(20),
  circunferencia_cintura DECIMAL(5,2),
  circunferencia_cadera DECIMAL(5,2),
  observaciones TEXT,
  creado_en TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (paciente_id) REFERENCES paciente(id)
) ENGINE=InnoDB;

CREATE TABLE plan (
  id INT AUTO_INCREMENT PRIMARY KEY,
  nombre VARCHAR(150) NOT NULL,
  descripcion TEXT,
  tipo VARCHAR(50),
  creado_por INT,
  fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (creado_por) REFERENCES usuario(id)
) ENGINE=InnoDB;

DROP TABLE IF EXISTS plan_item;

CREATE TABLE plan_item (
  id INT AUTO_INCREMENT PRIMARY KEY,
  plan_id INT NOT NULL,
  semana INT NOT NULL,
  dia INT NOT NULL,
  desayuno TEXT,
  colacion_manana TEXT,
  almuerzo TEXT,
  colacion_tarde TEXT,
  merienda TEXT,
  cena TEXT,
  calorias_estimadas INT,
  FOREIGN KEY (plan_id) REFERENCES plan(id)
) ENGINE=InnoDB;


CREATE TABLE paciente_plan (
  id INT AUTO_INCREMENT PRIMARY KEY,
  paciente_id INT NOT NULL,
  plan_id INT NOT NULL,
  fecha_inicio DATE NOT NULL,
  fecha_fin DATE,
  estado ENUM('ACTIVO','FINALIZADO','SUSPENDIDO') DEFAULT 'ACTIVO',
  FOREIGN KEY (paciente_id) REFERENCES paciente(id),
  FOREIGN KEY (plan_id) REFERENCES plan(id)
) ENGINE=InnoDB;

CREATE INDEX idx_paciente_documento ON paciente(documento);
CREATE INDEX idx_evaluacion_paciente_fecha ON evaluacion(paciente_id, fecha);
CREATE INDEX idx_turno_prof_fecha ON turno(profesional_id, fecha_hora);
