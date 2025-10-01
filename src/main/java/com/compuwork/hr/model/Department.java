package com.compuwork.hr.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Clase que representa un departamento en el sistema de gestión de recursos humanos.
 * Implementa los principios de POO con encapsulación y composición.
 */
public class Department {
    private String departmentId;
    private String name;
    private String description;
    private String managerId; // ID del empleado que es manager
    private List<String> employeeIds; // Lista de IDs de empleados asignados
    private double budget;
    private String location;
    
    /**
     * Constructor por defecto
     */
    public Department() {
        this.employeeIds = new ArrayList<>();
    }

    /**
     * Constructor parametrizado
     */
    public Department(String departmentId, String name, String description, 
                     String managerId, double budget, String location) {
        this.departmentId = departmentId;
        this.name = name;
        this.description = description;
        this.managerId = managerId;
        this.budget = budget;
        this.location = location;
        this.employeeIds = new ArrayList<>();
    }

    // Getters y Setters
    public String getDepartmentId() { return departmentId; }
    public void setDepartmentId(String departmentId) { this.departmentId = departmentId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getManagerId() { return managerId; }
    public void setManagerId(String managerId) { this.managerId = managerId; }

    public List<String> getEmployeeIds() { return new ArrayList<>(employeeIds); }
    public void setEmployeeIds(List<String> employeeIds) { 
        this.employeeIds = new ArrayList<>(employeeIds); 
    }

    public double getBudget() { return budget; }
    public void setBudget(double budget) { this.budget = budget; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    /**
     * Añade un empleado al departamento
     */
    public boolean addEmployee(String employeeId) {
        if (employeeId != null && !employeeIds.contains(employeeId)) {
            employeeIds.add(employeeId);
            return true;
        }
        return false;
    }

    /**
     * Remueve un empleado del departamento
     */
    public boolean removeEmployee(String employeeId) {
        return employeeIds.remove(employeeId);
    }

    /**
     * Verifica si un empleado pertenece al departamento
     */
    public boolean hasEmployee(String employeeId) {
        return employeeIds.contains(employeeId);
    }

    /**
     * Obtiene el número de empleados en el departamento
     */
    public int getEmployeeCount() {
        return employeeIds.size();
    }

    /**
     * Verifica si el departamento está vacío
     */
    public boolean isEmpty() {
        return employeeIds.isEmpty();
    }

    /**
     * Limpia todos los empleados del departamento
     */
    public void clearEmployees() {
        employeeIds.clear();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Department that = (Department) o;
        return Objects.equals(departmentId, that.departmentId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(departmentId);
    }

    @Override
    public String toString() {
        return "Department{" +
                "departmentId='" + departmentId + '\'' +
                ", name='" + name + '\'' +
                ", managerId='" + managerId + '\'' +
                ", employeeCount=" + getEmployeeCount() +
                ", budget=" + budget +
                ", location='" + location + '\'' +
                '}';
    }
}