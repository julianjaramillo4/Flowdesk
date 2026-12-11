package com.runtimedynamic.flowdesk.model;

/**
 * Evento de auditoría de acciones operativas y sesiones en el sistema.
 */
public class AuditLog {

    private String logId;
    private String username;
    private String role;
    private String action;
    private String module;
    private String details;
    private String timestamp;

    public AuditLog(
            String logId,
            String username,
            String role,
            String action,
            String module,
            String details,
            String timestamp) {
        this.logId = safe(logId);
        this.username = safe(username);
        this.role = safe(role);
        this.action = safe(action);
        this.module = safe(module);
        this.details = safe(details);
        this.timestamp = safe(timestamp);
    }

    private String safe(String value) {
        return value == null ? "" : value.trim();
    }

    public String getLogId() {
        return logId;
    }

    public void setLogId(String logId) {
        this.logId = safe(logId);
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = safe(username);
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = safe(role);
    }

    public String getAction() {
        return action;
    }

    public void setAction(String action) {
        this.action = safe(action);
    }

    public String getModule() {
        return module;
    }

    public void setModule(String module) {
        this.module = safe(module);
    }

    public String getDetails() {
        return details;
    }

    public void setDetails(String details) {
        this.details = safe(details);
    }

    public String getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(String timestamp) {
        this.timestamp = safe(timestamp);
    }
}
