package com.compuwork.hr.service;

import com.compuwork.hr.model.Department;
import com.compuwork.hr.model.Employee;
import com.compuwork.hr.repository.DepartmentRepository;
import com.compuwork.hr.repository.EmployeeRepository;

import java.util.List;
import java.util.Optional;

/**
 * Servicio para la gestión de departamentos.
 * Implementa la lógica de negocio para operaciones CRUD y funcionalidades específicas.
 */
public class DepartmentService {
    
    private final DepartmentRepository departmentRepository;
    private final EmployeeRepository employeeRepository;

    /**
     * Constructor que inyecta las dependencias del repositorio
     */
    public DepartmentService(DepartmentRepository departmentRepository, 
                           EmployeeRepository employeeRepository) {
        this.departmentRepository = departmentRepository;
        this.employeeRepository = employeeRepository;
    }

    /**
     * Crea un nuevo departamento
     */
    public Department createDepartment(String departmentId, String name, String description,
                                     String managerId, double budget, String location) {
        
        validateDepartmentData(departmentId, name);
        
        if (departmentRepository.existsById(departmentId)) {
            throw new IllegalArgumentException("Department with ID " + departmentId + " already exists");
        }

        // Validar que el manager existe si se proporciona
        if (managerId != null && !managerId.trim().isEmpty()) {
            if (!employeeRepository.existsById(managerId)) {
                throw new IllegalArgumentException("Manager with ID " + managerId + " not found");
            }
        }

        Department department = new Department(departmentId, name, description, 
                                             managerId, budget, location);
        
        return departmentRepository.save(department);
    }

    /**
     * Busca un departamento por ID
     */
    public Optional<Department> findDepartmentById(String departmentId) {
        if (departmentId == null || departmentId.trim().isEmpty()) {
            return Optional.empty();
        }
        return departmentRepository.findById(departmentId);
    }

    /**
     * Obtiene todos los departamentos
     */
    public List<Department> getAllDepartments() {
        return departmentRepository.findAll();
    }

    /**
     * Busca departamentos por nombre
     */
    public List<Department> searchDepartmentsByName(String name) {
        return departmentRepository.findByNameContaining(name);
    }

    /**
     * Obtiene departamentos por ubicación
     */
    public List<Department> getDepartmentsByLocation(String location) {
        return departmentRepository.findByLocation(location);
    }

    /**
     * Busca departamento por manager
     */
    public Optional<Department> findDepartmentByManager(String managerId) {
        return departmentRepository.findByManagerId(managerId);
    }

    /**
     * Actualiza la información de un departamento
     */
    public Department updateDepartment(Department department) {
        if (department == null) {
            throw new IllegalArgumentException("Department cannot be null");
        }

        if (!departmentRepository.existsById(department.getDepartmentId())) {
            throw new IllegalArgumentException("Department with ID " + department.getDepartmentId() + " not found");
        }

        // Validar que el manager existe si se proporciona
        if (department.getManagerId() != null && !department.getManagerId().trim().isEmpty()) {
            if (!employeeRepository.existsById(department.getManagerId())) {
                throw new IllegalArgumentException("Manager with ID " + department.getManagerId() + " not found");
            }
        }

        return departmentRepository.update(department);
    }

    /**
     * Asigna un manager a un departamento
     */
    public boolean assignManager(String departmentId, String managerId) {
        Optional<Department> departmentOpt = departmentRepository.findById(departmentId);
        
        if (departmentOpt.isEmpty()) {
            throw new IllegalArgumentException("Department with ID " + departmentId + " not found");
        }

        if (!employeeRepository.existsById(managerId)) {
            throw new IllegalArgumentException("Employee with ID " + managerId + " not found");
        }

        Department department = departmentOpt.get();
        department.setManagerId(managerId);
        departmentRepository.update(department);
        
        return true;
    }

    /**
     * Elimina un departamento
     */
    public boolean deleteDepartment(String departmentId) {
        Optional<Department> departmentOpt = departmentRepository.findById(departmentId);
        
        if (departmentOpt.isEmpty()) {
            return false;
        }

        Department department = departmentOpt.get();
        
        // Verificar que el departamento esté vacío
        if (!department.isEmpty()) {
            throw new IllegalStateException("Cannot delete department with assigned employees. " +
                                          "Please reassign employees first.");
        }

        return departmentRepository.deleteById(departmentId);
    }

    /**
     * Obtiene los empleados de un departamento
     */
    public List<Employee> getDepartmentEmployees(String departmentId) {
        if (!departmentRepository.existsById(departmentId)) {
            throw new IllegalArgumentException("Department with ID " + departmentId + " not found");
        }
        
        return employeeRepository.findByDepartmentId(departmentId);
    }

    /**
     * Obtiene el manager de un departamento
     */
    public Optional<Employee> getDepartmentManager(String departmentId) {
        Optional<Department> departmentOpt = departmentRepository.findById(departmentId);
        
        if (departmentOpt.isEmpty()) {
            return Optional.empty();
        }

        Department department = departmentOpt.get();
        if (department.getManagerId() == null) {
            return Optional.empty();
        }

        return employeeRepository.findById(department.getManagerId());
    }

    /**
     * Obtiene estadísticas del departamento
     */
    public DepartmentStatistics getDepartmentStatistics(String departmentId) {
        Optional<Department> departmentOpt = departmentRepository.findById(departmentId);
        
        if (departmentOpt.isEmpty()) {
            throw new IllegalArgumentException("Department with ID " + departmentId + " not found");
        }

        Department department = departmentOpt.get();
        List<Employee> employees = employeeRepository.findByDepartmentId(departmentId);
        
        long totalEmployees = employees.size();
        long permanentEmployees = employees.stream()
            .filter(emp -> "Permanent".equals(emp.getEmployeeType()))
            .count();
        long temporaryEmployees = totalEmployees - permanentEmployees;
        
        double averagePerformance = employees.stream()
            .mapToDouble(emp -> emp.getPerformanceMetrics().getOverallScore())
            .average()
            .orElse(0.0);

        double totalSalary = employees.stream()
            .mapToDouble(Employee::getSalary)
            .sum();

        return new DepartmentStatistics(department.getName(), totalEmployees, 
                                      permanentEmployees, temporaryEmployees, 
                                      averagePerformance, totalSalary, department.getBudget());
    }

    /**
     * Valida los datos básicos del departamento
     */
    private void validateDepartmentData(String departmentId, String name) {
        if (departmentId == null || departmentId.trim().isEmpty()) {
            throw new IllegalArgumentException("Department ID cannot be null or empty");
        }
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Department name cannot be null or empty");
        }
    }

    /**
     * Clase interna para estadísticas de departamento
     */
    public static class DepartmentStatistics {
        private final String departmentName;
        private final long totalEmployees;
        private final long permanentEmployees;
        private final long temporaryEmployees;
        private final double averagePerformance;
        private final double totalSalary;
        private final double budget;

        public DepartmentStatistics(String departmentName, long totalEmployees, 
                                  long permanentEmployees, long temporaryEmployees,
                                  double averagePerformance, double totalSalary, double budget) {
            this.departmentName = departmentName;
            this.totalEmployees = totalEmployees;
            this.permanentEmployees = permanentEmployees;
            this.temporaryEmployees = temporaryEmployees;
            this.averagePerformance = averagePerformance;
            this.totalSalary = totalSalary;
            this.budget = budget;
        }

        // Getters
        public String getDepartmentName() { return departmentName; }
        public long getTotalEmployees() { return totalEmployees; }
        public long getPermanentEmployees() { return permanentEmployees; }
        public long getTemporaryEmployees() { return temporaryEmployees; }
        public double getAveragePerformance() { return averagePerformance; }
        public double getTotalSalary() { return totalSalary; }
        public double getBudget() { return budget; }
        public double getBudgetUtilization() { 
            return budget > 0 ? (totalSalary / budget) * 100 : 0; 
        }

        @Override
        public String toString() {
            return "DepartmentStatistics{" +
                    "departmentName='" + departmentName + '\'' +
                    ", totalEmployees=" + totalEmployees +
                    ", averagePerformance=" + String.format("%.2f", averagePerformance) +
                    ", budgetUtilization=" + String.format("%.2f%%", getBudgetUtilization()) +
                    '}';
        }
    }
}