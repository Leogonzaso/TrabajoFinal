# TrabajoFinal
Sistema transaccional para gestión de trámites, certificados, cursos e inventario.

## Cursos y reservas

Ejecute `sql/clases.sql` una vez sobre la base del proyecto, después de instalar
el esquema base. El script agrega las tablas de agenda y reservas, y utiliza las
columnas `activo` y `apellidos` ya presentes en `usuario`.

- En `/admin/cursos` se administran los cursos.
- En `/admin/clases` se agendan las clases por curso, con fecha, hora y cupos.
- En `/cliente/reservas` cada cliente puede reservar o liberar su cupo en las
  próximas clases de su empresa.

## Módulo Supervisor (Kevin Ortega)

| HU | Funcionalidad | Ruta |
|----|---------------|------|
| — | Resumen con indicadores (certificados, inventario crítico, cursos por vencer) | `/supervisor/inicio` |
| HU-011 | Revisión de certificados: ver valores técnicos, aprobar / rechazar con comentario, auditoría | `/supervisor/revision` |
| HU-017 | Reporte de inventario con filtros (categoría, ubicación, nivel, fechas) y exportación PDF / Excel | `/supervisor/inventario` |
| — | Consulta de cursos y vencimientos (solo lectura) | `/supervisor/cursos` |

**Base de datos:** ejecutar `sql/supervisor.sql` una sola vez, después del script base.
Usuario de prueba: `supervisor@test.com` / `12345`.
