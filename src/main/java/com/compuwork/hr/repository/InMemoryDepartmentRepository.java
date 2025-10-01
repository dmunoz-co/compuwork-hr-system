package com.compuwork.hr.repository;

import com.compuwork.hr.model.Department;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import java.io.File;
import java.io.IOException;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * Implementación en memoria del repositorio de departamentos con persistencia JSON.
 * Utiliza un Map concurrente para thread-safety y Jackson para serialización.
 */
public class InMemoryDepartmentRepository implements DepartmentRepository {
    
    private final Map<String, Department> departments;
    private final ObjectMapper objectMapper;
    private final String dataFilePath;

    /**
     * Constructor que inicializa el repositorio y carga datos desde archivo
     */
    public InMemoryDepartmentRepository() {
        this.departments = new ConcurrentHashMap<>();
        this.objectMapper = new ObjectMapper();
        this.objectMapper.registerModule(new JavaTimeModule());
        this.dataFilePath = "data/departments.json";
        loadFromFile();
    }

    /**
     * Constructor con ruta de archivo personalizada
     */
    public InMemoryDepartmentRepository(String dataFilePath) {
        this.departments = new ConcurrentHashMap<>();
        this.objectMapper = new ObjectMapper();
        this.objectMapper.registerModule(new JavaTimeModule());
        this.dataFilePath = dataFilePath;
        loadFromFile();
    }

    @Override
    public Department save(Department department) {
        if (department == null || department.getDepartmentId() == null) {
            throw new IllegalArgumentException("Department and Department ID cannot be null");
        }
        
        departments.put(department.getDepartmentId(), department);
        saveToFile();
        return department;
    }

    @Override
    public Optional<Department> findById(String departmentId) {
        if (departmentId == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(departments.get(departmentId));
    }

    @Override
    public List<Department> findAll() {
        return new ArrayList<>(departments.values());
    }

    @Override
    public List<Department> findByNameContaining(String name) {
        if (name == null || name.trim().isEmpty()) {
            return new ArrayList<>();
        }
        
        String searchName = name.toLowerCase().trim();
        return departments.values().stream()
                .filter(department -> department.getName().toLowerCase().contains(searchName))
                .collect(Collectors.toList());
    }

    @Override
    public List<Department> findByLocation(String location) {
        if (location == null) {
            return new ArrayList<>();
        }
        
        return departments.values().stream()
                .filter(department -> location.equalsIgnoreCase(department.getLocation()))
                .collect(Collectors.toList());
    }

    @Override
    public Optional<Department> findByManagerId(String managerId) {
        if (managerId == null) {
            return Optional.empty();
        }
        
        return departments.values().stream()
                .filter(department -> managerId.equals(department.getManagerId()))
                .findFirst();
    }

    @Override
    public Department update(Department department) {
        if (department == null || department.getDepartmentId() == null) {
            throw new IllegalArgumentException("Department and Department ID cannot be null");
        }
        
        if (!departments.containsKey(department.getDepartmentId())) {
            throw new IllegalArgumentException("Department with ID " + department.getDepartmentId() + " not found");
        }
        
        departments.put(department.getDepartmentId(), department);
        saveToFile();
        return department;
    }

    @Override
    public boolean deleteById(String departmentId) {
        if (departmentId == null) {
            return false;
        }
        
        boolean removed = departments.remove(departmentId) != null;
        if (removed) {
            saveToFile();
        }
        return removed;
    }

    @Override
    public boolean existsById(String departmentId) {
        return departmentId != null && departments.containsKey(departmentId);
    }

    @Override
    public long count() {
        return departments.size();
    }

    /**
     * Carga los datos desde el archivo JSON
     */
    private void loadFromFile() {
        try {
            File file = new File(dataFilePath);
            if (file.exists() && file.length() > 0) {
                List<Department> departmentList = objectMapper.readValue(file, 
                    new TypeReference<List<Department>>() {});
                
                departments.clear();
                for (Department department : departmentList) {
                    departments.put(department.getDepartmentId(), department);
                }
            }
        } catch (IOException e) {
            // Se puede implementar logging aquí si se requiere
        }
    }

    /**
     * Guarda los datos al archivo JSON
     */
    private void saveToFile() {
        try {
            File file = new File(dataFilePath);
            file.getParentFile().mkdirs(); // Crear directorios padre si no existen
            
            List<Department> departmentList = new ArrayList<>(departments.values());
            objectMapper.writerWithDefaultPrettyPrinter().writeValue(file, departmentList);
        } catch (IOException e) {
            // Se puede implementar logging aquí si se requiere
        }
    }

    /**
     * Limpia todos los departamentos (útil para testing)
     */
    public void clear() {
        departments.clear();
        saveToFile();
    }
}