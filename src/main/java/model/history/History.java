package model.history;

import model.cashflow.*;
import model.deal.*;
import model.portfolio.Portfolio;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.*;

public class History {

    private final TreeMap<Integer,  Year>      years  = new TreeMap<>();
    private final TreeMap<YearMonth, Month>    months = new TreeMap<>();
    private final TreeMap<LocalDate, Day>      days   = new TreeMap<>();

    // ── добавление событий ДДС ────────────────────────────────────────────────
    public void add(CouponPayment e)         { day(e.getDate()).coupons.add(e);     propagate(e.getDate()); }
    public void add(DealCommission e)        { day(e.getDate()).dealComms.add(e);   propagate(e.getDate()); }
    public void add(DividendPayment e)       { day(e.getDate()).dividends.add(e);   propagate(e.getDate()); }
    public void add(TaxPayment e)            { day(e.getDate()).taxes.add(e);       propagate(e.getDate()); }
    public void add(MarginCarryCommission e) { day(e.getDate()).margins.add(e);     propagate(e.getDate()); }
    public void add(Deposit e)               { day(e.getDate()).deposits.add(e);    propagate(e.getDate()); }
    public void add(Withdrawal e)            { day(e.getDate()).withdrawals.add(e);    propagate(e.getDate()); }

    // ── добавление сделок ─────────────────────────────────────────────────────
    public void add(StockDeal d)  { day(d.getDate()).stockDeals.add(d);  propagate(d.getDate()); }
    public void add(BondDeal d)   { day(d.getDate()).bondDeals.add(d);   propagate(d.getDate()); }
    public void add(FundDeal d)   { day(d.getDate()).fundDeals.add(d);   propagate(d.getDate()); }
    public void add(FutureDeal d) { day(d.getDate()).futureDeals.add(d); propagate(d.getDate()); }
    public void add(BondRedemption e) { day(e.getDate()).bondRedemptions.add(e);propagate(e.getDate()); }
    public void add(BondMaturity e) { day(e.getDate()).maturities.add(e); propagate(e.getDate()); }    /**
     * Пересчитывает портфель для всех дней после загрузки всех событий.
     * Вызывать один раз после того как все файлы распарсены.
     */
    public void buildPortfolios() {
        Portfolio running = new Portfolio();
        for (Map.Entry<LocalDate, Day> entry : days.entrySet()) {
            Day day = entry.getValue();

            // сначала ДДС
            day.deposits.forEach(running::apply);
            day.withdrawals.forEach(running::apply);
            day.coupons.forEach(running::apply);
            day.dividends.forEach(running::apply);
            day.dealComms.forEach(running::apply);
            day.taxes.forEach(running::apply);
            day.margins.forEach(running::apply);
            day.redemptions.forEach(running::apply);
            day.bondRedemptions.forEach(running::apply);
            day.maturities.forEach(running::apply);

            // потом сделки
            day.stockDeals.forEach(running::apply);
            day.bondDeals.forEach(running::apply);
            day.fundDeals.forEach(running::apply);
            day.futureDeals.forEach(running::apply);

            // снимок на конец дня — копируем текущее состояние
            day.setPortfolioEod(copyPortfolio(running));
        }
    }

    // ── геттеры ───────────────────────────────────────────────────────────────
    public Collection<Year>  getYears()  { return years.values(); }
    public Collection<Month> getMonths() { return months.values(); }
    public Collection<Day>   getDays()   { return days.values(); }

    public Optional<Day>   getDay(LocalDate date)    { return Optional.ofNullable(days.get(date)); }
    public Optional<Month> getMonth(YearMonth ym)    { return Optional.ofNullable(months.get(ym)); }
    public Optional<Year>  getYear(int y)            { return Optional.ofNullable(years.get(y)); }

    /** Портфель на конец последнего известного дня */
    public Optional<Portfolio> latestPortfolio() {
        if (days.isEmpty()) return Optional.empty();
        return Optional.ofNullable(days.lastEntry().getValue().getPortfolioEod());
    }

    // ── приватные хелперы ─────────────────────────────────────────────────────

    private Day day(LocalDate date) {
        return days.computeIfAbsent(date, d -> {
            // при создании дня — регистрируем его в Month и Year
            YearMonth ym = YearMonth.from(d);
            Month m = months.computeIfAbsent(ym, Month::new);
            Year  y = years.computeIfAbsent(d.getYear(), Year::new);
            Day newDay = new Day(d);
            m.addDay(newDay);
            // добавляем Month в Year если ещё нет
            if (y.getMonths().stream().noneMatch(mo -> mo.getYearMonth().equals(ym)))
                y.addMonth(m);
            return newDay;
        });
    }

    /** propagate — Day уже добавлен в Month/Year через computeIfAbsent, ничего дополнительного не нужно */
    private void propagate(LocalDate date) { /* структура уже связана */ }

    /** Глубокая копия Portfolio для снимка на конец дня */
    private Portfolio copyPortfolio(Portfolio src) {
        Portfolio copy = new Portfolio();
        // копируем через сериализацию событий невозможно — используем специальный copy-конструктор
        return src.snapshot();
    }
}