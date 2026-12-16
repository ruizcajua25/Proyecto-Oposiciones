# MODELO DE DATOS

- Test: será un conjunto de preguntas que incluirán un nombre, una serie de etiquetas (i.e: fácil, medio, difícil, simulacro, …), …= 
- Pregunta: tendrá un enunciado y una lista de respuestas. Una o más respuestas podrán ser correctas. Cada pregunta puede tener una puntuación dentro de un test.
- Realización de un test: un usuario toma un test y responde a sus preguntas, obteniendo un resultado.
- Usuarios: personas que pueden gestionar test (crearlos, editarlos, borrarlos), o también realizarlos.
- Todas las demás asociaciones y/o entidades auxiliares para conformar este modelo de datos.


# FUNCIONALIDADES DE LA APLICACIÓN

Gestión de las entidades descritas anteriormente, de forma lógica a las necesidades de la aplicación.
Para agregar más funcionalidades a la aplicación, podéis hacer un brainstorming de funcionalidades atractivas que hagan destacar a la aplicación; podéis obtener información analizando y estudiando aplicaciones similares con la herramienta de IA gratuita que consideréis más adecuada.

# CÓMO LEVANTAR EL PROYECTO

El proyecto tiene dos partes independientes: `web/` (Angular 22) y `api/` (Spring Boot 4, Java 25).

## Web (Angular)

Requisitos: Node.js 22+ y npm.

```bash
cd web
npm ci          # solo la primera vez o tras cambios en package-lock.json
npx ng serve    # servidor de desarrollo en http://localhost:4200/
```

- Usa `environment.ts` → la API se espera en `http://localhost:8080/api`.
- Build de comprobación: `npx ng build`. Tests: `npx ng test`.

## API (Spring Boot)

Requisitos: JDK 25 instalado y `JAVA_HOME` apuntando a él (Maven no hace falta: se usa el wrapper incluido). En Arch/Omarchy: `sudo pacman -S jdk25-openjdk`, con `JAVA_HOME=/usr/lib/jvm/java-25-openjdk`.

```bash
cd api
JAVA_HOME=/usr/lib/jvm/java-25-openjdk ./mvnw spring-boot:run     # Windows: mvnw.cmd spring-boot:run, con JAVA_HOME a tu JDK 25
```

- Por defecto arranca con el perfil `dev` (H2 en memoria, sin configurar nada). API en `http://localhost:8080/api`.
- Consola H2: `http://localhost:8080/h2-console` (usuario `sa`, contraseña vacía).
- Perfil `prod` (PostgreSQL): copiar `api/.env.example` a `.env`, definir las variables (`DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, `JWT_SECRET`) en el entorno y arrancar con `-Dspring-boot.run.profiles=prod`. No subir `.env`.

Para probar todo a la vez, levantar la API y la web en dos terminales.

# DISEÑO (FIGMA)

Los estilos, colores, tipografías y componentes del proyecto están en el archivo de Figma llamado **Proyecto-Oposiciones**. Las IAs del equipo pueden consultarlo con el conector de Figma para ver los estilos antes de tocar la interfaz de `web/`. Si el conector no tiene acceso al archivo, pedir al equipo que lo comparta.
