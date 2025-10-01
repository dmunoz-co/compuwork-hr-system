package com.compuwork.hr.repository;

import com.compuwork.hr.model.Employee;
import java.util.List;
import java.util.Optional;

/**
 * Interfaz que define las operaciones CRUD para la gestión de empleados.
 * Sigue el patrón Repository para abstraer el acceso a datos.
 */
public interface EmployeeRepository {
    
    /**
     * Guarda un empleado en el repositorio
     */
    Employee save(Employee employee);
    
    /**
     * Busca un empleado por su ID
     */
    Optional<Employee> findById(String employeeId);
    
    /**
     * Obtiene todos los empleados
     */
    List<Employee> findAll();
    
    /**
     * Busca empleados por departamento
     */
    List<Employee> findByDepartmentId(String departmentId);
    
    /**
     * Busca empleados por tipo (Permanent/Temporary)
     */
    List<Employee> findByType(String type);
    
    /**
     * Busca empleados por nombre (parcial)
     */
    List<Employee> findByNameContaining(String name);
    
    /**
     * Actualiza un empleado existente
     */
    Employee update(Employee employee);
    
    /**
     * Elimina un empleado por su ID
     */
    boolean deleteById(String employeeId);
    
    /**
     * Verifica si existe un empleado con el ID dado
     */
    boolean existsById(String employeeId);
    
    /**
     * Cuenta el número total de empleados
     */
    long count();
    
    /**
     * Cuenta empleados por departamento
     */
    long countByDepartmentId(String departmentId);
}