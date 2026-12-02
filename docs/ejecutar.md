# Ejecutar PathMind en Windows
## Requisitos (una sola vez, PowerShell como administrador)
```powershell
winget install EclipseAdoptium.Temurin.21.JDK
winget install PostgreSQL.PostgreSQL.16
```
El instalador de PostgreSQL pide o define la clave del usuario `postgres`: anótala.
Cierra y vuelve a abrir PowerShell.

## Crear la base (una sola vez), desde la carpeta del proyecto
```powershell
& "C:\Program Files\PostgreSQL\16\bin\psql.exe" -U postgres -h localhost -f database\crear_base.sql
```

## Arrancar
```powershell
cd backend
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=demo"
```
La primera vez descarga las librerías y tarda unos minutos. Cuando aparezca `Started PathMindApplication`, abre http://localhost:8080. Para detener: Ctrl + C.

## Cuentas de prueba (solo perfil demo)
| Rol | Correo | Contraseña |
|---|---|---|
| Administrador | admin@pathmind.test | Admin2026* |
| Orientador | orientador@pathmind.test | Orienta2026* |
| Estudiante | estudiante@pathmind.test | Estudia2026* |

Enlaces de consentimiento y recuperación: http://localhost:8080/demo/buzon (el buzón se vacía al reiniciar).

## Pruebas
```powershell
.\mvnw.cmd test
```
Usan H2 en memoria: no necesitan PostgreSQL. Cobertura: `target\site\jacoco\index.html`.

Solo una clase: `.\mvnw.cmd test "-Dtest=AccountPolicyTest"`

## Mostrar una prueba que falla (para la evidencia)
En `AccountPolicy.java` cambia `< ADULT_AGE` por `<= ADULT_AGE`, ejecuta `.\mvnw.cmd test "-Dtest=AccountPolicyTest"`, toma la captura y **deshaz el cambio**.

## Fuera del perfil demo
Se requieren las variables DB_URL, DB_USER, DB_PASSWORD, JWT_SECRET (mínimo 32 caracteres), AES_KEY (32 bytes en Base64) y BASE_URL, además de HTTPS y un servicio de correo (aún no implementado).
