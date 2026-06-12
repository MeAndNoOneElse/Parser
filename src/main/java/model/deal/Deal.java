package model.deal;

import java.math.BigDecimal;
import java.time.LocalDate;

public abstract class Deal {
    public enum DealType { BUY, SELL }

    protected LocalDate date;   // ← добавить
    protected String name;
    protected String isin;
    protected DealType dealType;
    protected BigDecimal price;
    protected int quantity;
    protected BigDecimal total;

    public Deal(String name, String isin, DealType dealType,
                BigDecimal price, int quantity, BigDecimal total) {
        this.name = name;
        this.isin = isin;
        this.dealType = dealType;
        this.price = price;
        this.quantity = quantity;
        this.total = total;
    }

    // геттеры без изменений +
    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }

    public String getName()        { return name; }
    public String getIsin()        { return isin; }
    public DealType getDealType()  { return dealType; }
    public BigDecimal getPrice()   { return price; }
    public int getQuantity()       { return quantity; }
    public BigDecimal getTotal()   { return total; }
}