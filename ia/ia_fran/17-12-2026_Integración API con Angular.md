# Integración API con Angular

Conversación con Claude Code (17/12/2026). Se incluyen los mensajes del usuario y las respuestas del asistente; se omiten las salidas de herramientas.

> **Nota:** los prompts del usuario se han reformulado para mejorar su redacción y adoptar un tono profesional. El contenido y la intención de cada petición son los originales. Las respuestas de Claude se reproducen tal cual.

## Usuario

¿Cómo se integra la API con Angular? Necesito una explicación, ya que no lo tengo claro.

## Claude

Voy a revisar el código para explicártelo con los archivos reales del proyecto.

## Claude

Angular y la API son dos programas separados que se comunican por HTTP. Angular corre en el navegador (`localhost:4200`) y Spring Boot en su propio servidor (`localhost:8080`). Angular no "importa" la API: envía peticiones HTTP a su URL y recibe JSON de vuelta.

**1. La dirección de la API está en un único sitio**

En [web/src/environments/environment.ts](web/src/environments/environment.ts) está `apiUrl: 'http://localhost:8080/api'`. En producción se usa [environment.prod.ts](web/src/environments/environment.prod.ts), y [angular.json](web/angular.json) hace ese cambio al compilar.

**2. Los servicios hacen las peticiones**

Un servicio como [etiqueta.service.ts](web/src/app/services/etiqueta.service.ts) usa `HttpClient` para hablar con cada endpoint:

```ts
listar()          → GET    {apiUrl}/etiquetas
crear(datos)      → POST   {apiUrl}/etiquetas
actualizar(id, d)  → PUT    {apiUrl}/etiquetas/{id}
eliminar(id)      → DELETE {apiUrl}/etiquetas/{id}
```

Cada método devuelve un `Observable`, que es un flujo de datos que llega más tarde.

**3. Los componentes se suscriben y muestran los datos**

En [etiquetas-page.ts](web/src/app/pages/etiquetas-page/etiquetas-page.ts), `cargar()` llama a `listar().subscribe(...)`. Cuando llega la respuesta, guarda los datos en un *signal` (`this.etiquetas.set(...)`), y la plantilla se actualiza sola. Los errores se guardan en otro signal para mostrar un mensaje.

**4. Un interceptor añade la sesión a cada petición**

[app.config.ts](web/src/app/app.config.ts) registra `authInterceptor` con `provideHttpClient(withInterceptors([...]))`. Ese interceptor, en [auth.interceptor.ts](web/src/app/core/interceptors/auth.interceptor/auth.interceptor.ts):

- Añade la cabecera `Authorization: Bearer <token>` a todas las peticiones a la API, excepto login y registro.
- Si la API responde 401, cierra la sesión y redirige a `/login`.

Así los servicios no tienen que preocuparse del token.

**5. CORS: el permiso del backend**

El navegador bloquea por defecto una petición de `localhost:4200` a `localhost:8080`. [SecurityConfig.java](api/src/main/java/com/example/proyecto_oposiciones_api/security/SecurityConfig.java) lo permite para `/api/**`, con el origen `http://localhost:4200`, los métodos GET/POST/PUT/PATCH/DELETE y las cabeceras `Authorization` y `Content-Type`. Si cambias el puerto de Angular, hay que cambiar también ese origen.

**Flujo completo de ejemplo:** el usuario abre `/etiquetas` → `EtiquetasPage` llama a `listar()` → el interceptor añade el token → Spring valida CORS y el token → el controlador devuelve JSON → el `Observable` emite los datos → el signal se actualiza y la pantalla muestra la lista.

**Lo que no he comprobado:** que los modelos de TypeScript de `web/src/app/shared/models/` coincidan exactamente con los DTOs de Java. Angular confía en la forma del JSON, así que si un campo tiene otro nombre, falla en silencio. Si quieres, reviso esa correspondencia o te preparo un diagrama del flujo.

