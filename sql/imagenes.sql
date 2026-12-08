-- =====================================================================
--  RADIATION GROUP - Imágenes de productos y foto de perfil
--  Autor: Kevin Ortega Solano
--  Ejecutar UNA sola vez sobre la BD "radiationgroup".
-- =====================================================================

USE radiationgroup;

-- URL de la imagen de cada item del catálogo (producto, servicio o curso)
ALTER TABLE item
    ADD COLUMN imagen VARCHAR(1024) NULL;

-- URL de la foto de perfil de cada usuario
ALTER TABLE usuario
    ADD COLUMN imagen VARCHAR(1024) NULL;
