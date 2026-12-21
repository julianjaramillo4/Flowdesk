package com.runtimedynamic.flowdesk.dao;

import com.runtimedynamic.flowdesk.model.ReportRecord;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import org.bson.Document;

/**
 * DAO para la colección {@code reports_history} en MongoDB.
 */
public class ReportHistoryDAO extends AbstractMongoDAO<ReportRecord> {

    private static final DateTimeFormatter TS_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public ReportHistoryDAO() {
        super(false);
    }

    public ReportHistoryDAO(boolean memoryOnly) {
        super(memoryOnly);
    }

    @Override
    protected String getCollectionName() {
        return MongoConnection.COLLECTION_REPORTS_HISTORY;
    }

    @Override
    protected String getKeyField() {
        return "reportId";
    }

    @Override
    protected String extractId(ReportRecord entity) {
        return entity.getReportId();
    }

    @Override
    protected Document toDocument(ReportRecord r) {
        return new Document("reportId", r.getReportId())
                .append("reportType", r.getReportType())
                .append("period", r.getPeriod())
                .append("startDate", r.getStartDate())
                .append("endDate", r.getEndDate())
                .append("generatedBy", r.getGeneratedBy())
                .append("generatedAt", r.getGeneratedAt())
                .append("outputFile", r.getOutputFile())
                .append("recordCount", r.getRecordCount());
    }

    @Override
    protected ReportRecord fromDocument(Document doc) {
        return new ReportRecord(
                MongoConnection.extractString(doc, "reportId"),
                MongoConnection.extractString(doc, "reportType"),
                MongoConnection.extractString(doc, "period"),
                MongoConnection.extractString(doc, "startDate"),
                MongoConnection.extractString(doc, "endDate"),
                MongoConnection.extractString(doc, "generatedBy"),
                MongoConnection.extractString(doc, "generatedAt"),
                MongoConnection.extractString(doc, "outputFile"),
                MongoConnection.extractInt(doc, "recordCount", 0));
    }

    public List<ReportRecord> findByReportType(String reportType) {
        List<ReportRecord> result = new ArrayList<>();
        if (reportType == null || reportType.isBlank()) {
            return result;
        }
        for (ReportRecord record : findAll()) {
            if (reportType.trim().equalsIgnoreCase(record.getReportType())) {
                result.add(record);
            }
        }
        return result;
    }

    public String nextId() {
        return nextFormattedId("REP-");
    }

    public static void recordSafe(
            String reportType,
            String period,
            String startDate,
            String endDate,
            String generatedBy,
            String outputFile,
            int recordCount) {
        if (!MongoConnection.isCurrentlyConnected()) {
            return;
        }
        try {
            ReportHistoryDAO dao = new ReportHistoryDAO();
            dao.create(new ReportRecord(
                    dao.nextId(),
                    reportType,
                    period,
                    startDate == null ? "" : startDate,
                    endDate == null ? "" : endDate,
                    generatedBy,
                    LocalDateTime.now().format(TS_FMT),
                    outputFile,
                    recordCount));
        } catch (RuntimeException ex) {
            System.err.println("[ReportHistoryDAO] No se pudo registrar historial de reporte: " + ex.getMessage());
        }
    }
}
