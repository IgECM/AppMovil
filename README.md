# Kaiju — Gestión y trazabilidad de inventario

Aplicación académica Android desarrollada con Kotlin y Jetpack Compose. Kaiju permite consultar y administrar productos, registrar movimientos y ventas, controlar existencias, consultar el catálogo externo y conservar una copia local de consulta cuando no hay conexión.

## Integrantes

- Ignacio Cárdenas
- Vicente Araya
- Tomás Gaete

## Funcionalidades

- Registro y inicio de sesión con JWT.
- Recuperación y restablecer contraseña.
- Consulta y modificación del perfil.
- Cuatro roles, cada uno con permisos distintos: ADMINISTRADOR, ENCARGADO_INVENTARIO, VENDEDOR y CLIENTE.
- Creación, consulta, edición y eliminación de productos, dependiendo de permisos.
- Alertas visuales cuando las existencias llegan al stock mínimo.
- Registro de entradas, salidas y ventas con stock anterior y posterior.
- Descuento de existencias al registrar ventas.
- Consulta de historial, y de indicadores comerciales: productos más y menos vendidos y ventas por período.
- El telefono guarda los últimos productos, movimientos y ventas que el rol autenticado puede consultar usando ROOM, el cual guarda esto de manera local. WorkManager sincroniza la caché cuando existe conexión.
- Vibración al guardar un producto y boton para compartir el inventario en TXT.
- Transiciones y animaciones de carga en la interfaz.

## Tecnologías

- Android Studio, Kotlin, Jetpack Compose, MVVM, StateFlow y Retrofit.
- Room y WorkManager para consulta offline y sincronización.
- AndroidX Security Crypto para guardar la sesión en preferencias cifradas.
- Java 17, Spring Boot, Maven, Spring Security, JWT, BCrypt y H2.
- JUnit, MockK, Robolectric y JaCoCo.

## Estructura

```text
KaijuProyecto/
├── app/                         Aplicación Android
├── backend/
│   ├── ms-productos/             Productos y existencias (8081)
│   ├── ms-movimientos/           Entradas, salidas y trazabilidad (8082)
│   ├── ms-ventas/                Ventas (8083)
│   └── ms-usuarios/              Registro, JWT y perfiles (8084)
├── keystore/                     
├── keystore.properties           
├── gradle/                       Gradle
├── build.gradle.kts
└── settings.gradle.kts
```

## Microservicios y endpoints principales

| Servicio | Puerto | Endpoints principales |
|---|---:|---|
| Productos | 8081 | `GET/POST /api/productos`, `GET/PUT/DELETE /api/productos/{id}`, `POST /api/productos/{id}/ajustes`, `GET /api/identidad` |
| Movimientos | 8082 | `GET/POST /api/movimientos` |
| Ventas | 8083 | `GET/POST /api/ventas` |
| Usuarios | 8084 | `POST /api/auth/registro`, `POST /api/auth/login`, `POST /api/auth/recuperar`, `POST /api/auth/restablecer`, `GET/PUT /api/usuarios/perfil`, `GET/POST /api/usuarios` (administrador) |

## Permisos por rol

| Operación | ADMINISTRADOR | ENCARGADO_INVENTARIO | VENDEDOR | CLIENTE |
|---|:---:|:---:|:---:|:---:|
| Consultar productos | Sí | Sí | Sí | Sí |
| Crear, editar y eliminar productos | Sí | Sí | No | No |
| Registrar entradas, salidas y ajustes | Sí | Sí | No | No |
| Registrar ventas | Sí | No | Sí | No |
| Consultar movimientos | Sí | Sí | No | No |
| Consultar ventas | Sí | Sí | Sí | No |
| Administrar usuarios | Sí | No | No | No |
| Consultar catálogo público | Sí | Sí | Sí | Sí |

Las cuentas nuevas se quedan con rol CLIENTE.

## Requisitos previos

- JDK 17.
- Maven 3.9 o compatible.
- Android Studio con Gradle JDK 17.
- Teléfono y computador conectados al mismo internet, y que el computador tenga bien configurado el firewall.

## Configuración del backend

Los cuatro servicios deben compartir exactamente el mismo valor de `KAIJU_JWT_SECRET`.

## Cómo ejecutar el backend

1. Se abre `backend/` en IntelliJ.
2. Inicia los cuatro servicios, cada uno en una pantalla distinta.
3. Esperar a que cargue y que se abran los puertos.

## Conexión con Android

La aplicacion busca la base de datos en el internet conectado. Ambos dispositivos deben de estar contectados al mismo internet.

## Pruebas y cobertura

Desde la carpeta `KaijuProyecto/` se ejecuta:

```powershell
.\gradlew.bat :app:testDebugUnitTest
.\gradlew.bat :app:informeCoberturaLogica
```

El informe se hace usando JaCoCo

## Links

- GitHub: https://github.com/IgECM/AppMovil
- Trello: https://trello.com/invite/b/6ad0e58deaf6414da2d7214f/ATTIa7cf53fa540badbf7d1b127e2277f860B3F26DB3/trabajo-desarollo-movil
- Drive: https://drive.google.com/file/d/1nXCghdSdqdtD4OL6iNDZYR8vNCjTlVx1/view?usp=sharing
