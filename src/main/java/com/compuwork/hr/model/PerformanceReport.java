package com.compuwork.hr.model;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

/**
 * Clase que representa un reporte de desempeño.
 * Puede ser individual (para un empleado) o de departamento.
 */
public class PerformanceReport {
    
    public enum ReportType {
        INDIVIDUAL, DEPARTMENT
    }
    
    private String reportId;
    private ReportType reportType;
    private String subjectId; // Employee ID o Department ID
    private String subjectName; // Nombre del empleado o departamento
    private LocalDate reportDate;
    private LocalDate periodStart;
    private LocalDate periodEnd;
    private double overallScore;
    private String rating;
    private String summary;
    private List<String> recommendations;
    private String generatedBy; // ID del usuario que generó el reporte
    
    /**
     * Constructor por defecto
     */
    public PerformanceReport() {
        this.reportDate = LocalDate.now();
    }

    /**
     * Constructor para reporte individual
     */
    public PerformanceReport(String reportId, String employeeId, String employeeName,
                           LocalDate periodStart, LocalDate periodEnd, 
                           double overallScore, String rating, String summary,
                           List<String> recommendations, String generatedBy) {
        this.reportId = reportId;
        this.reportType = ReportType.INDIVIDUAL;
        this.subjectId = employeeId;
        this.subjectName = employeeName;
        this.reportDate = LocalDate.now();
        this.periodStart = periodStart;
        this.periodEnd = periodEnd;
        this.overallScore = overallScore;
        this.rating = rating;
        this.summary = summary;
        this.recommendations = recommendations;
        this.generatedBy = generatedBy;
    }

    /**
     * Constructor para reporte de departamento
     */
    public PerformanceReport(String reportId, ReportType reportType, String departmentId, 
                           String departmentName, LocalDate periodStart, LocalDate periodEnd,
                           double overallScore, String rating, String summary,
                           List<String> recommendations, String generatedBy) {
        this.reportId = reportId;
        this.reportType = reportType;
        this.subjectId = departmentId;
        this.subjectName = departmentName;
        this.reportDate = LocalDate.now();
        this.periodStart = periodStart;
        this.periodEnd = periodEnd;
        this.overallScore = overallScore;
        this.rating = rating;
        this.summary = summary;
        this.recommendations = recommendations;
        this.generatedBy = generatedBy;
    }

    // Getters y Setters
    public String getReportId() { return reportId; }
    public void setReportId(String reportId) { this.reportId = reportId; }

    public ReportType getReportType() { return reportType; }
    public void setReportType(ReportType reportType) { this.reportType = reportType; }

    public String getSubjectId() { return subjectId; }
    public void setSubjectId(String subjectId) { this.subjectId = subjectId; }

    public String getSubjectName() { return subjectName; }
    public void setSubjectName(String subjectName) { this.subjectName = subjectName; }

    public LocalDate getReportDate() { return reportDate; }
    public void setReportDate(LocalDate reportDate) { this.reportDate = reportDate; }

    public LocalDate getPeriodStart() { return periodStart; }
    public void setPeriodStart(LocalDate periodStart) { this.periodStart = periodStart; }

    public LocalDate getPeriodEnd() { return periodEnd; }
    public void setPeriodEnd(LocalDate periodEnd) { this.periodEnd = periodEnd; }

    public double getOverallScore() { return overallScore; }
    public void setOverallScore(double overallScore) { this.overallScore = overallScore; }

    public String getRating() { return rating; }
    public void setRating(String rating) { this.rating = rating; }

    public String getSummary() { return summary; }
    public void setSummary(String summary) { this.summary = summary; }

    public List<String> getRecommendations() { return recommendations; }
    public void setRecommendations(List<String> recommendations) { 
        this.recommendations = recommendations; 
    }

    public String getGeneratedBy() { return generatedBy; }
    public void setGeneratedBy(String generatedBy) { this.generatedBy = generatedBy; }

    /**
     * Verifica si es un reporte individual
     */
    public boolean isIndividualReport() {
        return reportType == ReportType.INDIVIDUAL;
    }

    /**
     * Verifica si es un reporte de departamento
     */
    public boolean isDepartmentReport() {
        return reportType == ReportType.DEPARTMENT;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        PerformanceReport that = (PerformanceReport) o;
        return Objects.equals(reportId, that.reportId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(reportId);
    }

    @Override
    public String toString() {
        return "PerformanceReport{" +
                "reportId='" + reportId + '\'' +
                ", reportType=" + reportType +
                ", subjectName='" + subjectName + '\'' +
                ", overallScore=" + String.format("%.2f", overallScore) +
                ", rating='" + rating + '\'' +
                ", reportDate=" + reportDate +
                '}';
    }
}