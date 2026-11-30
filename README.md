# ResultadosFutbol

Plataforma académica para registrar y consultar encuentros y resultados de fútbol mediante Spring Boot, MySQL, Eureka y Spring Cloud Gateway MVC.

## Arquitectura

| Aplicación | Puerto | Responsabilidad |
|---|---:|---|
| `eureka-server` | 8761 | Registro y descubrimiento de aplicaciones |
| `equipos-service` | 8081 | Registrar y consultar equipos |
| `encuentros-service` | 8082 | Crear y consultar encuentros; valida los equipos con `equipos-service` |
| `resultados-service` | 8083 | Registrar y consultar marcadores; valida y finaliza encuentros con `encuentros-service` |
| `api-gateway` | 8080 | Entrada para la interfaz y las APIs; enruta con `lb://` a través de Eureka |
| MySQL | 3306 | Base de datos local `resultados_futbol` |

Flujo de ejemplo: Postman o navegador → Gateway → servicio de dominio → MySQL. Al crear un encuentro, `encuentros-service` consulta a `equipos-service`. Al guardar un marcador, `resultados-service` consulta y actualiza `encuentros-service`. Cada aplicación funcional se registra en Eureka; Eureka Server es un proceso independiente.

La interfaz web está servida por el Gateway en `http://localhost:8080`. Sus formularios usan las APIs; no dependen de datos simulados. No se consulta una fuente deportiva en vivo.

## Requisitos

- Java JDK 21.
- MySQL Server 8.x o compatible y MySQL Workbench.
- Postman.
- Conexión a Internet la primera vez que Maven Wrapper descargue Maven y las dependencias.

El repositorio incluye Maven Wrapper. El wrapper descarga Maven 3.10.2 si todavía no está instalado.

## 1. Crear la base de datos

En MySQL Workbench abre y ejecuta el archivo `sql/01_resultados_futbol.sql`. Crea la base `resultados_futbol` y las tablas `equipos`, `encuentros` y `resultados`. No inserta datos de ejemplo; registra equipos desde la interfaz o Postman.

## 2. Configurar credenciales

Los servicios usan `root` por defecto y leen la contraseña desde `MYSQL_PASSWORD`. Si MySQL realmente no tiene contraseña, deja la variable sin definir. Si Workbench tiene una contraseña guardada para esa conexión, establece esa clave en cada terminal antes de iniciar los servicios:

- `equipos-service/src/main/resources/application.properties`
- `encuentros-service/src/main/resources/application.properties`
- `resultados-service/src/main/resources/application.properties`

```powershell
$env:MYSQL_PASSWORD = "TU_CLAVE_LOCAL"
```

No compartas ni guardes la clave real en el repositorio. La URL local habilita `allowPublicKeyRetrieval` para que Connector/J pueda autenticar cuentas locales con `caching_sha2_password` cuando SSL no está activo. Usa esa configuración solo para la conexión de desarrollo a `localhost`. La variable opcional `MYSQL_URL` permite cambiar la dirección de MySQL y `EUREKA_URL` la dirección de Eureka.

## 3. Iniciar las aplicaciones

Abre cinco terminales en la raíz del repositorio. En las terminales de `equipos-service`, `encuentros-service` y `resultados-service`, establece `MYSQL_PASSWORD` si la conexión requiere clave. Ejecuta los procesos en este orden y deja cada terminal abierta:

```powershell
.\mvnw.cmd -pl eureka-server spring-boot:run
```

```powershell
.\mvnw.cmd -pl equipos-service spring-boot:run
```

```powershell
.\mvnw.cmd -pl encuentros-service spring-boot:run
```

```powershell
.\mvnw.cmd -pl resultados-service spring-boot:run
```

```powershell
.\mvnw.cmd -pl api-gateway spring-boot:run
```

Comprueba Eureka en `http://localhost:8761`. Deben aparecer `EQUIPOS-SERVICE`, `ENCUENTROS-SERVICE`, `RESULTADOS-SERVICE` y `API-GATEWAY`. Abre la plataforma en `http://localhost:8080`.

También puedes abrir `iniciar-proyecto.bat` para ver el orden y los comandos.

## 4. Endpoints

Usa preferentemente las rutas del Gateway:

| Método | URL | Uso |
|---|---|---|
| `GET` | `http://localhost:8080/api/equipos` | Listar equipos |
| `POST` | `http://localhost:8080/api/equipos` | Crear un equipo |
| `GET` | `http://localhost:8080/api/equipos/{id}` | Consultar un equipo |
| `GET` | `http://localhost:8080/api/encuentros` | Listar encuentros |
| `GET` | `http://localhost:8080/api/encuentros?fecha=2026-12-01` | Filtrar por fecha |
| `GET` | `http://localhost:8080/api/encuentros?estado=PROGRAMADO` | Filtrar por estado |
| `POST` | `http://localhost:8080/api/encuentros` | Crear un encuentro |
| `GET` | `http://localhost:8080/api/resultados` | Listar marcadores |
| `GET` | `http://localhost:8080/api/resultados/{encuentroId}` | Consultar marcador por encuentro |
| `PUT` | `http://localhost:8080/api/resultados/{encuentroId}` | Registrar o actualizar el marcador |

### Crear un equipo

```json
{
  "nombre": "Equipo Demo Local",
  "pais": "Perú"
}
```

La respuesta esperada es `201 Created` con el equipo y su identificador.

### Crear un encuentro

Los dos identificadores deben corresponder a equipos existentes. La fecha usa formato ISO local:

```json
{
  "fechaHora": "2026-12-01T18:30:00",
  "equipoLocalId": 1,
  "equipoVisitanteId": 2
}
```

La respuesta esperada es `201 Created`. Un equipo no puede jugar contra sí mismo.

### Guardar un marcador

Envía `PUT /api/resultados/{encuentroId}`:

```json
{
  "golesLocal": 2,
  "golesVisitante": 1
}
```

La respuesta esperada es `200 OK`. Los goles deben ser enteros no negativos. El encuentro debe existir. Si se corrige un marcador, repetir el `PUT` lo actualiza.

Las rutas directas de los servicios también están disponibles para revisión local: equipos en `8081`, encuentros en `8082` y resultados en `8083`.

## 5. Postman

Importa `postman/ResultadosFutbol.postman_collection.json`. La colección crea dos equipos, programa un encuentro con esos identificadores, guarda un marcador y permite consultar los recursos por Gateway. Las pruebas de colección validan los códigos HTTP de creación y registro.

## 6. Verificar persistencia en MySQL

Después de registrar datos desde Postman o la interfaz, ejecuta en Workbench:

```sql
USE resultados_futbol;
SELECT * FROM equipos ORDER BY id;
SELECT * FROM encuentros ORDER BY fecha_hora;
SELECT * FROM resultados ORDER BY actualizado_en DESC;
```

## 7. Solución de errores frecuentes

- **Unknown database:** ejecuta `sql/01_resultados_futbol.sql` en Workbench.
- **Access denied:** revisa `MYSQL_USER` y `MYSQL_PASSWORD` en la terminal del servicio que falla.
- **No aparece un servicio en Eureka:** comprueba que Eureka Server esté activo primero y revisa `EUREKA_URL`.
- **Gateway devuelve 503:** confirma que el servicio de destino esté iniciado y registrado en Eureka.
- **No se puede crear un encuentro:** los equipos local y visitante deben existir y tener identificadores distintos.
- **No se puede guardar el marcador:** el encuentro debe existir y el servicio de encuentros debe estar disponible.
- **El puerto está ocupado:** cierra el proceso que ya usa 8761, 8080, 8081, 8082 o 8083.
- **Maven Wrapper falla al descargar:** revisa la conexión y vuelve a ejecutar el comando desde la raíz.

## Evidencias para la exposición

1. Workbench con la base y sus tres tablas.
2. Eureka mostrando los cuatro servicios registrados.
3. Postman creando equipos y un encuentro por el Gateway.
4. Postman guardando y consultando el marcador.
5. Workbench mostrando la persistencia de los datos.
6. Interfaz web mostrando los datos consultados desde las APIs.

## Alcance académico

Esta primera versión permite registrar equipos, encuentros y marcadores y consultar los datos guardados. Los estados disponibles son `PROGRAMADO`, `EN_JUEGO` y `FINALIZADO`; el sistema marca un encuentro como finalizado cuando se guarda su resultado. No incluye API deportiva externa, alineaciones ni estadísticas en vivo.
