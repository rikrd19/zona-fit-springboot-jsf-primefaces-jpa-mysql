# Zona Fit (GYM) — Spring Boot + JSF/PrimeFaces

Sistema de gestión de clientes para un gimnasio. El proyecto evoluciona desde una aplicación de consola y escritorio (Swing) hasta una **aplicación web** con arquitectura en capas, persistencia en **MySQL** y UI con **PrimeFaces**.

> Proyecto desarrollado en el marco del curso *Java de Cero a Experto* (Udemy), integrando el stack empresarial Java moderno con interfaces web JSF.

---

## Stack tecnológico

| Capa | Tecnología |
|------|------------|
| Lenguaje | Java 21 |
| Framework | Spring Boot 3.1.2 |
| Vista web | JSF 4 (Mojarra) + PrimeFaces 13 |
| Integración JSF/Spring | JoinFaces 5.1.2 |
| Persistencia | Spring Data JPA + Hibernate 6 |
| Base de datos | MySQL 8 |
| Utilidades | Lombok, PrimeFlex |
| Build | Maven |
| UI escritorio (opcional) | Java Swing + FlatLaf |

---

## Capturas de pantalla

### Tablero principal — Listado de clientes
![Tablero principal](assets/tablero_principal.png)

### Agregar cliente
![Agregar cliente](assets/anadir_cliente.png)

### Editar cliente
![Editar cliente](assets/editar_cliente.png)

### Eliminar cliente (confirmación)
![Eliminar cliente](assets/eliminar_cliente.png)

---

## Funcionalidades (módulo web)

- Listado de clientes en `p:dataTable`
- Alta de clientes (modal)
- Edición de clientes (modal + `setPropertyActionListener`)
- Eliminación con `p:confirmDialog`
- Notificaciones con `p:growl`
- Menú `p:menubar` con recarga AJAX
- Tema oscuro PrimeFaces configurable (`vela`, `luna-amber`, etc.)

---

## Arquitectura

```
index.xhtml  →  IndexControlador  →  ClienteServicio  →  ClienteRepositorio  →  MySQL
   (Vista)         (JSF Bean)           (@Service)           (JPA)
```

**Flujo al guardar un cliente:**

1. El usuario pulsa **Guardar** en el `p:dialog`.
2. JSF invoca `IndexControlador.guardarCliente()`.
3. El controlador delega en `ClienteServicio`.
4. `ClienteRepositorio` persiste con JPA/Hibernate.
5. PrimeFaces actualiza la tabla y muestra mensajes vía AJAX.

---

## Estructura del proyecto

```
src/main/java/group/avila/zona_fit/
├── ZonaFitWeb.java              # Main — aplicación web (usar este)
├── ZonaFitSwing.java            # Main — Swing (legacy del curso)
├── ZonaFitApplication.java      # Main — consola (legacy del curso)
├── controlador/
│   └── IndexControlador.java    # Managed Bean JSF (@ViewScoped)
├── modelo/
│   └── Cliente.java             # Entidad JPA
├── repositorio/
│   └── ClienteRepositorio.java  # Spring Data JPA
└── servicio/
    ├── IClienteServicio.java
    └── ClienteServicio.java

src/main/resources/
├── application.yaml             # Spring + JoinFaces + MySQL
└── META-INF/resources/
    └── index.xhtml              # Vista principal JSF/PrimeFaces
```

---

## Paso a paso — qué se construyó

### Fase 1: Backend con Spring Boot + JPA

1. Proyecto Spring Boot con `spring-boot-starter-data-jpa`.
2. Entidad `Cliente` mapeada a tabla MySQL (`id`, `nombre`, `apellido`, `membresia`).
3. `ClienteRepositorio` extendiendo `JpaRepository<Cliente, Integer>`.
4. `ClienteServicio` con operaciones CRUD.
5. Configuración de datasource en `application.yaml`.

### Fase 2: Interfaces alternativas (curso)

| Clase | Tipo | Descripción |
|-------|------|-------------|
| `ZonaFitApplication` | Consola | Menú interactivo en terminal |
| `ZonaFitSwing` | Escritorio | Formulario Swing con `ZonaFitForma` |
| `ZonaFitWeb` | **Web** | Punto de entrada final del proyecto |

### Fase 3: Integración JSF/PrimeFaces (JoinFaces)

1. Dependencia `primefaces-spring-boot-starter` en `pom.xml`.
2. Plugin `joinfaces-maven-plugin` para escaneo de beans JSF.
3. Clase principal `ZonaFitWeb` con `@SpringBootApplication`.
4. Vista `index.xhtml` en `META-INF/resources/`.

### Fase 4: Capa de presentación web

1. **`IndexControlador`**: bean `@Component` + `@ViewScoped`, inyecta `IClienteServicio`.
2. **`p:dataTable`**: `value` = lista, `var` = cliente por fila.
3. **Columnas**: Id, Nombre, Apellido, Membresía.
4. **`p:dialog`**: formulario modal para crear/editar.
5. **`p:confirmDialog`**: confirmación antes de eliminar.
6. **AJAX**: `update`, `actionListener`, `PrimeFaces.current().ajax().update()`.
7. **Tema**: `joinfaces.primefaces.theme` en YAML.

---

## Requisitos previos

- JDK 21+
- Maven 3.8+ (o usar `./mvnw`)
- MySQL 8 (local o Docker)
- IntelliJ IDEA (recomendado) u otro IDE Java

---

## Base de datos

```sql
CREATE DATABASE IF NOT EXISTS zona_fit_deb;
USE zona_fit_deb;

CREATE TABLE cliente (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    apellido VARCHAR(100),
    membresia INT NOT NULL
);
```

### MySQL con Docker (ejemplo)

```bash
docker run -d --name mysql-zonafit \
  -e MYSQL_ROOT_PASSWORD=tu_password \
  -e MYSQL_DATABASE=zona_fit_deb \
  -p 3306:3306 \
  mysql:8
```

---

## Configuración

La configuración está en `src/main/resources/application.yaml`. Las credenciales de BD se leen de **variables de entorno** para no exponer datos sensibles:

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/zona_fit_deb?useSSL=false&serverTimezone=UTC
    username: ${DB_USERNAME:root}
    password: ${DB_PASSWORD:}

joinfaces:
  primefaces:
    theme: vela
```

### Configurar credenciales (antes de ejecutar)

**Opción A — Variables de entorno:**

```bash
export DB_USERNAME=root
export DB_PASSWORD=tu_password
```

**Opción B — En IntelliJ (Run Configuration → Environment variables):**

```
DB_USERNAME=root;DB_PASSWORD=tu_password
```

---

## Cómo ejecutar

### Aplicación web

**IntelliJ IDEA**

1. Main class: `group.avila.zona_fit.ZonaFitWeb`
2. Espera: `Started ZonaFitWeb` y `http-nio-8080`
3. Navegador: http://localhost:8080/index.xhtml

**Maven**

```bash
./mvnw spring-boot:run -Dspring-boot.run.mainClass=group.avila.zona_fit.ZonaFitWeb
```

### Errores frecuentes

| Error | Causa | Solución |
|-------|--------|----------|
| `Port 8080 was already in use` | Otra instancia activa | Detener proceso anterior |
| `ERR_CONNECTION_REFUSED` | App no corriendo | Ejecutar `ZonaFitWeb` |
| `NoSuchBeanDefinitionException: ZonaFitForma` | Se ejecutó Swing | Usar `ZonaFitWeb` |

---

## Conceptos clave JSF/PrimeFaces

| Atributo | Significado |
|----------|-------------|
| `value="#{indexControlador.clientes}"` | La **lista** completa |
| `var="cliente"` | **Un elemento** por fila |
| `widgetVar="clientesTabla"` | Nombre en **JavaScript** (`PF('clientesTabla')`) |
| `update="forma-clientes:clientes-tabla"` | Componentes a refrescar vía AJAX |

---

## Autor

**Ricardo Ávila** — [GitHub](https://github.com/rikrd19)

Proyecto de aprendizaje Java / Spring Boot — Curso *Java de Cero a Experto* (Udemy).
