package model.cashflow;

import java.math.BigDecimal;
import java.time.LocalDate;

public class Deposit extends CashFlow {
    public Deposit(LocalDate date, BigDecimal amount, String securityName) {
        super(date, amount, "Приход ДС", securityName);
    }
}