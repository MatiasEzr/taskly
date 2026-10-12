# Migración Taskly — 2026-10-12

## Estado final

**Migración publicada y verificada.** Repositorio: [MatiasEzr/taskly](https://github.com/MatiasEzr/taskly), privado, activo y con `main` como rama predeterminada.

El usuario ejecutó `Publicar-Taskly.ps1` desde Windows con GitHub CLI autenticado como `MatiasEzr`. La ejecución creó el repositorio privado, publicó las cuatro referencias y clonó el destino desde GitHub para repetir la verificación de archivos e historial. Posteriormente se habilitó el acceso del repositorio nuevo a la conexión GitHub de ChatGPT y se confirmó de forma independiente la privacidad, las referencias, los commits y los árboles publicados.

Commit de publicación verificado: `5b545f9953ea6da5fc5369a7af9e6a65d8bc0973`. Los 99 archivos publicados coincidían exactamente con el árbol local de ese commit, incluidos sus SHA y modos. Los 47 commits originales están presentes en el historial remoto. Este documento se actualiza en un commit posterior que conserva ese historial.

La [CI de GitHub Actions](https://github.com/MatiasEzr/taskly/actions/runs/38303335287) terminó en **SUCCESS** para ese commit:

| Job | Resultado |
| --- | --- |
| Backend / Maven verify | SUCCESS |
| Frontend / build and lint | SUCCESS |

El bloqueo de red de la terminal de ChatGPT se resolvió operativamente mediante la publicación desde Windows. No quedan pendientes la creación, el push, la privacidad, la integridad remota ni la primera CI.

## Orígenes revisados

| Repositorio privado | Rama | Commit de origen | Commits originales |
| --- | --- | --- | --- |
| `MatiasEzr/taskly-api` | `main` | `57caa48e619d5414f81bb458dc9fc5bae23f9006` | 40 |
| `MatiasEzr/taskly-frontend` | `main` | `4395b736ed0419bc27e5a893222b312f089390eb` | 7 |

No se encontraron otras ramas publicadas. El backend también tenía la etiqueta anotada `v1.0`, objeto `dbc58dafcc74d3ed5851bd53fde6b739c81df6b1`, apuntando a `167a3ef77a242d9d1a774d4efc5aa925a2ea223a`. Se conserva como `backend/v1.0`. Ninguno de los dos repositorios tenía workflows en su commit de origen.

Las referencias originales se consultaron nuevamente al terminar la integración y coincidían con las de la revisión inicial. No se hizo ninguna escritura sobre los repositorios originales.

## Método e integridad

Se recuperaron los objetos originales a través de la conexión GitHub: 185 blobs, 366 árboles únicos, 47 commits y una etiqueta anotada. Cada objeto local se comprobó contra su SHA original. Se conservaron los autores, committers, fechas, mensajes, relaciones de padres y la firma del commit inicial del backend. No se reconstruyó un historial nuevo con hashes diferentes.

Como `git subtree` no estaba instalado, se usó su equivalente con Git: dos merges sin squash de historiales independientes (`merge -s ours --allow-unrelated-histories --no-commit`), seguidos por `read-tree --prefix=backend/` o `frontend/` y el commit de integración. Los commits originales son ancestros de `main`.

Los árboles importados antes de adaptar documentación coincidían exactamente con:

- Backend: `b67d3b1e4e45d9267e1363bcef8703fbe03cf8e2`.
- Frontend: `fad1a1267cdcc2565f49505d9e29a58e15714ff8`.

Se conservaron referencias de respaldo `source/backend/main` y `source/frontend/main`. La lista exacta de los 47 commits está en [migration-manifest.json](migration-manifest.json).

Después de las adaptaciones, 65 archivos del backend y 25 del frontend conservaron sus blobs originales y todos conservaron sus modos de archivo. Solo cambió el contenido de `backend/README.md`, `backend/.gitignore` y `frontend/README.md`. Se añadieron el README y `.gitignore` de raíz, la CI y los documentos y script de verificación de la migración.

La comparación se puede repetir desde un clon completo:

```bash
python3 scripts/verify-migration.py
```

El script comprueba los commits alcanzables, los blobs y modos de archivo, las adaptaciones permitidas, la etiqueta original y `git fsck --full`.

## Adaptaciones

- README raíz con comandos desde `backend/` y `frontend/`, configuración necesaria y licencia original.
- Documentación interna con las rutas del monorepo. Se corrigieron el comando `git clone` duplicado, la versión de Spring Boot que no coincidía con `pom.xml` y la afirmación incorrecta de que el `application.properties` base no estaba versionado.
- `.gitignore` raíz para dependencias, builds, configuración privada y certificados locales. Se separó una línea mal formada del `.gitignore` del backend (`application.yamllogin.json`).
- CI en la raíz con Java 21, Node 24, cachés con rutas al monorepo y jobs independientes de Maven y frontend. No contiene despliegues.
- Cuatro renombres por mayúsculas: `Authscreen.jsx` → `AuthScreen.jsx`, `Deleteconfirm.jsx` → `DeleteConfirm.jsx`, `Taskcard.jsx` → `TaskCard.jsx` y `Taskmodal.jsx` → `TaskModal.jsx`. Los imports ya usaban esos nombres. El fallo existía en el origen y se manifestaba en Linux. Los contenidos de los cuatro archivos no cambiaron.

No se modificaron la lógica de negocio, dependencias, lockfile, configuración Vite, recursos Spring ni tests. Los archivos de IDE ya versionados en el origen se conservaron; las reglas de ignore no eliminan archivos existentes del historial.

## Validaciones ejecutadas

| Validación | Resultado |
| --- | --- |
| SHA de objetos originales | PASS, todos coinciden |
| Historial original alcanzable desde `main` | PASS, 40 + 7 commits |
| Archivos y modos frente a orígenes | PASS, con las adaptaciones documentadas |
| Etiqueta anotada original | PASS |
| `git fsck --full` | PASS |
| `npm ci --no-audit --no-fund` | PASS |
| `npm run build` | PASS después de los cuatro renombres |
| `npm run lint` | PASS: 0 errores, 1 advertencia previa |
| Maven `verify`, Java 21 | PASS: 1 prueba, 0 fallos, 0 errores, 0 omitidas; JAR construido |
| Gitleaks 8.30.1, todas las referencias y el historial | PASS: sin hallazgos |

La advertencia de lint corresponde a `react-hooks/exhaustive-deps` en `HolidaysPanel.jsx`: falta `loadHolidays` en las dependencias del efecto. Se conservó porque corregirla implicaría alterar React fuera de la adaptación de rutas.

Maven usó el `application-test.properties` existente mediante `-Dspring.config.additional-location=classpath:application-test.properties`, con H2 y valores simulados. Este entorno necesitó un proxy y un truststore de sistema para descargar dependencias. También hubo una limitación de adjuntar agentes a la JVM: se cargó el JAR existente de Byte Buddy al iniciar la JVM de pruebas mediante `-DargLine=-javaagent:...`. Estas adaptaciones se hicieron fuera del repositorio y no cambian el código ni desactivan tests. La CI contiene el comando portable y también pasó en los runners de GitHub, sin los ajustes exclusivos de este entorno.

El escaneo no encontró credenciales; no constituye una garantía absoluta de ausencia de secretos. Las configuraciones revisadas usan variables de entorno y valores simulados en pruebas. No se incorporaron archivos privados, certificados ni credenciales de GitHub al monorepo.

## Uso después de la migración

Continuar el desarrollo en `MatiasEzr/taskly`. Los repositorios originales `MatiasEzr/taskly-api` y `MatiasEzr/taskly-frontend` permanecen intactos; no es necesario eliminarlos para usar el monorepo. Se recomienda conservarlos como respaldo y referencia. Si se desea archivarlos más adelante para dejarlos en modo lectura, esa será una acción separada que requiere autorización del usuario.

La advertencia previa del lint en `HolidaysPanel.jsx` queda documentada arriba. No bloqueó la compilación ni la CI y no se alteró la lógica de React para eliminarla.

No se eliminaron ni archivaron repositorios, no se desplegó ninguna aplicación y no se modificó LLP Web.
