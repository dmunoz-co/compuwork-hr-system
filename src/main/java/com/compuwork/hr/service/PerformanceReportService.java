package com.compuwork.hr.service;

import com.compuwork.hr.model.*;
import com.compuwork.hr.repository.EmployeeRepository;
import com.compuwork.hr.repository.DepartmentRepository;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Servicio para la generación de reportes de desempeño.
 * Genera reportes tanto individuales como de departamento con métricas detalladas.
 */
public class PerformanceReportService {
    
    private final EmployeeRepository employeeRepository;
    private final DepartmentRepository departmentRepository;

    /**
     * Constructor que inyecta las dependencias del repositorio
     */
    public PerformanceReportService(EmployeeRepository employeeRepository, 
                                   DepartmentRepository departmentRepository) {
        this.employeeRepository = employeeRepository;
        this.departmentRepository = departmentRepository;
    }

    /**
     * Genera un reporte de desempeño individual para un empleado
     */
    public PerformanceReport generateIndividualReport(String employeeId, 
                                                     LocalDate periodStart, 
                                                     LocalDate periodEnd,
                                                     String generatedBy) {
        
        Optional<Employee> employeeOpt = employeeRepository.findById(employeeId);
        if (employeeOpt.isEmpty()) {
            throw new IllegalArgumentException("Employee with ID " + employeeId + " not found");
        }

        Employee employee = employeeOpt.get();
        PerformanceMetrics metrics = employee.getPerformanceMetrics();
        
        String reportId = generateReportId("IND", employeeId);
        double overallScore = metrics.getOverallScore();
        String rating = metrics.getPerformanceRating();
        
        String summary = generateIndividualSummary(employee, metrics);
        List<String> recommendations = generateIndividualRecommendations(metrics);

        return new PerformanceReport(reportId, employeeId, employee.getFullName(),
                                   periodStart, periodEnd, overallScore, rating,
                                   summary, recommendations, generatedBy);
    }

    /**
     * Genera un reporte de desempeño de departamento
     */
    public PerformanceReport generateDepartmentReport(String departmentId, 
                                                     LocalDate periodStart, 
                                                     LocalDate periodEnd,
                                                     String generatedBy) {
        
        Optional<Department> departmentOpt = departmentRepository.findById(departmentId);
        if (departmentOpt.isEmpty()) {
            throw new IllegalArgumentException("Department with ID " + departmentId + " not found");
        }

        Department department = departmentOpt.get();
        List<Employee> employees = employeeRepository.findByDepartmentId(departmentId);
        
        if (employees.isEmpty()) {
            throw new IllegalArgumentException("Department " + department.getName() + " has no employees");
        }

        String reportId = generateReportId("DEPT", departmentId);
        
        DepartmentPerformanceMetrics deptMetrics = calculateDepartmentMetrics(employees);
        String summary = generateDepartmentSummary(department, employees, deptMetrics);
        List<String> recommendations = generateDepartmentRecommendations(deptMetrics, employees);

        return new PerformanceReport(reportId, PerformanceReport.ReportType.DEPARTMENT,
                                   departmentId, department.getName(), periodStart, periodEnd,
                                   deptMetrics.getOverallScore(), deptMetrics.getRating(),
                                   summary, recommendations, generatedBy);
    }

    /**
     * Genera reportes para todos los empleados
     */
    public List<PerformanceReport> generateAllEmployeeReports(LocalDate periodStart, 
                                                             LocalDate periodEnd,
                                                             String generatedBy) {
        
        List<Employee> allEmployees = employeeRepository.findAll();
        List<PerformanceReport> reports = new ArrayList<>();

        for (Employee employee : allEmployees) {
            try {
                PerformanceReport report = generateIndividualReport(
                    employee.getEmployeeId(), periodStart, periodEnd, generatedBy);
                reports.add(report);
            } catch (Exception e) {
                // Log error pero continúa con otros empleados
                System.err.println("Error generating report for employee " + 
                                 employee.getEmployeeId() + ": " + e.getMessage());
            }
        }

        return reports;
    }

    /**
     * Genera reportes para todos los departamentos
     */
    public List<PerformanceReport> generateAllDepartmentReports(LocalDate periodStart, 
                                                               LocalDate periodEnd,
                                                               String generatedBy) {
        
        List<Department> allDepartments = departmentRepository.findAll();
        List<PerformanceReport> reports = new ArrayList<>();

        for (Department department : allDepartments) {
            try {
                PerformanceReport report = generateDepartmentReport(
                    department.getDepartmentId(), periodStart, periodEnd, generatedBy);
                reports.add(report);
            } catch (Exception e) {
                // Log error pero continúa con otros departamentos
                System.err.println("Error generating report for department " + 
                                 department.getDepartmentId() + ": " + e.getMessage());
            }
        }

        return reports;
    }

    /**
     * Obtiene el ranking de empleados por desempeño
     */
    public List<EmployeePerformanceRanking> getEmployeePerformanceRanking() {
        List<Employee> allEmployees = employeeRepository.findAll();
        
        return allEmployees.stream()
            .map(emp -> new EmployeePerformanceRanking(
                emp.getEmployeeId(),
                emp.getFullName(),
                emp.getDepartmentId(),
                emp.getPerformanceMetrics().getOverallScore(),
                emp.getPerformanceMetrics().getPerformanceRating()
            ))
            .sorted(Comparator.comparingDouble(EmployeePerformanceRanking::getOverallScore).reversed())
            .collect(Collectors.toList());
    }

    /**
     * Obtiene el ranking de departamentos por desempeño
     */
    public List<DepartmentPerformanceRanking> getDepartmentPerformanceRanking() {
        List<Department> allDepartments = departmentRepository.findAll();
        List<DepartmentPerformanceRanking> rankings = new ArrayList<>();
        
        for (Department department : allDepartments) {
            List<Employee> employees = employeeRepository.findByDepartmentId(department.getDepartmentId());
            if (!employees.isEmpty()) {
                DepartmentPerformanceMetrics metrics = calculateDepartmentMetrics(employees);
                rankings.add(new DepartmentPerformanceRanking(
                    department.getDepartmentId(),
                    department.getName(),
                    employees.size(),
                    metrics.getOverallScore(),
                    metrics.getRating()
                ));
            }
        }
        
        return rankings.stream()
            .sorted(Comparator.comparingDouble(DepartmentPerformanceRanking::getOverallScore).reversed())
            .collect(Collectors.toList());
    }

    /**
     * Genera un ID único para el reporte
     */
    private String generateReportId(String prefix, String subjectId) {
        return prefix + "_" + subjectId + "_" + 
               LocalDate.now().toString().replace("-", "") + "_" +
               System.currentTimeMillis() % 10000;
    }

    /**
     * Genera el resumen para un reporte individual
     */
    private String generateIndividualSummary(Employee employee, PerformanceMetrics metrics) {
        StringBuilder summary = new StringBuilder();
        summary.append("Reporte de desempeño para ").append(employee.getFullName())
               .append(" (").append(employee.getEmployeeType()).append(")\n\n");
        
        summary.append("Métricas de Desempeño:\n");
        summary.append("- Productividad: ").append(String.format("%.1f", metrics.getProductivityScore())).append("/100\n");
        summary.append("- Calidad: ").append(String.format("%.1f", metrics.getQualityScore())).append("/100\n");
        summary.append("- Trabajo en Equipo: ").append(String.format("%.1f", metrics.getTeamworkScore())).append("/100\n");
        summary.append("- Puntualidad: ").append(String.format("%.1f", metrics.getPunctualityScore())).append("/100\n");
        summary.append("- Proyectos Completados: ").append(metrics.getProjectsCompleted()).append("\n");
        summary.append("- Tareas Completadas: ").append(metrics.getTasksCompleted()).append("\n\n");
        
        summary.append("Puntuación General: ").append(String.format("%.1f", metrics.getOverallScore()))
               .append("/100 (").append(metrics.getPerformanceRating()).append(")\n");
        
        if (metrics.getEvaluatorComments() != null && !metrics.getEvaluatorComments().trim().isEmpty()) {
            summary.append("\nComentarios del Evaluador:\n").append(metrics.getEvaluatorComments());
        }
        
        return summary.toString();
    }

    /**
     * Genera recomendaciones para un empleado individual
     */
    private List<String> generateIndividualRecommendations(PerformanceMetrics metrics) {
        List<String> recommendations = new ArrayList<>();
        
        if (metrics.getProductivityScore() < 70) {
            recommendations.add("Mejorar la productividad mediante capacitación en gestión del tiempo");
        }
        if (metrics.getQualityScore() < 70) {
            recommendations.add("Implementar revisiones de calidad y procesos de control");
        }
        if (metrics.getTeamworkScore() < 70) {
            recommendations.add("Participar en actividades de team building y comunicación");
        }
        if (metrics.getPunctualityScore() < 70) {
            recommendations.add("Establecer rutinas y recordatorios para mejorar la puntualidad");
        }
        if (metrics.getOverallScore() >= 85) {
            recommendations.add("Considerar para roles de liderazgo o mentoring");
        }
        
        return recommendations;
    }

    /**
     * Calcula métricas de desempeño del departamento
     */
    private DepartmentPerformanceMetrics calculateDepartmentMetrics(List<Employee> employees) {
        if (employees.isEmpty()) {
            return new DepartmentPerformanceMetrics(0, 0, 0, 0, 0, 0);
        }
        
        double avgProductivity = employees.stream()
            .mapToDouble(emp -> emp.getPerformanceMetrics().getProductivityScore())
            .average().orElse(0.0);
        
        double avgQuality = employees.stream()
            .mapToDouble(emp -> emp.getPerformanceMetrics().getQualityScore())
            .average().orElse(0.0);
        
        double avgTeamwork = employees.stream()
            .mapToDouble(emp -> emp.getPerformanceMetrics().getTeamworkScore())
            .average().orElse(0.0);
        
        double avgPunctuality = employees.stream()
            .mapToDouble(emp -> emp.getPerformanceMetrics().getPunctualityScore())
            .average().orElse(0.0);
        
        int totalProjects = employees.stream()
            .mapToInt(emp -> emp.getPerformanceMetrics().getProjectsCompleted())
            .sum();
        
        int totalTasks = employees.stream()
            .mapToInt(emp -> emp.getPerformanceMetrics().getTasksCompleted())
            .sum();
        
        return new DepartmentPerformanceMetrics(avgProductivity, avgQuality, 
                                              avgTeamwork, avgPunctuality, 
                                              totalProjects, totalTasks);
    }

    /**
     * Genera el resumen para un reporte de departamento
     */
    private String generateDepartmentSummary(Department department, List<Employee> employees,
                                           DepartmentPerformanceMetrics metrics) {
        StringBuilder summary = new StringBuilder();
        summary.append("Reporte de desempeño del departamento ").append(department.getName()).append("\n\n");
        
        summary.append("Información General:\n");
        summary.append("- Total de Empleados: ").append(employees.size()).append("\n");
        summary.append("- Empleados Permanentes: ")
               .append(employees.stream().filter(emp -> "Permanent".equals(emp.getEmployeeType())).count())
               .append("\n");
        summary.append("- Empleados Temporales: ")
               .append(employees.stream().filter(emp -> "Temporary".equals(emp.getEmployeeType())).count())
               .append("\n\n");
        
        summary.append("Métricas Promedio del Departamento:\n");
        summary.append("- Productividad: ").append(String.format("%.1f", metrics.getProductivityScore())).append("/100\n");
        summary.append("- Calidad: ").append(String.format("%.1f", metrics.getQualityScore())).append("/100\n");
        summary.append("- Trabajo en Equipo: ").append(String.format("%.1f", metrics.getTeamworkScore())).append("/100\n");
        summary.append("- Puntualidad: ").append(String.format("%.1f", metrics.getPunctualityScore())).append("/100\n");
        summary.append("- Total Proyectos Completados: ").append(metrics.getProjectsCompleted()).append("\n");
        summary.append("- Total Tareas Completadas: ").append(metrics.getTasksCompleted()).append("\n\n");
        
        summary.append("Puntuación General del Departamento: ")
               .append(String.format("%.1f", metrics.getOverallScore()))
               .append("/100 (").append(metrics.getRating()).append(")");
        
        return summary.toString();
    }

    /**
     * Genera recomendaciones para un departamento
     */
    private List<String> generateDepartmentRecommendations(DepartmentPerformanceMetrics metrics, 
                                                          List<Employee> employees) {
        List<String> recommendations = new ArrayList<>();
        
        if (metrics.getProductivityScore() < 70) {
            recommendations.add("Implementar herramientas de productividad y metodologías ágiles");
        }
        if (metrics.getQualityScore() < 70) {
            recommendations.add("Establecer estándares de calidad y procesos de revisión departamental");
        }
        if (metrics.getTeamworkScore() < 70) {
            recommendations.add("Organizar actividades de team building y mejorar la comunicación interna");
        }
        if (metrics.getPunctualityScore() < 70) {
            recommendations.add("Revisar horarios y políticas de asistencia del departamento");
        }
        
        // Análisis de distribución de rendimiento
        long lowPerformers = employees.stream()
            .filter(emp -> emp.getPerformanceMetrics().getOverallScore() < 60)
            .count();
        
        if (lowPerformers > employees.size() * 0.3) {
            recommendations.add("Implementar programa de capacitación para empleados con bajo rendimiento");
        }
        
        if (metrics.getOverallScore() >= 85) {
            recommendations.add("Departamento modelo - considerar como referencia para otros departamentos");
        }
        
        return recommendations;
    }

    /**
     * Clase interna para métricas de desempeño de departamento
     */
    private static class DepartmentPerformanceMetrics {
        private final double productivityScore;
        private final double qualityScore;
        private final double teamworkScore;
        private final double punctualityScore;
        private final int projectsCompleted;
        private final int tasksCompleted;

        public DepartmentPerformanceMetrics(double productivityScore, double qualityScore,
                                          double teamworkScore, double punctualityScore,
                                          int projectsCompleted, int tasksCompleted) {
            this.productivityScore = productivityScore;
            this.qualityScore = qualityScore;
            this.teamworkScore = teamworkScore;
            this.punctualityScore = punctualityScore;
            this.projectsCompleted = projectsCompleted;
            this.tasksCompleted = tasksCompleted;
        }

        public double getProductivityScore() { return productivityScore; }
        public double getQualityScore() { return qualityScore; }
        public double getTeamworkScore() { return teamworkScore; }
        public double getPunctualityScore() { return punctualityScore; }
        public int getProjectsCompleted() { return projectsCompleted; }
        public int getTasksCompleted() { return tasksCompleted; }

        public double getOverallScore() {
            return (productivityScore * 0.3 + qualityScore * 0.3 + 
                    teamworkScore * 0.2 + punctualityScore * 0.2);
        }

        public String getRating() {
            double overall = getOverallScore();
            if (overall >= 90) return "Excelente";
            else if (overall >= 80) return "Muy Bueno";
            else if (overall >= 70) return "Bueno";
            else if (overall >= 60) return "Satisfactorio";
            else return "Necesita Mejora";
        }
    }

    /**
     * Clase para ranking de empleados
     */
    public static class EmployeePerformanceRanking {
        private final String employeeId;
        private final String employeeName;
        private final String departmentId;
        private final double overallScore;
        private final String rating;

        public EmployeePerformanceRanking(String employeeId, String employeeName, String departmentId,
                                        double overallScore, String rating) {
            this.employeeId = employeeId;
            this.employeeName = employeeName;
            this.departmentId = departmentId;
            this.overallScore = overallScore;
            this.rating = rating;
        }

        // Getters
        public String getEmployeeId() { return employeeId; }
        public String getEmployeeName() { return employeeName; }
        public String getDepartmentId() { return departmentId; }
        public double getOverallScore() { return overallScore; }
        public String getRating() { return rating; }

        @Override
        public String toString() {
            return String.format("%s - %s (%.1f - %s)", employeeName, departmentId, overallScore, rating);
        }
    }

    /**
     * Clase para ranking de departamentos
     */
    public static class DepartmentPerformanceRanking {
        private final String departmentId;
        private final String departmentName;
        private final int employeeCount;
        private final double overallScore;
        private final String rating;

        public DepartmentPerformanceRanking(String departmentId, String departmentName, int employeeCount,
                                          double overallScore, String rating) {
            this.departmentId = departmentId;
            this.departmentName = departmentName;
            this.employeeCount = employeeCount;
            this.overallScore = overallScore;
            this.rating = rating;
        }

        // Getters
        public String getDepartmentId() { return departmentId; }
        public String getDepartmentName() { return departmentName; }
        public int getEmployeeCount() { return employeeCount; }
        public double getOverallScore() { return overallScore; }
        public String getRating() { return rating; }

        @Override
        public String toString() {
            return String.format("%s (%d empleados) - %.1f (%s)", 
                               departmentName, employeeCount, overallScore, rating);
        }
    }
}