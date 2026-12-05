# Tutorías: app multiplataforma (KMP)

Esta app sirve para que un alumno agende asesorías con sus profesores. Funciona en **Android** y en **Web** con el mismo código de interfaz.

| Pieza | Tecnología |
|---|---|
| Frontend (Android + Web) | Kotlin Multiplatform + Compose Multiplatform (Material 3) |
| Backend (API REST) | Ktor 3 + Exposed |
| Base de datos | MySQL 8 |
| Despliegue | Railway (backend + MySQL) |
| Control de versiones | GitHub |

---

## 1. Estructura: backend y frontend separados

```
TutoriasApp/
├── backend/                ← Proyecto Gradle INDEPENDIENTE (se despliega en Railway)
│   ├── Dockerfile
│   └── src/main/kotlin/com/tutorias/backend/
│       ├── Application.kt          → arranque del servidor
│       ├── database/               → conexión MySQL, tablas, datos iniciales
│       ├── models/                 → DTOs (JSON)
│       ├── repository/             → consultas SQL (Exposed)
│       ├── routes/                 → endpoints /api/...
│       └── plugins/                → JSON, CORS, errores, rutas
├── frontend/               ← Proyecto Gradle INDEPENDIENTE (Android Studio)
│   ├── androidApp/         → MainActivity (solo lanza App())
│   └── composeApp/
│       └── src/
│           ├── commonMain/ → TODA la UI y lógica compartida
│           │   ├── App.kt              → raíz + navegación adaptable
│           │   ├── navegacion/         → Pantalla (rutas) + Navegador (pila)
│           │   ├── data/               → TutoriasApi (Ktor Client), modelos
│           │   ├── viewmodel/          → ViewModels con StateFlow
│           │   └── ui/                 → pantallas, componentes, tema, íconos
│           ├── androidMain/→ motor HTTP Android, botón atrás
│           └── wasmJsMain/ → main() web, index.html
└── database/schema.sql     ← Script de MySQL (documentación)
```

El frontend **nunca** se conecta a MySQL. Solo habla con la API por HTTP mediante `TutoriasApi`.

---

## 2. Correr en local

### Backend
1. Ten MySQL corriendo en `localhost:3306`, con usuario `root` y contraseña vacía. Si tu contraseña es otra, defínela con la variable de entorno `DB_PASSWORD`.
2. En Android Studio o IntelliJ abre la carpeta **`backend`** y ejecuta `Application.kt`, o bien desde la terminal:
   ```
   cd backend
   ./gradlew run
   ```
3. Al arrancar, el backend crea la base `tutorias`, sus tablas y los datos de ejemplo.
4. Para probar que responde, abre http://localhost:8081/api/materias

> El backend usa el puerto **8081** en local porque el 8080 lo ocupa el servidor de la versión web.

### Frontend
1. En Android Studio usa **File → Open → `TutoriasApp/frontend`** y espera a que termine el Gradle Sync.
2. **Android:** ejecuta la configuración `androidApp` en un emulador. El emulador ve tu PC en `10.0.2.2:8081`.
3. **Web:** ejecuta esto en la terminal:
   ```
   cd frontend
   ./gradlew :composeApp:wasmJsBrowserDevelopmentRun
   ```
   Se abre http://localhost:8080
4. Para entrar usa el usuario demo `alumno@demo.com` con la contraseña `123456`.

---

## 3. Subir a GitHub

Desde Android Studio, con el proyecto `frontend` abierto, puedes subir **toda** la carpeta `TutoriasApp`. Desde una terminal ubicada en `TutoriasApp/` sería así:

```
git init
git add .
git commit -m "Proyecto Tutorías: backend Ktor + frontend KMP"
git branch -M main
git remote add origin https://github.com/TU_USUARIO/TutoriasApp.git
git push -u origin main
```

---

## 4. Desplegar en Railway

1. En https://railway.app selecciona **New Project → Deploy from GitHub repo** y elige `TutoriasApp`.
2. En el servicio creado, entra a **Settings → Root Directory** y escribe `/backend`. Railway detecta el `Dockerfile`.
3. En el mismo proyecto agrega una base de datos con **+ New → Database → MySQL**.
4. En el servicio del backend abre **Variables** y agrega referencias a las variables del servicio MySQL:
   `MYSQLHOST`, `MYSQLPORT`, `MYSQLUSER`, `MYSQLPASSWORD`, `MYSQLDATABASE`.
   Un ejemplo: `MYSQLHOST = ${{MySQL.MYSQLHOST}}`.
5. En **Settings → Networking → Generate Domain** se genera algo como `https://tutorias-production.up.railway.app`.
6. En `frontend/composeApp/src/commonMain/kotlin/com/tutorias/app/data/ApiConfig.kt` haz dos cambios:
   ```kotlin
   const val RAILWAY_URL = "https://tutorias-production.up.railway.app"
   const val USAR_RAILWAY = true
   ```

---

## 5. Endpoints de la API

| Método | Ruta | Qué hace |
|---|---|---|
| POST | `/api/auth/registro` | Crea una cuenta |
| POST | `/api/auth/login` | Inicia sesión |
| GET | `/api/materias` | Lista las materias, con su número de tutores |
| POST / PUT / DELETE | `/api/materias[/{id}]` | Hace el CRUD de materias |
| GET | `/api/tutores?materiaId=1` | Lista los tutores de una materia |
| GET | `/api/tutores/{id}` | Devuelve el detalle de un tutor |
| GET | `/api/tutores/{id}/horarios?fecha=2026-12-10` | Indica qué horarios están libres u ocupados |
| GET | `/api/calendario` | Devuelve los próximos 10 días hábiles |
| GET | `/api/sesiones?alumnoId=1` | Lista las sesiones del alumno |
| POST | `/api/sesiones` | Agenda una sesión y valida que el horario siga libre (si no, responde 409) |
| PUT | `/api/sesiones/{id}/estado` | Cambia el estado de una sesión, por ejemplo a cancelada |
| DELETE | `/api/sesiones/{id}` | Elimina una sesión |

## 6. Base de datos (4 tablas)

`usuarios`, `materias`, `tutores` y `sesiones`. Sus relaciones son:
- Una materia tiene muchos tutores: `tutores.materia_id`.
- Un usuario tiene muchas sesiones: `sesiones.alumno_id`.
- Un tutor tiene muchas sesiones: `sesiones.tutor_id`.

---

## 7. Navegación y UI/UX (para la exposición)

**Mapa de pantallas:**
```
Login ─► Registro
  │
  ▼
[Inicio] [Materias] [Mis sesiones] [Perfil]     ← pestañas
              │
              ▼
        Tutores de la materia ─► Detalle del tutor ─► Agendar (día → hora → tema) ─► Diálogo de éxito ─► Mis sesiones
```

- **Navegación con pila:** el archivo `Navegador.kt` usa `ir()` para avanzar y `regresar()` para volver. `cambiarPestana()` reinicia la pila en esa pestaña. En Android, el botón atrás del sistema llama a `regresar()`.
- **Diseño adaptable:**
  - En celular (menos de 840 dp de ancho) se usa `NavigationBar` abajo.
  - En web o tablet (840 dp o más) se usa `NavigationRail` a un lado y el contenido se limita a un ancho cómodo.
  - Las cuadrículas usan `GridCells.Adaptive`, así que muestran 1 columna en el celular y varias en el navegador.
- **Animaciones:** las pantallas entran desde la derecha al avanzar y desde la izquierda al regresar (`AnimatedContent`).
- **Estados de pantalla:** todas las pantallas que cargan datos manejan *Cargando*, *Error con reintentar* y *Vacío con acción*.
- **Prevención de errores:**
  - Los horarios ocupados aparecen tachados y no se pueden elegir.
  - El botón *Confirmar* solo se activa cuando el formulario está completo.
  - Antes de cancelar o salir se pide confirmación.
- **Retroalimentación:** se muestran Snackbars, diálogos de éxito y un indicador de carga en los botones.

## 8. Cómo funciona Compose aquí (patrón MVVM)

```
Pantalla (@Composable) ──evento──► ViewModel ──suspend──► TutoriasApi ──HTTP──► Ktor ──SQL──► MySQL
        ▲                              │
        └──── collectAsState() ◄── StateFlow<UiState>
```

- **ViewModel:** guarda el estado en un `MutableStateFlow` y lo expone como un `StateFlow` de solo lectura.
- **Pantalla:** lee ese estado con `collectAsState()`. Cuando el estado cambia, Compose **recompone** la pantalla automáticamente.
- **`remember` / `mutableStateOf`:** se usan para el estado local de la UI, como los diálogos.
- **`LaunchedEffect`:** recarga los datos al entrar a una pantalla.
- **`expect` / `actual`:** el código común declara qué necesita y cada plataforma lo implementa. Por ejemplo, el motor HTTP es Android en el celular y Js en la web.
