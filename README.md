# 🏗️ TIV Scraper API (Motor de Ingesta)

Este proyecto es el motor de ingesta automatizado (ETL) encargado de extraer la totalidad de los datos del CRM legacy "TecnoGestión" para poblar la base de datos del nuevo **CRM Berraz V2**.

El sistema utiliza una arquitectura de **Monolito Modular** en Spring Boot, donde cada desarrollador es responsable de un dominio de datos específico.

---

## 🛠️ Stack Tecnológico

| Componente | Tecnología | Versión |
| :--- | :--- | :--- |
| **Lenguaje** | Java (JDK) | **17** (Recomendado) |
| **Framework** | Spring Boot | **3.4.12** |
| **Base de Datos** | PostgreSQL | 18 |
| **Scraping** | Selenium + WebDriverManager | Latest |
| **Configuración** | Dotenv (Variables de Entorno) | Latest |
| **Utils** | Lombok | Latest |

---

## 👥 SQUAD: División de Responsabilidades

Para mantener el orden, el proyecto se divide en **4 Secciones (Módulos)**. Cada desarrollador tiene autoridad sobre su módulo y debe respetar los paquetes de los demás.

| Sección (Module) | Responsable | Alcance Técnico |
| :--- | :--- | :--- |
| **`Property`** | **Erick** | Scraping de Fichas de Propiedades, Multimedia, Arquitectura Core (`DriverConfig`, `AuthService`). |
| **`Administration`** | **Moises** | Listados de Clientes, Propietarios, Perfiles de Asesores, Asignaciones. |
| **`Entrepreneurship`** | **S/A** | Scraping de Emprendimientos (Fichas Madre) y Unidades Funcionales (Hijos). |
| **`Helper`** | **S/A** | Infraestructura (Wasabi S3), Reportes de Calidad, Exportación JSON/CSV, Soporte General. |

---

## 📏 Development Guidelines (Normas de Desarrollo)

⚠️ **IMPORTANTE:** Para mantener la consistencia del proyecto, es obligatorio seguir el **Manual de Convenciones de Desarrollo CRM Berraz - Backend**.
🔗 [Ver Manual en Linear](https://linear.app/metodokorex/issue/CRM-4/manual-de-convenciones-de-desarrollo-crm-berraz-backend)

### 1. Idioma del Código (Language)
Aunque este README y la documentación interna están en español, **TODO EL CÓDIGO DEBE ESTAR EN INGLÉS**.
* **Clases:** `PropertyService` (No `ServicioPropiedad`)
* **Métodos:** `extractPrice()` (No `extraerPrecio`)
* **Variables:** `clientList` (No `listaClientes`)
* **Comentarios:** Preferiblemente en inglés técnico, pero se acepta español si la lógica es muy compleja.

### 2. Flujo de Trabajo GIT (Workflow)
Seguiremos estrictamente **Conventional Commits** y nomenclatura de ramas en **INGLÉS**.

#### Nomenclatura de Ramas
Formato: `type/Module-description-in-english-autor`

* `feat/Property-extract-photos-erick` (✅ Correcto)
* `feat/Propiedad-extraer-fotos` (❌ Incorrecto - Mezcla idiomas)
* `fix/Administration-client-selector-moy` (✅ Correcto)

#### Tipos de Commits
* **`feat`**: New features.
* **`fix`**: Bug fixes.
* **`refactor`**: Code changes that neither fix a bug nor add a feature.
* **`docs`**: Documentation only changes.
* **`chore`**: Maintainance tasks (pom.xml, .gitignore).

**Ejemplo de Commit Message:**
> `feat(Property): add logic to parse garage details from HTML`

---

## 🚀 Configuración del Entorno (Setup)

Sigue estos pasos para levantar el proyecto en tu máquina local.

### 1. Variables de Entorno (.env)
El proyecto **NO arranca** sin credenciales. Crea un archivo llamado `.env` en la raíz del proyecto (al lado del `pom.xml`) con el siguiente contenido:

```env
# Server Config
SERVER_PORT=8080
APP_NAME=tiv-tecngest

# Local PostgreSQL Database
DB_URL=jdbc:postgresql://localhost:5432/tu_bd_creada
DB_USER=postgres
DB_PASS=tu_password_local

# Legacy CRM Credentials (TecnoGestión)
# IMPORTANTE: Usar la URL específica del cliente (tiv_berraz), NO la genérica.
TIV_LOGIN_URL=[https://tiv.tecnogestion.com.ar/tiv_berraz/login.php](https://tiv.tecnogestion.com.ar/tiv_berraz/login.php)
TIV_USER=usuario_proporcionado
TIV_PASS=password_proporcionado
```
---

### 2. Configuración del IDE (IntelliJ / VS Code)
Para que el IDE lea el archivo .env:
* VS Code: Asegúrate de tener la configuración "envFile": "${workspaceFolder}/.env" en tu launch.json.
* IntelliJ: Instala el plugin "EnvFile" y actívalo en la configuración de ejecución (Run Configuration).

### 3. Base de Datos
Crea una base de datos vacía llamada TIV-BERRAZ en tu PostgreSQL local(O el nombre que gustes).
* No necesitas correr scripts SQL. Al iniciar la app, Hibernate creará las tablas automáticamente basándose en las Entidades Java.

---

### 📂 Estructura de Paquetes
Mantengamos el código ordenado según los módulos asignados **(EJEMPLO)**:
```Estructura
src/main/java/api/scraping/tiv_tecngest/
├── config/             # Global Config (DriverConfig, EnvConfig)
├── service/            # Shared Services (TivAuthService)
├── property/           # 🏰 MODULE ERICK
│   ├── controller/
│   ├── service/
│   └── model/
├── administration/     # 🛡️ MODULE MOISES
│   ├── controller/
│   ├── service/
│   └── model/
├── entrepreneurship/   # 🏢 MODULE ZAMORA
│   ├── controller/
│   ├── service/
│   └── model/
└── helper/             # 🔧 MODULE SAMUEL
    ├── service/        # (WasabiService, ExportService)
    └── util/           # Shared Utils
```

# ⚠️ Reglas de Oro (Golden Rules)
* **AuthService es Sagrado: Nadie modifica TivAuthService sin consultar a Erick. Es el núcleo del login.**
* **Inyección de Dependencias: Prohibido instanciar new ChromeDriver(). Deben inyectar TivAuthService y usar getAuthenticatedDriver().**
* **Delays Tácticos: El sistema legacy es lento. Usen Thread.sleep(1000) o WebDriverWait explícitos.**
* **Seguridad: El archivo .env está en el .gitignore. NUNCA lo suban al repositorio.**

¡Feliz scraping! 🚀
