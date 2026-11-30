@echo off
echo ResultadosFutbol - Iniciar cada aplicacion en una terminal independiente.
echo Ejecuta desde la raiz del repositorio y deja cada terminal abierta.
echo.
echo Terminal 1: .\mvnw.cmd -pl eureka-server spring-boot:run
echo Terminal 2: .\mvnw.cmd -pl equipos-service spring-boot:run
echo Terminal 3: .\mvnw.cmd -pl encuentros-service spring-boot:run
echo Terminal 4: .\mvnw.cmd -pl resultados-service spring-boot:run
echo Terminal 5: .\mvnw.cmd -pl api-gateway spring-boot:run
echo.
echo Eureka: http://localhost:8761
echo Plataforma: http://localhost:8080
pause
