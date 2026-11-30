# Guía de ejecución y trabajo en 3 laptops — ResultadosFutbol

## Propósito y modo de colaboración

La forma más sencilla de compartir el mismo proyecto y los mismos datos es elegir **una laptop anfitriona**. Esa laptop ejecuta MySQL y las cinco aplicaciones. Las otras dos laptops se conectan como clientes por la misma red Wi‑Fi/LAN usando el navegador o Postman. No necesitan ejecutar Maven ni tener MySQL.

En esta modalidad, toda la información se guarda en la base de la laptop anfitriona. Las demás laptops ven y modifican esos mismos datos al usar el Gateway de esa laptop.

Si el profesor pide repartir los microservicios entre laptops distintas, no uses este procedimiento sin cambios: habrá que configurar Eureka, MySQL, direcciones de red y firewall para cada servicio.

## Componentes y puertos

| Componente | Puerto | Se ejecuta en |
|---|---:|---|
| MySQL `resultados_futbol` | 3306 | Laptop anfitriona |
| Eureka Server | 8761 | Laptop anfitriona |
| `equipos-service` | 8081 | Laptop anfitriona |
| `encuentros-service` | 8082 | Laptop anfitriona |
| `resultados-service` | 8084 | Laptop anfitriona |
| API Gateway e interfaz web | 8080 | Laptop anfitriona |

El puerto 8083 estaba ocupado en la laptop anfitriona; por eso `resultados-service` usa 8084. Eureka y el Gateway resuelven el servicio por su nombre registrado, así que no hay que cambiar otra ruta.

## 1. Preparar la base de datos

1. Inicia el servicio MySQL en la laptop anfitriona y abre MySQL Workbench.
2. Ejecuta `sql/01_resultados_futbol.sql` para crear la base y las tablas.
3. Si la práctica exige iniciar con datos vacíos, ejecuta **una sola vez** `sql/02_limpiar_datos.sql` antes de llenar la base con Postman.

El script de limpieza conserva la base y las tablas; elimina filas de `resultados`, `encuentros` y `equipos`, y reinicia sus contadores. No lo ejecutes si necesitas conservar datos. Para repetir la colección de Postman desde cero, limpia primero o usa nombres de equipo nuevos.

### Credenciales

Los servicios usan el usuario `root` por defecto. La contraseña se obtiene de la variable local `MYSQL_PASSWORD`; no está guardada en el repositorio. En cada terminal de PowerShell donde ejecutes `equipos-service`, `encuentros-service` o `resultados-service`, establece la clave que configuraste para MySQL:

```powershell
$env:MYSQL_PASSWORD = 'TU_CLAVE_LOCAL'
```

Reemplaza el texto de ejemplo por la clave real. No compartas capturas donde aparezca el valor.

## 2. Iniciar las cinco aplicaciones

En la laptop anfitriona, abre cinco terminales de PowerShell en la raíz del repositorio:

```powershell
cd C:\Users\user\Documents\GitHub\EncuentroDeFutbol
```

Ejecuta un comando por terminal, en este orden, y deja las cinco abiertas:

1. Eureka Server:

   ```powershell
   .\mvnw.cmd -pl eureka-server spring-boot:run
   ```

2. Equipos (establece `MYSQL_PASSWORD` primero en esa terminal):

   ```powershell
   .\mvnw.cmd -pl equipos-service spring-boot:run
   ```

3. Encuentros (establece `MYSQL_PASSWORD` primero en esa terminal):

   ```powershell
   .\mvnw.cmd -pl encuentros-service spring-boot:run
   ```

4. Resultados (establece `MYSQL_PASSWORD` primero en esa terminal):

   ```powershell
   .\mvnw.cmd -pl resultados-service spring-boot:run
   ```

5. Gateway:

   ```powershell
   .\mvnw.cmd -pl api-gateway spring-boot:run
   ```

El arranque exitoso se indica con `Started ...Application`. En [http://localhost:8761](http://localhost:8761), la laptop anfitriona debe mostrar cuatro clientes registrados: `EQUIPOS-SERVICE`, `ENCUENTROS-SERVICE`, `RESULTADOS-SERVICE` y `API-GATEWAY`.

## 3. Conectar las otras dos laptops

1. Conecta las tres laptops a la misma red Wi‑Fi/LAN.
2. En la laptop anfitriona, ejecuta `ipconfig` y anota la dirección IPv4 del adaptador Wi‑Fi/Ethernet, por ejemplo `192.168.1.25`.
3. En la laptop anfitriona, permite conexiones entrantes de **TCP 8080** en el perfil de red privada de Windows Firewall. No es necesario abrir MySQL 3306 a las otras laptops.
4. Desde las laptops de los compañeros, abre:

   ```text
   http://IPV4-DE-LA-ANFITRIONA:8080/
   ```

   Ejemplo de formato: `http://192.168.1.25:8080/`.

5. En Postman, importa `postman/ResultadosFutbol.postman_collection.json` y cambia la variable de colección `baseUrl` de `http://localhost:8080` a `http://IPV4-DE-LA-ANFITRIONA:8080`.

Los compañeros trabajan contra la misma base mientras la laptop anfitriona, MySQL y las cinco aplicaciones sigan encendidos y conectados a la red. Si el anfitrión cambia de Wi‑Fi o su IPv4 cambia, actualicen `baseUrl` y la URL del navegador.

## 4. Flujo de carga en Postman

Envía las solicitudes de la colección en orden. Los scripts de Postman guardan automáticamente los identificadores devueltos:

1. `POST /api/equipos` — crea el equipo local.
2. `POST /api/equipos` — crea el equipo visitante.
3. `GET /api/equipos` — comprueba ambos equipos.
4. `POST /api/encuentros` — programa el encuentro con los IDs guardados.
5. `GET /api/encuentros` — comprueba el encuentro.
6. `PUT /api/resultados/{encuentroId}` — registra el marcador.
7. `GET /api/resultados` — consulta el resultado.

El encuentro valida los equipos mediante `equipos-service`. El resultado valida y finaliza el encuentro mediante `encuentros-service`. Si se repiten las solicitudes de creación con los mismos nombres, puede aparecer `409 Conflict`; limpia los datos o usa nombres únicos.

La colección tiene pruebas de estado HTTP para las operaciones principales. La página web puede consultarse en `http://localhost:8080/` desde el anfitrión o por su IPv4 desde los compañeros.

## 5. Verificación en MySQL Workbench

En Workbench, ejecuta:

```sql
USE resultados_futbol;
SELECT * FROM equipos ORDER BY id;
SELECT * FROM encuentros ORDER BY fecha_hora;
SELECT * FROM resultados ORDER BY actualizado_en DESC;
```

La página no incluye encuentros ficticios. Las filas aparecen al registrarlas desde Postman o los formularios.

## 6. Detener servicios para las prácticas

### Detener solo una aplicación

En la terminal correspondiente, pulsa `Ctrl+C`. No cierres las otras terminales. Si se detiene un microservicio, Eureka dejará de verlo después de la actualización/expiración del registro; las solicitudes que necesiten ese servicio pueden responder `503 Service Unavailable`.

### Detener todas las aplicaciones

Pulsa `Ctrl+C` en cada terminal, preferiblemente en este orden:

1. API Gateway
2. `resultados-service`
3. `encuentros-service`
4. `equipos-service`
5. Eureka Server

Si Eureka Server permanece encendido mientras se detienen los clientes, su tablero puede seguir mostrando registros brevemente hasta que expiren. Si se detiene Eureka Server, `http://localhost:8761` deja de responder; no muestra una lista vacía.

### Detener MySQL y desconectar Workbench

Workbench es un cliente, no el servidor. Cerrar o desconectar Workbench **no detiene MySQL**. Primero detén las aplicaciones; luego, si la práctica lo pide, abre `services.msc`, localiza el servicio MySQL (en la laptop anfitriona aparece como `MySQL267`) y selecciona **Stop/Detener**. Para volver a trabajar, inicia el servicio MySQL, abre Workbench si lo necesitas y levanta de nuevo las cinco aplicaciones.

## 7. Qué significa “inactivo” en Eureka/Gateway

- Si un microservicio está detenido pero Eureka sigue activo, el registro puede desaparecer luego del tiempo de expiración. Si no hay instancia disponible, Gateway puede devolver 503.
- Si solo Gateway está detenido, Eureka puede continuar mostrando los microservicios; la URL 8080 no estará disponible.
- Si todos los procesos Java están detenidos y Eureka sigue arriba, espera a que expire el registro de cada cliente para ver la lista vacía.
- Si se detiene Eureka Server, el tablero de Eureka no carga. Esto es distinto de una lista vacía.
- La pantalla principal de Gateway es la web de ResultadosFutbol; el listado de instancias se revisa en Eureka, puerto 8761.

## 8. Problemas frecuentes

- **`Public Key Retrieval is not allowed`:** las URLs JDBC locales incluyen `allowPublicKeyRetrieval=true` para la autenticación local `caching_sha2_password`. Revisa que ejecutas con la configuración actual y que `MYSQL_PASSWORD` corresponde a MySQL.
- **`Access denied for user root`:** la contraseña configurada en `MYSQL_PASSWORD` no coincide con la de MySQL, o la variable no fue definida en esa terminal.
- **`Port 8083 was already in use`:** `resultados-service` usa 8084 en este proyecto.
- **Gateway 503:** comprueba Eureka y que el servicio de destino esté registrado.
- **La URL funciona en la laptop anfitriona pero no en compañeros:** confirma misma red, IPv4 actual y regla de firewall privada para TCP 8080.
- **Página en texto sin estilos:** usa `http://IPV4-DE-LA-ANFITRIONA:8080/`, no abras `index.html` como archivo local.

## 9. Alcance de esta guía para tres laptops

Esta guía cubre un host central y dos laptops cliente. No divide los procesos entre laptops. Para mover microservicios a hosts distintos hay que cambiar `EUREKA_URL`, registrar direcciones alcanzables, cambiar URLs de comunicación entre servicios y ajustar firewall/credenciales de MySQL. No abras el puerto 3306 a la red para esta modalidad centralizada.
