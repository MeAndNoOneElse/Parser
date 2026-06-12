package model.history;

import model.cashflow.*;
import model.deal.*;
import model.portfolio.Portfolio;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Day {
    private final LocalDate date;

    // ── события ДДС ──────────────────────────────────────────────────────────
    public final List<CouponPayment>         coupons     = new ArrayList<>();
    public final List<DealCommission>        dealComms   = new ArrayList<>();
    public final List<DividendPayment>       dividends   = new ArrayList<>();
    public final List<TaxPayment>            taxes       = new ArrayList<>();
    public final List<MarginCarryCommission> margins     = new ArrayList<>();
    public final List<Deposit>               deposits    = new ArrayList<>();
    public final List<Withdrawal>            withdrawals = new ArrayList<>();
    public final List<BondRedemption>        redemptions = new ArrayList<>();
    public final List<BondMaturity> maturities = new ArrayList<>();
    public final List<BondRedemption> bondRedemptions = new ArrayList<>();


    // ── сделки ───────────────────────────────────────────────────────────────
    public final List<StockDeal>  stockDeals  = new ArrayList<>();
    public final List<BondDeal>   bondDeals   = new ArrayList<>();
    public final List<FundDeal>   fundDeals   = new ArrayList<>();
    public final List<FutureDeal> futureDeals = new ArrayList<>();

    // ── портфель на конец дня ────────────────────────────────────────────────
    private Portfolio portfolioEod;

    public Day(LocalDate date) { this.date = date; }

    public LocalDate getDate()        { return date; }
    public Portfolio getPortfolioEod(){ return portfolioEod; }
    public void setPortfolioEod(Portfolio p) { this.portfolioEod = p; }

    /** Общее кол-во событий за день */
    public int eventCount() {
        return coupons.size() + dealComms.size() + dividends.size() + taxes.size()
                + margins.size() + deposits.size() + withdrawals.size() + redemptions.size()
                + stockDeals.size() + bondDeals.size() + fundDeals.size() + futureDeals.size();
    }
}