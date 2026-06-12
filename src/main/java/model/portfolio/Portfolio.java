package model.portfolio;

import model.cashflow.*;
import model.deal.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

public class Portfolio {

    private BigDecimal money = BigDecimal.ZERO;
    private final Map<String, Position> positions = new LinkedHashMap<>();

    // ── применение событий ДДС ────────────────────────────────────────────────

    public void apply(Deposit e)              { money = money.add(e.getAmount()); }
    public void apply(Withdrawal e)           { money = money.add(e.getAmount()); } // amount уже отрицательный
    public void apply(CouponPayment e)        { money = money.add(e.getAmount()); }
    public void apply(DividendPayment e)      { money = money.add(e.getAmount()); }
    public void apply(DealCommission e)       { money = money.add(e.getAmount()); } // отрицательная
    public void apply(TaxPayment e)           { money = money.add(e.getAmount()); } // отрицательная
    public void apply(MarginCarryCommission e){ money = money.add(e.getAmount()); } // отрицательная


    // ── применение сделок ─────────────────────────────────────────────────────

    public void apply(StockDeal d) {
        applyDeal(d.getIsin(), d.getDealType(), d.getQuantity(), d.getPrice(), d.getTotal(), false);
    }

    public void apply(FundDeal d) {
        applyDeal(d.getIsin(), d.getDealType(), d.getQuantity(), d.getPrice(), d.getTotal(), false);
    }

    public void apply(BondDeal d) {
        // total уже включает НКД
        applyDeal(d.getIsin(), d.getDealType(), d.getQuantity(), d.getPrice(), d.getTotal(), false);
    }

    public void apply(FutureDeal d) {
        String ticker = d.getName();
        double goRatio = FutureGo.getRatio(ticker);
        // для money списываем только ГО = total * ratio
        BigDecimal goAmount = d.getTotal().multiply(BigDecimal.valueOf(goRatio));
        applyDeal(ticker, d.getDealType(), d.getQuantity(), d.getPrice(), goAmount, true);
    }

    private void applyDeal(String id, Deal.DealType type, int qty, BigDecimal price, BigDecimal total, boolean isFuture) {
        Position pos = positions.computeIfAbsent(id, Position::new);
        int dq = type == Deal.DealType.BUY ? qty : -qty;
        pos.apply(dq, price);

        // money: BUY = -total, SELL = +total
        if (type == Deal.DealType.BUY)
            money = money.subtract(total);
        else
            money = money.add(total);
    }
    public void apply(BondRedemption e) {
        money = money.add(e.getAmount());
        if (e.getIsin() == null) return;
        Position pos = positions.get(e.getIsin());
        if (pos == null || pos.getQuantity() == 0) return;
        // уменьшаем qty на 1 (частичное погашение = -1 бумага)
        pos.applyRedemption(-1);
    }

    public void apply(BondMaturity e) {
        money = money.add(e.getAmount());
        if (e.getIsin() == null) return;
        Position pos = positions.get(e.getIsin());
        if (pos == null || pos.getQuantity() == 0) return;
        // логируем P&L
        BigDecimal nominalPerBond = new BigDecimal("1000");
        BigDecimal pnl = nominalPerBond.subtract(pos.getAvgPrice())
                .multiply(BigDecimal.valueOf(pos.getQuantity()));
        if (pnl.compareTo(BigDecimal.ZERO) != 0)
            System.out.printf("[P&L] Погашение %s: qty=%d avg=%s → P&L=%s%n",
                    e.getIsin(), pos.getQuantity(), pos.getAvgPrice(),
                    pnl.setScale(2, RoundingMode.HALF_UP));
        // закрываем позицию через applyRedemption на весь qty
        pos.applyRedemption(-pos.getQuantity());
    }

    // ── геттеры ───────────────────────────────────────────────────────────────

    public BigDecimal getMoney() { return money.setScale(2, RoundingMode.HALF_UP); }

    /** Только открытые позиции (qty != 0) */
    public Map<String, Position> getOpenPositions() {
        Map<String, Position> open = new LinkedHashMap<>();
        for (Map.Entry<String, Position> e : positions.entrySet())
            if (e.getValue().isOpen()) open.put(e.getKey(), e.getValue());
        return Collections.unmodifiableMap(open);
    }

    public Map<String, Position> getAllPositions() {
        return Collections.unmodifiableMap(positions);
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("  money = %s%n", getMoney()));
        getOpenPositions().forEach((id, pos) ->
                sb.append(String.format("  %-16s qty=%-6d avg=%s%n", id, pos.getQuantity(), pos.getAvgPrice())));
        return sb.toString();
    }
    public Portfolio snapshot() {
        Portfolio copy = new Portfolio();
        copy.money = this.money;
        this.positions.forEach((id, pos) -> {
            Position p = new Position(id);
            p.apply(pos.getQuantity(), pos.getAvgPrice()); // qty из 0 → avg = price, qty устанавливается
            copy.positions.put(id, p);
        });
        return copy;
    }


}