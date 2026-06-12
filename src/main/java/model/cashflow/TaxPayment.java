package model.cashflow;

import java.math.BigDecimal;
import java.time.LocalDate;

public class TaxPayment extends CashFlow {
    public TaxPayment(LocalDate date, BigDecimal amount) {
        super(date, amount, "Налог", null);
    }
    // getters inherited from CashFlow
}
