# AgroFlow — Frontend Android

Aplicación móvil nativa para Android desarrollada en **Kotlin** y **Jetpack Compose**, diseñada para digitalizar la gestión agrícola de fincas, tareas de campo, personal, inventario, finanzas y comercialización directa mediante una Vitrina Comercial sin intermediarios.

---

## Características principales

### Diseño y experiencia de usuario
- **Sistema visual Apple Liquid Glass (2026)**: superficies translúcidas con bordes especulares, barras superiores flotantes tipo cápsula, tarjetas Bento, avatares circulares con foto real de perfil y paleta **Botanical Emerald** (`#15805A`, `#0B4A35`, `#6EE7B7`, `#F0F8F4`).
- **Iconografía vectorial**: interfaz 100% basada en iconos vectoriales (`Material Icons Extended Rounded`), sin emojis.
- **Animaciones y rendimiento optimizado**: animaciones en fase de dibujo (`graphicsLayer` / `drawBehind` / `drawWithCache`), listas perezosas con claves estables, formateo de moneda cacheado (`es-CO`) y sincronización offline con Room y WorkManager.

### Módulos por rol

| Rol | Funcionalidades disponibles |
| :--- | :--- |
| **Agricultor** | Panel Bento con finca activa, clima en tiempo real, resumen financiero y Top 5 de inventario; gestión de fincas, empleados, inventario, tablero móvil de tareas (con filtros `Todas`, `Pend.`, `Proceso`, `Hechas` y gesto de deslizamiento), ventas, finanzas con exportación, catálogo de publicaciones y edición de perfil con foto. |
| **Trabajador** | Panel de control con fichaje de jornada, resumen de horas y gráfica semanal; gestión móvil de tareas asignadas con reporte de horas y novedades; consulta/descuento de insumos en inventario; resumen de pagos con generación de recibo PDF; perfil editable con foto en sidebar. |
| **Cliente** | Registro con validación de campos, acceso a la **Vitrina Comercial** con filtros por categoría y menor precio, vista en lista o mapa interactivo (OpenStreetMap) y contacto telefónico directo con el productor. |
| **Administrador** | Panel administrativo para la creación y gestión de cuentas de administradores y agricultores. |

---

## Stack tecnológico

- **Lenguaje**: Kotlin `2.2.10` (JVM 11)
- **UI**: Jetpack Compose (BOM `2026.02.01`), Material 3, Material Icons Extended
- **Arquitectura**: MVVM por módulos de funcionalidad (`feature/*` + `core/*`)
- **Red y APIs**: Retrofit `2.11.0`, Gson Converter
- **Almacenamiento y modo offline**: Room `2.7.2` (KSP) + WorkManager `2.10.0`
- **Imágenes**: Coil Compose `2.6.0`
- **Mapas**: OSMDroid `6.1.18`
- **Notificaciones push**: Firebase Cloud Messaging (Firebase BOM `33.1.2`)
- **SDK Android**: `minSdk 24` · `compileSdk 37` · `targetSdk 37`

---

## Estructura del proyecto

```text
app/src/main/java/com/agroflow/
├── AgroFlowApplication.kt          # Inicialización de canales de notificación y WorkManager offline
├── MainActivity.kt                 # Navegación raíz, permisos de notificación y sesión
├── core/
│   ├── RetrofitClient.kt           # Cliente HTTP y servicios API
│   ├── db/                         # Base de datos local Room
│   ├── fcm/                        # Servicio Firebase Cloud Messaging
│   ├── session/SessionManager.kt   # Persistencia y estado reactivo de sesión y perfil
│   ├── sync/OfflineSyncWorker.kt   # Sincronización periódica en segundo plano
│   ├── theme/                      # Color.kt, Theme.kt, Type.kt (Paleta Botanical Emerald)
│   └── ui/                         # LiquidGlassComponents.kt, ShimmerEffect.kt, FormatUtils.kt
└── feature/
    ├── admin/                      # Dashboard y gestión de usuarios administradores
    ├── auth/                       # Landing, Login, Registro de clientes y recuperación
    ├── dashboard/                  # Drawer principal, Bento Home y clima
    ├── empleado/                   # Panel, tareas, inventario y pagos del trabajador
    ├── finance/                    # Balance, tendencia gráfica, movimientos y reportes
    ├── inventory/                  # Gestión de insumos y stock por finca
    ├── personnel/                  # Gestión de fincas y trabajadores
    ├── profile/                    # Edición de datos y carga de foto de perfil
    ├── sales/                      # Registro e historial de ventas
    ├── tasks/                      # Panel móvil de tareas y asignación
    └── vitrina/                    # Vitrina comercial (lista/mapa) y Mis Publicaciones
```

---

## Requisitos y configuración

1. **Android Studio** reciente con JDK 11+ y Android SDK 37 instalado.
2. Clonar el repositorio:
   ```bash
   git clone https://github.com/Agroflow-Team/Agroflow-Frontend.git
   cd Agroflow-Frontend
   ```
3. Verificar que exista el archivo `app/google-services.json` para Firebase Cloud Messaging.
4. La URL base del backend se configura en `app/src/main/java/com/agroflow/core/session/SessionManager.kt` (`baseUrl`).

---

## Compilación y pruebas

### Compilar en modo debug
```powershell
.\gradlew.bat :app:compileDebugKotlin
```

### Generar APK debug
```powershell
.\gradlew.bat :app:assembleDebug
```

### Ejecutar pruebas unitarias
```powershell
.\gradlew.bat :app:testDebugUnitTest
```

Las pruebas unitarias cubren validaciones de registro de clientes (`ClienteRegistrationValidatorTest`) y el formateo/limpieza de metadatos de publicaciones (`FormatUtilsTest`).

---

## Licencia

Proyecto desarrollado por **AgroFlow Team**.
