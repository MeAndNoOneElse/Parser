package model.cashflow;

import java.math.BigDecimal;
import java.time.LocalDate;

public class Withdrawal extends CashFlow {
    public Withdrawal(LocalDate date, BigDecimal amount, String securityName) {
        super(date, amount, "Вывод ДС", securityName);
    }
}