package com.compuwork.hr.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;

/**
 * Tests unitarios para las clases Employee, PermanentEmployee y TemporaryEmployee
 */
class EmployeeTest {

    private PermanentEmployee permanentEmployee;
    private TemporaryEmployee temporaryEmployee;

    @BeforeEach
    void setUp() {
        permanentEmployee = new PermanentEmployee(
            "EMP001", "Juan", "Pérez", "juan@company.com", "+1-555-0001",
            LocalDate.of(2020, 1, 15), 5000.0, 20, true, 15.0
        );
        
        temporaryEmployee = new TemporaryEmployee(
            "EMP002", "María", "García", "maria@company.com", "+1-555-0002",
            LocalDate.of(2023, 6, 1), 3000.0, LocalDate.of(2024, 12, 31),
            "Project-based", 25.0, 40
        );
    }

    @Test
    void testPermanentEmployeeCreation() {
        assertEquals("EMP001", permanentEmployee.getEmployeeId());
        assertEquals("Juan", permanentEmployee.getFirstName());
        assertEquals("Pérez", permanentEmployee.getLastName());
        assertEquals("juan@company.com", permanentEmployee.getEmail());
        assertEquals("+1-555-0001", permanentEmployee.getPhone());
        assertEquals(5000.0, permanentEmployee.getSalary());
        assertEquals(20, permanentEmployee.getVacationDays());
        assertTrue(permanentEmployee.isHasHealthInsurance());
        assertEquals(15.0, permanentEmployee.getBonusPercentage());
        assertEquals("Permanent", permanentEmployee.getEmployeeType());
    }

    @Test
    void testTemporaryEmployeeCreation() {
        assertEquals("EMP002", temporaryEmployee.getEmployeeId());
        assertEquals("María", temporaryEmployee.getFirstName());
        assertEquals("García", temporaryEmployee.getLastName());
        assertEquals("maria@company.com", temporaryEmployee.getEmail());
        assertEquals("+1-555-0002", temporaryEmployee.getPhone());
        assertEquals(3000.0, temporaryEmployee.getSalary());
        assertEquals(LocalDate.of(2024, 12, 31), temporaryEmployee.getContractEndDate());
        assertEquals("Project-based", temporaryEmployee.getContractType());
        assertEquals(25.0, temporaryEmployee.getHourlyRate());
        assertEquals(40, temporaryEmployee.getMaxWorkingHours());
        assertEquals("Temporary", temporaryEmployee.getEmployeeType());
    }

    @Test
    void testFullName() {
        assertEquals("Juan Pérez", permanentEmployee.getFullName());
        assertEquals("María García", temporaryEmployee.getFullName());
    }

    @Test
    void testPermanentEmployeeAnnualSalary() {
        // Salary = 5000 * 12 = 60000
        // Bonus = 60000 * 0.15 = 9000
        // Total = 69000
        double expected = (5000.0 * 12) + (5000.0 * 12 * 0.15);
        assertEquals(expected, permanentEmployee.calculateAnnualSalary(), 0.01);
    }

    @Test
    void testTemporaryEmployeeAnnualSalary() {
        // 25.0 * 40 hours * 52 weeks = 52000
        double expected = 25.0 * 40 * 52;
        assertEquals(expected, temporaryEmployee.calculateAnnualSalary(), 0.01);
    }

    @Test
    void testPermanentEmployeeVacationDays() {
        // Empleado contratado en 2020, en 2023 tendría 3 años de experiencia
        // 20 días base + 3 días adicionales = 23 días (pero máximo 30)
        int availableDays = permanentEmployee.getAvailableVacationDays();
        assertTrue(availableDays >= 20); // Al menos los días base
        assertTrue(availableDays <= 30); // No más del máximo
    }

    @Test
    void testTemporaryEmployeeContractStatus() {
        // Create employee with future contract date to ensure it's not expired
        TemporaryEmployee futureEmployee = new TemporaryEmployee(
            "EMP004", "Test", "Future", "test@company.com", "+1-555-0004",
            LocalDate.now(), 3000.0, LocalDate.now().plusYears(1),
            "Project-based", 25.0, 40
        );
        
        assertFalse(futureEmployee.isContractExpired());
        
        // Días hasta el fin del contrato
        long daysUntilEnd = futureEmployee.getDaysUntilContractEnd();
        assertTrue(daysUntilEnd > 0);
    }

    @Test
    void testTemporaryEmployeeExpiredContract() {
        // Crear empleado con contrato expirado
        TemporaryEmployee expiredEmployee = new TemporaryEmployee(
            "EMP003", "Carlos", "López", "carlos@company.com", "+1-555-0003",
            LocalDate.now().minusYears(1), 3000.0, LocalDate.now().minusMonths(3),
            "Seasonal", 20.0, 35
        );
        
        assertTrue(expiredEmployee.isContractExpired());
        assertTrue(expiredEmployee.getDaysUntilContractEnd() < 0);
    }

    @Test
    void testEmployeePerformanceMetrics() {
        assertNotNull(permanentEmployee.getPerformanceMetrics());
        assertNotNull(temporaryEmployee.getPerformanceMetrics());
        
        // Verificar que las métricas se inicialicen correctamente
        assertEquals(0.0, permanentEmployee.getPerformanceMetrics().getOverallScore());
        assertEquals(0.0, temporaryEmployee.getPerformanceMetrics().getOverallScore());
    }

    @Test
    void testDepartmentAssignment() {
        assertNull(permanentEmployee.getDepartmentId());
        
        permanentEmployee.setDepartmentId("IT");
        assertEquals("IT", permanentEmployee.getDepartmentId());
        
        permanentEmployee.setDepartmentId(null);
        assertNull(permanentEmployee.getDepartmentId());
    }

    @Test
    void testEmployeeEquality() {
        PermanentEmployee employee1 = new PermanentEmployee();
        employee1.setEmployeeId("EMP001");
        
        PermanentEmployee employee2 = new PermanentEmployee();
        employee2.setEmployeeId("EMP001");
        
        PermanentEmployee employee3 = new PermanentEmployee();
        employee3.setEmployeeId("EMP999");
        
        assertEquals(employee1, employee2);
        assertEquals(employee1.hashCode(), employee2.hashCode());
        assertNotEquals(employee1, employee3);
    }

    @Test
    void testEmployeeToString() {
        String result = permanentEmployee.toString();
        
        assertTrue(result.contains("PermanentEmployee"));
        assertTrue(result.contains("EMP001"));
        assertTrue(result.contains("Juan Pérez"));
        assertTrue(result.contains("juan@company.com"));
    }

    @Test
    void testPerformanceMetricsUpdate() {
        PerformanceMetrics metrics = permanentEmployee.getPerformanceMetrics();
        metrics.updateMetrics(85.0, 90.0, 88.0, 92.0, 5, 25, "Excellent performance");
        
        assertEquals(85.0, metrics.getProductivityScore());
        assertEquals(90.0, metrics.getQualityScore());
        assertEquals(88.0, metrics.getTeamworkScore());
        assertEquals(92.0, metrics.getPunctualityScore());
        assertEquals(5, metrics.getProjectsCompleted());
        assertEquals(25, metrics.getTasksCompleted());
        assertEquals("Excellent performance", metrics.getEvaluatorComments());
        
        double expectedOverall = (85.0 * 0.3) + (90.0 * 0.3) + (88.0 * 0.2) + (92.0 * 0.2);
        assertEquals(expectedOverall, metrics.getOverallScore(), 0.01);
        assertEquals("Muy Bueno", metrics.getPerformanceRating());
    }

    @Test
    void testDefaultConstructors() {
        PermanentEmployee defaultPermanent = new PermanentEmployee();
        TemporaryEmployee defaultTemporary = new TemporaryEmployee();
        
        assertNotNull(defaultPermanent.getPerformanceMetrics());
        assertNotNull(defaultTemporary.getPerformanceMetrics());
        assertEquals("Permanent", defaultPermanent.getEmployeeType());
        assertEquals("Temporary", defaultTemporary.getEmployeeType());
    }

    @Test
    void testSalaryCalculationEdgeCases() {
        // Empleado permanente sin bonus
        PermanentEmployee noBonusEmployee = new PermanentEmployee(
            "EMP004", "Test", "User", "test@company.com", "+1-555-0004",
            LocalDate.now(), 4000.0, 15, false, 0.0
        );
        
        double expectedNoBonus = 4000.0 * 12;
        assertEquals(expectedNoBonus, noBonusEmployee.calculateAnnualSalary(), 0.01);
        
        // Empleado temporal con horas limitadas
        TemporaryEmployee limitedHoursEmployee = new TemporaryEmployee(
            "EMP005", "Test2", "User2", "test2@company.com", "+1-555-0005",
            LocalDate.now(), 2000.0, LocalDate.now().plusMonths(6),
            "Part-time", 15.0, 20
        );
        
        double expectedLimitedHours = 15.0 * 20 * 52;
        assertEquals(expectedLimitedHours, limitedHoursEmployee.calculateAnnualSalary(), 0.01);
    }
}