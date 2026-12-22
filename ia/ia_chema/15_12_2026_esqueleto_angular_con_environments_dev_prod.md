# Web: esqueleto Angular con environments dev/prod (T-04)

Conversación con Claude (15/12/2026, 12:27 – 14:14). Se incluyen los mensajes del usuario y las respuestas del asistente; se omiten salidas de herramientas, errores menores de 1–2 líneas y comandos de `git commit`.

> **Nota:** los prompts del usuario se han reformulado para mejorar su redacción y adoptar un tono profesional. Se conservan el error real de PowerShell y el fallo de `ng test` encontrados durante la verificación.

---

## Usuario

Soy Chema, trabajo en la rama `9-esqueleto-angular` y debo completar la tarjeta **[T-04] Esqueleto Angular con environments dev/prod** (issue #9). Adjunto `Proyecto-Oposiciones.zip`, `pmdm26.zip` (proyectos de clase, referencia estricta de nivel y sintaxis) y la captura de la tarjeta.

**Requisitos de la tarjeta:**
- **Estructura en `/web/src/app/`:** carpetas `core/` (servicios globales, interceptores, guards), `shared/`, `pages/` y `components/`.
- **Archivos de entorno (nombres exactos):** `environment.ts` (dev) y `environment.prod.ts` (prod) con la URL base de la API. La URL debe salir únicamente de estos archivos.
- **Configuración de compilación:** `ng serve` usa `environment.ts` por defecto y `ng build --configuration production` lo sustituye por `environment.prod.ts`.
- **Routing y página de ejemplo:** `app.routes.ts` cargando una página de ejemplo dentro de `pages/`.

**Instrucciones:**
1. Revisar `Intrucciones_equipo.md`, `web/CLAUDE.md` y el `pom.xml` / `application.properties` de `/api` para verificar el puerto de la API y respetar las convenciones del equipo.
2. Ceñirse a la sintaxis vista en `pmdm26.zip` (componentes *standalone*, `app.config.ts`, `app.routes.ts`, estructura de `pokedex` o `form-validation`, y `angular-maps` como referencia de entornos). Sin librerías externas.
3. Entrega paso a paso: comandos de Angular CLI, código completo de cada archivo nuevo o modificado y explicación de `fileReplacements`, de la estructura de carpetas y de cómo importarán `environment` mis compañeros.

---

## Claude

No he podido compilar ni arrancar nada (el entorno no tenía red para `npm install`), así que los archivos están escritos a mano con el formato que genera el CLI y hay que verificarlos en tu máquina.

### Hallazgos previos

- **Puerto de la API:** `application.properties` no define `server.port` ni `context-path`, así que Spring Boot usa `8080`. El Kanban nombra los endpoints como `/api/auth/register`, por eso la URL base es `http://localhost:8080/api`.
- **CORS pendiente:** la rama `8-esqueleto-api` (T-03) tampoco configura CORS. Cuando se haga la primera llamada desde `localhost:4200`, la API tendrá que permitir ese origen.
- **URL de prod:** no hay despliegue definido, así que uso un placeholder (`https://api.oposiciones.example.com/api`, dominio reservado que no existe) hasta que el equipo decida la real.
- **`angular-maps` hace lo contrario que la tarjeta:** allí `environment.ts` es la base y `fileReplacements` va en `development` hacia `environment.development.ts` (es lo que genera `ng generate environments`). La tarjeta pide `environment.ts` como dev, así que **no se usa ese generador**: los archivos se crean a mano y `fileReplacements` va en `production`.

### Paso 1: comandos (dentro de `/web`)

```bash
ng generate component pages/home-page --skip-tests
mkdir -p src/environments src/app/core/guards src/app/core/interceptors src/app/core/services src/app/shared src/app/components
touch src/app/core/guards/.gitkeep src/app/core/interceptors/.gitkeep src/app/core/services/.gitkeep src/app/shared/.gitkeep src/app/components/.gitkeep
```

Git no sube carpetas vacías: los `.gitkeep` hacen que `core/`, `shared/` y `components/` lleguen a la PR.

### Paso 2: código

**`src/environments/environment.ts`** (dev)
```ts
export const environment = {
  production: false,
  apiUrl: 'http://localhost:8080/api',
};
```

**`src/environments/environment.prod.ts`** (prod)
```ts
export const environment = {
  production: true,
  apiUrl: 'https://api.oposiciones.example.com/api',
};
```

**`angular.json`:** solo cambia la configuración `production` de `build`; `development` no se toca.
```json
"production": {
  "budgets": [
    { "type": "initial", "maximumWarning": "500kB", "maximumError": "1MB" },
    { "type": "anyComponentStyle", "maximumWarning": "4kB", "maximumError": "8kB" }
  ],
  "outputHashing": "all",
  "fileReplacements": [
    {
      "replace": "src/environments/environment.ts",
      "with": "src/environments/environment.prod.ts"
    }
  ]
},
```

**`src/app/app.routes.ts`**
```ts
import { Routes } from '@angular/router';
import { HomePage } from './pages/home-page/home-page';

export const routes: Routes = [
  { path: '', pathMatch: 'full', component: HomePage },
];
```

**`src/app/app.html`**
```html
<router-outlet />
```

**`src/app/app.ts`** (se elimina el signal `title`, que solo servía a la plantilla de bienvenida)
```ts
import { Component } from '@angular/core';
import { RouterOutlet } from '@angular/router';

@Component({
  imports: [RouterOutlet],
  selector: 'app-root',
  styleUrl: './app.css',
  templateUrl: './app.html',
})
export class App {}
```

**`src/app/app.spec.ts`:** se borra el test `should render title` (buscaba un `<h1>` con «Hello, web» de la plantilla eliminada) y se deja solo `should create the app`.

**`src/app/pages/home-page/home-page.ts`**
```ts
import { Component } from '@angular/core';
import { environment } from '../../../environments/environment';

@Component({
  imports: [],
  selector: 'app-home-page',
  styleUrl: './home-page.css',
  templateUrl: './home-page.html',
})
export class HomePage {
  protected readonly production = environment.production;
  protected readonly apiUrl = environment.apiUrl;
}
```

**`src/app/pages/home-page/home-page.html`**
```html
<h1>Proyecto Oposiciones</h1>
<p>Esqueleto Angular listo.</p>
<p>Entorno: {{ production ? 'producción' : 'desarrollo' }}</p>
<p>URL de la API: {{ apiUrl }}</p>
```

### Paso 3: cómo funciona `fileReplacements`

1. En el código siempre se importa `environment.ts`: es el único archivo que existe para el resto de la app.
2. Con `ng serve` (configuración `development`) no hay sustituciones, se usa `environment.ts` y sale `http://localhost:8080/api`.
3. Con `ng build --configuration production`, antes de compilar el CLI intercambia en memoria el archivo de `replace` por el de `with`. Cada `import ... from '.../environment'` acaba leyendo `environment.prod.ts`. No se modifica nada en disco.
4. Ambos archivos deben exportar `environment` con las **mismas claves**; si falta una en uno, el build de producción puede fallar o dar `undefined`.
5. En este repo `build` tiene `defaultConfiguration: "production"`: un `ng build` sin flag compila prod.

**Por qué esta estructura** (la de `INSTRUCCIONES_EQUIPO.md` §7): `core/` para lo que existe una sola vez (interceptor JWT, guards, servicios globales), `shared/` para piezas reutilizables sin lógica de negocio, `components/` para componentes reutilizables y `pages/` con una carpeta por pantalla y sufijo `-page`, como en `pokedex`.

**Cómo importan `environment` los compañeros** (patrón de `pokemon-service.ts` de clase):
```ts
import { HttpClient } from '@angular/common/http';
import { inject, Service } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';

@Service()
export class EtiquetaService {
  private http = inject(HttpClient);
  private baseUrl = `${environment.apiUrl}/etiquetas`;

  getAll(): Observable<unknown> {
    return this.http.get(this.baseUrl);
  }
}
```
Reglas: importar siempre `environment.ts` (nunca el `.prod`), no escribir `localhost:8080` fuera de `src/environments/` y contar los `../` según la profundidad del archivo. `provideHttpClient()` aún no está en `app.config.ts`: quien cree el primer servicio tendrá que añadirlo.

### Paso 4: verificación

```bash
cd web && npm install
ng serve                              # debe mostrar "desarrollo" y localhost:8080/api
ng build --configuration production   # debe compilar sin errores
grep -r "example.com" dist/web/browser | head -1
ng test
```

---

## Usuario

Al ejecutar el comando `mkdir -p src/environments src/app/core/guards ...` en la terminal me aparece este error (adjunto captura). ¿Qué ocurre?

```
mkdir : No se encuentra ningún parámetro de posición que acepte el argumento 'src/app/core/guards'.
CategoryInfo : InvalidArgument: (:) [mkdir], ParameterBindingException
FullyQualifiedErrorId : PositionalParameterNotFound,mkdir
```

---

## Claude

Es un problema de la terminal, no del proyecto: estás en **PowerShell** (Windows) y los comandos que di eran de **bash**. `mkdir -p` es sintaxis de bash (en PowerShell `-p` se interpreta como parámetro y falla al recibir varias rutas separadas por espacios) y `touch` tampoco existe. El `ng generate component` sí funcionó.

```powershell
mkdir src/environments, src/app/core/guards, src/app/core/interceptors, src/app/core/services, src/app/shared, src/app/components -Force

"src/app/core/guards", "src/app/core/interceptors", "src/app/core/services", "src/app/shared", "src/app/components" | ForEach-Object { New-Item -ItemType File -Path "$_/.gitkeep" -Force }
```

En PowerShell las rutas se separan con **comas**, `mkdir` ya crea las carpetas intermedias y `New-Item` hace de `touch`.

---

## Usuario

La carpeta `environments` está vacía.

---

## Claude

Es normal: `mkdir` solo crea carpetas. Los dos archivos de entorno hay que crearlos copiando el código (clic derecho sobre `src/environments` → *New File* en VS Code, o con *here-strings* de PowerShell y `Set-Content`). Se comprueba con `Get-ChildItem src/environments`.

Tampoco se hacen solos el resto de cambios. Quedan por hacer a mano: `angular.json` (`fileReplacements` en `production`), `app.routes.ts`, `app.html`, `app.ts` y `app.spec.ts`, y `home-page.ts` / `home-page.html`.

---

## Usuario

Explícame mejor el código y los pasos a seguir: hay ciertos pasos, como el paso 3, en los que no te explicas lo suficiente.

---

## Claude

Rehago la guía con el formato **qué haces, por qué y cómo comprobarlo**, ya en PowerShell:

1. **Carpetas:** tabla con el propósito de cada una (`core/guards` → `AuthGuard`, `core/interceptors` → interceptor JWT, `core/services` → servicios globales, `shared`, `components`, `pages`) y por qué los `.gitkeep`.
2. **Archivos de entorno:** qué significa `export const environment = {...}`, para qué sirve cada clave y la regla de que ambos archivos tengan las mismas claves.
3. **`angular.json`** (el paso peor explicado):
   - *Qué problema resuelve:* Angular no sabe cuál de los dos archivos usar ni cuándo; `fileReplacements` le dice «al compilar para producción, donde alguien importe `environment.ts`, usa `environment.prod.ts`».
   - *Dónde está:* `projects → web → architect → build → configurations → production`. Solo se toca `production`.
   - *Qué cambiar:* añadir una coma tras `"outputHashing": "all"` y el bloque `fileReplacements`. El error típico es olvidar esa coma.
   - *Por qué no hay que tocar `development` ni `serve`:* `serve` ya tiene `defaultConfiguration: "development"`, que no tiene `fileReplacements`, así que usa `environment.ts` tal cual.
4. **Página de ejemplo:** línea a línea (`@Component`, interpolación `{{ }}`, el condicional `production ? ... : ...`) y por qué hacen falta **tres** `../` en el import desde `pages/home-page/`.
5. **Routing:** qué es `Routes`, `path: ''`, `pathMatch: 'full'` y `component: HomePage`.
6. **`app.html`, `app.ts` y `app.spec.ts`:** por qué se borran la plantilla de 340 líneas, el signal `title` y el segundo test.
7. **Comprobación:** `ng serve` (debe verse «desarrollo» y la URL local), `ng build --configuration production`, una búsqueda en `dist` de la URL de prod y `ng test`.
8. **Uso por los compañeros:** las tres reglas del paso anterior.

---

## Usuario

Esto es lo que aparece nada más empezar el paso 7 (captura de `ng serve`).

---

## Claude

Buena señal: `ng serve` compiló sin errores y el servidor está en `http://localhost:4200/`, lo que confirma que el import de `environment`, las rutas y `app.ts` están bien. Debes ver «Entorno: desarrollo» y «URL de la API: http://localhost:8080/api».

**Algo que revisar:** `styles.css` pesa 277 kB, y el `styles.css` original solo tenía un comentario. Sugiere que en tu copia local se ha añadido una librería de estilos (probablemente Bootstrap, como en clase). No es del esqueleto: una librería de estilos es decisión de equipo y no debe ir en esta PR. Se comprueba con `git status` y `git diff` de `styles.css`, `package.json` y `app.config.ts`.

---

## Usuario

Al ejecutar `Select-String -Path dist/web/browser/*.js -Pattern "example.com" -List` obtengo el resultado de la captura (un muro de código).

---

## Claude

No es un error: el código de producción está *minificado* (cada `.js` es una sola línea gigante) y `Select-String` imprime la línea entera donde encuentra el texto. Lo importante es que encontró algo, pero así no se ve dónde. Para ver solo el archivo:

```powershell
Select-String -Path dist/web/browser/*.js -Pattern "oposiciones.example.com" -List | Select-Object Path
```

El código que aparece en la captura (`ngb-modal-window`) es de **ng-bootstrap**, que el esqueleto no usa. Cuadra con los 277 kB de `styles.css`: alguien lo importó en tu copia local y **no debe ir en esta PR**. Se revisa con `git diff` de `package.json`, `app.config.ts` y `styles.css`.

---

## Usuario

He añadido todo lo que me indicaste pero sigue saliendo el mismo ruido.

---

## Claude

Usa comandos que no pueden imprimir código porque solo devuelven `True` o `False`:

```powershell
Select-String -Path dist/web/browser/*.js -Pattern "oposiciones.example.com" -Quiet
Select-String -Path dist/web/browser/*.js -Pattern "localhost:8080" -Quiet
```

Un build correcto da `True` en el primero (está la URL de prod) y `False` en el segundo (la de dev se ha sustituido). Si ambos dan `True`, `fileReplacements` no se está aplicando. Para seguir investigando pido el comando exacto escrito, `Get-ChildItem dist/web/browser | Select-Object Name, Length` y el `git diff` de `package.json` y `app.config.ts`.

---

## Usuario

El primero devuelve `True` y el segundo `False`, exactamente lo que dijiste.

---

## Claude

Con ese resultado el criterio principal está probado: la URL de prod está en el build, la de dev ya no, y `ng serve` mostró el lado dev.

**Antes de la PR:**
1. `ng test` debe pasar.
2. Revisar qué se sube con `git status` y los `git diff` (sobre todo por el posible `ng-bootstrap`). Solo deben aparecer como cambios reales `angular.json`, `app.routes.ts`, `app.html`, `app.ts`, `app.spec.ts`, `src/environments/`, `pages/home-page/` y los `.gitkeep`.
3. Añadir a git **solo** lo de la tarjeta (`git add angular.json src/app src/environments`), nunca `git add .`.
4. Abrir la PR contra `develop` con el título `[T-04] Esqueleto Angular con environments dev/prod` y `Closes #9`.
5. Avisar en el chat del grupo de que se ha tocado `app.routes.ts` (fichero compartido), de que la URL de prod es un placeholder y de que falta CORS en la API para `localhost:4200`.

---

## Usuario

Resultado de `ng test` (captura): 1 test fallido, `should render title`.

---

## Claude

Es justo lo avisado: el test `should render title` sigue en tu `app.spec.ts`. Busca un `<h1>` con «Hello, web» que venía de la plantilla de bienvenida ya borrada de `app.html`, por lo que `querySelector('h1')` devuelve `undefined`. El test `should create the app` sí pasa.

Se arregla dejando el archivo solo con el primer test:

```ts
import { TestBed } from '@angular/core/testing';
import { App } from './app';

describe('App', () => {
  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [App],
    })
      .compileComponents();
  });

  it('should create the app', () => {
    const fixture = TestBed.createComponent(App);
    const app = fixture.componentInstance;
    expect(app).toBeTruthy();
  });
});
```

Al guardar, `ng test` (en *watch mode*) se relanza y debe quedar `1 passed (1)`. Después, `q` para salir y seguir con la revisión de `git status`, commit, push y PR.
