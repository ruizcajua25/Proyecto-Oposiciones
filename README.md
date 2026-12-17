# Proyecto Oposiciones

## Datos de prueba (perfil `dev`)

Al arrancar la API en `dev` (H2 en memoria, perfil por defecto) se cargan datos de ejemplo. No se cargan en `prod`.

| Usuario | Contraseña   | Rol   |
| ------- | ------------ | ----- |
| `admin` | `Admin1234`  | ADMIN |
| `user`  | `User1234`   | USER  |
| `maria` | `Maria1234`  | USER  |

Contenido: 8 etiquetas, 15 preguntas (con varias de respuesta múltiple), 6 tests (uno de ellos borrador, no visible para los usuarios) y realizaciones de ejemplo: acertadas, falladas, una de respuesta múltiple incompleta (todo o nada) y una en curso.

Los datos se recrean en cada arranque. Los tests de integración los desactivan (`app.datos-prueba.contenido=false`).

> La guía completa de arranque y entornos llegará con la tarjeta T-33.
