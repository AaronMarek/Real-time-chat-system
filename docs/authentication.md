# Autenticacion

Autenticacion sin estado (*stateless*) mediante JSON Web Tokens (JWT). Un usuario se registra, inicia sesion con su nombre de usuario y contraseña y recibe un token de acceso que debe enviar con cada peticion

```mermaid
sequenceDiagram
    participant C as Client
    participant A as API
    participant D as MySQL
    C->>A: POST /api/auth/register
    A->>D: save user (BCrypt hash)
    A-->>C: 201 Created
    C->>A: POST /api/auth/login
    A->>D: find user and check password
    A-->>C: 200 OK (access token)
    C->>A: GET /api/users/me (Authorization: Bearer token)
    A->>A: validate signature and expiration
    A-->>C: 200 OK (profile)
```

## Endpoints

| Metodo | Ruta | Acceso | Exito | Errores |
|---|---|---|---|---|
| POST | `/api/auth/register` | Public | `201` con el usuario creado | `400` datos no validos, `409` nombre de usuario o correo electronico ya registrado |
| POST | `/api/auth/login` | Public | `200` con el token de acceso | `400` datos no validos, `401` credenciales incorrectas |
| GET | `/api/users/me` | Authenticated | `200` con el perfil del usuario actual | `401` |
| GET | `/actuator/health` | Public | `200` | n/a |
| Cualquier otro | n/a | Authenticated | n/a | `401` |

## Reglas de validacion

| Campo | Regla |
|---|---|
| `username` | Entre 3 y 30 caracteres: letras, números y `_` |
| `email` | Correo electrónico valido, hasta 255 caracteres |
| `password` | Entre 8 y 72 caracteres (limite de BCrypt) |
| `displayName` | Opcional, hasta 50 caracteres. Por defecto, utiliza el nombre de usuario |

## Token

- Firmado con HS256 utilizando un secreto de al menos 32 bytes (`JWT_SECRET`, leido desde `.env` y nunca incluido en Git)
- Claims: `sub` (ID del usuario), `username`, `iat` y `exp`
- Duracion: 60 minutos, configurable mediante (`app.security.jwt.expiration-minutes`).
- Respuesta de `/api/auth/login`:

```json
{
  "accessToken": "eyJ...",
  "tokenType": "Bearer",
  "expiresIn": 3600
}
```

## Errores

Los errores utilizan el formato estandar `ProblemDetail` (RFC 9457, `application/problem+json`):

```json
{
  "type": "about:blank",
  "title": "Conflict",
  "status": 409,
  "detail": "Username already in use",
  "instance": "/api/auth/register"
}
```

Los errores de validacion (`400`) añaden un objeto `errors` con un mensaje por cada campo no valido

## Decisiones de diseño

- **Sin estado (*stateless*):** no se utilizan sesiones HTTP ni cookies, por lo que la proteccion CSRF esta deshabilitada. El token se envia en la cabecera `Authorization`.
- **Spring Security Resource Server en lugar de un filtro escrito manualmente:** Spring valida la firma y la fecha de expiracion. Ademas, el mismo decodificador se utilizara para autenticar las conexiones WebSocket en la fase 5
- **BCrypt** para las contraseñas. Unicamente se almacena el hash de cada contraseña.
- **Error de inicio de sesión generico:** un nombre de usuario incorrecto y una contraseña incorrecta devuelven el mismo `401`, evitando que el endpoint revele que nombres de usuario existen. El registro si informa de los duplicados (`409`).
- **ID del usuario como `sub`:** el identificador nunca cambia y los servicios lo obtienen directamente de la autenticacion.
- **Autorizacion:** en esta fase, todos los usuarios autenticados tienen los mismos permisos. El acceso a conversaciones y salas se basa en la pertenencia a ellas y se incorpora con la API REST (fase 4), ademas de revisarse en la fase 7.
- **Funcionalidades aplazadas intencionadamente:** tokens de renovacion (*refresh tokens*) y cierre de sesion (en su lugar, los tokens de acceso tienen una duracion limitada), inicio de sesion mediante correo electronico, verificacion del correo electronico, restablecimiento de contraseñas y limitacion de peticiones (*rate limiting*) (fase 7).