package com.compuwork.hr.model;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import java.time.LocalDate;
import java.util.Objects;

/**
 * Clase abstracta que representa un empleado en el sistema de gestión de recursos humanos.
 * Implementa los principios de POO con encapsulación y herencia.
 */
@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, property = "type")
@JsonSubTypes({
    @JsonSubTypes.Type(value = PermanentEmployee.class, name = "permanent"),
    @JsonSubTypes.Type(value = TemporaryEmployee.class, name = "temporary")
})
public abstract class Employee {
    protected String employeeId;
    protected String firstName;
    protected String lastName;
    protected String email;
    protected String phone;
    protected LocalDate hireDate;
    protected double salary;
    protected String departmentId;
    protected PerformanceMetrics performanceMetrics;

    /**
     * Constructor por defecto requerido para Jackson JSON
     */
    public Employee() {
        this.performanceMetrics = new PerformanceMetrics();
    }

    /**
     * Constructor parametrizado
     */
    public Employee(String employeeId, String firstName, String lastName, 
                   String email, String phone, LocalDate hireDate, double salary) {
        this.employeeId = employeeId;
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.phone = phone;
        this.hireDate = hireDate;
        this.salary = salary;
        this.performanceMetrics = new PerformanceMetrics();
    }

    // Getters y Setters
    public String getEmployeeId() { return employeeId; }
    public void setEmployeeId(String employeeId) { this.employeeId = employeeId; }

    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }

    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public LocalDate getHireDate() { return hireDate; }
    public void setHireDate(LocalDate hireDate) { this.hireDate = hireDate; }

    public double getSalary() { return salary; }
    public void setSalary(double salary) { this.salary = salary; }

    public String getDepartmentId() { return departmentId; }
    public void setDepartmentId(String departmentId) { this.departmentId = departmentId; }

    public PerformanceMetrics getPerformanceMetrics() { return performanceMetrics; }
    public void setPerformanceMetrics(PerformanceMetrics performanceMetrics) { 
        this.performanceMetrics = performanceMetrics; 
    }

    /**
     * Método abstracto que debe ser implementado por las clases hijas
     */
    public abstract String getEmployeeType();

    /**
     * Calcula el salario anual del empleado
     */
    public abstract double calculateAnnualSalary();

    /**
     * Obtiene el nombre completo del empleado
     */
    public String getFullName() {
        return firstName + " " + lastName;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Employee employee = (Employee) o;
        return Objects.equals(employeeId, employee.employeeId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(employeeId);
    }

    @Override
    public String toString() {
        return "Employee{" +
                "employeeId='" + employeeId + '\'' +
                ", fullName='" + getFullName() + '\'' +
                ", email='" + email + '\'' +
                ", type='" + getEmployeeType() + '\'' +
                ", departmentId='" + departmentId + '\'' +
                '}';
    }
}