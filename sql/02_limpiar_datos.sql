-- Vacía los datos de demostración sin eliminar la base ni sus tablas.
-- ADVERTENCIA: elimina todos los equipos, encuentros y resultados existentes.

USE resultados_futbol;

TRUNCATE TABLE resultados;
TRUNCATE TABLE encuentros;
TRUNCATE TABLE equipos;
