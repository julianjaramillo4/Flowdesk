package com.runtimedynamic.models;

import java.util.List;

public interface IReportExporter {
    String getFormatName();

    String exportOrders(List<WorkOrder> orders);

    String exportMovements(List<CashMovement> movements);
}
