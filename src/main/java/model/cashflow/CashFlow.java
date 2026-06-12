package model.cashflow;

import java.math.BigDecimal;
import java.time.LocalDate;

public abstract class CashFlow {
    protected LocalDate date;
    protected BigDecimal amount;
    protected String name;
    protected String securityName; // nullable

    public CashFlow(LocalDate date, BigDecimal amount, String name, String securityName) {
        this.date = date;
        this.amount = amount;
        this.name = name;
        this.securityName = securityName;
    }

    public LocalDate getDate() {
        return date;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public String getName() {
        return name;
    }

    public String getSecurityName() {
        return securityName;
    }
}

// ===== наследники model.cashflow.CashFlow =====
