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
| `COLEGIO_NOMBRE` | Nombre del colegio de esta copia (sale en los correos). Por defecto `Colegio Horizonte` |
| `APP_DEMO` | `true` **solo en la demo pública**: vuelve a cargar los datos de ejemplo cada noche |
| `FRONTEND_URL` | La misma URL del frontend |
| `FACTURACION_PROVEEDOR` | `simulado` (por defecto, no envía nada a SUNAT), `lucode` o `apisperu` |
| `APISUNAT_TOKEN` | Solo con `lucode`: el token del RUC del colegio en APISUNAT. Secreto, nunca en el repositorio |
| `APISUNAT_ENTORNO` | Solo con `lucode`: `sandbox` (pruebas, por defecto) o `produccion` |
| `APISPERU_TOKEN` | Solo con `apisperu`: el token de la empresa del colegio en APIsPeru. Secreto, nunca en el repositorio |
| `FACTURACION_RUC`, `FACTURACION_RAZON_SOCIAL`, `FACTURACION_DIRECCION`, `FACTURACION_UBIGEO`, `FACTURACION_DISTRITO` | Solo con `apisperu`: datos del colegio como emisor, tal como figuran en SUNAT. Opcionales: `FACTURACION_NOMBRE_COMERCIAL`, `FACTURACION_DEPARTAMENTO` y `FACTURACION_PROVINCIA` (por defecto `LIMA`) |
| `FACTURACION_SERIE_BOLETA` / `FACTURACION_SERIE_FACTURA` | Series a usar. Por defecto `B001` y `F001` |
| `FACTURACION_AFECTACION_IGV` | `EXONERADO` (por defecto), `INAFECTO` o `GRAVADO`, según el contador del colegio |

Con `APP_DEMO=true` las boletas y facturas siempre son simuladas, aunque haya un proveedor configurado.

3. En **Settings → Networking**, pulsa **Generate Domain**. Esa es la dirección del backend
   (por ejemplo `https://intranet-backend-production.up.railway.app`).

`PORT` lo pone Railway; el backend ya lo lee.

## 3. Datos de ejemplo

Con `SEED_DEMO_DATA=always`, al arrancar se carga `src/main/resources/data-sample.sql`
(Colegio Horizonte, ficticio: 19 alumnos, 12 familias, 8 docentes, con notas de los cuatro
bimestres, asistencia, pensiones, boletas, comunicados y mensajes, todos con correos
`@horizonte.demo`). La contraseña de todos es la que indica el encabezado de ese archivo; el
director es `director@horizonte.demo`. Para cambiar los datos, edita
`scripts/generar-datos-demo.py` y vuelve a generar el archivo con
`python3 scripts/generar-datos-demo.py src/main/resources/data-sample.sql`.

En la demo pública pon además `APP_DEMO=true`: cada noche a las 3:00 a. m. (hora de Lima) se
vuelven a cargar los datos de ejemplo, así lo que cambien los visitantes no se acumula. Nunca
la actives en la copia de un colegio real.

**Importante:** ese script borra y vuelve a cargar todas las tablas en cada arranque.
Cuando la demo ya cargó, **borra la variable `SEED_DEMO_DATA`** para no perder cambios.

## 4. Avisos

- Los archivos subidos se guardan en el disco del contenedor y se pierden al volver a desplegar.
  Para conservarlos, agrega un *Volume* en Railway montado en `/app/uploads`.
- Las credenciales de ejemplo están en este repositorio público y la demo las muestra en el
  login: es a propósito, para que cualquiera pueda probarla. Un colegio real no usa estos datos.

## Nuevo colegio

Cada colegio tiene su propia copia (backend + base en Railway y frontend en Cloudflare Pages).
Los pasos completos están en `NUEVO_COLEGIO.md` del repositorio del frontend.

## Probar la imagen en tu computadora

```bash
docker build -t intranet-backend .
docker run -p 8080:8080 --env-file .env intranet-backend
```
