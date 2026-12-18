# Web: unificar el color de los botones «Ver tests» (#F08A30) (T-54)

Conversación con Gemini (18/12/2026, 13:43 – 13:58). Se incluyen los mensajes del usuario y las respuestas del asistente; se omiten salidas de herramientas y comandos de `git commit`.

> **Nota:** los prompts del usuario se han reformulado para mejorar su redacción y adoptar un tono profesional. El contenido y la intención de cada petición son los originales.

---

## Usuario

Adjunto los requisitos de la tarjeta **[T-54] Web: unificar el color de los botones «Ver tests» (`#F08A30`)** (issue #101). Necesito generar el prompt definitivo.

---

## Gemini

Prompt definitivo para la Tarjeta **[T-54] Web: unificar el color de los botones «Ver tests» (`#F08A30`) (issue #101)**:

> **Rol y Contexto:**
> Actúa como un desarrollador Senior de Angular y CSS. Te adjunto `web/src/styles.css`, `home-page.html` y `historial-page.html`, dentro de `/web` (Angular 22 *standalone* con Bootstrap 5), junto con las normas del equipo.
>
> **Mi Tarea:**
> Completar la Tarjeta `[T-54]` (issue #101):
> - **Problemas actuales:**
>   1. En `home-page.html`, solo el primer botón es naranja (`i === 0 ? btn-aula : btn-aula-claro`).
>   2. La variable `--aula-naranja` está definida como `#ff9b45`, y `#F08A30` solo se aplica en `:hover`.
>   3. Los botones «Ver tests» / «Empezar» de inicio e historial deben tener exactamente el mismo aspecto.
> - **Criterios de aceptación:**
>   1. Todos los botones «Ver tests» / «Empezar» usan el mismo estilo con fondo `#F08A30`.
>   2. El valor `#F08A30` está definido como variable CSS en `styles.css`, coherente con Figma.

---

## Usuario

Adjunto `styles.css` y `historial-page.html` para aplicar los cambios directamente.

---

## Gemini

Con `styles.css` e `historial-page.html` delante ya está claro qué hay que tocar para cerrar **T-54 (issue #101)**:

### Qué se cambia y por qué
- **En `web/src/styles.css`:** cambiamos `--aula-naranja` de `#ff9b45` a `#f08a30` en `:root` para que todos los botones `.btn-aula` usen `#F08A30` como fondo base (coherente con Figma). Oscurecemos el estado `:hover` / `:active` a `#d97724` y eliminamos la línea duplicada `--bs-btn-hover-color: #fff;`.
- **En `web/src/app/pages/home-page/home-page.html`:** quitamos la condición `[class.btn-aula]="i === 0" [class.btn-aula-claro]="i !== 0"` para que todas las tarjetas de «Elige un test» lleven `class="btn btn-aula"`.
- **En `web/src/app/pages/historial-page/historial-page.html`:** el botón «Ver tests» (cuando el historial está vacío) ya usa `class="btn btn-aula"`, así que se unifica automáticamente al actualizar `--aula-naranja`.

### 1. Fragmento actualizado en `web/src/styles.css`

En `:root`:
```css
  --aula-naranja: #f08a30;
```

En `.btn-aula`:
```css
.btn-aula {
  --bs-btn-bg: var(--aula-naranja);
  --bs-btn-border-color: var(--aula-naranja);
  --bs-btn-color: var(--aula-marca);
  --bs-btn-hover-bg: #d97724;
  --bs-btn-hover-border-color: #d97724;
  --bs-btn-hover-color: var(--aula-marca);
  --bs-btn-active-bg: #d97724;
  --bs-btn-active-border-color: #d97724;
  --bs-btn-active-color: var(--aula-marca);
  --bs-btn-disabled-bg: var(--aula-naranja);
  --bs-btn-disabled-border-color: var(--aula-naranja);
  font-weight: 600;
}
```

### 2. Fragmento actualizado en `web/src/app/pages/home-page/home-page.html`

```html
<button
  type="button"
  class="btn btn-aula"
  [disabled]="iniciando() !== null"
  (click)="empezar(test)"
>
  {{ iniciando() === test.id ? 'Iniciando…' : 'Empezar →' }}
</button>
```

### Checklist de verificación visual
1. Comprueba en el inicio (`/`) que todos los botones de las tarjetas se ven naranjas con fondo `#F08A30` (y se oscurecen al pasar el ratón).
2. Comprueba en el historial (`/historial`, con una cuenta sin realizaciones) que el botón «Ver tests» tiene exactamente el mismo color `#F08A30`.