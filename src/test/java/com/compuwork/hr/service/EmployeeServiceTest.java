package com.compuwork.hr.service;

import com.compuwork.hr.model.*;
import com.compuwork.hr.repository.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.time.LocalDate;
import java.util.*;

/**
 * Tests unitarios para la clase EmployeeService
 */
class EmployeeServiceTest {

    private EmployeeService employeeService;
    private EmployeeRepository employeeRepository;
    private DepartmentRepository departmentRepository;

    @BeforeEach
    void setUp() {
        employeeRepository = mock(EmployeeRepository.class);
        departmentRepository = mock(DepartmentRepository.class);
        employeeService = new EmployeeService(employeeRepository, departmentRepository);
    }

    @Test
    void testCreatePermanentEmployee() {
        // Arrange
        String employeeId = "EMP001";
        when(employeeRepository.existsById(employeeId)).thenReturn(false);
        when(employeeRepository.save(any(PermanentEmployee.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        Employee result = employeeService.createPermanentEmployee(
            employeeId, "Juan", "Pérez", "juan@company.com", "+1-555-0001", 
            5000.0, 20, true, 15.0
        );

        // Assert
        assertNotNull(result);
        assertEquals(employeeId, result.getEmployeeId());
        assertEquals("Juan", result.getFirstName());
        assertEquals("Pérez", result.getLastName());
        assertEquals("Permanent", result.getEmployeeType());
        assertTrue(result instanceof PermanentEmployee);
        
        verify(employeeRepository).existsById(employeeId);
        verify(employeeRepository).save(any(PermanentEmployee.class));
    }

    @Test
    void testCreatePermanentEmployeeWithExistingId() {
        // Arrange
        String employeeId = "EMP001";
        when(employeeRepository.existsById(employeeId)).thenReturn(true);

        // Act & Assert
        Exception exception = assertThrows(IllegalArgumentException.class, () -> {
            employeeService.createPermanentEmployee(
                employeeId, "Juan", "Pérez", "juan@company.com", "+1-555-0001", 
                5000.0, 20, true, 15.0
            );
        });
        
        assertEquals("Employee with ID EMP001 already exists", exception.getMessage());
        verify(employeeRepository).existsById(employeeId);
        verify(employeeRepository, never()).save(any());
    }

    @Test
    void testCreateTemporaryEmployee() {
        // Arrange
        String employeeId = "EMP002";
        when(employeeRepository.existsById(employeeId)).thenReturn(false);
        when(employeeRepository.save(any(TemporaryEmployee.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        Employee result = employeeService.createTemporaryEmployee(
            employeeId, "María", "García", "maria@company.com", "+1-555-0002", 
            3000.0, LocalDate.of(2024, 12, 31), "Project-based", 25.0, 40
        );

        // Assert
        assertNotNull(result);
        assertEquals(employeeId, result.getEmployeeId());
        assertEquals("María", result.getFirstName());
        assertEquals("García", result.getLastName());
        assertEquals("Temporary", result.getEmployeeType());
        assertTrue(result instanceof TemporaryEmployee);
        
        verify(employeeRepository).existsById(employeeId);
        verify(employeeRepository).save(any(TemporaryEmployee.class));
    }

    @Test
    void testFindEmployeeById() {
        // Arrange
        String employeeId = "EMP001";
        PermanentEmployee employee = new PermanentEmployee();
        employee.setEmployeeId(employeeId);
        when(employeeRepository.findById(employeeId)).thenReturn(Optional.of(employee));

        // Act
        Optional<Employee> result = employeeService.findEmployeeById(employeeId);

        // Assert
        assertTrue(result.isPresent());
        assertEquals(employeeId, result.get().getEmployeeId());
        verify(employeeRepository).findById(employeeId);
    }

    @Test
    void testFindEmployeeByIdNotFound() {
        // Arrange
        String employeeId = "EMP999";
        when(employeeRepository.findById(employeeId)).thenReturn(Optional.empty());

        // Act
        Optional<Employee> result = employeeService.findEmployeeById(employeeId);

        // Assert
        assertFalse(result.isPresent());
        verify(employeeRepository).findById(employeeId);
    }

    @Test
    void testGetAllEmployees() {
        // Arrange
        List<Employee> employees = Arrays.asList(
            new PermanentEmployee(), new TemporaryEmployee()
        );
        when(employeeRepository.findAll()).thenReturn(employees);

        // Act
        List<Employee> result = employeeService.getAllEmployees();

        // Assert
        assertEquals(2, result.size());
        verify(employeeRepository).findAll();
    }

    @Test
    void testAssignEmployeeToDepartment() {
        // Arrange
        String employeeId = "EMP001";
        String departmentId = "IT";
        
        PermanentEmployee employee = new PermanentEmployee();
        employee.setEmployeeId(employeeId);
        
        Department department = new Department();
        department.setDepartmentId(departmentId);
        
        when(employeeRepository.findById(employeeId)).thenReturn(Optional.of(employee));
        when(departmentRepository.existsById(departmentId)).thenReturn(true);
        when(departmentRepository.findById(departmentId)).thenReturn(Optional.of(department));
        when(employeeRepository.update(any(Employee.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(departmentRepository.update(any(Department.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        boolean result = employeeService.assignEmployeeToDepartment(employeeId, departmentId);

        // Assert
        assertTrue(result);
        assertEquals(departmentId, employee.getDepartmentId());
        assertTrue(department.hasEmployee(employeeId));
        
        verify(employeeRepository).findById(employeeId);
        verify(departmentRepository).existsById(departmentId);
        verify(employeeRepository).update(employee);
        verify(departmentRepository).update(department);
    }

    @Test
    void testAssignEmployeeToDepartmentEmployeeNotFound() {
        // Arrange
        String employeeId = "EMP999";
        String departmentId = "IT";
        when(employeeRepository.findById(employeeId)).thenReturn(Optional.empty());

        // Act & Assert
        Exception exception = assertThrows(IllegalArgumentException.class, () -> {
            employeeService.assignEmployeeToDepartment(employeeId, departmentId);
        });
        
        assertEquals("Employee with ID EMP999 not found", exception.getMessage());
        verify(employeeRepository).findById(employeeId);
        verify(departmentRepository, never()).existsById(any());
    }

    @Test
    void testAssignEmployeeToDepartmentDepartmentNotFound() {
        // Arrange
        String employeeId = "EMP001";
        String departmentId = "INVALID";
        
        PermanentEmployee employee = new PermanentEmployee();
        employee.setEmployeeId(employeeId);
        
        when(employeeRepository.findById(employeeId)).thenReturn(Optional.of(employee));
        when(departmentRepository.existsById(departmentId)).thenReturn(false);

        // Act & Assert
        Exception exception = assertThrows(IllegalArgumentException.class, () -> {
            employeeService.assignEmployeeToDepartment(employeeId, departmentId);
        });
        
        assertEquals("Department with ID INVALID not found", exception.getMessage());
        verify(employeeRepository).findById(employeeId);
        verify(departmentRepository).existsById(departmentId);
    }

    @Test
    void testUpdateEmployeePerformance() {
        // Arrange
        String employeeId = "EMP001";
        PermanentEmployee employee = new PermanentEmployee();
        employee.setEmployeeId(employeeId);
        
        when(employeeRepository.findById(employeeId)).thenReturn(Optional.of(employee));
        when(employeeRepository.update(any(Employee.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        boolean result = employeeService.updateEmployeePerformance(
            employeeId, 85.0, 90.0, 88.0, 92.0, 5, 25, "Excellent performance"
        );

        // Assert
        assertTrue(result);
        PerformanceMetrics metrics = employee.getPerformanceMetrics();
        assertEquals(85.0, metrics.getProductivityScore());
        assertEquals(90.0, metrics.getQualityScore());
        assertEquals(88.0, metrics.getTeamworkScore());
        assertEquals(92.0, metrics.getPunctualityScore());
        assertEquals(5, metrics.getProjectsCompleted());
        assertEquals(25, metrics.getTasksCompleted());
        assertEquals("Excellent performance", metrics.getEvaluatorComments());
        
        verify(employeeRepository).findById(employeeId);
        verify(employeeRepository).update(employee);
    }

    @Test
    void testUpdateEmployeePerformanceEmployeeNotFound() {
        // Arrange
        String employeeId = "EMP999";
        when(employeeRepository.findById(employeeId)).thenReturn(Optional.empty());

        // Act
        boolean result = employeeService.updateEmployeePerformance(
            employeeId, 85.0, 90.0, 88.0, 92.0, 5, 25, "Comments"
        );

        // Assert
        assertFalse(result);
        verify(employeeRepository).findById(employeeId);
        verify(employeeRepository, never()).update(any());
    }

    @Test
    void testDeleteEmployee() {
        // Arrange
        String employeeId = "EMP001";
        String departmentId = "IT";
        
        PermanentEmployee employee = new PermanentEmployee();
        employee.setEmployeeId(employeeId);
        employee.setDepartmentId(departmentId);
        
        Department department = new Department();
        department.setDepartmentId(departmentId);
        department.addEmployee(employeeId);
        
        when(employeeRepository.findById(employeeId)).thenReturn(Optional.of(employee));
        when(departmentRepository.findById(departmentId)).thenReturn(Optional.of(department));
        when(departmentRepository.update(any(Department.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(employeeRepository.deleteById(employeeId)).thenReturn(true);

        // Act
        boolean result = employeeService.deleteEmployee(employeeId);

        // Assert
        assertTrue(result);
        assertFalse(department.hasEmployee(employeeId));
        
        verify(employeeRepository).findById(employeeId);
        verify(departmentRepository).findById(departmentId);
        verify(departmentRepository).update(department);
        verify(employeeRepository).deleteById(employeeId);
    }

    @Test
    void testDeleteEmployeeNotFound() {
        // Arrange
        String employeeId = "EMP999";
        when(employeeRepository.findById(employeeId)).thenReturn(Optional.empty());

        // Act
        boolean result = employeeService.deleteEmployee(employeeId);

        // Assert
        assertFalse(result);
        verify(employeeRepository).findById(employeeId);
        verify(employeeRepository, never()).deleteById(any());
    }

    @Test
    void testGetEmployeeStatistics() {
        // Arrange
        List<Employee> employees = Arrays.asList(
            createPermanentEmployee("EMP001", 85.0),
            createPermanentEmployee("EMP002", 75.0),
            createTemporaryEmployee("EMP003", 80.0)
        );
        when(employeeRepository.findAll()).thenReturn(employees);

        // Act
        EmployeeService.EmployeeStatistics stats = employeeService.getEmployeeStatistics();

        // Assert
        assertEquals(3, stats.getTotalEmployees());
        assertEquals(2, stats.getPermanentEmployees());
        assertEquals(1, stats.getTemporaryEmployees());
        assertEquals(80.0, stats.getAveragePerformance(), 0.01); // (85+75+80)/3
        
        verify(employeeRepository).findAll();
    }

    @Test
    void testValidateEmployeeDataInvalidEmail() {
        // Act & Assert
        Exception exception = assertThrows(IllegalArgumentException.class, () -> {
            employeeService.createPermanentEmployee(
                "EMP001", "Juan", "Pérez", "invalid-email", "+1-555-0001", 
                5000.0, 20, true, 15.0
            );
        });
        
        assertEquals("Invalid email format", exception.getMessage());
    }

    @Test
    void testValidateEmployeeDataNullFields() {
        // Test null employee ID
        Exception exception1 = assertThrows(IllegalArgumentException.class, () -> {
            employeeService.createPermanentEmployee(
                null, "Juan", "Pérez", "juan@company.com", "+1-555-0001", 
                5000.0, 20, true, 15.0
            );
        });
        assertEquals("Employee ID cannot be null or empty", exception1.getMessage());

        // Test empty first name
        Exception exception2 = assertThrows(IllegalArgumentException.class, () -> {
            employeeService.createPermanentEmployee(
                "EMP001", "", "Pérez", "juan@company.com", "+1-555-0001", 
                5000.0, 20, true, 15.0
            );
        });
        assertEquals("First name cannot be null or empty", exception2.getMessage());

        // Test null last name
        Exception exception3 = assertThrows(IllegalArgumentException.class, () -> {
            employeeService.createPermanentEmployee(
                "EMP001", "Juan", null, "juan@company.com", "+1-555-0001", 
                5000.0, 20, true, 15.0
            );
        });
        assertEquals("Last name cannot be null or empty", exception3.getMessage());
    }

    // Helper methods
    private PermanentEmployee createPermanentEmployee(String id, double performanceScore) {
        PermanentEmployee emp = new PermanentEmployee();
        emp.setEmployeeId(id);
        emp.setFirstName("Test");
        emp.setLastName("Employee");
        emp.getPerformanceMetrics().updateMetrics(performanceScore, performanceScore, 
                                                 performanceScore, performanceScore, 1, 1, "");
        return emp;
    }

    private TemporaryEmployee createTemporaryEmployee(String id, double performanceScore) {
        TemporaryEmployee emp = new TemporaryEmployee();
        emp.setEmployeeId(id);
        emp.setFirstName("Test");
        emp.setLastName("Temp");
        emp.getPerformanceMetrics().updateMetrics(performanceScore, performanceScore, 
                                                 performanceScore, performanceScore, 1, 1, "");
        return emp;
    }
}