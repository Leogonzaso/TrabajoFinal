USE radiationgroup;

ALTER TABLE cotizacion
    ADD COLUMN id_item INT NULL,
    ADD COLUMN precio_unitario DECIMAL(12,2) NULL,
    ADD COLUMN estado VARCHAR(20) NOT NULL DEFAULT 'ENVIADA',
    ADD CONSTRAINT fk_cotizacion_item
        FOREIGN KEY(id_item) REFERENCES item(id_item);

INSERT INTO item (codigo, nombre, descripcion, tipo_item, precio, estado, categoria)
VALUES
('S002', 'Certificación de equipo de rayos X', 'Medición y certificado de buen funcionamiento', 'SERVICIO', 180000, 'ACTIVO', 'Certificación'),
('S003', 'Capacitación en protección radiológica', 'Curso presencial por grupo', 'SERVICIO', 95000, 'ACTIVO', 'Capacitación');