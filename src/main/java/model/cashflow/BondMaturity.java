package model.cashflow;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Полное погашение облигации.
 * securityName = ISIN из примечания.
 * amount = итоговая выплата (зачисляется на счёт).
 * Позиция закрывается, фиксируется P&L если avgPrice != номиналу.
 */
public class BondMaturity extends CashFlow {

    public BondMaturity(LocalDate date, BigDecimal amount, String isin) {
        super(date, amount, "Погашение облигации", isin);
    }

    /** ISIN бумаги — берём из securityName */
    public String getIsin() { return getSecurityName(); }
}