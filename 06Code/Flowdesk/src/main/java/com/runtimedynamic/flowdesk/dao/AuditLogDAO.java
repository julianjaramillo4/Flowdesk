package com.runtimedynamic.flowdesk.dao;

import com.runtimedynamic.flowdesk.controller.AuthController;
import com.runtimedynamic.flowdesk.model.AuditLog;
import com.runtimedynamic.flowdesk.model.User;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import org.bson.Document;

/**
 * DAO para la colección {@code audit_logs} en MongoDB.
 */
public class AuditLogDAO extends AbstractMongoDAO<AuditLog> {

    private static final DateTimeFormatter TS_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public AuditLogDAO() {
        super(false);
    }

    public AuditLogDAO(boolean memoryOnly) {
        super(memoryOnly);
    }

    @Override
    protected String getCollectionName() {
        return MongoConnection.COLLECTION_AUDIT_LOGS;
    }

    @Override
    protected String getKeyField() {
        return "logId";
    }

    @Override
    protected String extractId(AuditLog entity) {
        return entity.getLogId();
    }

    @Override
    protected Document toDocument(AuditLog log) {
        return new Document("logId", log.getLogId())
                .append("username", log.getUsername())
                .append("role", log.getRole())
                .append("action", log.getAction())
                .append("module", log.getModule())
                .append("details", log.getDetails())
                .append("timestamp", log.getTimestamp());
    }

    @Override
    protected AuditLog fromDocument(Document doc) {
        return new AuditLog(
                MongoConnection.extractString(doc, "logId"),
                MongoConnection.extractString(doc, "username"),
                MongoConnection.extractString(doc, "role"),
                MongoConnection.extractString(doc, "action"),
                MongoConnection.extractString(doc, "module"),
                MongoConnection.extractString(doc, "details"),
                MongoConnection.extractString(doc, "timestamp"));
    }

    public AuditLog record(String username, String role, String action, String module, String details) {
        AuditLog entry = new AuditLog(
                nextId(),
                username,
                role,
                action,
                module,
                details,
                LocalDateTime.now().format(TS_FMT));
        create(entry);
        return entry;
    }

    public List<AuditLog> findByModule(String module) {
        List<AuditLog> result = new ArrayList<>();
        if (module == null || module.isBlank()) {
            return result;
        }
        for (AuditLog log : findAll()) {
            if (module.trim().equalsIgnoreCase(log.getModule())) {
                result.add(log);
            }
        }
        return result;
    }

    public String nextId() {
        return nextFormattedId("LOG-");
    }

    public static void recordSafe(String action, String module, String details) {
        if (!MongoConnection.isCurrentlyConnected()) {
            return;
        }
        try {
            User current = AuthController.getCurrentUser();
            String username = current != null ? current.getUsername() : "system";
            String role = current != null ? current.getRole() : "SYSTEM";
            new AuditLogDAO().record(username, role, action, module, details);
        } catch (RuntimeException ex) {
            System.err.println("[AuditLogDAO] No se pudo registrar auditoría: " + ex.getMessage());
        }
    }
}
