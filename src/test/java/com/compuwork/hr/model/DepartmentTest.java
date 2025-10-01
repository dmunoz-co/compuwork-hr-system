package com.compuwork.hr.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests unitarios para la clase Department
 */
class DepartmentTest {

    private Department department;

    @BeforeEach
    void setUp() {
        department = new Department("IT", "Information Technology", 
                                  "Technology department", "MGR001", 150000.0, "Floor 3");
    }

    @Test
    void testDepartmentCreation() {
        assertEquals("IT", department.getDepartmentId());
        assertEquals("Information Technology", department.getName());
        assertEquals("Technology department", department.getDescription());
        assertEquals("MGR001", department.getManagerId());
        assertEquals(150000.0, department.getBudget());
        assertEquals("Floor 3", department.getLocation());
        assertTrue(department.isEmpty());
        assertEquals(0, department.getEmployeeCount());
    }

    @Test
    void testDefaultConstructor() {
        Department defaultDept = new Department();
        assertNotNull(defaultDept.getEmployeeIds());
        assertTrue(defaultDept.isEmpty());
        assertEquals(0, defaultDept.getEmployeeCount());
    }

    @Test
    void testAddEmployee() {
        assertTrue(department.addEmployee("EMP001"));
        assertEquals(1, department.getEmployeeCount());
        assertFalse(department.isEmpty());
        assertTrue(department.hasEmployee("EMP001"));
        
        // Agregar el mismo empleado nuevamente (no debería agregarse)
        assertFalse(department.addEmployee("EMP001"));
        assertEquals(1, department.getEmployeeCount());
        
        // Agregar otro empleado
        assertTrue(department.addEmployee("EMP002"));
        assertEquals(2, department.getEmployeeCount());
        assertTrue(department.hasEmployee("EMP002"));
    }

    @Test
    void testRemoveEmployee() {
        // Agregar empleados
        department.addEmployee("EMP001");
        department.addEmployee("EMP002");
        assertEquals(2, department.getEmployeeCount());
        
        // Remover empleado existente
        assertTrue(department.removeEmployee("EMP001"));
        assertEquals(1, department.getEmployeeCount());
        assertFalse(department.hasEmployee("EMP001"));
        assertTrue(department.hasEmployee("EMP002"));
        
        // Intentar remover empleado que no existe
        assertFalse(department.removeEmployee("EMP999"));
        assertEquals(1, department.getEmployeeCount());
        
        // Remover último empleado
        assertTrue(department.removeEmployee("EMP002"));
        assertEquals(0, department.getEmployeeCount());
        assertTrue(department.isEmpty());
    }

    @Test
    void testAddNullEmployee() {
        assertFalse(department.addEmployee(null));
        assertEquals(0, department.getEmployeeCount());
        assertTrue(department.isEmpty());
    }

    @Test
    void testHasEmployee() {
        assertFalse(department.hasEmployee("EMP001"));
        assertFalse(department.hasEmployee(null));
        
        department.addEmployee("EMP001");
        assertTrue(department.hasEmployee("EMP001"));
        assertFalse(department.hasEmployee("EMP002"));
        assertFalse(department.hasEmployee(null));
    }

    @Test
    void testClearEmployees() {
        department.addEmployee("EMP001");
        department.addEmployee("EMP002");
        department.addEmployee("EMP003");
        assertEquals(3, department.getEmployeeCount());
        
        department.clearEmployees();
        assertEquals(0, department.getEmployeeCount());
        assertTrue(department.isEmpty());
        assertFalse(department.hasEmployee("EMP001"));
        assertFalse(department.hasEmployee("EMP002"));
        assertFalse(department.hasEmployee("EMP003"));
    }

    @Test
    void testGetEmployeeIds() {
        department.addEmployee("EMP001");
        department.addEmployee("EMP002");
        
        var employeeIds = department.getEmployeeIds();
        assertEquals(2, employeeIds.size());
        assertTrue(employeeIds.contains("EMP001"));
        assertTrue(employeeIds.contains("EMP002"));
        
        // Verificar que es una copia defensiva
        employeeIds.add("EMP999");
        assertEquals(2, department.getEmployeeCount()); // No debe cambiar
        assertFalse(department.hasEmployee("EMP999"));
    }

    @Test
    void testSetEmployeeIds() {
        var newEmployeeIds = new java.util.ArrayList<>(java.util.Arrays.asList("EMP001", "EMP002", "EMP003"));
        department.setEmployeeIds(newEmployeeIds);
        
        assertEquals(3, department.getEmployeeCount());
        assertTrue(department.hasEmployee("EMP001"));
        assertTrue(department.hasEmployee("EMP002"));
        assertTrue(department.hasEmployee("EMP003"));
        
        // Verificar que se hace una copia defensiva
        newEmployeeIds.clear(); // No debe afectar al departamento
        assertEquals(3, department.getEmployeeCount());
    }

    @Test
    void testDepartmentEquality() {
        Department dept1 = new Department();
        dept1.setDepartmentId("IT");
        
        Department dept2 = new Department();
        dept2.setDepartmentId("IT");
        
        Department dept3 = new Department();
        dept3.setDepartmentId("HR");
        
        assertEquals(dept1, dept2);
        assertEquals(dept1.hashCode(), dept2.hashCode());
        assertNotEquals(dept1, dept3);
    }

    @Test
    void testToString() {
        String result = department.toString();
        
        assertTrue(result.contains("Department"));
        assertTrue(result.contains("IT"));
        assertTrue(result.contains("Information Technology"));
        assertTrue(result.contains("MGR001"));
        assertTrue(result.contains("employeeCount=0"));
        assertTrue(result.contains("budget=150000"));
        assertTrue(result.contains("Floor 3"));
    }

    @Test
    void testManagerOperations() {
        assertEquals("MGR001", department.getManagerId());
        
        department.setManagerId("MGR002");
        assertEquals("MGR002", department.getManagerId());
        
        department.setManagerId(null);
        assertNull(department.getManagerId());
    }

    @Test
    void testBudgetOperations() {
        assertEquals(150000.0, department.getBudget());
        
        department.setBudget(200000.0);
        assertEquals(200000.0, department.getBudget());
        
        department.setBudget(0.0);
        assertEquals(0.0, department.getBudget());
    }

    @Test
    void testLocationOperations() {
        assertEquals("Floor 3", department.getLocation());
        
        department.setLocation("Floor 2");
        assertEquals("Floor 2", department.getLocation());
        
        department.setLocation("");
        assertEquals("", department.getLocation());
        
        department.setLocation(null);
        assertNull(department.getLocation());
    }

    @Test
    void testDepartmentWithManyEmployees() {
        // Agregar muchos empleados
        for (int i = 1; i <= 100; i++) {
            assertTrue(department.addEmployee("EMP" + String.format("%03d", i)));
        }
        
        assertEquals(100, department.getEmployeeCount());
        assertFalse(department.isEmpty());
        
        // Verificar que todos están presentes
        for (int i = 1; i <= 100; i++) {
            assertTrue(department.hasEmployee("EMP" + String.format("%03d", i)));
        }
        
        // Remover algunos empleados
        for (int i = 1; i <= 50; i++) {
            assertTrue(department.removeEmployee("EMP" + String.format("%03d", i)));
        }
        
        assertEquals(50, department.getEmployeeCount());
        
        // Verificar que los empleados correctos fueron removidos
        for (int i = 1; i <= 50; i++) {
            assertFalse(department.hasEmployee("EMP" + String.format("%03d", i)));
        }
        for (int i = 51; i <= 100; i++) {
            assertTrue(department.hasEmployee("EMP" + String.format("%03d", i)));
        }
    }

    @Test
    void testDepartmentImmutability() {
        department.addEmployee("EMP001");
        department.addEmployee("EMP002");
        
        var employeeIdsCopy = department.getEmployeeIds();
        
        // Modificar la copia no debe afectar el original
        employeeIdsCopy.clear();
        assertEquals(2, department.getEmployeeCount()); // Debe seguir siendo 2
        assertTrue(department.hasEmployee("EMP001"));
        assertTrue(department.hasEmployee("EMP002"));
    }
}