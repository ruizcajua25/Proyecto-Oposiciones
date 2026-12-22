---
name: run
description: Levanta Aula Opositora en modo desarrollo (API Spring Boot en :8080 con H2 y datos de prueba + web Angular en :4200) para que el usuario la use en el navegador. Úsalo cuando el usuario escriba /run o pida arrancar, levantar o ejecutar el proyecto.
---

# Levantar el proyecto en modo desarrollo

Objetivo: dejar la API y la web corriendo en segundo plano y darle al usuario las URLs y credenciales. Todos los comandos, en Bash (Git Bash) desde la raíz del repo.

## 1. ¿Ya está levantado?

```bash
curl -s -o /dev/null -w "api %{http_code}\n" localhost:8080/api/auth/login   # 401 = API arriba
curl -s -o /dev/null -w "web %{http_code}\n" localhost:4200                  # 200 = web arriba
```

Si las dos responden, no arranques nada: puede tenerlas otra sesión. Salta al paso 5. Si solo una responde, arranca únicamente la otra. Si un puerto está ocupado pero no responde como se espera, díselo al usuario en vez de matar el proceso.

## 2. Requisitos

- **JDK 25.** Usa `JAVA_HOME` si apunta a un JDK 25; si no, busca uno:
  ```bash
  ls -d "/c/Program Files/Java/"jdk-25* "/c/Program Files/Eclipse Adoptium/"jdk-25* 2>/dev/null
  ```
  Pásalo con ruta Windows (p. ej. `JAVA_HOME='C:\Program Files\Java\jdk-25.0.4.1'`). Si no hay ninguno, pide al usuario que instale el JDK 25 y para.
- **Dependencias de la web.** Si no existe `web/node_modules`, ejecuta `(cd web && npm ci)` antes de arrancar.

## 3. Arrancar

Lanza cada proceso con la herramienta Bash y `run_in_background: true` (no uses `&` ni `nohup`), y guarda los logs en el scratchpad de la sesión, nunca en el repo:

```bash
cd api && JAVA_HOME='<ruta del JDK 25>' ./mvnw.cmd spring-boot:run > "<scratchpad>/api.log" 2>&1
```
```bash
cd web && npx ng serve > "<scratchpad>/web.log" 2>&1
```

La API arranca con el perfil `dev` por defecto (H2 en memoria y datos de prueba de `DatosPruebaDev`).

## 4. Esperar a que respondan

```bash
for i in $(seq 1 60); do
  a=$(curl -s -o /dev/null -w "%{http_code}" localhost:8080/api/auth/login)
  w=$(curl -s -o /dev/null -w "%{http_code}" localhost:4200)
  [ "$a" = 401 ] && [ "$w" = 200 ] && echo LISTO && break
  sleep 5
done
```

La API tarda ~10-20 s; la primera vez `ng serve` puede tardar alrededor de un minuto. Si a los 5 minutos no responde, lee el final de los logs y explica al usuario el error.

## 5. Avisar al usuario

Responde corto, con:

- Web: http://localhost:4200
- API: http://localhost:8080/api
- Consola H2: http://localhost:8080/h2-console (JDBC URL `jdbc:h2:mem:oposiciones`, usuario `sa`, contraseña vacía)
- Usuarios de prueba: `admin / Admin1234` (ADMIN), `user / User1234` y `maria / Maria1234` (USER)
- Si lo arrancaste tú: que lo pare pidiéndotelo.

## Parar

Para solo los procesos que arrancaste tú en esta sesión, por su id de tarea en segundo plano. Si eso no libera el puerto (el wrapper de Maven o `npx` dejan procesos hijos), busca el proceso que escucha en ese puerto y comprueba que es el tuyo antes de pararlo:

```powershell
Get-NetTCPConnection -LocalPort 8080,4200 -State Listen | Select-Object LocalPort, OwningProcess
```

Nunca pares servidores levantados por otra sesión o por el usuario.

## A tener en cuenta

- El perfil `dev` usa H2 `create-drop`: al reiniciar la API se pierden los datos creados y se vuelven a cargar los de prueba.
- Tras cambiar código de la API hay que reiniciarla; `ng serve` recarga la web sola.
