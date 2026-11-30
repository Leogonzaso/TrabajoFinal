-- Ejecutar una vez en la base del proyecto, después de crear curso y usuario.
ALTER TABLE curso
    ADD CONSTRAINT uk_curso_empresa UNIQUE (id_curso, id_empresa);

CREATE TABLE clase_curso (
    id_clase INT AUTO_INCREMENT PRIMARY KEY,
    id_curso INT NOT NULL,
    id_empresa INT NOT NULL,
    fecha_hora DATETIME NOT NULL,
    cupos INT NOT NULL,
    CONSTRAINT uk_clase_horario UNIQUE (id_curso, fecha_hora),
    CONSTRAINT uk_clase_cupos UNIQUE (id_clase, id_curso, cupos),
    CONSTRAINT fk_clase_curso FOREIGN KEY (id_curso, id_empresa)
        REFERENCES curso (id_curso, id_empresa),
    CONSTRAINT chk_clase_cupos CHECK (cupos > 0)
);

CREATE TABLE reserva_clase (
    id_reserva INT AUTO_INCREMENT PRIMARY KEY,
    id_clase INT NOT NULL,
    id_curso INT NOT NULL,
    id_usuario INT NOT NULL,
    cupos_clase INT NOT NULL,
    numero_cupo INT NOT NULL,
    -- Las dos restricciones impiden repetir una reserva o asignar el mismo cupo.
    CONSTRAINT uk_reserva_usuario UNIQUE (id_clase, id_usuario),
    CONSTRAINT uk_reserva_cupo UNIQUE (id_clase, numero_cupo),
    CONSTRAINT fk_reserva_clase FOREIGN KEY (id_clase, id_curso, cupos_clase)
        REFERENCES clase_curso (id_clase, id_curso, cupos),
    CONSTRAINT fk_reserva_usuario FOREIGN KEY (id_usuario) REFERENCES usuario (id_usuario),
    CONSTRAINT chk_reserva_cupo CHECK (numero_cupo BETWEEN 1 AND cupos_clase)
);
