# Publicar el backend (demo)

Guía para subir el backend a **Render** con la base de datos en **Neon**.

## 1. Base de datos en Neon (gratis)

1. Crea un proyecto en Neon con PostgreSQL.
2. Copia los datos de conexión. Spring necesita la URL en formato JDBC:
   `jdbc:postgresql://<host-de-neon>/<base>?sslmode=require`

## 2. Backend en Render

1. Crea un **Web Service** desde este repositorio. Render detecta el `Dockerfile`.
2. Plan: **Free** para probar (se apaga tras 15 min sin uso) o el de pago más barato para que quede siempre prendido.
3. Configura estas variables de entorno:

| Variable | Obligatoria | Qué poner |
|---|---|---|
| `DB_URL` | Sí | URL JDBC de Neon (paso 1) |
| `DB_USERNAME` | Sí | Usuario de Neon |
| `DB_PASSWORD` | Sí | Contraseña de Neon |
| `JWT_SECRET` | Sí | Cadena aleatoria larga (mínimo 32 caracteres) |
| `CORS_ALLOWED_ORIGINS` | Sí | URL del frontend, por ejemplo `https://tu-sitio.netlify.app` |
| `FRONTEND_URL` | Sí | La misma URL del frontend (para los enlaces de los correos) |
| `MAIL_USERNAME` | Sí | Correo de Gmail que envía los mensajes |
| `MAIL_PASSWORD` | Sí | Contraseña de aplicación de Google |
| `RENIEC_TOKEN` | Sí | Token de la API de DNI (puede ser uno de prueba si no la vas a mostrar) |
| `SPRING_PROFILES_ACTIVE` | No | Ya viene en `prod` en la imagen |
| `JPA_DDL_AUTO` | No | `update` crea las tablas solo la primera vez |

`PORT` lo pone Render solo; no hace falta configurarlo.

## 3. Avisos

- Los archivos subidos se guardan en el disco del contenedor (`/app/uploads`). En Render se pierden al reiniciar o volver a desplegar. Para un colegio real conviene guardarlos en un almacenamiento externo.
- Con el plan gratis de Render, la primera visita tras 15 minutos sin uso tarda alrededor de un minuto.

## Probar la imagen en tu computadora

```bash
docker build -t intranet-backend .
docker run -p 8080:8080 --env-file .env intranet-backend
```
