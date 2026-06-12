import model.cashflow.*;
import model.deal.*;
import model.history.History;
import model.history.Day;
import model.history.Month;
import model.portfolio.Position;

import java.io.File;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class Main {

    static final String DIR = "C:\\Users\\Eternal_Core\\OneDrive\\инвестиции\\Prog_for_analis\\Invest\\reports\\ocn";
    static final DateTimeFormatter DATE_FMT  = DateTimeFormatter.ofPattern("dd.MM.yyyy");
    static final DateTimeFormatter MONTH_FMT = DateTimeFormatter.ofPattern("MM.yyyy");

    public static void main(String[] args) throws Exception {
        History history = loadHistory();

        Scanner sc = new Scanner(System.in);
        while (true) {
            System.out.println("""
                    ╔════════════════════════════════╗
                    ║  1 — Портфель на дату          ║
                    ║  2 — История по бумаге         ║
                    ║  3 — Итоги по месяцу           ║
                    ║  0 — Выход                     ║
                    ╚════════════════════════════════╝
                    Режим: """);
            String mode = sc.nextLine().trim();
            switch (mode) {
                case "1" -> portfolioOnDate(history, sc);
                case "2" -> securityHistory(history, sc);
                case "3" -> monthSummary(history, sc);
                case "0" -> { System.out.println("Выход."); return; }
                default  -> System.out.println("Неизвестный режим.");
            }
        }
    }

    // ── загрузка всех файлов ─────────────────────────────────────────────────

    static History loadHistory() throws Exception {
        History history = new History();
        File[] files = new File(DIR).listFiles((d, n) -> n.toLowerCase().endsWith(".xls"));
        if (files == null || files.length == 0) {
            System.out.println("Файлы не найдены в: " + DIR);
            return history;
        }
        Arrays.sort(files, Comparator.comparing(File::getName));
        for (File f : files) {
            System.out.println("Парсим: " + f.getName());
            if (f.getName().contains("_26-03"))
                BCS_for_3_26.parse(f.getAbsolutePath(), history);
            else
                BCS.parse(f.getAbsolutePath(), history);
        }
        history.buildPortfolios();
        System.out.println("Загружено файлов: " + files.length + "\n");
        return history;
    }

    // ── режим 1: портфель на дату ────────────────────────────────────────────

    static void portfolioOnDate(History history, Scanner sc) {
        System.out.print("Дата (dd.MM.yyyy): ");
        LocalDate target;
        try {
            target = LocalDate.parse(sc.nextLine().trim(), DATE_FMT);
        } catch (Exception e) {
            System.out.println("Неверный формат даты.");
            return;
        }

        Optional<Day> dayOpt = history.getDays().stream()
                .map(d -> (Day) d)
                .filter(d -> !d.getDate().isAfter(target))
                .max(Comparator.comparing(Day::getDate));

        if (dayOpt.isEmpty()) {
            System.out.println("Нет данных до этой даты.");
            return;
        }

        Day day = dayOpt.get();
        if (day.getPortfolioEod() == null) {
            System.out.println("Портфель не построен.");
            return;
        }

        model.portfolio.Portfolio pf = day.getPortfolioEod();

        Map<String, SecurityView> stocks = new LinkedHashMap<>();
        Map<String, SecurityView> bonds = new LinkedHashMap<>();
        Map<String, SecurityView> funds = new LinkedHashMap<>();
        Map<String, SecurityView> futures = new LinkedHashMap<>();

        for (Object obj : history.getDays()) {
            Day d = (Day) obj;
            if (d.getDate().isAfter(target)) break;

            for (Object x : d.stockDeals) {
                StockDeal deal = (StockDeal) x;
                String id = deal.getIsin();
                SecurityView v = stocks.computeIfAbsent(id,
                        k -> new SecurityView(deal.getIsin(), deal.getTicker(), deal.getName(), "Акции"));
                v.history.add(formatDeal(d.getDate(), deal.getDealType(), deal.getQuantity(), deal.getPrice(), deal.getTotal()));
            }

            for (Object x : d.bondDeals) {
                BondDeal deal = (BondDeal) x;
                String id = deal.getIsin();
                SecurityView v = bonds.computeIfAbsent(id,
                        k -> new SecurityView(deal.getIsin(), null, deal.getName(), "Облигации"));
                v.history.add(formatDeal(d.getDate(), deal.getDealType(), deal.getQuantity(), deal.getPrice(), deal.getTotal()));
            }

            for (Object x : d.fundDeals) {
                FundDeal deal = (FundDeal) x;
                String id = deal.getIsin();
                SecurityView v = funds.computeIfAbsent(id,
                        k -> new SecurityView(deal.getIsin(), null, deal.getName(), "Фонды"));
                v.history.add(formatDeal(d.getDate(), deal.getDealType(), deal.getQuantity(), deal.getPrice(), deal.getTotal()));
            }

            for (Object x : d.futureDeals) {
                FutureDeal deal = (FutureDeal) x;
                String id = deal.getName();
                SecurityView v = futures.computeIfAbsent(id,
                        k -> new SecurityView(null, deal.getName(), deal.getName(), "Фьючерсы"));
                v.history.add(formatDeal(d.getDate(), deal.getDealType(), deal.getQuantity(), deal.getPrice(), deal.getTotal()));
            }
        }

        System.out.printf("%n═══ Портфель на %s (данные на %s) ══════════════════%n",
                target.format(DATE_FMT), day.getDate().format(DATE_FMT));
        System.out.printf("Деньги: %s%n%n", pf.getMoney());

        printGroup("Акции", pf, stocks);
        printGroup("Облигации", pf, bonds);
        printGroup("Фонды", pf, funds);
        printGroup("Фьючерсы", pf, futures);
    }

    // ── режим 2: история по бумаге ───────────────────────────────────────────

    static void securityHistory(History history, Scanner sc) {
        System.out.print("ISIN или тикер: ");
        String id = sc.nextLine().trim().toUpperCase();

        System.out.printf("%n═══ История по %s ══════════════════════════════════%n", id);
        boolean found = false;

        for (Day day : history.getDays()) {
            List<String> lines = new ArrayList<>();

            for (StockDeal d  : day.stockDeals)  if (match(d.getIsin(), id))   lines.add(dealLine(d));
            for (BondDeal d   : day.bondDeals)   if (match(d.getIsin(), id))   lines.add(dealLine(d));
            for (FundDeal d   : day.fundDeals)   if (match(d.getIsin(), id))   lines.add(dealLine(d));
            for (FutureDeal d : day.futureDeals) if (match(d.getName(), id))   lines.add(dealLine(d));

            for (CouponPayment e   : day.coupons)    if (match(e.getSecurityName(), id)) lines.add(cashLine("Купон",     e.getAmount()));
            for (DividendPayment e : day.dividends)  if (match(e.getSecurityName(), id)) lines.add(cashLine("Дивиденд",  e.getAmount()));
            for (BondRedemption e  : day.redemptions)if (match(e.getSecurityName(), id)) lines.add(cashLine("Погашение ч.",e.getAmount()));
            for (BondMaturity e    : day.maturities) if (match(e.getSecurityName(), id)) lines.add(cashLine("Погашение", e.getAmount()));

            if (!lines.isEmpty()) {
                System.out.printf("  %s%n", day.getDate().format(DATE_FMT));
                lines.forEach(l -> System.out.println("    " + l));
                found = true;
            }
        }
        if (!found) System.out.println("  Событий не найдено.");
        System.out.println();
    }

    // ── режим 3: итоги по месяцу ─────────────────────────────────────────────

    static void monthSummary(History history, Scanner sc) {
        System.out.print("Месяц и год (MM.yyyy): ");
        YearMonth ym;
        try { ym = YearMonth.parse(sc.nextLine().trim(), MONTH_FMT); }
        catch (Exception e) { System.out.println("Неверный формат."); return; }

        Optional<Month> mOpt = history.getMonth(ym);
        if (mOpt.isEmpty()) { System.out.println("Нет данных за этот месяц."); return; }

        BigDecimal commissions = BigDecimal.ZERO;
        BigDecimal margin      = BigDecimal.ZERO;
        BigDecimal deposit     = BigDecimal.ZERO;
        BigDecimal withdrawal  = BigDecimal.ZERO;
        BigDecimal coupons     = BigDecimal.ZERO;
        BigDecimal dividends   = BigDecimal.ZERO;
        BigDecimal dealPnl     = BigDecimal.ZERO;

        for (Day day : mOpt.get().getDays()) {
            for (DealCommission e       : day.dealComms)   commissions = commissions.add(e.getAmount());
            for (MarginCarryCommission e: day.margins)     margin      = margin.add(e.getAmount());
            for (Deposit e              : day.deposits)    deposit     = deposit.add(e.getAmount());
            for (Withdrawal e           : day.withdrawals) withdrawal  = withdrawal.add(e.getAmount());
            for (CouponPayment e        : day.coupons)     coupons     = coupons.add(e.getAmount());
            for (DividendPayment e      : day.dividends)   dividends   = dividends.add(e.getAmount());

            // профит со сделок = разница цены продажи и средней покупки
            if (day.getPortfolioEod() != null) {
                for (StockDeal d : day.stockDeals)  if (d.getDealType() == Deal.DealType.SELL) dealPnl = dealPnl.add(calcDealPnl(d, day));
                for (BondDeal d  : day.bondDeals)   if (d.getDealType() == Deal.DealType.SELL) dealPnl = dealPnl.add(calcDealPnl(d, day));
                for (FundDeal d  : day.fundDeals)   if (d.getDealType() == Deal.DealType.SELL) dealPnl = dealPnl.add(calcDealPnl(d, day));
            }
        }

        System.out.printf("%n═══ Итоги за %s ═══════════════════════════════════%n", ym.format(MONTH_FMT));
        printLine("Приход ДС",       deposit);
        printLine("Вывод ДС",        withdrawal);
        printLine("Комиссии",        commissions);
        printLine("Маржа (перенос)", margin);
        printLine("Купоны",          coupons);
        printLine("Дивиденды",       dividends);
        printLine("Профит сделок",   dealPnl);

        BigDecimal total = deposit.add(withdrawal).add(commissions).add(margin)
                .add(coupons).add(dividends).add(dealPnl);
        System.out.println("  ─────────────────────────────");
        printLine("ИТОГО",           total);
        System.out.println();
    }

    // ── хелперы ──────────────────────────────────────────────────────────────

    static boolean match(String field, String id) {
        return field != null && field.equalsIgnoreCase(id);
    }

    static String dealLine(Deal d) {
        return String.format("%-5s  qty=%-6d  price=%-10s  total=%s",
                d.getDealType() == Deal.DealType.BUY ? "BUY" : "SELL",
                d.getQuantity(), d.getPrice(), d.getTotal());
    }

    static String cashLine(String label, BigDecimal amount) {
        return String.format("%-14s  %s", label, amount.setScale(2, RoundingMode.HALF_UP));
    }

    static void printLine(String label, BigDecimal value) {
        System.out.printf("  %-20s %+.2f%n", label, value.setScale(2, RoundingMode.HALF_UP));
    }

    /**
     * P&L по сделке продажи = (цена продажи - avgPrice на начало дня) * qty.
     * Используем портфель предыдущего дня для avgPrice до сделки.
     */
    static BigDecimal calcDealPnl(Deal d, Day day) {
        // ищем avgPrice из снимка предыдущего дня
        String id = d instanceof FutureDeal fd ? fd.getName() : d.getIsin();
        // Берём avgPrice из портфеля на конец текущего дня как приближение
        // (точнее было бы из предыдущего дня — но требует доступа к истории)
        if (day.getPortfolioEod() == null) return BigDecimal.ZERO;
        Position pos = day.getPortfolioEod().getAllPositions().get(id);
        if (pos == null) return BigDecimal.ZERO;
        BigDecimal avg = pos.getAvgPrice();
        return d.getPrice().subtract(avg)
                .multiply(BigDecimal.valueOf(d.getQuantity()))
                .setScale(2, RoundingMode.HALF_UP);
    }
    static class SecurityView {
        String isin;
        String ticker;
        String name;
        String group;
        List<String> history = new ArrayList<>();

        SecurityView(String isin, String ticker, String name, String group) {
            this.isin = isin;
            this.ticker = ticker;
            this.name = name;
            this.group = group;
        }
    }
    static String formatDeal(LocalDate date, Deal.DealType type, int qty, BigDecimal price, BigDecimal total) {
        return String.format("%s  %-4s qty=%d price=%s total=%s",
                date.format(DATE_FMT),
                type == Deal.DealType.BUY ? "BUY" : "SELL",
                qty,
                price.stripTrailingZeros().toPlainString(),
                total.stripTrailingZeros().toPlainString());
    }

    static void printGroup(String title, model.portfolio.Portfolio pf, Map<String, SecurityView> meta) {
        System.out.println("=== " + title + " ===");

        boolean any = false;
        for (Object entryObj : pf.getOpenPositions().entrySet()) {
            Map.Entry<?, ?> e = (Map.Entry<?, ?>) entryObj;
            String id = (String) e.getKey();
            Position pos = (Position) e.getValue();

            SecurityView view = meta.get(id);
            if (view == null) continue;

            any = true;
            BigDecimal sum = pos.getAvgPrice()
                    .multiply(BigDecimal.valueOf(pos.getQuantity()))
                    .setScale(2, RoundingMode.HALF_UP);

            System.out.printf("ISIN: %s | Тикер: %s | Название: %s%n",
                    view.isin != null ? view.isin : "—",
                    view.ticker != null ? view.ticker : "—",
                    view.name != null ? view.name : "—");
            System.out.printf("  Кол-во: %d | Средняя цена: %s | Сумма: %s%n",
                    pos.getQuantity(),
                    pos.getAvgPrice().setScale(2, RoundingMode.HALF_UP),
                    sum);

            System.out.println("  История сделок:");
            if (view.history.isEmpty()) {
                System.out.println("    нет");
            } else {
                for (String h : view.history) {
                    System.out.println("    " + h);
                }
            }
            System.out.println();
        }

        if (!any) {
            System.out.println("  Нет открытых позиций.\n");
        }
    }
}
