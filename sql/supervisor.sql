-- =====================================================================
--  RADIATION GROUP - Script del módulo SUPERVISOR (Avance 2)
--  Autor: Kevin Ortega Solano
--  HU-011 Aprobación de certificados de buen funcionamiento
--  HU-017 Reportes de inventario
--  + Consulta de cursos y vencimientos (solo lectura)
--
--  Ejecutar UNA sola vez sobre la BD "radiationgroup", DESPUÉS del
--  script base de Leo (rol, empresa, usuario, certificado, item,
--  producto, mov_inventario, curso, participante_curso).
-- =====================================================================

SET SQL_SAFE_UPDATES = 0;

-- ---------------------------------------------------------------------
-- 1. MEDICION  (valores técnicos del equipo de rayos X - HU-009)
--    Propuesta para que el módulo Técnico la use. Si el compañero ya
--    tiene su propia tabla, se ajusta el FK de certificado.id_medicion.
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS medicion(
    id_medicion INT AUTO_INCREMENT PRIMARY KEY,
    id_empresa INT NOT NULL,
    id_tecnico INT,
    equipo_descripcion VARCHAR(150) NOT NULL,
    numero_serie VARCHAR(80),
    kvp DECIMAL(8,2) NOT NULL,
    ma DECIMAL(8,2) NOT NULL,
    tiempo_exposicion DECIMAL(8,3) NOT NULL,
    dosis DECIMAL(10,4) NOT NULL,
    fecha_medicion DATETIME NOT NULL,
    observaciones VARCHAR(300),

    FOREIGN KEY(id_empresa) REFERENCES empresa(id_empresa),
    FOREIGN KEY(id_tecnico) REFERENCES usuario(id_usuario)
);

-- ---------------------------------------------------------------------
-- 2. CERTIFICADO: estado del flujo de aprobación + medición asociada
-- ---------------------------------------------------------------------
ALTER TABLE certificado
    ADD COLUMN estado VARCHAR(20) NOT NULL DEFAULT 'PENDIENTE',
    ADD COLUMN id_medicion INT NULL,
    ADD CONSTRAINT fk_certificado_medicion
        FOREIGN KEY(id_medicion) REFERENCES medicion(id_medicion);

-- ---------------------------------------------------------------------
-- 3. APROBACION_CERTIFICADO: comentario del supervisor
-- ---------------------------------------------------------------------
ALTER TABLE aprobacion_certificado
    ADD COLUMN comentario VARCHAR(500);

-- ---------------------------------------------------------------------
-- 4. HISTORIAL_CERTIFICADO (auditoría - viene del diagrama ER)
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS historial_certificado(
    id_historial_certificado INT AUTO_INCREMENT PRIMARY KEY,
    id_certificado INT NOT NULL,
    estado_anterior VARCHAR(50),
    estado_nuevo VARCHAR(50),
    fecha_cambio DATETIME,
    usuario_responsable VARCHAR(100),

    FOREIGN KEY(id_certificado) REFERENCES certificado(id_certificado)
);

-- ---------------------------------------------------------------------
-- 5. INVENTARIO: categoría y ubicación para los filtros del reporte
-- ---------------------------------------------------------------------
ALTER TABLE item
    ADD COLUMN categoria VARCHAR(50);

ALTER TABLE producto
    ADD COLUMN ubicacion VARCHAR(100);

-- =====================================================================
--  DATOS DE PRUEBA
-- =====================================================================

-- Mediciones
INSERT INTO medicion
(id_empresa, id_tecnico, equipo_descripcion, numero_serie, kvp, ma,
 tiempo_exposicion, dosis, fecha_medicion, observaciones)
VALUES
(1, 2, 'Rayos X convencional Siemens Multix', 'SMX-44821', 80.00, 200.00, 0.100, 0.0350, NOW() - INTERVAL 6 DAY, 'Valores dentro de rango'),
(1, 2, 'Mamógrafo GE Senographe',             'GES-11902', 28.00, 100.00, 1.200, 0.0210, NOW() - INTERVAL 4 DAY, 'Calibración reciente'),
(2, 2, 'Equipo dental Planmeca ProX',         'PLX-77310', 70.00,   8.00, 0.320, 0.0040, NOW() - INTERVAL 3 DAY, NULL),
(2, 2, 'Tomógrafo Philips Ingenuity',         'PHI-90021',120.00, 300.00, 1.000, 0.4800, NOW() - INTERVAL 2 DAY, 'Dosis cercana al límite'),
(1, 2, 'Fluoroscopio Shimadzu',               'SHM-30455',110.00, 450.00, 2.000, 0.9200, NOW() - INTERVAL 1 DAY, 'Revisar blindaje');

-- El certificado CERT-001 del script base se liga a la primera medición
UPDATE certificado SET id_medicion = 1 WHERE codigo_certificado = 'CERT-001';

-- Certificados nuevos en distintos estados
INSERT INTO certificado
(id_empresa, codigo_certificado, tipo_certificado, fecha_emision,
 fecha_vencimiento, archivo_pdf, estado, id_medicion)
VALUES
(1, 'CERT-002', 'Buen Funcionamiento', CURDATE(), DATE_ADD(CURDATE(), INTERVAL 1 YEAR), 'certificado002.pdf', 'PENDIENTE', 2),
(2, 'CERT-003', 'Buen Funcionamiento', CURDATE(), DATE_ADD(CURDATE(), INTERVAL 1 YEAR), 'certificado003.pdf', 'PENDIENTE', 3),
(2, 'CERT-004', 'Buen Funcionamiento', CURDATE(), DATE_ADD(CURDATE(), INTERVAL 1 YEAR), 'certificado004.pdf', 'PENDIENTE', 4),
(1, 'CERT-005', 'Buen Funcionamiento', CURDATE() - INTERVAL 20 DAY, DATE_ADD(CURDATE(), INTERVAL 345 DAY), 'certificado005.pdf', 'APROBADO', 1),
(1, 'CERT-006', 'Buen Funcionamiento', CURDATE() - INTERVAL 15 DAY, DATE_ADD(CURDATE(), INTERVAL 350 DAY), 'certificado006.pdf', 'RECHAZADO', 5);

-- Auditoría de los dos certificados ya revisados (usuario 3 = supervisor)
INSERT INTO aprobacion_certificado (id_certificado, id_usuario, estado, fecha_aprobacion, comentario)
SELECT id_certificado, 3, 'APROBADO', NOW() - INTERVAL 19 DAY, 'Valores conformes a normativa'
FROM certificado WHERE codigo_certificado = 'CERT-005';

INSERT INTO aprobacion_certificado (id_certificado, id_usuario, estado, fecha_aprobacion, comentario)
SELECT id_certificado, 3, 'RECHAZADO', NOW() - INTERVAL 14 DAY, 'Dosis fuera de rango, repetir medición'
FROM certificado WHERE codigo_certificado = 'CERT-006';

INSERT INTO historial_certificado (id_certificado, estado_anterior, estado_nuevo, fecha_cambio, usuario_responsable)
SELECT id_certificado, 'PENDIENTE', 'APROBADO', NOW() - INTERVAL 19 DAY, 'supervisor@test.com'
FROM certificado WHERE codigo_certificado = 'CERT-005';

INSERT INTO historial_certificado (id_certificado, estado_anterior, estado_nuevo, fecha_cambio, usuario_responsable)
SELECT id_certificado, 'PENDIENTE', 'RECHAZADO', NOW() - INTERVAL 14 DAY, 'supervisor@test.com'
FROM certificado WHERE codigo_certificado = 'CERT-006';

-- Inventario: categorías de los items existentes
UPDATE item SET categoria = 'Dosimetría'   WHERE codigo = 'P001';
UPDATE item SET categoria = 'Servicios'    WHERE codigo = 'S001';
UPDATE item SET categoria = 'Capacitación' WHERE codigo = 'C001';

-- Items nuevos (productos físicos)
INSERT INTO item (codigo, nombre, descripcion, tipo_item, precio, estado, categoria)
VALUES
('P002', 'Delantal plomado',        'Delantal de protección 0.5 mm Pb', 'PRODUCTO', 85000, 'ACTIVO', 'Protección'),
('P003', 'Collarín tiroideo',       'Protector de tiroides 0.5 mm Pb',  'PRODUCTO', 32000, 'ACTIVO', 'Protección'),
('P004', 'Lentes plomados',         'Lentes de protección radiológica', 'PRODUCTO', 64000, 'ACTIVO', 'Protección'),
('P005', 'Detector Geiger-Müller',  'Monitor de radiación portátil',    'PRODUCTO',240000, 'ACTIVO', 'Instrumentos'),
('P006', 'Cámara de ionización',    'Medidor de kerma en aire',         'PRODUCTO',520000, 'ACTIVO', 'Instrumentos'),
('P007', 'Dosímetro de anillo',     'Dosímetro de extremidades',        'PRODUCTO', 12000, 'ACTIVO', 'Dosimetría'),
('P008', 'Señalización trébol',     'Rótulo de zona controlada',        'PRODUCTO',  6500, 'ACTIVO', 'Señalización');

-- Productos (stock). Se insertan por código para no depender de ids.
-- Si el producto del item P001 ya existe (script base), solo se le pone ubicación.
UPDATE producto p JOIN item i ON i.id_item = p.id_item
SET p.ubicacion = 'Bodega central'
WHERE i.codigo = 'P001';

INSERT INTO producto (id_item, stock_actual, stock_minimo, fecha_actualizacion, ubicacion)
SELECT id_item, 25, 5, NOW(), 'Bodega central' FROM item
WHERE codigo = 'P001'
  AND NOT EXISTS (SELECT 1 FROM producto p WHERE p.id_item = item.id_item);

INSERT INTO producto (id_item, stock_actual, stock_minimo, fecha_actualizacion, ubicacion)
SELECT id_item, 3,  4, NOW() - INTERVAL 2 DAY,  'Bodega central'  FROM item WHERE codigo = 'P002';
INSERT INTO producto (id_item, stock_actual, stock_minimo, fecha_actualizacion, ubicacion)
SELECT id_item, 9,  5, NOW() - INTERVAL 5 DAY,  'Bodega central'  FROM item WHERE codigo = 'P003';
INSERT INTO producto (id_item, stock_actual, stock_minimo, fecha_actualizacion, ubicacion)
SELECT id_item, 18, 4, NOW() - INTERVAL 9 DAY,  'Sucursal Alajuela' FROM item WHERE codigo = 'P004';
INSERT INTO producto (id_item, stock_actual, stock_minimo, fecha_actualizacion, ubicacion)
SELECT id_item, 2,  2, NOW() - INTERVAL 1 DAY,  'Laboratorio'     FROM item WHERE codigo = 'P005';
INSERT INTO producto (id_item, stock_actual, stock_minimo, fecha_actualizacion, ubicacion)
SELECT id_item, 4,  1, NOW() - INTERVAL 20 DAY, 'Laboratorio'     FROM item WHERE codigo = 'P006';
INSERT INTO producto (id_item, stock_actual, stock_minimo, fecha_actualizacion, ubicacion)
SELECT id_item, 40, 10, NOW() - INTERVAL 3 DAY, 'Sucursal Alajuela' FROM item WHERE codigo = 'P007';
INSERT INTO producto (id_item, stock_actual, stock_minimo, fecha_actualizacion, ubicacion)
SELECT id_item, 0,  5, NOW() - INTERVAL 12 DAY, 'Bodega central'  FROM item WHERE codigo = 'P008';

-- Movimientos de inventario (para la rotación del reporte)
INSERT INTO mov_inventario (id_producto, tipo_movimiento, cantidad, fecha_movimiento, usuario_responsable)
SELECT p.id_producto, 'SALIDA', 6, NOW() - INTERVAL 10 DAY, 'tecnico@test.com'
FROM producto p JOIN item i ON i.id_item = p.id_item WHERE i.codigo = 'P001';
INSERT INTO mov_inventario (id_producto, tipo_movimiento, cantidad, fecha_movimiento, usuario_responsable)
SELECT p.id_producto, 'SALIDA', 4, NOW() - INTERVAL 6 DAY, 'tecnico@test.com'
FROM producto p JOIN item i ON i.id_item = p.id_item WHERE i.codigo = 'P002';
INSERT INTO mov_inventario (id_producto, tipo_movimiento, cantidad, fecha_movimiento, usuario_responsable)
SELECT p.id_producto, 'ENTRADA', 10, NOW() - INTERVAL 15 DAY, 'admin@test.com'
FROM producto p JOIN item i ON i.id_item = p.id_item WHERE i.codigo = 'P007';
INSERT INTO mov_inventario (id_producto, tipo_movimiento, cantidad, fecha_movimiento, usuario_responsable)
SELECT p.id_producto, 'SALIDA', 5, NOW() - INTERVAL 4 DAY, 'tecnico@test.com'
FROM producto p JOIN item i ON i.id_item = p.id_item WHERE i.codigo = 'P008';
INSERT INTO mov_inventario (id_producto, tipo_movimiento, cantidad, fecha_movimiento, usuario_responsable)
SELECT p.id_producto, 'SALIDA', 1, NOW() - INTERVAL 2 DAY, 'tecnico@test.com'
FROM producto p JOIN item i ON i.id_item = p.id_item WHERE i.codigo = 'P005';

-- Participantes extra para ver estados de vencimiento en "Cursos"
INSERT INTO participante_curso
(id_curso, nombre_participante, correo, fecha_emision, fecha_vencimiento, estado)
VALUES
(1, 'Ana Vargas',     'ana@test.com',    CURDATE() - INTERVAL 21 MONTH, CURDATE() + INTERVAL 3 MONTH, 'ACTIVO'),
(1, 'Luis Mora',      'luis@test.com',   CURDATE() - INTERVAL 26 MONTH, CURDATE() - INTERVAL 2 MONTH, 'ACTIVO'),
(2, 'Sofía Jiménez',  'sofia@test.com',  CURDATE() - INTERVAL 20 MONTH, CURDATE() + INTERVAL 4 MONTH, 'ACTIVO'),
(2, 'Diego Herrera',  'diego@test.com',  CURDATE() - INTERVAL 30 MONTH, CURDATE() - INTERVAL 6 MONTH, 'ACTIVO');

SET SQL_SAFE_UPDATES = 1;

ALTER TABLE usuario
ADD COLUMN intentos_fallidos INT DEFAULT 0;

ALTER TABLE usuario
ADD COLUMN bloqueo_hasta DATETIME NULL;

select * from medicion;


ALTER TABLE certificado
ADD COLUMN id_usuario_creador INT;

ALTER TABLE certificado
ADD CONSTRAINT fk_certificado_usuario
FOREIGN KEY (id_usuario_creador)
REFERENCES usuario(id_usuario);

ALTER TABLE certificado
ADD COLUMN fecha_creacion DATETIME DEFAULT CURRENT_TIMESTAMP;

SELECT *
FROM certificado
ORDER BY id_certificado DESC;


CREATE TABLE equipo(
    id_equipo INT AUTO_INCREMENT PRIMARY KEY,

    id_empresa INT NOT NULL,

    identificador VARCHAR(50) NOT NULL UNIQUE,

    fabricante VARCHAR(100) NOT NULL,

    modelo VARCHAR(100) NOT NULL,

    numero_serie VARCHAR(100) NOT NULL UNIQUE,

    ubicacion VARCHAR(150),

    estado VARCHAR(20) DEFAULT 'ACTIVO',

    FOREIGN KEY(id_empresa)
        REFERENCES empresa(id_empresa)
);

INSERT INTO equipo
(id_empresa, identificador, fabricante, modelo,
 numero_serie, ubicacion, estado)
VALUES
(1,'EQ-001','Siemens','Multix Fusion',
 'SMX-44821','Radiología 1','ACTIVO'),

(1,'EQ-002','GE','Senographe',
 'GES-11902','Mamografía','ACTIVO'),

(2,'EQ-003','Philips','Ingenuity CT',
 'PHI-90021','Tomografía','ACTIVO');
 
 ALTER TABLE medicion
ADD COLUMN id_equipo INT;

ALTER TABLE medicion
ADD CONSTRAINT fk_medicion_equipo
FOREIGN KEY (id_equipo)
REFERENCES equipo(id_equipo);

Select * from equipo;
