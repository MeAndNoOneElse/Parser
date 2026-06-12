package model.cashflow;

import java.math.BigDecimal;
import java.time.LocalDate;

public class CouponPayment extends CashFlow {
    public CouponPayment(LocalDate date, BigDecimal amount, String securityName) {
        super(date, amount, "Погашение купона", securityName);
    }
    // getters inherited from CashFlow
}
