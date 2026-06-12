package model.cashflow;

import java.math.BigDecimal;
import java.time.LocalDate;

public class MarginCarryCommission extends CashFlow {
    public MarginCarryCommission(LocalDate date, BigDecimal amount, String securityName) {
        super(date, amount, "Комиссия за перенос маржинальной позиции", securityName);
    }
    // getters inherited from CashFlow
}
