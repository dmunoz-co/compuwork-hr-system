package com.compuwork.hr.model;

import com.fasterxml.jackson.annotation.JsonTypeName;
import java.time.LocalDate;

/**
 * Clase que representa un empleado temporal en el sistema.
 * Extiende la clase abstracta Employee con características específicas de empleados temporales.
 */
@JsonTypeName("temporary")
public class TemporaryEmployee extends Employee {
    private LocalDate contractEndDate;
    private String contractType; // "Project-based", "Seasonal", "Internship"
    private double hourlyRate;
    private int maxWorkingHours;

    /**
     * Constructor por defecto requerido para Jackson JSON
     */
    public TemporaryEmployee() {
        super();
    }

    /**
     * Constructor parametrizado
     */
    public TemporaryEmployee(String employeeId, String firstName, String lastName,
                           String email, String phone, LocalDate hireDate, double salary,
                           LocalDate contractEndDate, String contractType, 
                           double hourlyRate, int maxWorkingHours) {
        super(employeeId, firstName, lastName, email, phone, hireDate, salary);
        this.contractEndDate = contractEndDate;
        this.contractType = contractType;
        this.hourlyRate = hourlyRate;
        this.maxWorkingHours = maxWorkingHours;
    }

    // Getters y Setters específicos
    public LocalDate getContractEndDate() { return contractEndDate; }
    public void setContractEndDate(LocalDate contractEndDate) { 
        this.contractEndDate = contractEndDate; 
    }

    public String getContractType() { return contractType; }
    public void setContractType(String contractType) { this.contractType = contractType; }

    public double getHourlyRate() { return hourlyRate; }
    public void setHourlyRate(double hourlyRate) { this.hourlyRate = hourlyRate; }

    public int getMaxWorkingHours() { return maxWorkingHours; }
    public void setMaxWorkingHours(int maxWorkingHours) { 
        this.maxWorkingHours = maxWorkingHours; 
    }

    @Override
    public String getEmployeeType() {
        return "Temporary";
    }

    @Override
    public double calculateAnnualSalary() {
        // Para empleados temporales, calculamos basado en horas máximas y tarifa por hora
        double weeklyEarnings = hourlyRate * Math.min(maxWorkingHours, 40); // Máximo 40 horas/semana
        return weeklyEarnings * 52; // 52 semanas al año
    }

    /**
     * Verifica si el contrato ha expirado
     */
    public boolean isContractExpired() {
        return LocalDate.now().isAfter(contractEndDate) || LocalDate.now().equals(contractEndDate);
    }

    /**
     * Calcula los días restantes del contrato
     */
    public long getDaysUntilContractEnd() {
        return java.time.temporal.ChronoUnit.DAYS.between(LocalDate.now(), contractEndDate);
    }

    @Override
    public String toString() {
        return "TemporaryEmployee{" +
                "employeeId='" + employeeId + '\'' +
                ", fullName='" + getFullName() + '\'' +
                ", email='" + email + '\'' +
                ", contractEndDate=" + contractEndDate +
                ", contractType='" + contractType + '\'' +
                ", hourlyRate=" + hourlyRate +
                '}';
    }
}