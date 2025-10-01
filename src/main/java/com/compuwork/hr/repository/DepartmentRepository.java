package com.compuwork.hr.repository;

import com.compuwork.hr.model.Department;
import java.util.List;
import java.util.Optional;

/**
 * Interfaz que define las operaciones CRUD para la gestión de departamentos.
 * Sigue el patrón Repository para abstraer el acceso a datos.
 */
public interface DepartmentRepository {
    
    /**
     * Guarda un departamento en el repositorio
     */
    Department save(Department department);
    
    /**
     * Busca un departamento por su ID
     */
    Optional<Department> findById(String departmentId);
    
    /**
     * Obtiene todos los departamentos
     */
    List<Department> findAll();
    
    /**
     * Busca departamentos por nombre (parcial)
     */
    List<Department> findByNameContaining(String name);
    
    /**
     * Busca departamentos por ubicación
     */
    List<Department> findByLocation(String location);
    
    /**
     * Busca departamento por manager ID
     */
    Optional<Department> findByManagerId(String managerId);
    
    /**
     * Actualiza un departamento existente
     */
    Department update(Department department);
    
    /**
     * Elimina un departamento por su ID
     */
    boolean deleteById(String departmentId);
    
    /**
     * Verifica si existe un departamento con el ID dado
     */
    boolean existsById(String departmentId);
    
    /**
     * Cuenta el número total de departamentos
     */
    long count();
}