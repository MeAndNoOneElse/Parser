package model.cashflow;

import java.math.BigDecimal;
import java.time.LocalDate;

public class DividendPayment extends CashFlow {
    public DividendPayment(LocalDate date, BigDecimal amount, String securityName) {
        super(date, amount, "Выплата дивидендов", securityName);
    }
    // getters inherited from CashFlow
}
