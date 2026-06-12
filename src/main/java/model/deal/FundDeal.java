package model.deal;

import java.math.BigDecimal;

public class FundDeal extends Deal {
    public FundDeal(String name, String isin, DealType dealType,
                    BigDecimal price, int quantity, BigDecimal total) {
        super(name, isin, dealType, price, quantity, total);
    }
    // getters inherited from Deal
}
