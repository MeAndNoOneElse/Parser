package model.deal;

import java.math.BigDecimal;

public class StockDeal extends Deal {
    private final String ticker;

    public StockDeal(String name, String isin, String ticker, DealType dealType,
                     BigDecimal price, int quantity, BigDecimal total) {
        super(name, isin, dealType, price, quantity, total);
        this.ticker = ticker;
    }

    public String getTicker() { return ticker; }
}