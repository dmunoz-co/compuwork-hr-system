package com.compuwork.hr.model;

import com.fasterxml.jackson.annotation.JsonTypeName;
import java.time.LocalDate;

/**
 * Clase que representa un empleado permanente en el sistema.
 * Extiende la clase abstracta Employee con características específicas de empleados permanentes.
 */
@JsonTypeName("permanent")
public class PermanentEmployee extends Employee {
    private int vacationDays;
    private boolean hasHealthInsurance;
    private double bonusPercentage;

    /**
     * Constructor por defecto requerido para Jackson JSON
     */
    public PermanentEmployee() {
        super();
    }

    /**
     * Constructor parametrizado
     */
    public PermanentEmployee(String employeeId, String firstName, String lastName,
                           String email, String phone, LocalDate hireDate, double salary,
                           int vacationDays, boolean hasHealthInsurance, double bonusPercentage) {
        super(employeeId, firstName, lastName, email, phone, hireDate, salary);
        this.vacationDays = vacationDays;
        this.hasHealthInsurance = hasHealthInsurance;
        this.bonusPercentage = bonusPercentage;
    }

    // Getters y Setters específicos
    public int getVacationDays() { return vacationDays; }
    public void setVacationDays(int vacationDays) { this.vacationDays = vacationDays; }

    public boolean isHasHealthInsurance() { return hasHealthInsurance; }
    public void setHasHealthInsurance(boolean hasHealthInsurance) { 
        this.hasHealthInsurance = hasHealthInsurance; 
    }

    public double getBonusPercentage() { return bonusPercentage; }
    public void setBonusPercentage(double bonusPercentage) { 
        this.bonusPercentage = bonusPercentage; 
    }

    @Override
    public String getEmployeeType() {
        return "Permanent";
    }

    @Override
    public double calculateAnnualSalary() {
        double baseSalary = salary * 12;
        double bonus = baseSalary * (bonusPercentage / 100);
        return baseSalary + bonus;
    }

    /**
     * Método específico para empleados permanentes: calcular días de vacaciones disponibles
     */
    public int getAvailableVacationDays() {
        // Por cada año de trabajo, se otorgan días adicionales (máximo 30)
        int yearsWorked = LocalDate.now().getYear() - hireDate.getYear();
        int additionalDays = Math.min(yearsWorked, 10); // Máximo 10 días adicionales
        return Math.min(vacationDays + additionalDays, 30);
    }

    @Override
    public String toString() {
        return "PermanentEmployee{" +
                "employeeId='" + employeeId + '\'' +
                ", fullName='" + getFullName() + '\'' +
                ", email='" + email + '\'' +
                ", vacationDays=" + vacationDays +
                ", hasHealthInsurance=" + hasHealthInsurance +
                ", bonusPercentage=" + bonusPercentage +
                '}';
    }
}