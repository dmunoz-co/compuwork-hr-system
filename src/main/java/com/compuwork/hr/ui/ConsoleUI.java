package com.compuwork.hr.ui;

import com.compuwork.hr.model.*;
import com.compuwork.hr.service.*;
import com.compuwork.hr.repository.*;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.*;

/**
 * Interfaz de usuario de consola para el sistema de gestión de recursos humanos.
 * Proporciona menús interactivos para gestionar empleados, departamentos y reportes.
 */
public class ConsoleUI {
    
    private final Scanner scanner;
    private final EmployeeService employeeService;
    private final DepartmentService departmentService;
    private final PerformanceReportService reportService;
    private final DateTimeFormatter dateFormatter;
    
    private static final String SEPARATOR = "=====================================";
    private static final String CURRENT_USER = "SYSTEM_ADMIN"; // Usuario actual del sistema

    /**
     * Constructor que inicializa los servicios y el scanner
     */
    public ConsoleUI() {
        this.scanner = new Scanner(System.in);
        this.dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        
        // Inicializar repositorios
        EmployeeRepository employeeRepo = new InMemoryEmployeeRepository();
        DepartmentRepository departmentRepo = new InMemoryDepartmentRepository();
        
        // Inicializar servicios
        this.employeeService = new EmployeeService(employeeRepo, departmentRepo);
        this.departmentService = new DepartmentService(departmentRepo, employeeRepo);
        this.reportService = new PerformanceReportService(employeeRepo, departmentRepo);
        
        // Cargar datos de ejemplo
        loadSampleData();
    }

    /**
     * Método principal que inicia la aplicación
     */
    public void start() {
        System.out.println("\n" + SEPARATOR);
        System.out.println("  COMPUWORK - SISTEMA DE GESTIÓN DE RRHH");
        System.out.println(SEPARATOR);
        
        boolean running = true;
        while (running) {
            try {
                showMainMenu();
                int choice = getIntInput("Seleccione una opción: ");
                
                switch (choice) {
                    case 1:
                        manageEmployees();
                        break;
                    case 2:
                        manageDepartments();
                        break;
                    case 3:
                        generateReports();
                        break;
                    case 4:
                        showStatistics();
                        break;
                    case 0:
                        running = false;
                        System.out.println("¡Gracias por usar CompuWork HR System!");
                        break;
                    default:
                        System.out.println("Opción inválida. Intente nuevamente.");
                }
            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
                System.out.println("Presione Enter para continuar...");
                scanner.nextLine();
            }
        }
    }

    /**
     * Muestra el menú principal
     */
    private void showMainMenu() {
        System.out.println("\n" + SEPARATOR);
        System.out.println("MENÚ PRINCIPAL");
        System.out.println(SEPARATOR);
        System.out.println("1. Gestión de Empleados");
        System.out.println("2. Gestión de Departamentos");
        System.out.println("3. Reportes de Desempeño");
        System.out.println("4. Estadísticas del Sistema");
        System.out.println("0. Salir");
        System.out.println(SEPARATOR);
    }

    /**
     * Gestión de empleados
     */
    private void manageEmployees() {
        boolean back = false;
        while (!back) {
            System.out.println("\n" + SEPARATOR);
            System.out.println("GESTIÓN DE EMPLEADOS");
            System.out.println(SEPARATOR);
            System.out.println("1. Crear Empleado Permanente");
            System.out.println("2. Crear Empleado Temporal");
            System.out.println("3. Listar Todos los Empleados");
            System.out.println("4. Buscar Empleado por ID");
            System.out.println("5. Buscar Empleados por Nombre");
            System.out.println("6. Asignar Empleado a Departamento");
            System.out.println("7. Actualizar Desempeño de Empleado");
            System.out.println("8. Eliminar Empleado");
            System.out.println("0. Volver al Menú Principal");
            System.out.println(SEPARATOR);
            
            int choice = getIntInput("Seleccione una opción: ");
            
            switch (choice) {
                case 1:
                    createPermanentEmployee();
                    break;
                case 2:
                    createTemporaryEmployee();
                    break;
                case 3:
                    listAllEmployees();
                    break;
                case 4:
                    searchEmployeeById();
                    break;
                case 5:
                    searchEmployeesByName();
                    break;
                case 6:
                    assignEmployeeToDepartment();
                    break;
                case 7:
                    updateEmployeePerformance();
                    break;
                case 8:
                    deleteEmployee();
                    break;
                case 0:
                    back = true;
                    break;
                default:
                    System.out.println("Opción inválida.");
            }
        }
    }

    /**
     * Gestión de departamentos
     */
    private void manageDepartments() {
        boolean back = false;
        while (!back) {
            System.out.println("\n" + SEPARATOR);
            System.out.println("GESTIÓN DE DEPARTAMENTOS");
            System.out.println(SEPARATOR);
            System.out.println("1. Crear Departamento");
            System.out.println("2. Listar Todos los Departamentos");
            System.out.println("3. Buscar Departamento por ID");
            System.out.println("4. Ver Empleados de Departamento");
            System.out.println("5. Asignar Manager a Departamento");
            System.out.println("6. Eliminar Departamento");
            System.out.println("0. Volver al Menú Principal");
            System.out.println(SEPARATOR);
            
            int choice = getIntInput("Seleccione una opción: ");
            
            switch (choice) {
                case 1:
                    createDepartment();
                    break;
                case 2:
                    listAllDepartments();
                    break;
                case 3:
                    searchDepartmentById();
                    break;
                case 4:
                    viewDepartmentEmployees();
                    break;
                case 5:
                    assignManagerToDepartment();
                    break;
                case 6:
                    deleteDepartment();
                    break;
                case 0:
                    back = true;
                    break;
                default:
                    System.out.println("Opción inválida.");
            }
        }
    }

    /**
     * Generación de reportes
     */
    private void generateReports() {
        boolean back = false;
        while (!back) {
            System.out.println("\n" + SEPARATOR);
            System.out.println("REPORTES DE DESEMPEÑO");
            System.out.println(SEPARATOR);
            System.out.println("1. Reporte Individual de Empleado");
            System.out.println("2. Reporte de Departamento");
            System.out.println("3. Ranking de Empleados");
            System.out.println("4. Ranking de Departamentos");
            System.out.println("5. Reportes de Todos los Empleados");
            System.out.println("0. Volver al Menú Principal");
            System.out.println(SEPARATOR);
            
            int choice = getIntInput("Seleccione una opción: ");
            
            switch (choice) {
                case 1:
                    generateIndividualReport();
                    break;
                case 2:
                    generateDepartmentReport();
                    break;
                case 3:
                    showEmployeeRanking();
                    break;
                case 4:
                    showDepartmentRanking();
                    break;
                case 5:
                    generateAllEmployeeReports();
                    break;
                case 0:
                    back = true;
                    break;
                default:
                    System.out.println("Opción inválida.");
            }
        }
    }

    /**
     * Crear empleado permanente
     */
    private void createPermanentEmployee() {
        System.out.println("\n--- Crear Empleado Permanente ---");
        
        String employeeId = getStringInput("ID del Empleado: ");
        String firstName = getStringInput("Nombre: ");
        String lastName = getStringInput("Apellido: ");
        String email = getStringInput("Email: ");
        String phone = getStringInput("Teléfono: ");
        double salary = getDoubleInput("Salario mensual: ");
        int vacationDays = getIntInput("Días de vacaciones: ");
        boolean hasHealthInsurance = getBooleanInput("¿Tiene seguro médico? (s/n): ");
        double bonusPercentage = getDoubleInput("Porcentaje de bonus anual: ");
        
        try {
            Employee employee = employeeService.createPermanentEmployee(
                employeeId, firstName, lastName, email, phone, salary,
                vacationDays, hasHealthInsurance, bonusPercentage
            );
            System.out.println("Empleado permanente creado exitosamente: " + employee);
        } catch (Exception e) {
            System.out.println("Error al crear empleado: " + e.getMessage());
        }
        
        pauseForUser();
    }

    /**
     * Crear empleado temporal
     */
    private void createTemporaryEmployee() {
        System.out.println("\n--- Crear Empleado Temporal ---");
        
        String employeeId = getStringInput("ID del Empleado: ");
        String firstName = getStringInput("Nombre: ");
        String lastName = getStringInput("Apellido: ");
        String email = getStringInput("Email: ");
        String phone = getStringInput("Teléfono: ");
        double salary = getDoubleInput("Salario mensual: ");
        LocalDate contractEndDate = getDateInput("Fecha fin de contrato (yyyy-MM-dd): ");
        String contractType = getStringInput("Tipo de contrato: ");
        double hourlyRate = getDoubleInput("Tarifa por hora: ");
        int maxWorkingHours = getIntInput("Máximo horas semanales: ");
        
        try {
            Employee employee = employeeService.createTemporaryEmployee(
                employeeId, firstName, lastName, email, phone, salary,
                contractEndDate, contractType, hourlyRate, maxWorkingHours
            );
            System.out.println("Empleado temporal creado exitosamente: " + employee);
        } catch (Exception e) {
            System.out.println("Error al crear empleado: " + e.getMessage());
        }
        
        pauseForUser();
    }

    /**
     * Listar todos los empleados
     */
    private void listAllEmployees() {
        System.out.println("\n--- Lista de Todos los Empleados ---");
        
        List<Employee> employees = employeeService.getAllEmployees();
        if (employees.isEmpty()) {
            System.out.println("No hay empleados registrados.");
        } else {
            for (Employee employee : employees) {
                System.out.println(employee);
                System.out.println("  Desempeño: " + employee.getPerformanceMetrics().getOverallScore() + 
                                 "/100 (" + employee.getPerformanceMetrics().getPerformanceRating() + ")");
                System.out.println();
            }
        }
        
        pauseForUser();
    }

    /**
     * Buscar empleado por ID
     */
    private void searchEmployeeById() {
        String employeeId = getStringInput("Ingrese ID del empleado: ");
        
        Optional<Employee> employeeOpt = employeeService.findEmployeeById(employeeId);
        if (employeeOpt.isPresent()) {
            Employee employee = employeeOpt.get();
            System.out.println("\nEmpleado encontrado:");
            System.out.println(employee);
            System.out.println("Métricas de Desempeño: " + employee.getPerformanceMetrics());
        } else {
            System.out.println("Empleado no encontrado.");
        }
        
        pauseForUser();
    }

    /**
     * Buscar empleados por nombre
     */
    private void searchEmployeesByName() {
        String name = getStringInput("Ingrese nombre a buscar: ");
        
        List<Employee> employees = employeeService.searchEmployeesByName(name);
        if (employees.isEmpty()) {
            System.out.println("No se encontraron empleados con ese nombre.");
        } else {
            System.out.println("\nEmpleados encontrados:");
            for (Employee employee : employees) {
                System.out.println(employee);
            }
        }
        
        pauseForUser();
    }

    /**
     * Asignar empleado a departamento
     */
    private void assignEmployeeToDepartment() {
        String employeeId = getStringInput("ID del empleado: ");
        String departmentId = getStringInput("ID del departamento: ");
        
        try {
            boolean success = employeeService.assignEmployeeToDepartment(employeeId, departmentId);
            if (success) {
                System.out.println("Empleado asignado al departamento exitosamente.");
            } else {
                System.out.println("Error al asignar empleado al departamento.");
            }
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
        
        pauseForUser();
    }

    /**
     * Actualizar desempeño de empleado
     */
    private void updateEmployeePerformance() {
        String employeeId = getStringInput("ID del empleado: ");
        
        System.out.println("Ingrese las métricas de desempeño (0-100):");
        double productivity = getDoubleInput("Productividad: ");
        double quality = getDoubleInput("Calidad: ");
        double teamwork = getDoubleInput("Trabajo en equipo: ");
        double punctuality = getDoubleInput("Puntualidad: ");
        int projects = getIntInput("Proyectos completados: ");
        int tasks = getIntInput("Tareas completadas: ");
        String comments = getStringInput("Comentarios del evaluador: ");
        
        try {
            boolean success = employeeService.updateEmployeePerformance(
                employeeId, productivity, quality, teamwork, punctuality, projects, tasks, comments
            );
            if (success) {
                System.out.println("Desempeño actualizado exitosamente.");
            } else {
                System.out.println("Empleado no encontrado.");
            }
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
        
        pauseForUser();
    }

    /**
     * Eliminar empleado
     */
    private void deleteEmployee() {
        String employeeId = getStringInput("ID del empleado a eliminar: ");
        
        try {
            boolean success = employeeService.deleteEmployee(employeeId);
            if (success) {
                System.out.println("Empleado eliminado exitosamente.");
            } else {
                System.out.println("Empleado no encontrado.");
            }
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
        
        pauseForUser();
    }

    /**
     * Crear departamento
     */
    private void createDepartment() {
        System.out.println("\n--- Crear Departamento ---");
        
        String departmentId = getStringInput("ID del Departamento: ");
        String name = getStringInput("Nombre: ");
        String description = getStringInput("Descripción: ");
        String managerId = getStringInput("ID del Manager (opcional): ");
        double budget = getDoubleInput("Presupuesto: ");
        String location = getStringInput("Ubicación: ");
        
        try {
            Department department = departmentService.createDepartment(
                departmentId, name, description, 
                managerId.trim().isEmpty() ? null : managerId, 
                budget, location
            );
            System.out.println("Departamento creado exitosamente: " + department);
        } catch (Exception e) {
            System.out.println("Error al crear departamento: " + e.getMessage());
        }
        
        pauseForUser();
    }

    /**
     * Listar todos los departamentos
     */
    private void listAllDepartments() {
        System.out.println("\n--- Lista de Todos los Departamentos ---");
        
        List<Department> departments = departmentService.getAllDepartments();
        if (departments.isEmpty()) {
            System.out.println("No hay departamentos registrados.");
        } else {
            for (Department department : departments) {
                System.out.println(department);
                
                // Mostrar manager si existe
                Optional<Employee> manager = departmentService.getDepartmentManager(department.getDepartmentId());
                if (manager.isPresent()) {
                    System.out.println("  Manager: " + manager.get().getFullName());
                }
                
                // Mostrar estadísticas básicas
                try {
                    DepartmentService.DepartmentStatistics stats = 
                        departmentService.getDepartmentStatistics(department.getDepartmentId());
                    System.out.println("  " + stats);
                } catch (Exception e) {
                    System.out.println("  Sin estadísticas disponibles");
                }
                System.out.println();
            }
        }
        
        pauseForUser();
    }

    /**
     * Buscar departamento por ID
     */
    private void searchDepartmentById() {
        String departmentId = getStringInput("Ingrese ID del departamento: ");
        
        Optional<Department> departmentOpt = departmentService.findDepartmentById(departmentId);
        if (departmentOpt.isPresent()) {
            Department department = departmentOpt.get();
            System.out.println("\nDepartamento encontrado:");
            System.out.println(department);
            
            // Mostrar empleados
            List<Employee> employees = departmentService.getDepartmentEmployees(departmentId);
            System.out.println("Empleados (" + employees.size() + "):");
            for (Employee employee : employees) {
                System.out.println("  - " + employee.getFullName() + " (" + employee.getEmployeeId() + ")");
            }
        } else {
            System.out.println("Departamento no encontrado.");
        }
        
        pauseForUser();
    }

    /**
     * Ver empleados de departamento
     */
    private void viewDepartmentEmployees() {
        String departmentId = getStringInput("ID del departamento: ");
        
        try {
            List<Employee> employees = departmentService.getDepartmentEmployees(departmentId);
            if (employees.isEmpty()) {
                System.out.println("El departamento no tiene empleados asignados.");
            } else {
                System.out.println("\nEmpleados del departamento:");
                for (Employee employee : employees) {
                    System.out.println("- " + employee.getFullName() + " (" + employee.getEmployeeType() + 
                                     ") - Desempeño: " + employee.getPerformanceMetrics().getOverallScore() + "/100");
                }
            }
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
        
        pauseForUser();
    }

    /**
     * Asignar manager a departamento
     */
    private void assignManagerToDepartment() {
        String departmentId = getStringInput("ID del departamento: ");
        String managerId = getStringInput("ID del empleado manager: ");
        
        try {
            boolean success = departmentService.assignManager(departmentId, managerId);
            if (success) {
                System.out.println("Manager asignado exitosamente.");
            } else {
                System.out.println("Error al asignar manager.");
            }
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
        
        pauseForUser();
    }

    /**
     * Eliminar departamento
     */
    private void deleteDepartment() {
        String departmentId = getStringInput("ID del departamento a eliminar: ");
        
        try {
            boolean success = departmentService.deleteDepartment(departmentId);
            if (success) {
                System.out.println("Departamento eliminado exitosamente.");
            } else {
                System.out.println("Departamento no encontrado.");
            }
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
        
        pauseForUser();
    }

    /**
     * Generar reporte individual
     */
    private void generateIndividualReport() {
        String employeeId = getStringInput("ID del empleado: ");
        LocalDate startDate = getDateInput("Fecha inicio del período (yyyy-MM-dd): ");
        LocalDate endDate = getDateInput("Fecha fin del período (yyyy-MM-dd): ");
        
        try {
            PerformanceReport report = reportService.generateIndividualReport(
                employeeId, startDate, endDate, CURRENT_USER
            );
            
            System.out.println("\n" + SEPARATOR);
            System.out.println("REPORTE DE DESEMPEÑO INDIVIDUAL");
            System.out.println(SEPARATOR);
            System.out.println("ID del Reporte: " + report.getReportId());
            System.out.println("Fecha de Generación: " + report.getReportDate());
            System.out.println("\n" + report.getSummary());
            System.out.println("\nRecomendaciones:");
            for (String recommendation : report.getRecommendations()) {
                System.out.println("- " + recommendation);
            }
            System.out.println(SEPARATOR);
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
        
        pauseForUser();
    }

    /**
     * Generar reporte de departamento
     */
    private void generateDepartmentReport() {
        String departmentId = getStringInput("ID del departamento: ");
        LocalDate startDate = getDateInput("Fecha inicio del período (yyyy-MM-dd): ");
        LocalDate endDate = getDateInput("Fecha fin del período (yyyy-MM-dd): ");
        
        try {
            PerformanceReport report = reportService.generateDepartmentReport(
                departmentId, startDate, endDate, CURRENT_USER
            );
            
            System.out.println("\n" + SEPARATOR);
            System.out.println("REPORTE DE DESEMPEÑO DEL DEPARTAMENTO");
            System.out.println(SEPARATOR);
            System.out.println("ID del Reporte: " + report.getReportId());
            System.out.println("Fecha de Generación: " + report.getReportDate());
            System.out.println("\n" + report.getSummary());
            System.out.println("\nRecomendaciones:");
            for (String recommendation : report.getRecommendations()) {
                System.out.println("- " + recommendation);
            }
            System.out.println(SEPARATOR);
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
        
        pauseForUser();
    }

    /**
     * Mostrar ranking de empleados
     */
    private void showEmployeeRanking() {
        System.out.println("\n" + SEPARATOR);
        System.out.println("RANKING DE EMPLEADOS POR DESEMPEÑO");
        System.out.println(SEPARATOR);
        
        List<PerformanceReportService.EmployeePerformanceRanking> ranking = 
            reportService.getEmployeePerformanceRanking();
        
        if (ranking.isEmpty()) {
            System.out.println("No hay empleados para mostrar en el ranking.");
        } else {
            int position = 1;
            for (PerformanceReportService.EmployeePerformanceRanking emp : ranking) {
                System.out.printf("%d. %s%n", position++, emp);
            }
        }
        
        pauseForUser();
    }

    /**
     * Mostrar ranking de departamentos
     */
    private void showDepartmentRanking() {
        System.out.println("\n" + SEPARATOR);
        System.out.println("RANKING DE DEPARTAMENTOS POR DESEMPEÑO");
        System.out.println(SEPARATOR);
        
        List<PerformanceReportService.DepartmentPerformanceRanking> ranking = 
            reportService.getDepartmentPerformanceRanking();
        
        if (ranking.isEmpty()) {
            System.out.println("No hay departamentos para mostrar en el ranking.");
        } else {
            int position = 1;
            for (PerformanceReportService.DepartmentPerformanceRanking dept : ranking) {
                System.out.printf("%d. %s%n", position++, dept);
            }
        }
        
        pauseForUser();
    }

    /**
     * Generar reportes de todos los empleados
     */
    private void generateAllEmployeeReports() {
        LocalDate startDate = getDateInput("Fecha inicio del período (yyyy-MM-dd): ");
        LocalDate endDate = getDateInput("Fecha fin del período (yyyy-MM-dd): ");
        
        try {
            List<PerformanceReport> reports = reportService.generateAllEmployeeReports(
                startDate, endDate, CURRENT_USER
            );
            
            System.out.println("\n" + SEPARATOR);
            System.out.println("REPORTES DE TODOS LOS EMPLEADOS");
            System.out.println(SEPARATOR);
            System.out.println("Total de reportes generados: " + reports.size());
            
            for (PerformanceReport report : reports) {
                System.out.println("\n--- " + report.getSubjectName() + " ---");
                System.out.println("Puntuación: " + String.format("%.1f", report.getOverallScore()) + 
                                 "/100 (" + report.getRating() + ")");
            }
            
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
        
        pauseForUser();
    }

    /**
     * Mostrar estadísticas del sistema
     */
    private void showStatistics() {
        System.out.println("\n" + SEPARATOR);
        System.out.println("ESTADÍSTICAS DEL SISTEMA");
        System.out.println(SEPARATOR);
        
        try {
            EmployeeService.EmployeeStatistics empStats = employeeService.getEmployeeStatistics();
            System.out.println("Estadísticas de Empleados:");
            System.out.println(empStats);
            System.out.println();
            
            List<Department> departments = departmentService.getAllDepartments();
            System.out.println("Total de Departamentos: " + departments.size());
            
            System.out.println("\nEstadísticas por Departamento:");
            for (Department dept : departments) {
                try {
                    DepartmentService.DepartmentStatistics deptStats = 
                        departmentService.getDepartmentStatistics(dept.getDepartmentId());
                    System.out.println("- " + deptStats);
                } catch (Exception e) {
                    System.out.println("- " + dept.getName() + ": Sin estadísticas");
                }
            }
            
        } catch (Exception e) {
            System.out.println("Error al obtener estadísticas: " + e.getMessage());
        }
        
        pauseForUser();
    }

    /**
     * Carga datos de ejemplo para demostración
     */
    private void loadSampleData() {
        try {
            // Crear departamentos de ejemplo
            departmentService.createDepartment("IT", "Tecnología", 
                "Departamento de Tecnología de la Información", null, 150000, "Piso 3");
            departmentService.createDepartment("HR", "Recursos Humanos", 
                "Departamento de Gestión de Recursos Humanos", null, 80000, "Piso 1");
            departmentService.createDepartment("SALES", "Ventas", 
                "Departamento de Ventas y Marketing", null, 120000, "Piso 2");
            
            // Crear empleados de ejemplo
            Employee emp1 = employeeService.createPermanentEmployee(
                "EMP001", "Juan", "Pérez", "juan.perez@compuwork.com", "+1-555-0001", 
                5000, 20, true, 15.0
            );
            
            Employee emp2 = employeeService.createPermanentEmployee(
                "EMP002", "María", "González", "maria.gonzalez@compuwork.com", "+1-555-0002", 
                4500, 18, true, 12.0
            );
            
            Employee emp3 = employeeService.createTemporaryEmployee(
                "EMP003", "Carlos", "Rodríguez", "carlos.rodriguez@compuwork.com", "+1-555-0003", 
                3000, LocalDate.now().plusMonths(6), "Project-based", 25.0, 40
            );
            
            // Asignar empleados a departamentos
            employeeService.assignEmployeeToDepartment("EMP001", "IT");
            employeeService.assignEmployeeToDepartment("EMP002", "HR");
            employeeService.assignEmployeeToDepartment("EMP003", "SALES");
            
            // Asignar managers
            departmentService.assignManager("IT", "EMP001");
            departmentService.assignManager("HR", "EMP002");
            
            // Actualizar métricas de desempeño
            employeeService.updateEmployeePerformance("EMP001", 85, 90, 88, 92, 5, 25, "Excelente líder técnico");
            employeeService.updateEmployeePerformance("EMP002", 88, 85, 95, 90, 3, 20, "Muy buena gestión de personal");
            employeeService.updateEmployeePerformance("EMP003", 75, 80, 70, 85, 2, 15, "Buen desempeño en proyecto");
            
        } catch (Exception e) {
            System.out.println("Advertencia: Error al cargar datos de ejemplo: " + e.getMessage());
        }
    }

    // Métodos utilitarios para entrada de datos

    private String getStringInput(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    private int getIntInput(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                int value = Integer.parseInt(scanner.nextLine().trim());
                return value;
            } catch (NumberFormatException e) {
                System.out.println("Por favor ingrese un número válido.");
            }
        }
    }

    private double getDoubleInput(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                double value = Double.parseDouble(scanner.nextLine().trim());
                return value;
            } catch (NumberFormatException e) {
                System.out.println("Por favor ingrese un número válido.");
            }
        }
    }

    private boolean getBooleanInput(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim().toLowerCase();
            if (input.equals("s") || input.equals("si") || input.equals("y") || input.equals("yes")) {
                return true;
            } else if (input.equals("n") || input.equals("no")) {
                return false;
            } else {
                System.out.println("Por favor ingrese 's' para sí o 'n' para no.");
            }
        }
    }

    private LocalDate getDateInput(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                String input = scanner.nextLine().trim();
                return LocalDate.parse(input, dateFormatter);
            } catch (DateTimeParseException e) {
                System.out.println("Por favor ingrese una fecha válida en formato yyyy-MM-dd.");
            }
        }
    }

    private void pauseForUser() {
        System.out.println("\nPresione Enter para continuar...");
        scanner.nextLine();
    }

    /**
     * Método principal para ejecutar la aplicación
     */
    public static void main(String[] args) {
        // Limpiar archivos de datos corruptos si existen
        try {
            java.io.File dataDir = new java.io.File("data");
            java.io.File testDataDir = new java.io.File("test-data");
            if (dataDir.exists()) {
                java.io.File[] files = dataDir.listFiles();
                if (files != null) {
                    for (java.io.File file : files) {
                        file.delete();
                    }
                }
                dataDir.delete();
            }
            if (testDataDir.exists()) {
                java.io.File[] files = testDataDir.listFiles();
                if (files != null) {
                    for (java.io.File file : files) {
                        file.delete();
                    }
                }
                testDataDir.delete();
            }
        } catch (Exception e) {
            // Ignorar errores de limpieza
        }
        
        // Crear e inicializar la interfaz de usuario
        ConsoleUI ui = new ConsoleUI();
        
        // Mostrar mensaje de bienvenida
        System.out.println("=".repeat(60));
        System.out.println("    COMPUWORK - SISTEMA DE GESTIÓN DE RECURSOS HUMANOS");
        System.out.println("=".repeat(60));
        System.out.println("Bienvenido al sistema de gestión de recursos humanos CompuWork.");
        System.out.println("Utilice los menús para gestionar empleados, departamentos y reportes.");
        System.out.println("=".repeat(60));
        
        // Ejecutar el loop interactivo
        ui.start();
        
        System.out.println("\n¡Gracias por usar CompuWork HR System!");
    }
}