# Publicar el backend (demo) en Railway

El repositorio tiene un `Dockerfile`, así que Railway lo construye solo.

## 1. Proyecto y base de datos

1. En Railway, crea un proyecto nuevo.
2. Agrega una base **PostgreSQL** (botón *Create* → *Database* → *PostgreSQL*). Railway la llama `Postgres`.

## 2. Servicio del backend

1. *Create* → *GitHub Repo* → `intranet_backend` (rama `main`).
2. En **Variables** del servicio, agrega:

| Variable | Valor |
|---|---|
| `DB_URL` | `jdbc:postgresql://${{Postgres.PGHOST}}:${{Postgres.PGPORT}}/${{Postgres.PGDATABASE}}` |
| `DB_USERNAME` | `${{Postgres.PGUSER}}` |
| `DB_PASSWORD` | `${{Postgres.PGPASSWORD}}` |
| `JWT_SECRET` | Cadena aleatoria larga (mínimo 32 caracteres) |
| `MAIL_USERNAME` | Correo de Gmail que envía los mensajes (para la demo puede ser uno cualquiera) |
| `MAIL_PASSWORD` | Contraseña de aplicación de Google (para la demo puede ser cualquier texto) |
| `RENIEC_TOKEN` | Token de la API de DNI (para la demo puede ser cualquier texto) |
| `SEED_DEMO_DATA` | `always` **solo en el primer despliegue** (ver abajo) |
| `CORS_ALLOWED_ORIGINS` | URL del frontend, por ejemplo `https://intranet.pages.dev` |
| `FRONTEND_URL` | La misma URL del frontend |

3. En **Settings → Networking**, pulsa **Generate Domain**. Esa es la dirección del backend
   (por ejemplo `https://intranet-backend-production.up.railway.app`).

`PORT` lo pone Railway; el backend ya lo lee.

## 3. Datos de ejemplo

Con `SEED_DEMO_DATA=always`, al arrancar se carga `src/main/resources/data-sample.sql`
(colegio Albert Einstein, 13 usuarios). La contraseña de todos es la que indica el
encabezado de ese archivo; el director es `director@einstein.edu.pe`.

**Importante:** ese script borra y vuelve a cargar todas las tablas en cada arranque.
Cuando la demo ya cargó, **borra la variable `SEED_DEMO_DATA`** para no perder cambios.

## 4. Avisos

- Los archivos subidos se guardan en el disco del contenedor y se pierden al volver a desplegar.
  Para conservarlos, agrega un *Volume* en Railway montado en `/app/uploads`.
- Las credenciales de ejemplo están en este repositorio público: cualquiera que las lea puede
  entrar a la demo. Cambia las contraseñas si no quieres eso.

## Probar la imagen en tu computadora

```bash
docker build -t intranet-backend .
docker run -p 8080:8080 --env-file .env intranet-backend
```
