package model.deal;

import java.math.BigDecimal;

public class FutureDeal extends Deal {

    public FutureDeal(String ticker, DealType dealType,
                      BigDecimal price, int quantity, BigDecimal total) {
        super(ticker, null, dealType, price, quantity, total);
        // name = ticker, isin = null
    }
}
