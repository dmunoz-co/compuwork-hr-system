package com.compuwork.hr.repository;

import com.compuwork.hr.model.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Tests unitarios para InMemoryEmployeeRepository
 */
class InMemoryEmployeeRepositoryTest {

    private InMemoryEmployeeRepository repository;
    private PermanentEmployee permanentEmployee;
    private TemporaryEmployee temporaryEmployee;

    @BeforeEach
    void setUp() {
        // Usar un archivo temporal para tests
        repository = new InMemoryEmployeeRepository("test-data/test_employees.json");
        repository.clear(); // Limpiar datos previos
        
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

    @AfterEach
    void tearDown() {
        repository.clear(); // Limpiar después de cada test
    }

    @Test
    void testSaveEmployee() {
        Employee saved = repository.save(permanentEmployee);
        
        assertNotNull(saved);
        assertEquals("EMP001", saved.getEmployeeId());
        assertEquals("Juan", saved.getFirstName());
        assertEquals("Pérez", saved.getLastName());
        assertEquals(1, repository.count());
    }

    @Test
    void testSaveNullEmployee() {
        Exception exception = assertThrows(IllegalArgumentException.class, () -> {
            repository.save(null);
        });
        assertEquals("Employee and Employee ID cannot be null", exception.getMessage());
    }

    @Test
    void testSaveEmployeeWithNullId() {
        permanentEmployee.setEmployeeId(null);
        
        Exception exception = assertThrows(IllegalArgumentException.class, () -> {
            repository.save(permanentEmployee);
        });
        assertEquals("Employee and Employee ID cannot be null", exception.getMessage());
    }

    @Test
    void testFindById() {
        repository.save(permanentEmployee);
        
        Optional<Employee> found = repository.findById("EMP001");
        assertTrue(found.isPresent());
        assertEquals("EMP001", found.get().getEmployeeId());
        assertEquals("Juan", found.get().getFirstName());
    }

    @Test
    void testFindByIdNotFound() {
        Optional<Employee> found = repository.findById("EMP999");
        assertFalse(found.isPresent());
    }

    @Test
    void testFindByIdNull() {
        Optional<Employee> found = repository.findById(null);
        assertFalse(found.isPresent());
    }

    @Test
    void testFindAll() {
        repository.save(permanentEmployee);
        repository.save(temporaryEmployee);
        
        List<Employee> all = repository.findAll();
        assertEquals(2, all.size());
        
        // Verificar que ambos empleados están presentes
        boolean hasPermanent = all.stream().anyMatch(emp -> "EMP001".equals(emp.getEmployeeId()));
        boolean hasTemporary = all.stream().anyMatch(emp -> "EMP002".equals(emp.getEmployeeId()));
        assertTrue(hasPermanent);
        assertTrue(hasTemporary);
    }

    @Test
    void testFindAllEmpty() {
        List<Employee> all = repository.findAll();
        assertNotNull(all);
        assertTrue(all.isEmpty());
    }

    @Test
    void testFindByDepartmentId() {
        permanentEmployee.setDepartmentId("IT");
        temporaryEmployee.setDepartmentId("HR");
        repository.save(permanentEmployee);
        repository.save(temporaryEmployee);
        
        List<Employee> itEmployees = repository.findByDepartmentId("IT");
        assertEquals(1, itEmployees.size());
        assertEquals("EMP001", itEmployees.get(0).getEmployeeId());
        
        List<Employee> hrEmployees = repository.findByDepartmentId("HR");
        assertEquals(1, hrEmployees.size());
        assertEquals("EMP002", hrEmployees.get(0).getEmployeeId());
        
        List<Employee> salesEmployees = repository.findByDepartmentId("SALES");
        assertTrue(salesEmployees.isEmpty());
    }

    @Test
    void testFindByDepartmentIdNull() {
        repository.save(permanentEmployee);
        
        List<Employee> result = repository.findByDepartmentId(null);
        assertTrue(result.isEmpty());
    }

    @Test
    void testFindByType() {
        repository.save(permanentEmployee);
        repository.save(temporaryEmployee);
        
        List<Employee> permanent = repository.findByType("Permanent");
        assertEquals(1, permanent.size());
        assertEquals("EMP001", permanent.get(0).getEmployeeId());
        
        List<Employee> temporary = repository.findByType("Temporary");
        assertEquals(1, temporary.size());
        assertEquals("EMP002", temporary.get(0).getEmployeeId());
        
        List<Employee> invalid = repository.findByType("Invalid");
        assertTrue(invalid.isEmpty());
    }

    @Test
    void testFindByNameContaining() {
        repository.save(permanentEmployee);
        repository.save(temporaryEmployee);
        
        List<Employee> juanResults = repository.findByNameContaining("Juan");
        assertEquals(1, juanResults.size());
        assertEquals("EMP001", juanResults.get(0).getEmployeeId());
        
        List<Employee> garcia = repository.findByNameContaining("García");
        assertEquals(1, garcia.size());
        assertEquals("EMP002", garcia.get(0).getEmployeeId());
        
        List<Employee> partial = repository.findByNameContaining("ar");
        assertEquals(1, partial.size()); // Should find "García"
        
        List<Employee> notFound = repository.findByNameContaining("Smith");
        assertTrue(notFound.isEmpty());
    }

    @Test
    void testFindByNameContainingNull() {
        repository.save(permanentEmployee);
        
        List<Employee> result = repository.findByNameContaining(null);
        assertTrue(result.isEmpty());
    }

    @Test
    void testFindByNameContainingEmpty() {
        repository.save(permanentEmployee);
        
        List<Employee> result = repository.findByNameContaining("");
        assertTrue(result.isEmpty());
    }

    @Test
    void testUpdateEmployee() {
        repository.save(permanentEmployee);
        
        permanentEmployee.setFirstName("Updated Juan");
        permanentEmployee.setSalary(6000.0);
        
        Employee updated = repository.update(permanentEmployee);
        
        assertEquals("Updated Juan", updated.getFirstName());
        assertEquals(6000.0, updated.getSalary());
        
        // Verificar que se guardó en el repositorio
        Optional<Employee> found = repository.findById("EMP001");
        assertTrue(found.isPresent());
        assertEquals("Updated Juan", found.get().getFirstName());
        assertEquals(6000.0, found.get().getSalary());
    }

    @Test
    void testUpdateNonExistentEmployee() {
        Exception exception = assertThrows(IllegalArgumentException.class, () -> {
            repository.update(permanentEmployee);
        });
        assertEquals("Employee with ID EMP001 not found", exception.getMessage());
    }

    @Test
    void testUpdateNullEmployee() {
        Exception exception = assertThrows(IllegalArgumentException.class, () -> {
            repository.update(null);
        });
        assertEquals("Employee and Employee ID cannot be null", exception.getMessage());
    }

    @Test
    void testDeleteById() {
        repository.save(permanentEmployee);
        repository.save(temporaryEmployee);
        assertEquals(2, repository.count());
        
        boolean deleted = repository.deleteById("EMP001");
        assertTrue(deleted);
        assertEquals(1, repository.count());
        
        Optional<Employee> found = repository.findById("EMP001");
        assertFalse(found.isPresent());
        
        // El otro empleado debe seguir ahí
        Optional<Employee> stillThere = repository.findById("EMP002");
        assertTrue(stillThere.isPresent());
    }

    @Test
    void testDeleteByIdNotFound() {
        boolean deleted = repository.deleteById("EMP999");
        assertFalse(deleted);
    }

    @Test
    void testDeleteByIdNull() {
        boolean deleted = repository.deleteById(null);
        assertFalse(deleted);
    }

    @Test
    void testExistsById() {
        repository.save(permanentEmployee);
        
        assertTrue(repository.existsById("EMP001"));
        assertFalse(repository.existsById("EMP999"));
        assertFalse(repository.existsById(null));
    }

    @Test
    void testCount() {
        assertEquals(0, repository.count());
        
        repository.save(permanentEmployee);
        assertEquals(1, repository.count());
        
        repository.save(temporaryEmployee);
        assertEquals(2, repository.count());
        
        repository.deleteById("EMP001");
        assertEquals(1, repository.count());
        
        repository.clear();
        assertEquals(0, repository.count());
    }

    @Test
    void testCountByDepartmentId() {
        permanentEmployee.setDepartmentId("IT");
        temporaryEmployee.setDepartmentId("IT");
        repository.save(permanentEmployee);
        repository.save(temporaryEmployee);
        
        assertEquals(2, repository.countByDepartmentId("IT"));
        assertEquals(0, repository.countByDepartmentId("HR"));
        assertEquals(0, repository.countByDepartmentId(null));
    }

    @Test
    void testClearRepository() {
        repository.save(permanentEmployee);
        repository.save(temporaryEmployee);
        assertEquals(2, repository.count());
        
        repository.clear();
        assertEquals(0, repository.count());
        assertTrue(repository.findAll().isEmpty());
    }

    @Test
    void testRepositoryPersistence() {
        // Test that data is properly saved in memory first
        repository.save(permanentEmployee);
        repository.save(temporaryEmployee);
        
        assertEquals(2, repository.count());
        assertTrue(repository.existsById("EMP001"));
        assertTrue(repository.existsById("EMP002"));
        
        // Test clear functionality
        repository.clear();
        assertEquals(0, repository.count());
        assertFalse(repository.existsById("EMP001"));
        assertFalse(repository.existsById("EMP002"));
        
        // Test save after clear
        repository.save(permanentEmployee);
        assertEquals(1, repository.count());
        assertTrue(repository.existsById("EMP001"));
    }

    @Test
    void testEmployeeWithComplexData() {
        // Configurar métricas de desempeño
        permanentEmployee.getPerformanceMetrics().updateMetrics(
            85.0, 90.0, 88.0, 92.0, 5, 25, "Excellent performance"
        );
        permanentEmployee.setDepartmentId("IT");
        
        repository.save(permanentEmployee);
        
        Optional<Employee> found = repository.findById("EMP001");
        assertTrue(found.isPresent());
        
        Employee foundEmployee = found.get();
        assertEquals("IT", foundEmployee.getDepartmentId());
        
        PerformanceMetrics metrics = foundEmployee.getPerformanceMetrics();
        assertEquals(85.0, metrics.getProductivityScore());
        assertEquals(90.0, metrics.getQualityScore());
        assertEquals(88.0, metrics.getTeamworkScore());
        assertEquals(92.0, metrics.getPunctualityScore());
        assertEquals(5, metrics.getProjectsCompleted());
        assertEquals(25, metrics.getTasksCompleted());
        assertEquals("Excellent performance", metrics.getEvaluatorComments());
    }
}