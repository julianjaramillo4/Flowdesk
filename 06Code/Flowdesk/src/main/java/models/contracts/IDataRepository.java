package models.contracts;

import models.CashRegister;

/**
 * Persistence abstraction that localizes storage design decisions behind an interface.
 */
public interface IDataRepository {
    void initialize();

    void loadAll();

    void saveAll();

    void saveUsers();

    CashRegister loadCashRegister();

    void saveCashRegister(CashRegister cashRegister);
}
