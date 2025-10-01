package com.compuwork.hr.service;

import com.compuwork.hr.model.Employee;
import com.compuwork.hr.model.PermanentEmployee;
import com.compuwork.hr.model.TemporaryEmployee;
import com.compuwork.hr.model.PerformanceMetrics;
import com.compuwork.hr.repository.EmployeeRepository;
import com.compuwork.hr.repository.DepartmentRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Servicio para la gestión de empleados.
 * Implementa la lógica de negocio para operaciones CRUD y funcionalidades específicas.
 */
public class EmployeeService {
    
    private final EmployeeRepository employeeRepository;
    private final DepartmentRepository departmentRepository;

    /**
     * Constructor que inyecta las dependencias del repositorio
     */
    public EmployeeService(EmployeeRepository employeeRepository, 
                          DepartmentRepository departmentRepository) {
        this.employeeRepository = employeeRepository;
        this.departmentRepository = departmentRepository;
    }

    /**
     * Crea un nuevo empleado permanente
     */
    public Employee createPermanentEmployee(String employeeId, String firstName, String lastName,
                                          String email, String phone, double salary,
                                          int vacationDays, boolean hasHealthInsurance, 
                                          double bonusPercentage) {
        
        validateEmployeeData(employeeId, firstName, lastName, email);
        
        if (employeeRepository.existsById(employeeId)) {
            throw new IllegalArgumentException("Employee with ID " + employeeId + " already exists");
        }

        PermanentEmployee employee = new PermanentEmployee(
            employeeId, firstName, lastName, email, phone, LocalDate.now(), salary,
            vacationDays, hasHealthInsurance, bonusPercentage
        );

        return employeeRepository.save(employee);
    }

    /**
     * Crea un nuevo empleado temporal
     */
    public Employee createTemporaryEmployee(String employeeId, String firstName, String lastName,
                                          String email, String phone, double salary,
                                          LocalDate contractEndDate, String contractType,
                                          double hourlyRate, int maxWorkingHours) {
        
        validateEmployeeData(employeeId, firstName, lastName, email);
        
        if (employeeRepository.existsById(employeeId)) {
            throw new IllegalArgumentException("Employee with ID " + employeeId + " already exists");
        }

        TemporaryEmployee employee = new TemporaryEmployee(
            employeeId, firstName, lastName, email, phone, LocalDate.now(), salary,
            contractEndDate, contractType, hourlyRate, maxWorkingHours
        );

        return employeeRepository.save(employee);
    }

    /**
     * Busca un empleado por ID
     */
    public Optional<Employee> findEmployeeById(String employeeId) {
        if (employeeId == null || employeeId.trim().isEmpty()) {
            return Optional.empty();
        }
        return employeeRepository.findById(employeeId);
    }

    /**
     * Obtiene todos los empleados
     */
    public List<Employee> getAllEmployees() {
        return employeeRepository.findAll();
    }

    /**
     * Obtiene empleados por departamento
     */
    public List<Employee> getEmployeesByDepartment(String departmentId) {
        return employeeRepository.findByDepartmentId(departmentId);
    }

    /**
     * Obtiene empleados por tipo
     */
    public List<Employee> getEmployeesByType(String type) {
        return employeeRepository.findByType(type);
    }

    /**
     * Busca empleados por nombre
     */
    public List<Employee> searchEmployeesByName(String name) {
        return employeeRepository.findByNameContaining(name);
    }

    /**
     * Actualiza la información de un empleado
     */
    public Employee updateEmployee(Employee employee) {
        if (employee == null) {
            throw new IllegalArgumentException("Employee cannot be null");
        }

        if (!employeeRepository.existsById(employee.getEmployeeId())) {
            throw new IllegalArgumentException("Employee with ID " + employee.getEmployeeId() + " not found");
        }

        return employeeRepository.update(employee);
    }

    /**
     * Asigna un empleado a un departamento
     */
    public boolean assignEmployeeToDepartment(String employeeId, String departmentId) {
        Optional<Employee> employeeOpt = employeeRepository.findById(employeeId);
        
        if (employeeOpt.isEmpty()) {
            throw new IllegalArgumentException("Employee with ID " + employeeId + " not found");
        }

        if (!departmentRepository.existsById(departmentId)) {
            throw new IllegalArgumentException("Department with ID " + departmentId + " not found");
        }

        Employee employee = employeeOpt.get();
        
        // Remover del departamento anterior si existe
        if (employee.getDepartmentId() != null) {
            departmentRepository.findById(employee.getDepartmentId())
                .ifPresent(dept -> {
                    dept.removeEmployee(employeeId);
                    departmentRepository.update(dept);
                });
        }

        // Asignar al nuevo departamento
        employee.setDepartmentId(departmentId);
        employeeRepository.update(employee);

        // Agregar al departamento
        return departmentRepository.findById(departmentId)
            .map(dept -> {
                dept.addEmployee(employeeId);
                departmentRepository.update(dept);
                return true;
            })
            .orElse(false);
    }

    /**
     * Actualiza las métricas de desempeño de un empleado
     */
    public boolean updateEmployeePerformance(String employeeId, double productivity, 
                                           double quality, double teamwork, double punctuality,
                                           int projectsCompleted, int tasksCompleted, 
                                           String comments) {
        
        Optional<Employee> employeeOpt = employeeRepository.findById(employeeId);
        
        if (employeeOpt.isEmpty()) {
            return false;
        }

        Employee employee = employeeOpt.get();
        employee.getPerformanceMetrics().updateMetrics(
            productivity, quality, teamwork, punctuality,
            projectsCompleted, tasksCompleted, comments
        );

        employeeRepository.update(employee);
        return true;
    }

    /**
     * Elimina un empleado
     */
    public boolean deleteEmployee(String employeeId) {
        Optional<Employee> employeeOpt = employeeRepository.findById(employeeId);
        
        if (employeeOpt.isEmpty()) {
            return false;
        }

        Employee employee = employeeOpt.get();
        
        // Remover del departamento si está asignado
        if (employee.getDepartmentId() != null) {
            departmentRepository.findById(employee.getDepartmentId())
                .ifPresent(dept -> {
                    dept.removeEmployee(employeeId);
                    departmentRepository.update(dept);
                });
        }

        return employeeRepository.deleteById(employeeId);
    }

    /**
     * Obtiene estadísticas de empleados
     */
    public EmployeeStatistics getEmployeeStatistics() {
        List<Employee> allEmployees = employeeRepository.findAll();
        
        long totalEmployees = allEmployees.size();
        long permanentEmployees = allEmployees.stream()
            .filter(emp -> "Permanent".equals(emp.getEmployeeType()))
            .count();
        long temporaryEmployees = totalEmployees - permanentEmployees;
        
        double averagePerformance = allEmployees.stream()
            .mapToDouble(emp -> emp.getPerformanceMetrics().getOverallScore())
            .average()
            .orElse(0.0);

        return new EmployeeStatistics(totalEmployees, permanentEmployees, 
                                    temporaryEmployees, averagePerformance);
    }

    /**
     * Valida los datos básicos del empleado
     */
    private void validateEmployeeData(String employeeId, String firstName, 
                                    String lastName, String email) {
        if (employeeId == null || employeeId.trim().isEmpty()) {
            throw new IllegalArgumentException("Employee ID cannot be null or empty");
        }
        if (firstName == null || firstName.trim().isEmpty()) {
            throw new IllegalArgumentException("First name cannot be null or empty");
        }
        if (lastName == null || lastName.trim().isEmpty()) {
            throw new IllegalArgumentException("Last name cannot be null or empty");
        }
        if (email == null || email.trim().isEmpty()) {
            throw new IllegalArgumentException("Email cannot be null or empty");
        }
        if (!isValidEmail(email)) {
            throw new IllegalArgumentException("Invalid email format");
        }
    }

    /**
     * Valida el formato del email
     */
    private boolean isValidEmail(String email) {
        return email.contains("@") && email.contains(".");
    }

    /**
     * Clase interna para estadísticas de empleados
     */
    public static class EmployeeStatistics {
        private final long totalEmployees;
        private final long permanentEmployees;
        private final long temporaryEmployees;
        private final double averagePerformance;

        public EmployeeStatistics(long totalEmployees, long permanentEmployees, 
                                long temporaryEmployees, double averagePerformance) {
            this.totalEmployees = totalEmployees;
            this.permanentEmployees = permanentEmployees;
            this.temporaryEmployees = temporaryEmployees;
            this.averagePerformance = averagePerformance;
        }

        // Getters
        public long getTotalEmployees() { return totalEmployees; }
        public long getPermanentEmployees() { return permanentEmployees; }
        public long getTemporaryEmployees() { return temporaryEmployees; }
        public double getAveragePerformance() { return averagePerformance; }

        @Override
        public String toString() {
            return "EmployeeStatistics{" +
                    "totalEmployees=" + totalEmployees +
                    ", permanentEmployees=" + permanentEmployees +
                    ", temporaryEmployees=" + temporaryEmployees +
                    ", averagePerformance=" + String.format("%.2f", averagePerformance) +
                    '}';
        }
    }
}