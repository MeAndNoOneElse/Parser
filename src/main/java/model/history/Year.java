package model.history;

import model.cashflow.*;
import model.deal.*;

import java.util.*;
import java.util.stream.Collectors;

public class Year {
    private final int year;
    private final List<Month> months = new ArrayList<>();

    public Year(int year) { this.year = year; }

    public void addMonth(Month month) { months.add(month); }

    public int getYear()              { return year; }
    public List<Month> getMonths()    { return Collections.unmodifiableList(months); }

    // ── агрегированные списки (flatMap из месяцев) ────────────────────────────
    public List<CouponPayment>         getCoupons()     { return flat(Month::getCoupons); }
    public List<DealCommission>        getDealComms()   { return flat(Month::getDealComms); }
    public List<DividendPayment>       getDividends()   { return flat(Month::getDividends); }
    public List<TaxPayment>            getTaxes()       { return flat(Month::getTaxes); }
    public List<MarginCarryCommission> getMargins()     { return flat(Month::getMargins); }
    public List<Deposit>               getDeposits()    { return flat(Month::getDeposits); }
    public List<Withdrawal>            getWithdrawals() { return flat(Month::getWithdrawals); }
    public List<BondRedemption>        getRedemptions() { return flat(Month::getRedemptions); }
    public List<StockDeal>             getStockDeals()  { return flat(Month::getStockDeals); }
    public List<BondDeal>              getBondDeals()   { return flat(Month::getBondDeals); }
    public List<FundDeal>              getFundDeals()   { return flat(Month::getFundDeals); }
    public List<FutureDeal>            getFutureDeals() { return flat(Month::getFutureDeals); }

    public Optional<Month> lastMonth() {
        return months.stream().max(Comparator.comparing(Month::getYearMonth));
    }

    private <T> List<T> flat(java.util.function.Function<Month, List<T>> getter) {
        return months.stream().flatMap(m -> getter.apply(m).stream()).collect(Collectors.toList());
    }
}