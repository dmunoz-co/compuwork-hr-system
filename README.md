# CompuWork - Sistema de Gestión de Recursos Humanos

## Descripción

CompuWork es un sistema integral de gestión de recursos humanos desarrollado en Java que permite administrar empleados, organizar departamentos y generar reportes detallados de desempeño. El sistema está diseñado siguiendo los principios de la Programación Orientada a Objetos (POO) y utiliza patrones de diseño modernos para garantizar escalabilidad, mantenibilidad y flexibilidad.

## Características Principales

### 🧑‍💼 Gestión de Empleados
- **Tipos de Empleados**: Soporte para empleados permanentes y temporales con atributos específicos
- **CRUD Completo**: Crear, leer, actualizar y eliminar registros de empleados
- **Asignación Departamental**: Gestión de asignaciones de empleados a departamentos
- **Métricas de Desempeño**: Sistema integral de evaluación con múltiples criterios

### 🏢 Organización de Departamentos
- **Gestión Departamental**: Crear, modificar y eliminar departamentos
- **Gestión de Managers**: Asignación y gestión de gerentes departamentales
- **Visualización de Equipos**: Ver empleados asignados a cada departamento
- **Control Presupuestario**: Gestión de presupuestos departamentales

### 📊 Reportes de Desempeño
- **Reportes Individuales**: Análisis detallado del desempeño de empleados individuales
- **Reportes Departamentales**: Métricas agregadas y análisis de equipos
- **Rankings**: Clasificaciones de empleados y departamentos por desempeño
- **Recomendaciones**: Sugerencias automáticas basadas en métricas de rendimiento

### 🖥️ Interfaz de Usuario
- **Interfaz de Consola Intuitiva**: Menús interactivos fáciles de navegar
- **Datos de Ejemplo**: Datos precargados para demostración inmediata
- **Validación de Entrada**: Validación robusta de datos de usuario
- **Manejo de Errores**: Gestión elegante de errores con mensajes informativos

## Arquitectura del Sistema

### Estructura del Proyecto
```
compuwork-hr-system/
├── src/
│   ├── main/java/com/compuwork/hr/
│   │   ├── model/           # Clases de dominio
│   │   ├── repository/      # Capa de acceso a datos
│   │   ├── service/         # Lógica de negocio
│   │   ├── ui/             # Interfaz de usuario
│   │   └── CompuWorkHRApplication.java
│   └── test/java/com/compuwork/hr/
│       ├── model/          # Tests de modelos
│       ├── repository/     # Tests de repositorios
│       └── service/        # Tests de servicios
├── pom.xml                 # Configuración Maven
└── README.md
```

### Patrones de Diseño Implementados

1. **Repository Pattern**: Abstrae el acceso a datos
2. **Service Layer Pattern**: Encapsula la lógica de negocio
3. **Factory Pattern**: Para la creación de diferentes tipos de empleados
4. **Strategy Pattern**: Para diferentes tipos de cálculos salariales
5. **Observer Pattern**: Para notificaciones de cambios (implícito en el diseño)

### Principios SOLID Aplicados

- **Single Responsibility**: Cada clase tiene una responsabilidad específica
- **Open/Closed**: Extensible para nuevos tipos de empleados sin modificar código existente
- **Liskov Substitution**: Los subtipos de Employee son intercambiables
- **Interface Segregation**: Interfaces específicas y cohesivas
- **Dependency Inversion**: Dependencia de abstracciones, no de implementaciones concretas

## Tecnologías Utilizadas

- **Java 11**: Lenguaje de programación principal
- **Maven**: Gestión de dependencias y construcción del proyecto
- **JUnit 5**: Framework de testing unitario
- **Mockito**: Framework para mocking en tests
- **Jackson**: Serialización/deserialización JSON para persistencia
- **Java Time API**: Manejo moderno de fechas y tiempo

## Instalación y Configuración

### Prerrequisitos
- Java 11 o superior
- Maven 3.6 o superior

### Pasos de Instalación

1. **Clonar o descargar el proyecto**
   ```bash
   # Si tienes git:
   git clone <repository-url>
   cd compuwork-hr-system
   ```

2. **Compilar el proyecto**
   ```bash
   mvn clean compile
   ```

3. **Ejecutar tests**
   ```bash
   mvn test
   ```

4. **Ejecutar la aplicación**
   ```bash
   mvn exec:java -Dexec.mainClass="com.compuwork.hr.ui.ConsoleUI"
   ```

   O alternativamente usando Maven compile + exec:
   ```bash
   mvn compile exec:java -Dexec.mainClass="com.compuwork.hr.ui.ConsoleUI"
   ```

   O compilar y ejecutar directamente:
   ```bash
   mvn compile
   java -cp "target/classes:target/dependency/*" com.compuwork.hr.ui.ConsoleUI
   ```

## Cómo Ejecutar la Aplicación

### Método Recomendado (Maven Exec)

1. **Navegar al directorio del proyecto**
   ```bash
   cd compuwork-hr-system
   ```

2. **Ejecutar directamente con Maven**
   ```bash
   mvn exec:java -Dexec.mainClass="com.compuwork.hr.ui.ConsoleUI"
   ```

### Método Alternativo (Compilar + Ejecutar)

1. **Compilar el proyecto**
   ```bash
   mvn clean compile
   ```

2. **Ejecutar la aplicación**
   ```bash
   java -cp target/classes com.compuwork.hr.ui.ConsoleUI
   ```

### Verificación del Sistema

Antes de ejecutar, puedes verificar que todo funciona correctamente:

```bash
# Ejecutar todos los tests
mvn clean test

# Compilar sin ejecutar
mvn clean compile

# Verificar que no hay errores de compilación
mvn clean validate compile
```

### Salida Esperada

Al ejecutar correctamente, deberías ver:

```
============================================================
    COMPUWORK - SISTEMA DE GESTIÓN DE RECURSOS HUMANOS
============================================================
Bienvenido al sistema de gestión de recursos humanos CompuWork.
Utilice los menús para gestionar empleados, departamentos y reportes.
============================================================

=====================================
MENÚ PRINCIPAL
=====================================
1. Gestión de Empleados
2. Gestión de Departamentos  
3. Reportes de Desempeño
4. Estadísticas del Sistema
0. Salir
=====================================
```

### Solución de Problemas de Ejecución

**Error: "Could not find or load main class"**
```bash
# Solución: Asegurar que el proyecto está compilado
mvn clean compile
```

**Error: "No POM in this directory"**
```bash
# Solución: Verificar que estás en el directorio correcto
pwd
ls -la pom.xml  # Debe mostrar el archivo pom.xml
```

**Error: Maven no encontrado**
```bash
# Verificar instalación de Maven
mvn -version

# Si no está instalado, instalar Maven:
# macOS: brew install maven
# Ubuntu: sudo apt install maven
# Windows: Descargar desde https://maven.apache.org/
```

**Error: Java version incompatible**
```bash
# Verificar versión de Java (debe ser 11+)
java -version

# Si es necesario, instalar Java 11+:
# macOS: brew install openjdk@11
# Ubuntu: sudo apt install openjdk-11-jdk
```

## Uso del Sistema

### Navegación Principal

Al iniciar la aplicación, verás el menú principal:

```
=====================================
  COMPUWORK - SISTEMA DE GESTIÓN DE RRHH
=====================================
MENÚ PRINCIPAL
=====================================
1. Gestión de Empleados
2. Gestión de Departamentos
3. Reportes de Desempeño
4. Estadísticas del Sistema
0. Salir
=====================================
```

### Gestión de Empleados

#### Crear Empleado Permanente
- Proporciona información básica (ID, nombre, email, etc.)
- Configura beneficios específicos (días de vacaciones, seguro médico, bonus)
- El sistema calcula automáticamente el salario anual incluyendo bonificaciones

#### Crear Empleado Temporal
- Información básica similar a empleados permanentes
- Configuración específica de contrato (fecha fin, tipo, tarifa por hora)
- Gestión automática de límites de horas de trabajo

#### Funciones Adicionales
- Búsqueda por ID o nombre
- Asignación a departamentos
- Actualización de métricas de desempeño
- Eliminación con validaciones de integridad

### Gestión de Departamentos

#### Crear Departamento
- Información básica (ID, nombre, descripción)
- Configuración presupuestaria
- Asignación opcional de manager

#### Funciones de Gestión
- Visualización de empleados por departamento
- Cambio de managers
- Estadísticas departamentales en tiempo real
- Eliminación con validaciones (departamento debe estar vacío)

### Reportes de Desempeño

#### Reporte Individual
Incluye:
- Métricas detalladas de desempeño (productividad, calidad, trabajo en equipo, puntualidad)
- Proyectos y tareas completadas
- Puntuación general y clasificación
- Recomendaciones personalizadas

#### Reporte Departamental
Incluye:
- Métricas promedio del departamento
- Distribución de tipos de empleados
- Proyectos totales completados
- Análisis comparativo y recomendaciones

#### Rankings
- Clasificación de empleados por desempeño
- Ranking de departamentos
- Identificación de top performers y áreas de mejora

## Modelo de Datos

### Empleados

#### Empleado Base (Abstract)
```java
- employeeId: String
- firstName: String
- lastName: String
- email: String
- phone: String
- hireDate: LocalDate
- salary: double
- departmentId: String
- performanceMetrics: PerformanceMetrics
```

#### Empleado Permanente
```java
- vacationDays: int
- hasHealthInsurance: boolean
- bonusPercentage: double
```

#### Empleado Temporal
```java
- contractEndDate: LocalDate
- contractType: String
- hourlyRate: double
- maxWorkingHours: int
```

### Métricas de Desempeño
```java
- productivityScore: double (0-100)
- qualityScore: double (0-100)
- teamworkScore: double (0-100)
- punctualityScore: double (0-100)
- projectsCompleted: int
- tasksCompleted: int
- lastEvaluationDate: LocalDate
- evaluatorComments: String
```

### Departamentos
```java
- departmentId: String
- name: String
- description: String
- managerId: String
- employeeIds: List<String>
- budget: double
- location: String
```

## Testing

### Cobertura de Tests
- **Tests Unitarios**: Cobertura completa de modelos, servicios y repositorios
- **Tests de Integración**: Validación de interacciones entre componentes
- **Mocking**: Uso de Mockito para aislar unidades de testing
- **Casos Edge**: Manejo de casos límite y validaciones

### Ejecutar Tests
```bash
# Ejecutar todos los tests
mvn test

# Ejecutar tests con reporte de cobertura
mvn test jacoco:report

# Ver reporte de cobertura
open target/site/jacoco/index.html
```

### Categorías de Tests
1. **Model Tests**: Validación de lógica de dominio
2. **Repository Tests**: Persistencia y recuperación de datos
3. **Service Tests**: Lógica de negocio y validaciones
4. **Integration Tests**: Flujos completos del sistema

## Datos de Ejemplo

El sistema incluye datos precargados para demostración:

### Departamentos
- **IT**: Tecnología de la Información (Piso 3, Presupuesto: $150,000)
- **HR**: Recursos Humanos (Piso 1, Presupuesto: $80,000)
- **SALES**: Ventas y Marketing (Piso 2, Presupuesto: $120,000)

### Empleados
- **Juan Pérez (EMP001)**: Empleado permanente, Manager de IT
- **María González (EMP002)**: Empleada permanente, Manager de HR
- **Carlos Rodríguez (EMP003)**: Empleado temporal, Departamento de Ventas

Todos los empleados incluyen métricas de desempeño preconfiguradas para demostración inmediata de la funcionalidad de reportes.

## Extensibilidad

### Agregar Nuevos Tipos de Empleados
1. Extender la clase `Employee`
2. Implementar métodos abstractos
3. Agregar anotaciones Jackson para serialización
4. Crear tests correspondientes

### Nuevos Tipos de Reportes
1. Extender `PerformanceReportService`
2. Implementar nuevos métodos de generación
3. Agregar opciones en la UI
4. Crear tests de validación

### Nuevas Métricas de Desempeño
1. Extender `PerformanceMetrics`
2. Actualizar cálculos de puntuación general
3. Modificar generación de reportes
4. Actualizar tests y validaciones

## Consideraciones de Seguridad

### Validación de Datos
- Validación de formato de email
- Restricciones en rangos de métricas (0-100)
- Validación de fechas y coherencia temporal
- Prevención de datos nulos o vacíos

### Integridad de Datos
- Validación de referencias entre empleados y departamentos
- Prevención de eliminación de departamentos con empleados
- Consistencia en asignaciones departamentales
- Validación de IDs únicos

## Rendimiento

### Optimizaciones Implementadas
- Uso de ConcurrentHashMap para thread-safety
- Índices en memoria para búsquedas rápidas
- Serialización eficiente con Jackson
- Lazy loading de datos cuando es apropiado

### Escalabilidad
- Arquitectura modular permite fácil migración a bases de datos
- Patrones de diseño soportan crecimiento del sistema
- Separación clara de responsabilidades
- APIs preparadas para integración externa

## Troubleshooting

### Problemas Comunes

1. **Error de Java Version**
   ```
   Solución: Asegurar Java 11+ instalado
   Verificar: java -version
   ```

2. **Problemas de Maven**
   ```
   Solución: mvn clean install
   Verificar: mvn -version
   ```

3. **Errores de Persistencia**
   ```
   Solución: Verificar permisos de escritura en directorio
   Limpiar: Eliminar archivos .json en directorio data/
   ```

4. **Tests Fallidos**
   ```
   Solución: mvn clean test
   Verificar: Dependencias actualizadas
   ```

## Contribución

### Estándares de Código
- Seguir convenciones de naming de Java
- Documentar métodos públicos con JavaDoc
- Mantener cobertura de tests > 80%
- Seguir principios SOLID

### Proceso de Desarrollo
1. Crear feature branch
2. Implementar cambios con tests
3. Validar todos los tests pasan
4. Actualizar documentación si es necesario
5. Crear pull request

## Roadmap Futuro

### Funcionalidades Planificadas
- [ ] Interfaz web con Spring Boot
- [ ] Base de datos relacional (PostgreSQL/MySQL)
- [ ] API REST para integración externa
- [ ] Sistema de autenticación y autorización
- [ ] Notificaciones automáticas
- [ ] Dashboard de métricas en tiempo real
- [ ] Exportación de reportes a PDF/Excel
- [ ] Módulo de nómina integrado

### Mejoras Técnicas
- [ ] Migración a microservicios
- [ ] Implementación de caching con Redis
- [ ] Monitoring y logging avanzado
- [ ] CI/CD pipeline
- [ ] Containerización con Docker
- [ ] Deployment en cloud (AWS/Azure)

## Licencia

Este proyecto es parte de un ejercicio académico y está disponible bajo términos educativos.

## Contacto y Soporte

Para preguntas técnicas o sugerencias sobre el sistema, por favor consulte la documentación del código o revise los tests unitarios para ejemplos de uso.

---

**CompuWork HR System** - Desarrollado siguiendo las mejores prácticas de ingeniería de software y principios de POO para crear un sistema robusto, escalable y mantenible de gestión de recursos humanos.