# MS-Usuarios

[![CI](https://github.com/Home-Rent-Solution/MS-Usuarios/actions/workflows/ci.yml/badge.svg)](https://github.com/Home-Rent-Solution/MS-Usuarios/actions/workflows/ci.yml)

Microservicio de usuarios y autenticación de **Home Rent Solution**. Registra cuentas, inicia sesión con **JWT**, renueva el token y permite que el administrador gestione los usuarios.

- Spring Boot 3.5 · Java 25 · Spring Security · jjwt 0.12 · MySQL · Eureka · Swagger
- Puerto: **8091** · Base de datos: `db_usuarios` (se crea sola)

## Roles

| Rol | En la pauta | Qué puede hacer en este servicio |
|---|---|---|
| `ADMIN` | Administrador | Todo, incluido el CRUD de usuarios |
| `ANFITRION` | Vendedor | Iniciar sesión y ver sus datos (`/me`) |
| `INQUILINO` | Cliente | Iniciar sesión y ver sus datos (`/me`) |

El registro público siempre crea un `INQUILINO`. Los otros roles los asigna el administrador.

## Endpoints

| Método | Ruta | Acceso | Descripción |
|---|---|---|---|
| POST | `/api/v1/auth/registro` | Público | Crea la cuenta y devuelve los tokens |
| POST | `/api/v1/auth/login` | Público | Devuelve el token de acceso y el de renovación |
| POST | `/api/v1/auth/refresh` | Público (con token de renovación) | Entrega tokens nuevos |
| GET | `/api/v1/auth/me` | Con token | Datos del usuario de la sesión |
| GET | `/api/v1/usuarios` | Solo ADMIN | Lista los usuarios |
| GET | `/api/v1/usuarios/{id}` | Solo ADMIN | Un usuario |
| POST | `/api/v1/usuarios` | Solo ADMIN | Crea un usuario con cualquier rol |
| PUT | `/api/v1/usuarios/{id}` | Solo ADMIN | Edita un usuario (si la contraseña viene vacía, no cambia) |
| DELETE | `/api/v1/usuarios/{id}` | Solo ADMIN | Elimina un usuario |

Las rutas protegidas reciben el token en la cabecera `Authorization: Bearer <tokenAcceso>`.
Sin token responden **401**; con un rol que no corresponde, **403**.

## Tokens

- **Token de acceso:** dura 15 minutos. Lleva el correo, el id, el rol y `tipo: acceso`.
- **Token de renovación:** dura 7 días y solo sirve en `/api/v1/auth/refresh`.
- Están firmados con HMAC-SHA256. Si alguien cambia el contenido (por ejemplo, el rol), la firma deja de coincidir y se rechaza.
- El secreto se configura con la variable de entorno `JWT_SECRETO`. El API Gateway debe usar el mismo.

## Usuarios de prueba

El `DataInitializer` crea un usuario por rol si no existen: el administrador (`admin.correo` y `admin.clave` en `application.yml`, el mismo del frontend), `anfitrion@duoc.cl` e `inquilino@duoc.cl`, más dos inquilinos (`camila.rojas@gmail.com` y `matias.silva@gmail.com`). Así cada perfil de ejemplo de MS-Inquilinos tiene su cuenta, con el mismo correo. Las contraseñas están en `config/DataInitializer.java`.

## Cómo ejecutarlo

1. Tener MySQL corriendo (`root` sin contraseña) y arrancar Eureka.
2. `.\mvnw spring-boot:run` (o correr `MsUsuariosApplication` en IntelliJ).
3. Swagger: http://localhost:8091/swagger-ui/index.html. Para las rutas protegidas, iniciar sesión en `/login`, copiar `tokenAcceso` y pegarlo en **Authorize**.

## Pruebas

`.\mvnw test` corre 19 pruebas sobre una base H2 en memoria (no toca MySQL). Se ejecutan solas en cada push con GitHub Actions:

- `JwtServiceTest`: contenido del token, token firmado con otra clave y token vencido.
- `AuthIntegracionTest`: registro, login, `/me`, permisos por rol (401 y 403) y renovación del token.