package ProjectRestaurantManagement.entity;

import ProjectRestaurantManagement.model.MenuItemType;

import java.math.BigDecimal;

public class MenuItem {
    private int itemId;
    private String itemName;
    private BigDecimal price;
    private MenuItemType type;
    private Integer stock;

    public MenuItem() {
    }

    public MenuItem(int itemId, String itemName, BigDecimal price, MenuItemType type, Integer stock) {
        this.itemId = itemId;
        this.itemName = itemName;
        this.price = price;
        this.type = type;
        this.stock = stock;
    }

    public int getItemId() {
        return itemId;
    }

    public void setItemId(int itemId) {
        this.itemId = itemId;
    }

    public String getItemName() {
        return itemName;
    }

    public void setItemName(String itemName) {
        this.itemName = itemName;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public MenuItemType getType() {
        return type;
    }

    public void setType(MenuItemType type) {
        this.type = type;
    }

    public Integer getStock() {
        return stock;
    }

    public void setStock(Integer stock) {
        this.stock = stock;
    }

    public String getTypeLabelVi() {
        if (type == null) {
            return "";
        }
        return type == MenuItemType.DISH ? "Đồ ăn" : "Đồ uống";
    }

    public String getStockLabelVi() {
        if (type == MenuItemType.DISH) {
            return "—";
        }
        if (stock == null) {
            return "—";
        }
        return String.valueOf(stock);
    }

    public String toMenuTableRow() {
        String name = itemName != null ? itemName : "";
        if (name.length() > 22) {
            name = name.substring(0, 21) + "…";
        }
        return String.format("%-5d | %-22s | %12s | %-10s | %8s",
                itemId, name, price != null ? price.toPlainString() : "", getTypeLabelVi(), getStockLabelVi());
    }

    @Override
    public String toString() {
        return toMenuTableRow();
    }
}

