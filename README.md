# TrabajoFinal
Sistema transaccional para gestión de trámites, certificados, cursos e inventario.

## Módulo Supervisor (Kevin Ortega)

| HU | Funcionalidad | Ruta |
|----|---------------|------|
| — | Resumen con indicadores (certificados, inventario crítico, cursos por vencer) | `/supervisor/inicio` |
| HU-011 | Revisión de certificados: ver valores técnicos, aprobar / rechazar con comentario, auditoría | `/supervisor/revision` |
| HU-017 | Reporte de inventario con filtros (categoría, ubicación, nivel, fechas) y exportación PDF / Excel | `/supervisor/inventario` |
| — | Consulta de cursos y vencimientos (solo lectura) | `/supervisor/cursos` |

**Base de datos:** ejecutar `sql/supervisor.sql` una sola vez, después del script base.
Usuario de prueba: `supervisor@test.com` / `12345`.
