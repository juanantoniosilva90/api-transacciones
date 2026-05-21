# API de Transacciones Fullstack con VueJS

## Descripción del Proyecto

Sistema completo para procesar transacciones financieras con:
- **Backend**: Spring Boot con Java 17, seguridad JWT, encriptación AES-256
- **Frontend**: Vue.js 3 responsive con validaciones en cliente
- **Base de datos**: H2 (en memoria)
- **Despliegue**: Docker para Azure y otros servicios en la nube

##  Características Principales

 Validación robusta de datos JSON con `@Valid`, `@Regex` y `@RestControllerAdvice`
 Encriptación/Desencriptación AES-256 de datos sensibles
Autenticación con JWT y contraseñas encriptadas con Bcrypt
 Comunicación entre APIs usando OpenFeign
 Persistencia en base de datos H2
 Paginación completa con ordenamiento (JPA)
Frontend responsivo con Vue.js 3
Manejo de excepciones global
Documentación con Swagger/OpenAPI
Docker ready para despliegue en Azure

---

## Requisitos Previos

### Para desarrollo local:
- **Java 17** o superior
- **Maven 3.9+**
- **Node.js 18+** y npm
- **Docker y Docker Compose** (opcional)

### Para Azure:
- Cuenta de Azure
- Azure CLI instalado
- Container Registry (ACR) creado

---

## Instalación y Ejecución

### Opción 1: Ejecución Local (Desarrollo)

#### 1. Backend (Spring Boot)

```bash
# Clonar o extraer el proyecto
cd api-transacciones

# Compilar y ejecutar
mvn clean install
mvn spring-boot:run

# O compilar JAR
mvn clean package
java -jar target/api-transacciones-1.0.0.jar
```

El backend estará disponible en: `http://localhost:8080/api`

#### 2. Frontend (Vue.js)

```bash
# Abrir otra terminal
cd frontend

# Instalar dependencias
npm install

# Ejecutar en modo desarrollo
npm run dev
```

El frontend estará disponible en: `http://localhost:5173`

#### 3. Credenciales de Prueba

Usa estas credenciales en el login:

| Usuario | Contraseña |
|---------|-----------|
| admin | admin123 |
| usuario1 | usuario123 |

---

### Opción 2: Ejecución con Docker Compose

```bash
# Desde la raíz del proyecto
docker-compose up -d

# Ver logs
docker-compose logs -f

# Detener
docker-compose down
```

Accede a:
- Frontend: `http://localhost:5173`
- Backend: `http://localhost:8080/api`
- Swagger: `http://localhost:8080/api/swagger-ui.html`
- H2 Console: `http://localhost:8080/api/h2-console`

---

### Opción 3: Despliegue en Azure

#### A. Construir imagen Docker

```bash
# Compilar imagen
docker build -t api-transacciones:1.0 .

# Etiquetar para ACR
docker tag api-transacciones:1.0 <your-acr>.azurecr.io/api-transacciones:1.0

# Push a Azure Container Registry
az acr login --name <your-acr>
docker push <your-acr>.azurecr.io/api-transacciones:1.0
```

#### B. Desplegar en Azure Container Instances

```bash
az container create \
  --resource-group <your-rg> \
  --name api-transacciones \
  --image <your-acr>.azurecr.io/api-transacciones:1.0 \
  --registry-login-server <your-acr>.azurecr.io \
  --registry-username <username> \
  --registry-password <password> \
  --ports 8080 \
  --environment-variables \
    JWT_SECRET="mySecretKey" \
    ENCRYPTION_SECRET_KEY="myEncryptionKey"
```

#### C. Desplegar en Azure App Service

```bash
# Crear plan de app service
az appservice plan create \
  --name myAppPlan \
  --resource-group <your-rg> \
  --sku B1 \
  --is-linux

# Crear web app
az webapp create \
  --resource-group <your-rg> \
  --plan myAppPlan \
  --name api-transacciones \
  --deployment-container-image-name <your-acr>.azurecr.io/api-transacciones:1.0

# Configurar variables de entorno
az webapp config appsettings set \
  --resource-group <your-rg> \
  --name api-transacciones \
  --settings \
    JWT_SECRET="mySecretKey" \
    ENCRYPTION_SECRET_KEY="myEncryptionKey" \
    WEBSITES_PORT=8080
```

---

##  Endpoints API

### Autenticación

```
POST /api/auth/login
Content-Type: application/json

{
  "usuario": "admin",
  "password": "admin123"
}

Response:
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "usuario": "admin",
  "mensaje": "Login exitoso"
}
```

### Procesar Transacción

```
POST /api/transacciones/api/procesar
Authorization: Bearer <token>
Content-Type: application/json

{
  "operacion": "venta",
  "importe": 1500.50,
  "cliente": "Juan Perez",
  "secreto": "encrypted_data_here"
}

Response:
{
  "id": 1,
  "estatus": "Aprobada",
  "referencia": "262737",
  "operacion": "venta"
}
```

### Consultar Transacciones (Paginación)

```
GET /api/transacciones?page=0&size=10&sortBy=id&direction=DESC
Authorization: Bearer <token>

Response:
{
  "content": [
    {
      "id": 1,
      "operacion": "venta",
      "importe": 1500.50,
      "cliente": "Juan Perez",
      "referencia": "262737",
      "estatus": "Aprobada",
      "fechaCreacion": "2024-01-15T10:30:00"
    }
  ],
  "totalElements": 5,
  "totalPages": 1,
  "number": 0,
  "size": 10,
  "last": true
}
```

### Actualizar Estatus (PATCH)

```
PATCH /api/transacciones/actualizar?id=1&referencia=262737&estatus=cancelar
Authorization: Bearer <token>

Response:
{
  "id": 1,
  "estatus": "Cancelada",
  "referencia": "262737",
  "operacion": "venta"
}
```

---

##  Base de Datos H2

### Acceder a H2 Console

1. Ir a: `http://localhost:8080/api/h2-console`
2. JDBC URL: `jdbc:h2:mem:transaccionesdb`
3. User: `sa`
4. Password: (dejar en blanco)

### Estructura de Tablas

**Tabla: usuarios**
```sql
CREATE TABLE usuarios (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  usuario VARCHAR(255) UNIQUE NOT NULL,
  password VARCHAR(255) NOT NULL
);
```

**Tabla: transacciones**
```sql
CREATE TABLE transacciones (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  operacion VARCHAR(255) NOT NULL,
  importe DECIMAL(19,2) NOT NULL,
  cliente VARCHAR(255) NOT NULL,
  referencia VARCHAR(255) UNIQUE NOT NULL,
  estatus VARCHAR(50) NOT NULL,
  secreto VARCHAR(255) NOT NULL,
  fecha_creacion TIMESTAMP NOT NULL,
  fecha_actualizacion TIMESTAMP
);
```

---

##  Seguridad

### Encriptación AES-256
- **Clave**: Configurada en `application.properties`
- **Algoritmo**: AES/ECB/PKCS5Padding
- **Uso**: Encriptación del campo "secreto" en cliente y desencriptación en servidor

### Bcrypt (Contraseñas)
- **Rondas**: 10 (configurado en Spring Security)
- **Hashing**: Automático en `AuthService`

### JWT
- **Expiración**: 24 horas (configurable)
- **Algoritmo**: HS256
- **Secreto**: 256 caracteres en `application.properties`

### CORS
- **Orígenes permitidos**: `http://localhost:3000`, `http://localhost:5173`
- **Métodos**: GET, POST, PUT, PATCH, DELETE, OPTIONS
- **Headers**: `*` (todos)

---

## Estructura del Proyecto

```
api-transacciones/
├── src/
│   ├── main/
│   │   ├── java/com/transacciones/
│   │   │   ├── ApiTransaccionesApplication.java
│   │   │   ├── entity/
│   │   │   │   ├── Usuario.java
│   │   │   │   └── Transaccion.java
│   │   │   ├── dto/
│   │   │   │   ├── TransaccionRequestDTO.java
│   │   │   │   ├── TransaccionResponseDTO.java
│   │   │   │   ├── TransaccionUpdateDTO.java
│   │   │   │   ├── LoginRequestDTO.java
│   │   │   │   └── LoginResponseDTO.java
│   │   │   ├── repository/
│   │   │   │   ├── UsuarioRepository.java
│   │   │   │   └── TransaccionRepository.java
│   │   │   ├── service/
│   │   │   │   ├── EncryptionService.java
│   │   │   │   ├── JwtService.java
│   │   │   │   ├── AuthService.java
│   │   │   │   ├── TransaccionPrimeraAPIService.java
│   │   │   │   ├── TransaccionSegundaAPIService.java
│   │   │   │   └── TransaccionFeignClient.java
│   │   │   ├── controller/
│   │   │   │   ├── AuthController.java
│   │   │   │   ├── TransaccionPrimeraAPIController.java
│   │   │   │   └── TransaccionSegundaAPIController.java
│   │   │   └── exception/
│   │   │       └── GlobalExceptionHandler.java
│   │   └── resources/
│   │       ├── application.properties
│   │       └── data.sql
│   └── test/
├── frontend/
│   ├── src/
│   │   ├── components/
│   │   ├── views/
│   │   │   ├── LoginView.vue
│   │   │   ├── MainView.vue
│   │   │   ├── RegistroOperacionView.vue
│   │   │   └── ConsultaTransaccionesView.vue
│   │   ├── services/
│   │   │   ├── api.js
│   │   │   └── encryption.js
│   │   ├── App.vue
│   │   ├── main.js
│   │   └── style.css
│   ├── package.json
│   ├── vite.config.js
│   └── index.html
├── pom.xml
├── Dockerfile
├── docker-compose.yml
└── README.md
```

---

## Testing

### Test de Endpoints con cURL

```bash
# Login
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"usuario":"admin","password":"admin123"}'

# Procesar Transacción
curl -X POST http://localhost:8080/api/transacciones/api/procesar \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_TOKEN" \
  -d '{
    "operacion":"venta",
    "importe":1000.00,
    "cliente":"Test Client",
    "secreto":"encrypted_secret"
  }'

# Consultar Transacciones
curl -X GET "http://localhost:8080/api/transacciones?page=0&size=10" \
  -H "Authorization: Bearer YOUR_TOKEN"
```

### Test con Postman

1. Importar endpoints desde `/api/v3/api-docs`
2. Configurar variable `token` en el environment
3. Ejecutar requests en orden

---

##  Configuración Personalizada

### Cambiar Puerto Backend

Editar `application.properties`:
```properties
server.port=8081
```

### Cambiar Expiración JWT

Editar `application.properties`:
```properties
jwt.expiration=3600000  # 1 hora en milisegundos
```

### Cambiar Clave de Encriptación

Editar `application.properties`:
```properties
encryption.secret-key=TU_NUEVA_CLAVE_SECRETA_AQUI
```

### Configurar CORS para otros orígenes

Editar `ApiTransaccionesApplication.java`:
```java
config.addAllowedOrigin("https://mi-dominio.com");
```

---

##  Logs y Debugging

### Ver logs en tiempo real

```bash
# Backend
mvn spring-boot:run -X

# Con Docker Compose
docker-compose logs -f backend
```

### Nivel de Log

Editar `application.properties`:
```properties
logging.level.root=INFO
logging.level.com.transacciones=DEBUG
logging.level.org.springframework.security=DEBUG
```

---

## Problemas Comunes

### Puerto 8080 en uso

```bash
# Cambiar puerto en application.properties
server.port=8081

# O liberar el puerto
lsof -i :8080
kill -9 <PID>
```

### Error de conexión entre APIs

- Verificar que ambas APIs estén ejecutándose
- Revisar URL en `TransaccionFeignClient`
- Revisar configuración de CORS

### Problemas con CORS en frontend

```
Access to XMLHttpRequest blocked by CORS policy
```

Solución: Verificar `CORS_FILTER` en `ApiTransaccionesApplication.java`

### Base de datos vacía

H2 se resetea al reiniciar. Los usuarios se crean automáticamente con `data.sql`

---


---

