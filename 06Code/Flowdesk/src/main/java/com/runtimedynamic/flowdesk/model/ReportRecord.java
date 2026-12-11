package com.runtimedynamic.flowdesk.model;

/**
 * Registro de historial de reportes generados o exportados a PDF/CSV.
 */
public class ReportRecord {

    private String reportId;
    private String reportType;
    private String period;
    private String startDate;
    private String endDate;
    private String generatedBy;
    private String generatedAt;
    private String outputFile;
    private int recordCount;

    public ReportRecord(
            String reportId,
            String reportType,
            String period,
            String startDate,
            String endDate,
            String generatedBy,
            String generatedAt,
            String outputFile,
            int recordCount) {
        this.reportId = safe(reportId);
        this.reportType = safe(reportType);
        this.period = safe(period);
        this.startDate = safe(startDate);
        this.endDate = safe(endDate);
        this.generatedBy = safe(generatedBy);
        this.generatedAt = safe(generatedAt);
        this.outputFile = safe(outputFile);
        this.recordCount = Math.max(0, recordCount);
    }

    private String safe(String value) {
        return value == null ? "" : value.trim();
    }

    public String getReportId() {
        return reportId;
    }

    public void setReportId(String reportId) {
        this.reportId = safe(reportId);
    }

    public String getReportType() {
        return reportType;
    }

    public void setReportType(String reportType) {
        this.reportType = safe(reportType);
    }

    public String getPeriod() {
        return period;
    }

    public void setPeriod(String period) {
        this.period = safe(period);
    }

    public String getStartDate() {
        return startDate;
    }

    public void setStartDate(String startDate) {
        this.startDate = safe(startDate);
    }

    public String getEndDate() {
        return endDate;
    }

    public void setEndDate(String endDate) {
        this.endDate = safe(endDate);
    }

    public String getGeneratedBy() {
        return generatedBy;
    }

    public void setGeneratedBy(String generatedBy) {
        this.generatedBy = safe(generatedBy);
    }

    public String getGeneratedAt() {
        return generatedAt;
    }

    public void setGeneratedAt(String generatedAt) {
        this.generatedAt = safe(generatedAt);
    }

    public String getOutputFile() {
        return outputFile;
    }

    public void setOutputFile(String outputFile) {
        this.outputFile = safe(outputFile);
    }

    public int getRecordCount() {
        return recordCount;
    }

    public void setRecordCount(int recordCount) {
        this.recordCount = Math.max(0, recordCount);
    }
}
