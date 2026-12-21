package com.runtimedynamic.flowdesk.dao;

import com.runtimedynamic.flowdesk.model.CashMovement;
import com.runtimedynamic.flowdesk.model.CashRegister;
import java.util.List;
import org.bson.Document;

/**
 * DAO para la colección {@code cash_registers} (arqueos y cierres de caja) en MongoDB.
 */
public class CashRegisterDAO extends AbstractMongoDAO<CashRegister> {

    public CashRegisterDAO() {
        super(false);
    }

    public CashRegisterDAO(boolean memoryOnly) {
        super(memoryOnly);
    }

    @Override
    protected String getCollectionName() {
        return MongoConnection.COLLECTION_CASH_REGISTERS;
    }

    @Override
    protected String getKeyField() {
        return "registerId";
    }

    @Override
    protected String extractId(CashRegister entity) {
        return entity.getRegisterId();
    }

    @Override
    protected Document toDocument(CashRegister r) {
        return new Document("registerId", r.getRegisterId())
                .append("date", r.getDate())
                .append("income", r.getIncome())
                .append("expenses", r.getExpenses())
                .append("balance", r.getBalance())
                .append("closedBy", r.getClosedBy())
                .append("notes", r.getNotes());
    }

    @Override
    protected CashRegister fromDocument(Document doc) {
        String registerId = MongoConnection.extractString(doc, "registerId");
        if (registerId.isBlank()) {
            registerId = MongoConnection.extractString(doc, "id");
        }
        double income = doc.containsKey("income")
                ? MongoConnection.extractDouble(doc, "income")
                : MongoConnection.extractDouble(doc, "totalIncome");
        double expenses = doc.containsKey("expenses")
                ? MongoConnection.extractDouble(doc, "expenses")
                : MongoConnection.extractDouble(doc, "totalExpenses");
        String closedBy = MongoConnection.extractString(doc, "closedBy");
        if (closedBy.isBlank()) {
            closedBy = MongoConnection.extractString(doc, "user");
        }
        return new CashRegister(
                registerId,
                MongoConnection.extractDate(doc),
                income,
                expenses,
                closedBy,
                MongoConnection.extractString(doc, "notes"));
    }

    public CashRegister findByDate(String date) {
        if (date == null || date.isBlank()) {
            return null;
        }
        for (CashRegister register : findAll()) {
            if (date.trim().equals(register.getDate())) {
                return register;
            }
        }
        return null;
    }

    public CashRegister buildFromMovements(String date, List<CashMovement> movements, String closedBy, String notes) {
        double income = 0.0;
        double expenses = 0.0;
        if (movements != null) {
            for (CashMovement m : movements) {
                if ("INCOME".equalsIgnoreCase(m.getType())) {
                    income += m.getAmount();
                } else {
                    expenses += m.getAmount();
                }
            }
        }
        return new CashRegister(nextId(), date, income, expenses, closedBy, notes);
    }

    public String nextId() {
        return nextFormattedId("CR-");
    }
}
