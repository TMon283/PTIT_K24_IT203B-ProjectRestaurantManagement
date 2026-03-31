package ProjectRestaurantManagement.entity;

import ProjectRestaurantManagement.model.TableStatus;

public class Table {
    private int tableId;
    private String tableNumber;
    private String zone;
    private TableStatus status;
    private int capacity;

    public Table() {
    }

    public Table(int tableId, String tableNumber, String zone, TableStatus status, int capacity) {
        this.tableId = tableId;
        this.tableNumber = tableNumber;
        this.zone = zone;
        this.status = status;
        this.capacity = capacity;
    }

    public int getTableId() {
        return tableId;
    }

    public void setTableId(int tableId) {
        this.tableId = tableId;
    }

    public String getTableNumber() {
        return tableNumber;
    }

    public void setTableNumber(String tableNumber) {
        this.tableNumber = tableNumber;
    }

    public String getZone() {
        return zone;
    }

    public void setZone(String zone) {
        this.zone = zone;
    }

    public TableStatus getStatus() {
        return status;
    }

    public void setStatus(TableStatus status) {
        this.status = status;
    }

    public int getCapacity() {
        return capacity;
    }

    public void setCapacity(int capacity) {
        this.capacity = capacity;
    }

    @Override
    public String toString() {
        return String.format("%-5d | %-5s | %-4s | %-10s | %-8d",
                tableId,
                tableNumber,
                zone,
                status,
                capacity);
    }

}

