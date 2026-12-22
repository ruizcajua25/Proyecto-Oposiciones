# Web de Aula Opositora

Cliente Angular 22 (componentes standalone). La visión general, los usuarios de prueba y la configuración de producción están en el [README principal](../README.md).

## Requisitos

Node.js 22 o superior y npm 11.

## Comandos

Desde `web/`:

| Comando | Uso |
| --- | --- |
| `npm ci` | Instala las dependencias (la primera vez o si cambia `package-lock.json`) |
| `npm start` | Servidor de desarrollo en http://localhost:4200, con recarga automática |
| `npm run build` | Compilación de producción en `dist/web` |
| `npm test` | Pruebas unitarias con Vitest (`npm test -- --watch=false` para ejecutarlas una sola vez) |

## Entornos

| Fichero | Se usa en | `apiUrl` |
| --- | --- | --- |
| `src/environments/environment.ts` | `npm start` | `http://localhost:8080/api` |
| `src/environments/environment.prod.ts` | `npm run build` | URL de ejemplo: hay que cambiarla antes de desplegar |
