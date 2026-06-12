package model.deal;

import java.math.BigDecimal;

public class BondDeal extends Deal {
    private BigDecimal nkd;    // НКД

    public BondDeal(String name, String isin, DealType dealType,
                    BigDecimal price, int quantity, BigDecimal total, BigDecimal nkd) {
        super(name, isin, dealType, price, quantity, total);

        this.nkd = nkd;
    }



    public BigDecimal getNkd() {
        return nkd;
    }
}
