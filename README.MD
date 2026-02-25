# Raven Challenge: Calculator API 🧮

Este proyecto consiste en una API REST desarrollada con **Java 17** y **Spring Boot 3.4**, diseñada para realizar operaciones aritméticas con persistencia de datos y seguridad.

---

## 🚀 Decisiones Técnicas

* **Organización en Capas:** Se aplicó un diseño de tres capas (**Controller, Service, Repository**) para garantizar una clara separación de responsabilidades y facilitar el mantenimiento del código.
* **Manejo de Precisión:** Uso de `BigDecimal` para todos los cálculos y almacenamiento de datos, garantizando la exactitud requerida frente a los errores de redondeo de los tipos flotantes tradicionales.
* **Seguridad:** Implementación de **Spring Security** con **JWT (JSON Web Token)**. Cada operación queda vinculada de forma única al usuario autenticado.
* **Persistencia:** Uso de **H2 Database** en memoria con **Spring Data JPA**. Los registros utilizan **UUID** como identificador primario para mejorar la seguridad y evitar la enumeración de recursos.
* **Documentación Activa:** Uso de **OpenAPI 3 (Swagger)** con configuración personalizada para soportar la autorización mediante Bearer Tokens directamente desde la interfaz web.

---

## 📧 Validación de Email (API Externa)

Para el registro de usuarios, se integra la API de **MailboxLayer**.

* **Razón de la elección:** Se eligió por su capacidad de realizar validaciones profundas que van más allá del formato, verificando la disponibilidad real del servidor de correo y detectando cuentas temporales.
* **Lógica de Aceptación:** Un correo se considera válido solo si la API externa confirma:
    1.  **Formato:** Estructura de email sintácticamente correcta.
    2.  **MX Check:** El dominio debe tener registros de servidor de correo (MX) activos.
    3.  **No desechable:** Se rechazan explícitamente correos de proveedores temporales para evitar registros fraudulentos.

---

## 🛠️ Instalación y Configuración

### 1. Clonar y Preparar
```bash
git clone https://github.com/Gaedo1984/calculator-challenge.git
cd calculator-challenge
```

### 2. Configuración de API Key
En el archivo `src/main/resources/application.properties`, debe configurar su propia llave de MailboxLayer:

```properties
external.api.mailboxlayer.key=TU_API_KEY_AQUI
```

### 3. Base de Datos
La base de datos H2 está configurada para ejecutarse en memoria. Al iniciar la aplicación, puede acceder a la consola de gestión en:
`http://localhost:8080/h2-console`

* **JDBC URL:** `jdbc:h2:mem:calculatordb`
* **User:** `sa`
* **Password:** (en blanco)

---

## 📖 Documentación y Pruebas
* **Swagger UI:** Documentación interactiva y prueba de endpoints: [http://localhost:8080/swagger-ui/index.html](http://localhost:8080/swagger-ui/index.html).
* **Postman:** Se adjunta la colección de pruebas en la raíz del proyecto: `Raven_Challenge.postman_collection.json`.

---

## 💻 Ejemplos de Uso (cURL)

### Registro de Usuario:
```bash
curl -X POST http://localhost:8080/api/auth/register \
     -H "Content-Type: application/json" \
     -d '{"username":"gustavo","password":"Password123!","email":"test@gmail.com"}'
```

### Login (Obtención de JWT):
```bash
curl -X POST http://localhost:8080/api/auth/login \
     -H "Content-Type: application/json" \
     -d '{"username":"gustavo","password":"Password123!"}'
```

### Realizar Cálculo (Requiere Token):
```bash
curl -X POST http://localhost:8080/api/calculate \
     -H "Authorization: Bearer <TOKEN_JWT>" \
     -H "Content-Type: application/json" \
     -d '{"operation": "ADDITION", "operandA": 10.5, "operandB": 5.5}'
```

### Consultar Historial Paginado:
```bash
curl -H "Authorization: Bearer <TOKEN_JWT>" \
     "http://localhost:8080/api/history?page=0&size=10&sort=timestamp,desc"
```

---

## 📁 Entregables
* **Código Fuente:** Código Java organizado por capas con gestión de excepciones global.
* **Documentación:** Swagger (OpenAPI 3.0) configurado y funcional.
* **Calidad:** Cobertura de tests unitarios con JUnit 5 y Mockito.
* **Pruebas:** Colección Postman con flujos completos de autenticación y cálculo.
