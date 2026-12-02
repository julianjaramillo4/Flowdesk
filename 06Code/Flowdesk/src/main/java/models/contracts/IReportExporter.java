package models.contracts;

import java.util.List;
import models.CashMovement;
import models.WorkOrder;

public interface IReportExporter {
    String getFormatName();

    String exportOrders(List<WorkOrder> orders);

    String exportMovements(List<CashMovement> movements);
}
