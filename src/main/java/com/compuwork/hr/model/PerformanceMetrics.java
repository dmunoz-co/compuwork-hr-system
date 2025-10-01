package com.compuwork.hr.model;

import java.time.LocalDate;
import java.util.Objects;

/**
 * Clase que representa las métricas de desempeño de un empleado.
 * Encapsula todos los datos relacionados con el rendimiento laboral.
 */
public class PerformanceMetrics {
    private double productivityScore; // 0-100
    private double qualityScore; // 0-100
    private double teamworkScore; // 0-100
    private double punctualityScore; // 0-100
    private int projectsCompleted;
    private int tasksCompleted;
    private LocalDate lastEvaluationDate;
    private String evaluatorComments;

    /**
     * Constructor por defecto
     */
    public PerformanceMetrics() {
        this.productivityScore = 0.0;
        this.qualityScore = 0.0;
        this.teamworkScore = 0.0;
        this.punctualityScore = 0.0;
        this.projectsCompleted = 0;
        this.tasksCompleted = 0;
        this.lastEvaluationDate = LocalDate.now();
        this.evaluatorComments = "";
    }

    /**
     * Constructor parametrizado
     */
    public PerformanceMetrics(double productivityScore, double qualityScore, 
                            double teamworkScore, double punctualityScore,
                            int projectsCompleted, int tasksCompleted) {
        this.productivityScore = productivityScore;
        this.qualityScore = qualityScore;
        this.teamworkScore = teamworkScore;
        this.punctualityScore = punctualityScore;
        this.projectsCompleted = projectsCompleted;
        this.tasksCompleted = tasksCompleted;
        this.lastEvaluationDate = LocalDate.now();
        this.evaluatorComments = "";
    }

    // Getters y Setters
    public double getProductivityScore() { return productivityScore; }
    public void setProductivityScore(double productivityScore) { 
        this.productivityScore = Math.max(0, Math.min(100, productivityScore)); 
    }

    public double getQualityScore() { return qualityScore; }
    public void setQualityScore(double qualityScore) { 
        this.qualityScore = Math.max(0, Math.min(100, qualityScore)); 
    }

    public double getTeamworkScore() { return teamworkScore; }
    public void setTeamworkScore(double teamworkScore) { 
        this.teamworkScore = Math.max(0, Math.min(100, teamworkScore)); 
    }

    public double getPunctualityScore() { return punctualityScore; }
    public void setPunctualityScore(double punctualityScore) { 
        this.punctualityScore = Math.max(0, Math.min(100, punctualityScore)); 
    }

    public int getProjectsCompleted() { return projectsCompleted; }
    public void setProjectsCompleted(int projectsCompleted) { 
        this.projectsCompleted = Math.max(0, projectsCompleted); 
    }

    public int getTasksCompleted() { return tasksCompleted; }
    public void setTasksCompleted(int tasksCompleted) { 
        this.tasksCompleted = Math.max(0, tasksCompleted); 
    }

    public LocalDate getLastEvaluationDate() { return lastEvaluationDate; }
    public void setLastEvaluationDate(LocalDate lastEvaluationDate) { 
        this.lastEvaluationDate = lastEvaluationDate; 
    }

    public String getEvaluatorComments() { return evaluatorComments; }
    public void setEvaluatorComments(String evaluatorComments) { 
        this.evaluatorComments = evaluatorComments; 
    }

    /**
     * Calcula el puntaje general de desempeño como promedio ponderado
     */
    public double getOverallScore() {
        return (productivityScore * 0.3 + qualityScore * 0.3 + 
                teamworkScore * 0.2 + punctualityScore * 0.2);
    }

    /**
     * Obtiene la clasificación de desempeño basada en el puntaje general
     */
    public String getPerformanceRating() {
        double overall = getOverallScore();
        if (overall >= 90) return "Excelente";
        else if (overall >= 80) return "Muy Bueno";
        else if (overall >= 70) return "Bueno";
        else if (overall >= 60) return "Satisfactorio";
        else return "Necesita Mejora";
    }

    /**
     * Actualiza todas las métricas de una vez
     */
    public void updateMetrics(double productivity, double quality, 
                            double teamwork, double punctuality,
                            int projects, int tasks, String comments) {
        setProductivityScore(productivity);
        setQualityScore(quality);
        setTeamworkScore(teamwork);
        setPunctualityScore(punctuality);
        setProjectsCompleted(projects);
        setTasksCompleted(tasks);
        setEvaluatorComments(comments);
        setLastEvaluationDate(LocalDate.now());
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        PerformanceMetrics that = (PerformanceMetrics) o;
        return Double.compare(that.productivityScore, productivityScore) == 0 &&
               Double.compare(that.qualityScore, qualityScore) == 0 &&
               Double.compare(that.teamworkScore, teamworkScore) == 0 &&
               Double.compare(that.punctualityScore, punctualityScore) == 0 &&
               projectsCompleted == that.projectsCompleted &&
               tasksCompleted == that.tasksCompleted &&
               Objects.equals(lastEvaluationDate, that.lastEvaluationDate);
    }

    @Override
    public int hashCode() {
        return Objects.hash(productivityScore, qualityScore, teamworkScore, 
                          punctualityScore, projectsCompleted, tasksCompleted, 
                          lastEvaluationDate);
    }

    @Override
    public String toString() {
        return "PerformanceMetrics{" +
                "overallScore=" + String.format("%.2f", getOverallScore()) +
                ", rating='" + getPerformanceRating() + '\'' +
                ", projectsCompleted=" + projectsCompleted +
                ", tasksCompleted=" + tasksCompleted +
                ", lastEvaluation=" + lastEvaluationDate +
                '}';
    }
}