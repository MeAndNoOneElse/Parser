package model.cashflow;

import java.math.BigDecimal;
import java.time.LocalDate;

public class DealCommission extends CashFlow {
    public DealCommission(LocalDate date, BigDecimal amount, String securityName) {
        super(date, amount, "Вознаграждение компании", securityName);
    }
    // getters inherited from CashFlow
}
