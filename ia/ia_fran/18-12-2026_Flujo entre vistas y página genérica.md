# Flujo entre vistas y página genérica

Conversación con Claude Code (18/12/2026). Se incluyen los mensajes del usuario y las respuestas del asistente; se omiten las salidas de herramientas.

> **Nota:** los prompts del usuario se han reformulado para mejorar su redacción y adoptar un tono profesional. El contenido y la intención de cada petición son los originales. Las respuestas de Claude se reproducen tal cual.

## Usuario

Cambia a una nueva rama para corregir el flujo entre vistas. La aplicación debe iniciarse en una página genérica de entrada, que deberás crear manteniendo la estética y el diseño de las vistas existentes, sin que sea demasiado elaborada. Debe incluir el botón para iniciar sesión (la página de login ya existe). Crea además la tarjeta correspondiente en el Kanban y asígnamela para que quede constancia.

## Claude

Falta `ng2-charts` en `node_modules`, un fallo que ya existía. Instalo las dependencias con `npm ci`, como indica el README, y vuelvo a compilar.

## Claude

Compila. Ahora la tarjeta del Kanban: busco el tablero en GitHub.

## Claude

Las tarjetas del equipo son issues con formato `[T-NN]`, con etiquetas y responsable. Creo la T-43 con etiqueta `web`, asignada a ti.

## Claude

Estás en la rama nueva `feature/pagina-inicio-flujo-vistas`. La app ahora arranca en una página pública y `ng build` compila. No he probado el flujo en el navegador y no he hecho commit.

**Página de inicio** ([landing-page](web/src/app/pages/landing-page/landing-page.html)):
- Reutiliza la cabecera, el pie y la paleta marrón y naranja de login y registro.
- Tiene un hero con el lema, un botón **Iniciar sesión**, un enlace a **Crear una cuenta** y una sección "Así funciona" con tres pasos.

**Flujo entre vistas** ([app.routes.ts](web/src/app/app.routes.ts)):
- `/` muestra la página pública si no hay sesión y el inicio de siempre, el de USER o el resumen de ADMIN, si la hay. Antes `/` enseñaba el panel a cualquiera.
- `/login` y `/registro` redirigen a `/` si ya has iniciado sesión (nuevo [guest.guard.ts](web/src/app/core/guards/guest.guard.ts)).
- Cerrar sesión te lleva a `/` en vez de a `/login`.
- Las rutas desconocidas redirigen a `/`.

**Kanban:** creé la tarjeta [T-43 Web: página de inicio pública y flujo entre vistas](https://github.com/ruizcajua25/Proyecto-Oposiciones/issues/80). Sigue el formato de las demás (hito, prioridad, estimación, criterios), con etiqueta `web` y asignada a `borrerogufra25-collab`. No he podido comprobar si aparece en el tablero del GitHub Project, porque a `gh` le falta el permiso `read:project`. Si no aparece, añádela a mano.

Para que compilara tuve que ejecutar `npm ci`, porque faltaba `ng2-charts` en `node_modules`. El build avisa de que el bundle inicial supera el presupuesto de 500 kB; no lo he tocado.

## Usuario

Desarrolla más la página de inicio incluyendo las siguientes secciones:

> - Qué solucionamos
> - Cómo lo hacemos
> - Factor humano

Inventa los datos necesarios, manteniendo la paleta de colores y la tipografía. Un dato adicional: al arrancar la aplicación parece que se abrió la vista de administrador, pero tras recargar volvió a mostrarse la página de inicio. Por favor, revísalo.

## Claude

Falló por la red: el build no pudo descargar la fuente de Google Fonts. Reintento con la configuración de desarrollo, que no hace esa descarga.

## Claude

La página de inicio pública ya tiene las tres secciones que pediste, con datos inventados y la misma paleta y fuente (Source Sans 3) de las otras vistas. Compila en modo desarrollo, pero no la he abierto en el navegador y no hay commit.

Está en [landing-page.html](web/src/app/pages/landing-page/landing-page.html), con los datos en [landing-page.ts](web/src/app/pages/landing-page/landing-page.ts):
- **Cabecera:** enlaces a cada sección y botón **Iniciar sesión**.
- **Hero:** igual que antes, con los botones de iniciar sesión y crear cuenta.
- **Cifras:** cuatro datos inventados, como +1.200 preguntas o 45 temas.
- **Qué solucionamos:** tres tarjetas, sobre material disperso, errores sin revisar y progreso invisible.
- **Cómo lo hacemos:** banda oscura con cuatro pasos: elegir test, responder, revisar y medir el avance.
- **Factor humano:** tres personas inventadas (Lucía, Miguel y Carmen) y una cita de un opositor.
- **Cierre:** llamada a crear cuenta o iniciar sesión.

**Lo de arrancar en la vista de admin:** no es un fallo del flujo. La sesión se guarda en `localStorage`, y al abrir la app seguía activo el token de admin de tu prueba anterior. Al recargar, la API (que usa H2 en memoria) rechazó ese token con un 401. El interceptor cerró la sesión y volviste a la página pública. Para ver la página pública desde cero, cierra sesión o borra `oposiciones.sesion` de `localStorage`.

El build de producción (`ng build`) falló al intentar descargar la fuente de Google Fonts. Fue un fallo de red, no del código; el build de desarrollo sí compila.

## Usuario

Realiza el commit de los cambios y crea la Pull Request hacia `develop`.

## Claude

Hice commit de los cambios en `feature/pagina-inicio-flujo-vistas`, los subí y abrí la PR contra `develop`: [PR #81](https://github.com/ruizcajua25/Proyecto-Oposiciones/pull/81).

- **Commit:** `feat(web): página de inicio pública y flujo entre vistas`. No lleva `Co-Authored-By` ni la firma de Claude, como indican tus instrucciones.
- **PR:** el cuerpo incluye `Closes #80`, así que la tarjeta T-43 se cerrará al fusionarla. Resume los cambios y avisa de que no se probó a mano en el navegador.
- **Estado:** la PR espera revisión y el repositorio no tiene checks de CI. Si la protección de rama pide 2 aprobaciones, hacen falta antes de fusionar.

