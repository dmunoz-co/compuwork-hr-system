package com.compuwork.hr.repository;

import com.compuwork.hr.model.Employee;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import java.io.File;
import java.io.IOException;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * Implementación en memoria del repositorio de empleados con persistencia JSON.
 * Utiliza un Map concurrente para thread-safety y Jackson para serialización.
 */
public class InMemoryEmployeeRepository implements EmployeeRepository {
    
    private final Map<String, Employee> employees;
    private final ObjectMapper objectMapper;
    private final String dataFilePath;

    /**
     * Constructor que inicializa el repositorio y carga datos desde archivo
     */
    public InMemoryEmployeeRepository() {
        this.employees = new ConcurrentHashMap<>();
        this.objectMapper = new ObjectMapper();
        this.objectMapper.registerModule(new JavaTimeModule());
        this.dataFilePath = "data/employees.json";
        loadFromFile();
    }

    /**
     * Constructor con ruta de archivo personalizada
     */
    public InMemoryEmployeeRepository(String dataFilePath) {
        this.employees = new ConcurrentHashMap<>();
        this.objectMapper = new ObjectMapper();
        this.objectMapper.registerModule(new JavaTimeModule());
        this.dataFilePath = dataFilePath;
        loadFromFile();
    }

    @Override
    public Employee save(Employee employee) {
        if (employee == null || employee.getEmployeeId() == null) {
            throw new IllegalArgumentException("Employee and Employee ID cannot be null");
        }
        
        employees.put(employee.getEmployeeId(), employee);
        saveToFile();
        return employee;
    }

    @Override
    public Optional<Employee> findById(String employeeId) {
        if (employeeId == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(employees.get(employeeId));
    }

    @Override
    public List<Employee> findAll() {
        return new ArrayList<>(employees.values());
    }

    @Override
    public List<Employee> findByDepartmentId(String departmentId) {
        if (departmentId == null) {
            return new ArrayList<>();
        }
        
        return employees.values().stream()
                .filter(employee -> departmentId.equals(employee.getDepartmentId()))
                .collect(Collectors.toList());
    }

    @Override
    public List<Employee> findByType(String type) {
        if (type == null) {
            return new ArrayList<>();
        }
        
        return employees.values().stream()
                .filter(employee -> type.equalsIgnoreCase(employee.getEmployeeType()))
                .collect(Collectors.toList());
    }

    @Override
    public List<Employee> findByNameContaining(String name) {
        if (name == null || name.trim().isEmpty()) {
            return new ArrayList<>();
        }
        
        String searchName = name.toLowerCase().trim();
        return employees.values().stream()
                .filter(employee -> employee.getFullName().toLowerCase().contains(searchName))
                .collect(Collectors.toList());
    }

    @Override
    public Employee update(Employee employee) {
        if (employee == null || employee.getEmployeeId() == null) {
            throw new IllegalArgumentException("Employee and Employee ID cannot be null");
        }
        
        if (!employees.containsKey(employee.getEmployeeId())) {
            throw new IllegalArgumentException("Employee with ID " + employee.getEmployeeId() + " not found");
        }
        
        employees.put(employee.getEmployeeId(), employee);
        saveToFile();
        return employee;
    }

    @Override
    public boolean deleteById(String employeeId) {
        if (employeeId == null) {
            return false;
        }
        
        boolean removed = employees.remove(employeeId) != null;
        if (removed) {
            saveToFile();
        }
        return removed;
    }

    @Override
    public boolean existsById(String employeeId) {
        return employeeId != null && employees.containsKey(employeeId);
    }

    @Override
    public long count() {
        return employees.size();
    }

    @Override
    public long countByDepartmentId(String departmentId) {
        if (departmentId == null) {
            return 0;
        }
        
        return employees.values().stream()
                .filter(employee -> departmentId.equals(employee.getDepartmentId()))
                .count();
    }

    /**
     * Carga los datos desde el archivo JSON
     */
    private void loadFromFile() {
        try {
            File file = new File(dataFilePath);
            if (file.exists() && file.length() > 0) {
                List<Employee> employeeList = objectMapper.readValue(file, 
                    new TypeReference<List<Employee>>() {});
                
                employees.clear();
                for (Employee employee : employeeList) {
                    employees.put(employee.getEmployeeId(), employee);
                }
            }
        } catch (IOException e) {
            System.err.println("Error loading employees from file: " + e.getMessage());
        }
    }

    /**
     * Guarda los datos al archivo JSON
     */
    private void saveToFile() {
        try {
            File file = new File(dataFilePath);
            file.getParentFile().mkdirs(); // Crear directorios padre si no existen
            
            List<Employee> employeeList = new ArrayList<>(employees.values());
            objectMapper.writerWithDefaultPrettyPrinter().writeValue(file, employeeList);
        } catch (IOException e) {
            System.err.println("Error saving employees to file: " + e.getMessage());
        }
    }

    /**
     * Limpia todos los empleados (útil para testing)
     */
    public void clear() {
        employees.clear();
        saveToFile();
    }
}