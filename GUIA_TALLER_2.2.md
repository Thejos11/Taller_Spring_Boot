# Guía de Taller Práctico: (Sesión 2.2)

## 1. Ficha Técnica del Taller

| Campo | Detalles |
| :--- | :--- |
| **Módulo** | Módulo 2: Persistencia de Datos |
| **Sesión** | Sesión 2.2. Gestión de Bases de Datos mediante JPA y MySQL |
| **Duración** | 75 Minutos (Taller Práctico de Laboratorio) |
| **Proyecto Integrador** | TaskFlow API (Migración H2 -> MySQL 8.x) |
| **Tecnologías** | Java 17+, Spring Boot 3.x, Spring Data JPA, MySQL 8.x, MySQL Connector/J |

---

## 2. Contexto Didáctico y Justificación Arquitectónica

En la **Sesión 2.1** utilizamos H2 Database en memoria para comprender la teoría del mapeo objeto-relacional (ORM) sin la sobrecarga de instalar un motor externo.

En esta **Sesión 2.2**, daremos el paso hacia un entorno de producción relacional adoptando **MySQL 8.x**. Esto le permite a los estudiantes experimentar:

1. **La independencia de la base de datos que ofrece JPA:** el código Java de las entidades (`Task` y `Category`) no cambia en absoluto al cambiar el motor subyacente.
2. **La sustitución del driver:** cambio del motor H2 por `MySQL Connector/J` en `pom.xml`.
3. **El ajuste de parámetros de conexión:** dialectos (`MySQLDialect`) y credenciales dentro del archivo `application.yaml`.
4. **La abstracción total del acceso a datos:** mediante `JpaRepository`, métodos de consulta derivados (*Derived Query Methods*) y transacciones con `@Transactional`.

---

## 3. Configuración del Proyecto (Paso a Paso)

### Paso 1: Actualización de Dependencias en `pom.xml`
Reemplazar la dependencia de H2 por el conector oficial de MySQL:

```xml
<dependency>
    <groupId>com.mysql</groupId>
    <artifactId>mysql-connector-j</artifactId>
    <scope>runtime</scope>
</dependency>
```

### Paso 2: Parametrización en `src/main/resources/application.yaml`
Configurar las propiedades relacionales para conectar a MySQL:

```yaml
server:
  port: 8081

spring:
  application:
    name: TaskFlow API
  # Conexión a Base de Datos Relacional MySQL
  datasource:
    url: jdbc:mysql://localhost:3306/taskflowdb?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
    driver-class-name: com.mysql.cj.jdbc.Driver
    username: root
    password: rootpassword
  # Configuración JPA para MySQL
  jpa:
    database-platform: org.hibernate.dialect.MySQLDialect
    hibernate:
      ddl-auto: update
    show-sql: true
    properties:
      hibernate:
        format_sql: true

taskflow:
  environment: Desarrollo Local (MySQL)
  max-tasks: 100
```

---

## 4. Implementación de Repositorios y Servicios JPA

### Paso 3: Definición del Repositorio `TaskRepository`
Crear la interfaz `com.taskflow.api.repository.TaskRepository` haciendo uso de búsquedas derivadas (*Derived Query Methods*):

```java
package com.taskflow.api.repository;

import com.taskflow.api.model.Task;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TaskRepository extends JpaRepository<Task, Long> {
    // Derived Query Methods (Spring Data genera el SQL automáticamente)
    List<Task> findByCompleted(boolean completed);
    List<Task> findByTitleContainingIgnoreCase(String title);
}
```

### Paso 4: Capa de Servicio `TaskService` con Gestión de Transacciones
Actualizar `com.taskflow.api.service.TaskService` para operar sobre MySQL:

```java
package com.taskflow.api.service;

import com.taskflow.api.model.Task;
import com.taskflow.api.repository.TaskRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class TaskService {

    private final TaskRepository taskRepository;

    // Inyección de dependencias por constructor
    public TaskService(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    @Transactional(readOnly = true)
    public List<Task> getAllTasks() {
        return taskRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Optional<Task> getTaskById(Long id) {
        return taskRepository.findById(id);
    }

    @Transactional
    public Task createTask(String title, String description) {
        Task task = new Task(title, description);
        return taskRepository.save(task);
    }

    @Transactional
    public Optional<Task> markAsCompleted(Long id) {
        return taskRepository.findById(id).map(task -> {
            task.setCompleted(true);
            return taskRepository.save(task);
        });
    }

    @Transactional(readOnly = true)
    public List<Task> filterTasks(Boolean completed, String searchTitle) {
        if (completed != null) {
            return taskRepository.findByCompleted(completed);
        }
        if (searchTitle != null && !searchTitle.isBlank()) {
            return taskRepository.findByTitleContainingIgnoreCase(searchTitle);
        }
        return taskRepository.findAll();
    }
}
```

---

## 5. Guía del Taller Práctico y Reto (75 Minutos)

### Consignas para los Estudiantes:
1. **Verificación de la BD en MySQL:** Garantizar que el servicio local de MySQL esté activo o que la propiedad `createDatabaseIfNotExist=true` esté habilitada en la URL JDBC.
2. **Repositorio de Categorías (Reto):** Crear la interfaz `CategoryRepository` extendiendo de `JpaRepository<Category, Long>` e incorporar el método derivado:
   ```java
   package com.taskflow.api.repository;

   import com.taskflow.api.model.Category;
   import org.springframework.data.jpa.repository.JpaRepository;
   import org.springframework.stereotype.Repository;

   @Repository
   public interface CategoryRepository extends JpaRepository<Category, Long> {
       boolean existsByNameIgnoreCase(String name);
   }
   ```

### Criterio de Éxito:
Los estudiantes deben comprobar que las tablas `tasks` y `categories` se hayan creado físicamente en MySQL con sus llaves primarias autoincrementales, y que los endpoints HTTP expuestos persistan y filtren información en la base de datos MySQL real.

---

## 6. Endpoints HTTP para Pruebas (curl / PowerShell)

### 1. Listar todas las tareas:
```bash
curl -X GET http://localhost:8081/api/v1/tasks
```

### 2. Crear una nueva tarea:
```bash
curl -X POST http://localhost:8081/api/v1/tasks \
  -H "Content-Type: application/json" \
  -d '{"title": "Configurar MySQL", "description": "Conectar Spring Boot con MySQL 8.x"}'
```

### 3. Marcar tarea como completada:
```bash
curl -X PATCH http://localhost:8081/api/v1/tasks/1/complete
```

### 4. Filtrar tareas por estado o título:
```bash
curl -X GET "http://localhost:8081/api/v1/tasks?completed=true"
curl -X GET "http://localhost:8081/api/v1/tasks?search=MySQL"
```

### 5. Verificar estadísticas generales:
```bash
curl -X GET http://localhost:8081/api/v1/stats
```

### 6. Comprobar existencia de categorías (Reto):
```bash
curl -X GET "http://localhost:8081/api/v1/categories/exists?name=Trabajo"
```
