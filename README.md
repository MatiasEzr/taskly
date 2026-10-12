# Taskly

Monorepo de la API de tareas y su interfaz web.

```text
taskly/
├── backend/                 # Java 21, Spring Boot, Maven
├── frontend/                # React, Vite
├── .github/workflows/ci.yml  # Pruebas y compilación; sin despliegues
├── docs/MIGRATION.md
├── .gitignore
└── README.md
```

## Requisitos

- Java 21. El `pom.xml` fija Spring Boot 3.2.5.
- Node.js 24 LTS y npm. Usar el lockfile existente con `npm ci`.
- Para ejecutar la aplicación: PostgreSQL y las variables de configuración descritas abajo.
- Maven se descarga mediante el wrapper incluido en `backend/`.

## Desarrollo local

```bash
git clone https://github.com/MatiasEzr/taskly.git
cd taskly
```

### Backend

```bash
cd backend
sh ./mvnw spring-boot:run
```

En Windows, desde `backend/`, usar `.\mvnw.cmd spring-boot:run`.

La configuración existente escucha en `https://localhost:8443` y requiere `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, `SSL_KEY_STORE_PASSWORD`, `GOOGLE_CLIENT_ID`, `GOOGLE_CLIENT_SECRET` y `JWT_SECRET`. El certificado local `src/main/resources/taskly-local.p12` debe obtenerse o generarse localmente; está excluido de Git. `application-local.properties` también está excluido. No introducir secretos en archivos versionados.

El backend conserva su configuración original de inicialización de datos; elegir una base local de desarrollo al ejecutarlo. La migración no cambia ese comportamiento.

### Frontend

En otra terminal, desde la raíz:

```bash
cd frontend
npm ci
npm run dev
```

Abrir `http://localhost:5173`. `frontend/src/api.js` conserva la URL original `https://localhost:8443`; el certificado local debe ser confiable para el navegador. No se modificaron las rutas de la API ni la lógica de autenticación.

## Validación

Desde `backend/`:

```bash
sh ./mvnw --batch-mode -Dspring.config.additional-location=classpath:application-test.properties verify
```

En Windows:

```powershell
.\mvnw.cmd --batch-mode "-Dspring.config.additional-location=classpath:application-test.properties" verify
```

El test original activa `local`. El comando carga explícitamente el archivo de pruebas ya existente, con H2 en memoria, HTTPS desactivado y valores simulados de OAuth/JWT, para que las pruebas no necesiten la configuración privada local. No modifica el test ni los recursos.

Desde `frontend/`:

```bash
npm ci
npm run build
npm run lint
```

La CI ejecuta estos mismos comandos en jobs independientes. Los resultados y las limitaciones de la migración están en [docs/MIGRATION.md](docs/MIGRATION.md).

## Historial y licencia

Se conservaron los historiales completos de `MatiasEzr/taskly-api` y `MatiasEzr/taskly-frontend`, sin squash ni reescritura. Las ramas `source/backend/main` y `source/frontend/main` mantienen las referencias originales. La etiqueta anotada del backend está en `backend/v1.0`, con su objeto original.

La licencia original del backend está en [backend/LICENSE](backend/LICENSE). El frontend no incluía un archivo de licencia independiente.
