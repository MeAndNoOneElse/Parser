package model.history;

import model.cashflow.*;
import model.deal.*;

import java.time.YearMonth;
import java.util.*;
import java.util.stream.Collectors;

public class Month {
    private final YearMonth yearMonth;
    private final List<Day> days = new ArrayList<>();

    public Month(YearMonth yearMonth) { this.yearMonth = yearMonth; }

    public void addDay(Day day) { days.add(day); }

    public YearMonth getYearMonth() { return yearMonth; }
    public List<Day> getDays()      { return Collections.unmodifiableList(days); }

    // ── агрегированные списки (flatMap из дней) ───────────────────────────────
    public List<CouponPayment>         getCoupons()     { return flat(d -> d.coupons); }
    public List<DealCommission>        getDealComms()   { return flat(d -> d.dealComms); }
    public List<DividendPayment>       getDividends()   { return flat(d -> d.dividends); }
    public List<TaxPayment>            getTaxes()       { return flat(d -> d.taxes); }
    public List<MarginCarryCommission> getMargins()     { return flat(d -> d.margins); }
    public List<Deposit>               getDeposits()    { return flat(d -> d.deposits); }
    public List<Withdrawal>            getWithdrawals() { return flat(d -> d.withdrawals); }
    public List<BondRedemption>        getRedemptions() { return flat(d -> d.redemptions); }
    public List<StockDeal>             getStockDeals()  { return flat(d -> d.stockDeals); }
    public List<BondDeal>              getBondDeals()   { return flat(d -> d.bondDeals); }
    public List<FundDeal>              getFundDeals()   { return flat(d -> d.fundDeals); }
    public List<FutureDeal>            getFutureDeals() { return flat(d -> d.futureDeals); }

    /** Портфель на конец последнего дня месяца */
    public Optional<Day> lastDay() {
        return days.stream().max(Comparator.comparing(Day::getDate));
    }

    private <T> List<T> flat(java.util.function.Function<Day, List<T>> getter) {
        return days.stream().flatMap(d -> getter.apply(d).stream()).collect(Collectors.toList());
    }
}