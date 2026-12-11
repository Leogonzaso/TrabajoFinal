
CREATE DATABASE IF NOT EXISTS radiationgroup
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_0900_ai_ci;
USE radiationgroup;

CREATE TABLE IF NOT EXISTS rol (
    id_rol BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(50) NOT NULL,
    CONSTRAINT uk_rol_nombre UNIQUE (nombre)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS empresa (
    id_empresa BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    cedula_juridica VARCHAR(50),
    direccion VARCHAR(200),
    telefono VARCHAR(30),
    correo VARCHAR(100),
    estado VARCHAR(20) DEFAULT 'ACTIVA'
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS usuario (
    id_usuario BIGINT AUTO_INCREMENT PRIMARY KEY,
    id_empresa BIGINT,
    id_rol BIGINT,
    nombre VARCHAR(100),
    apellidos VARCHAR(100),
    correo VARCHAR(100),
    password VARCHAR(255),
    clave_recuperacion VARCHAR(100),
    activo BOOLEAN NOT NULL DEFAULT TRUE,
    intentos_fallidos INT DEFAULT 0,
    bloqueo_hasta DATETIME(6),
    imagen VARCHAR(1024),
    CONSTRAINT uk_usuario_correo UNIQUE (correo),
    CONSTRAINT fk_usuario_empresa FOREIGN KEY (id_empresa)
        REFERENCES empresa (id_empresa),
    CONSTRAINT fk_usuario_rol FOREIGN KEY (id_rol)
        REFERENCES rol (id_rol)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS tramite (
    id_tramite INT AUTO_INCREMENT PRIMARY KEY,
    id_empresa BIGINT,
    tipo_tramite VARCHAR(100),
    fecha_creacion DATE,
    fecha_vencimiento DATE,
    fecha_finalizado DATE,
    CONSTRAINT fk_tramite_empresa FOREIGN KEY (id_empresa)
        REFERENCES empresa (id_empresa)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS historial_tramite (
    id_historial INT AUTO_INCREMENT PRIMARY KEY,
    id_tramite INT,
    estado_anterior VARCHAR(50),
    estado_nuevo VARCHAR(50),
    fecha_cambio DATETIME(6),
    usuario_responsable VARCHAR(100),
    CONSTRAINT fk_historial_tramite FOREIGN KEY (id_tramite)
        REFERENCES tramite (id_tramite)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS equipo (
    id_equipo BIGINT AUTO_INCREMENT PRIMARY KEY,
    id_empresa BIGINT NOT NULL,
    identificador VARCHAR(50) NOT NULL,
    fabricante VARCHAR(100) NOT NULL,
    modelo VARCHAR(100) NOT NULL,
    numero_serie VARCHAR(100) NOT NULL,
    ubicacion VARCHAR(150),
    estado VARCHAR(20) DEFAULT 'ACTIVO',
    CONSTRAINT uk_equipo_identificador UNIQUE (identificador),
    CONSTRAINT uk_equipo_numero_serie UNIQUE (numero_serie),
    CONSTRAINT fk_equipo_empresa FOREIGN KEY (id_empresa)
        REFERENCES empresa (id_empresa)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS medicion (
    id_medicion BIGINT AUTO_INCREMENT PRIMARY KEY,
    id_empresa BIGINT NOT NULL,
    id_tecnico BIGINT,
    id_equipo BIGINT,
    equipo_descripcion VARCHAR(150) NOT NULL,
    numero_serie VARCHAR(80),
    kvp DECIMAL(8, 2) NOT NULL,
    ma DECIMAL(8, 2) NOT NULL,
    tiempo_exposicion DECIMAL(8, 3) NOT NULL,
    dosis DECIMAL(10, 4) NOT NULL,
    fecha_medicion DATETIME(6) NOT NULL,
    observaciones VARCHAR(300),
    CONSTRAINT fk_medicion_empresa FOREIGN KEY (id_empresa)
        REFERENCES empresa (id_empresa),
    CONSTRAINT fk_medicion_tecnico FOREIGN KEY (id_tecnico)
        REFERENCES usuario (id_usuario),
    CONSTRAINT fk_medicion_equipo FOREIGN KEY (id_equipo)
        REFERENCES equipo (id_equipo)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS certificado (
    id_certificado BIGINT AUTO_INCREMENT PRIMARY KEY,
    id_empresa BIGINT,
    id_medicion BIGINT,
    id_usuario_creador BIGINT,
    codigo_certificado VARCHAR(50),
    tipo_certificado VARCHAR(100),
    fecha_emision DATE,
    fecha_vencimiento DATE,
    archivo_pdf VARCHAR(200),
    estado VARCHAR(20) NOT NULL DEFAULT 'PENDIENTE',
    fecha_creacion DATETIME(6) DEFAULT CURRENT_TIMESTAMP(6),
    CONSTRAINT fk_certificado_empresa FOREIGN KEY (id_empresa)
        REFERENCES empresa (id_empresa),
    CONSTRAINT fk_certificado_medicion FOREIGN KEY (id_medicion)
        REFERENCES medicion (id_medicion),
    CONSTRAINT fk_certificado_usuario FOREIGN KEY (id_usuario_creador)
        REFERENCES usuario (id_usuario)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS aprobacion_certificado (
    id_aprobacion INT AUTO_INCREMENT PRIMARY KEY,
    id_certificado BIGINT,
    id_usuario BIGINT,
    estado VARCHAR(50),
    fecha_aprobacion DATETIME(6),
    comentario VARCHAR(500),
    CONSTRAINT fk_aprobacion_certificado FOREIGN KEY (id_certificado)
        REFERENCES certificado (id_certificado),
    CONSTRAINT fk_aprobacion_usuario FOREIGN KEY (id_usuario)
        REFERENCES usuario (id_usuario)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS historial_certificado (
    id_historial_certificado BIGINT AUTO_INCREMENT PRIMARY KEY,
    id_certificado BIGINT NOT NULL,
    estado_anterior VARCHAR(50),
    estado_nuevo VARCHAR(50),
    fecha_cambio DATETIME(6),
    usuario_responsable VARCHAR(100),
    CONSTRAINT fk_historial_certificado FOREIGN KEY (id_certificado)
        REFERENCES certificado (id_certificado)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS curso (
    id_curso BIGINT AUTO_INCREMENT PRIMARY KEY,
    id_empresa BIGINT NOT NULL,
    id_responsable BIGINT NOT NULL,
    descripcion VARCHAR(200) NOT NULL,
    vigencia_meses INT NOT NULL,
    CONSTRAINT uk_curso_empresa UNIQUE (id_curso, id_empresa),
    CONSTRAINT fk_curso_empresa FOREIGN KEY (id_empresa)
        REFERENCES empresa (id_empresa),
    CONSTRAINT fk_curso_responsable FOREIGN KEY (id_responsable)
        REFERENCES usuario (id_usuario)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS participante_curso (
    id_participante BIGINT AUTO_INCREMENT PRIMARY KEY,
    id_curso BIGINT NOT NULL,
    nombre_participante VARCHAR(100) NOT NULL,
    correo VARCHAR(100) NOT NULL,
    fecha_emision DATE,
    fecha_vencimiento DATE,
    estado VARCHAR(30),
    CONSTRAINT fk_participante_curso FOREIGN KEY (id_curso)
        REFERENCES curso (id_curso)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS clase_curso (
    id_clase BIGINT AUTO_INCREMENT PRIMARY KEY,
    id_curso BIGINT NOT NULL,
    id_empresa BIGINT NOT NULL,
    fecha_hora DATETIME(6) NOT NULL,
    cupos INT NOT NULL,
    CONSTRAINT uk_clase_horario UNIQUE (id_curso, fecha_hora),
    CONSTRAINT uk_clase_cupos UNIQUE (id_clase, id_curso, cupos),
    CONSTRAINT fk_clase_curso FOREIGN KEY (id_curso, id_empresa)
        REFERENCES curso (id_curso, id_empresa),
    CONSTRAINT chk_clase_cupos CHECK (cupos > 0)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS reserva_clase (
    id_reserva BIGINT AUTO_INCREMENT PRIMARY KEY,
    id_clase BIGINT NOT NULL,
    id_curso BIGINT NOT NULL,
    id_usuario BIGINT NOT NULL,
    cupos_clase INT NOT NULL,
    numero_cupo INT NOT NULL,
    CONSTRAINT uk_reserva_usuario UNIQUE (id_clase, id_usuario),
    CONSTRAINT uk_reserva_cupo UNIQUE (id_clase, numero_cupo),
    CONSTRAINT fk_reserva_clase FOREIGN KEY (id_clase, id_curso, cupos_clase)
        REFERENCES clase_curso (id_clase, id_curso, cupos),
    CONSTRAINT fk_reserva_usuario FOREIGN KEY (id_usuario)
        REFERENCES usuario (id_usuario),
    CONSTRAINT chk_reserva_cupo CHECK (numero_cupo BETWEEN 1 AND cupos_clase)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS item (
    id_item BIGINT AUTO_INCREMENT PRIMARY KEY,
    codigo VARCHAR(50),
    nombre VARCHAR(100),
    descripcion VARCHAR(200),
    tipo_item VARCHAR(50),
    precio DECIMAL(12, 2),
    estado VARCHAR(20),
    categoria VARCHAR(50),
    imagen VARCHAR(1024)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS producto (
    id_producto BIGINT AUTO_INCREMENT PRIMARY KEY,
    id_item BIGINT,
    stock_actual INT,
    stock_minimo INT,
    fecha_actualizacion DATETIME(6),
    ubicacion VARCHAR(100),
    CONSTRAINT fk_producto_item FOREIGN KEY (id_item)
        REFERENCES item (id_item)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS mov_inventario (
    id_movimiento BIGINT AUTO_INCREMENT PRIMARY KEY,
    id_producto BIGINT,
    tipo_movimiento VARCHAR(30),
    cantidad INT,
    fecha_movimiento DATETIME(6),
    usuario_responsable VARCHAR(100),
    CONSTRAINT fk_movimiento_producto FOREIGN KEY (id_producto)
        REFERENCES producto (id_producto)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS cotizacion (
    id_cotizacion BIGINT AUTO_INCREMENT PRIMARY KEY,
    id_empresa BIGINT,
    id_item BIGINT,
    fecha_vencimiento DATE,
    precio_unitario DECIMAL(12, 2),
    subtotal DECIMAL(12, 2),
    descuento_total DECIMAL(12, 2),
    impuesto DECIMAL(12, 2),
    total DECIMAL(12, 2),
    fecha_creacion DATE,
    estado VARCHAR(20) NOT NULL DEFAULT 'ENVIADA',
    CONSTRAINT fk_cotizacion_empresa FOREIGN KEY (id_empresa)
        REFERENCES empresa (id_empresa),
    CONSTRAINT fk_cotizacion_item FOREIGN KEY (id_item)
        REFERENCES item (id_item)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS detalle_cotizacion (
    id_detalle BIGINT AUTO_INCREMENT PRIMARY KEY,
    id_cotizacion BIGINT,
    id_item BIGINT,
    cantidad INT,
    precio_unitario DECIMAL(12, 2),
    descuento DECIMAL(12, 2),
    subtotal DECIMAL(12, 2),
    CONSTRAINT fk_detalle_cotizacion FOREIGN KEY (id_cotizacion)
        REFERENCES cotizacion (id_cotizacion),
    CONSTRAINT fk_detalle_item FOREIGN KEY (id_item)
        REFERENCES item (id_item)
) ENGINE=InnoDB;

INSERT INTO rol (nombre)
SELECT roles.nombre
FROM (
    SELECT 'ADMIN' AS nombre
    UNION ALL SELECT 'TECNICO'
    UNION ALL SELECT 'SUPERVISOR'
    UNION ALL SELECT 'USUARIO'
) AS roles
WHERE NOT EXISTS (
    SELECT 1 FROM rol WHERE rol.nombre = roles.nombre
);
