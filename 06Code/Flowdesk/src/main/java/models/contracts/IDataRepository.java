package models.contracts;

import models.CashRegister;

public interface IDataRepository {
    void initialize();

    void loadAll();

    void saveAll();

    void saveUsers();

    CashRegister loadCashRegister();

    void saveCashRegister(CashRegister cashRegister);
}
