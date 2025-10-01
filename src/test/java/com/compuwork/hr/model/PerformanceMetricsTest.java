package com.compuwork.hr.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;

/**
 * Tests unitarios para la clase PerformanceMetrics
 */
class PerformanceMetricsTest {

    private PerformanceMetrics performanceMetrics;

    @BeforeEach
    void setUp() {
        performanceMetrics = new PerformanceMetrics();
    }

    @Test
    void testDefaultConstructor() {
        assertEquals(0.0, performanceMetrics.getProductivityScore());
        assertEquals(0.0, performanceMetrics.getQualityScore());
        assertEquals(0.0, performanceMetrics.getTeamworkScore());
        assertEquals(0.0, performanceMetrics.getPunctualityScore());
        assertEquals(0, performanceMetrics.getProjectsCompleted());
        assertEquals(0, performanceMetrics.getTasksCompleted());
        assertNotNull(performanceMetrics.getLastEvaluationDate());
        assertEquals("", performanceMetrics.getEvaluatorComments());
    }

    @Test
    void testParametrizedConstructor() {
        PerformanceMetrics metrics = new PerformanceMetrics(85.0, 90.0, 88.0, 92.0, 5, 25);
        
        assertEquals(85.0, metrics.getProductivityScore());
        assertEquals(90.0, metrics.getQualityScore());
        assertEquals(88.0, metrics.getTeamworkScore());
        assertEquals(92.0, metrics.getPunctualityScore());
        assertEquals(5, metrics.getProjectsCompleted());
        assertEquals(25, metrics.getTasksCompleted());
    }

    @Test
    void testScoreValidation() {
        // Probar límites superiores
        performanceMetrics.setProductivityScore(150.0);
        assertEquals(100.0, performanceMetrics.getProductivityScore());
        
        // Probar límites inferiores
        performanceMetrics.setQualityScore(-10.0);
        assertEquals(0.0, performanceMetrics.getQualityScore());
        
        // Probar valores válidos
        performanceMetrics.setTeamworkScore(75.5);
        assertEquals(75.5, performanceMetrics.getTeamworkScore());
    }

    @Test
    void testOverallScoreCalculation() {
        performanceMetrics.setProductivityScore(80.0); // 30%
        performanceMetrics.setQualityScore(90.0);      // 30%
        performanceMetrics.setTeamworkScore(70.0);     // 20%
        performanceMetrics.setPunctualityScore(85.0);  // 20%
        
        double expected = (80.0 * 0.3) + (90.0 * 0.3) + (70.0 * 0.2) + (85.0 * 0.2);
        assertEquals(expected, performanceMetrics.getOverallScore(), 0.01);
    }

    @Test
    void testPerformanceRating() {
        // Excelente (90+)
        performanceMetrics.setProductivityScore(95.0);
        performanceMetrics.setQualityScore(95.0);
        performanceMetrics.setTeamworkScore(95.0);
        performanceMetrics.setPunctualityScore(95.0);
        assertEquals("Excelente", performanceMetrics.getPerformanceRating());
        
        // Muy Bueno (80-89)
        performanceMetrics.setProductivityScore(85.0);
        performanceMetrics.setQualityScore(85.0);
        performanceMetrics.setTeamworkScore(85.0);
        performanceMetrics.setPunctualityScore(85.0);
        assertEquals("Muy Bueno", performanceMetrics.getPerformanceRating());
        
        // Bueno (70-79)
        performanceMetrics.setProductivityScore(75.0);
        performanceMetrics.setQualityScore(75.0);
        performanceMetrics.setTeamworkScore(75.0);
        performanceMetrics.setPunctualityScore(75.0);
        assertEquals("Bueno", performanceMetrics.getPerformanceRating());
        
        // Satisfactorio (60-69)
        performanceMetrics.setProductivityScore(65.0);
        performanceMetrics.setQualityScore(65.0);
        performanceMetrics.setTeamworkScore(65.0);
        performanceMetrics.setPunctualityScore(65.0);
        assertEquals("Satisfactorio", performanceMetrics.getPerformanceRating());
        
        // Necesita Mejora (<60)
        performanceMetrics.setProductivityScore(50.0);
        performanceMetrics.setQualityScore(50.0);
        performanceMetrics.setTeamworkScore(50.0);
        performanceMetrics.setPunctualityScore(50.0);
        assertEquals("Necesita Mejora", performanceMetrics.getPerformanceRating());
    }

    @Test
    void testUpdateMetrics() {
        LocalDate beforeUpdate = LocalDate.now();
        
        performanceMetrics.updateMetrics(80.0, 85.0, 75.0, 90.0, 3, 15, "Good performance");
        
        assertEquals(80.0, performanceMetrics.getProductivityScore());
        assertEquals(85.0, performanceMetrics.getQualityScore());
        assertEquals(75.0, performanceMetrics.getTeamworkScore());
        assertEquals(90.0, performanceMetrics.getPunctualityScore());
        assertEquals(3, performanceMetrics.getProjectsCompleted());
        assertEquals(15, performanceMetrics.getTasksCompleted());
        assertEquals("Good performance", performanceMetrics.getEvaluatorComments());
        
        // La fecha de evaluación debe ser actualizada
        assertTrue(performanceMetrics.getLastEvaluationDate().isEqual(beforeUpdate) || 
                  performanceMetrics.getLastEvaluationDate().isAfter(beforeUpdate));
    }

    @Test
    void testNegativeProjectsAndTasks() {
        performanceMetrics.setProjectsCompleted(-5);
        assertEquals(0, performanceMetrics.getProjectsCompleted());
        
        performanceMetrics.setTasksCompleted(-10);
        assertEquals(0, performanceMetrics.getTasksCompleted());
    }

    @Test
    void testEqualsAndHashCode() {
        PerformanceMetrics metrics1 = new PerformanceMetrics(80.0, 85.0, 75.0, 90.0, 3, 15);
        PerformanceMetrics metrics2 = new PerformanceMetrics(80.0, 85.0, 75.0, 90.0, 3, 15);
        
        // Configurar la misma fecha para que sean iguales
        metrics1.setLastEvaluationDate(LocalDate.of(2023, 1, 1));
        metrics2.setLastEvaluationDate(LocalDate.of(2023, 1, 1));
        
        assertEquals(metrics1, metrics2);
        assertEquals(metrics1.hashCode(), metrics2.hashCode());
        
        // Cambiar una métrica y verificar que ya no son iguales
        metrics2.setProductivityScore(85.0);
        assertNotEquals(metrics1, metrics2);
    }

    @Test
    void testToString() {
        performanceMetrics.setProductivityScore(80.0);
        performanceMetrics.setQualityScore(85.0);
        performanceMetrics.setTeamworkScore(75.0);
        performanceMetrics.setPunctualityScore(90.0);
        performanceMetrics.setProjectsCompleted(3);
        performanceMetrics.setTasksCompleted(15);
        
        String result = performanceMetrics.toString();
        
        assertTrue(result.contains("PerformanceMetrics"));
        assertTrue(result.contains("overallScore"));
        assertTrue(result.contains("rating"));
        assertTrue(result.contains("projectsCompleted=3"));
        assertTrue(result.contains("tasksCompleted=15"));
    }
}