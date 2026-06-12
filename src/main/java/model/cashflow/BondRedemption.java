package model.cashflow;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Частичное погашение облигации.
 * Кол-во бумаг не меняется, номинал уменьшился.
 * securityName = ISIN из примечания.
 * amount = выплата (зачисляется на счёт, уменьшает стоимостную базу позиции).
 */
public class BondRedemption extends CashFlow {

    public BondRedemption(LocalDate date, BigDecimal amount, String isin) {
        super(date, amount, "Частичное погашение облигации", isin);
    }

    /** ISIN бумаги — берём из securityName */
    public String getIsin() { return getSecurityName(); }
}