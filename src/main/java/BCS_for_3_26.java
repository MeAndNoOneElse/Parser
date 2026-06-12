import model.cashflow.*;
import model.deal.*;
import model.history.History;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ss.usermodel.*;

import java.io.FileInputStream;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Optional;

public class BCS_for_3_26 {

    private static final int COL = 1;
    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd.MM.yy");

    public static void parse(String path, History history) throws Exception {
        try (Workbook wb = new HSSFWorkbook(new FileInputStream(path))) {
            Sheet sheet = wb.getSheetAt(0);

            boolean block1 = false, block11 = false, block13 = false, block21 = false;
            boolean dealStocks = false, dealBonds = false, dealFunds = false,
                    dealFutures = false, dealIgnore = false;

            String currentIsin = null;
            String currentName = null;

            for (Row row : sheet) {
                Cell cell = row.getCell(COL);
                if (cell == null) continue;
                String v = cellStr(cell).trim();
                if (v.isEmpty()) continue;

                if (v.startsWith("1. Движение денежных средств")) { block1 = true; continue; }
                if (block1 && v.startsWith("2."))                 { block1 = false; block11 = false; block13 = false; }
                if (block1 && v.startsWith("1.1."))               { block11 = true;  block13 = false; continue; }
                if (block1 && v.startsWith("1.3."))               { block13 = true;  block11 = false; continue; }
                if (v.startsWith("2.1."))                         { block21 = true;  continue; }
                if (block21 && (v.startsWith("2.2") || v.startsWith("2.3") || v.startsWith("3.") || v.startsWith("4."))) {
                    block21 = false; dealStocks = dealBonds = dealFunds = dealFutures = false;
                }
                if (block21) {
                    if (v.equals("Акция"))     { dealStocks=true;  dealBonds=dealFunds=dealFutures=dealIgnore=false; currentIsin=null; continue; }
                    if (v.equals("Облигация")) { dealBonds=true;   dealStocks=dealFunds=dealFutures=dealIgnore=false; currentIsin=null; continue; }
                    if (v.equals("Пай"))       { dealFunds=true;   dealStocks=dealBonds=dealFutures=dealIgnore=false; currentIsin=null; continue; }
                    if (v.equals("Фьючерс") || v.startsWith("Инструменты срочного рынка МосБирж(FORTS)")) {
                        dealFutures=true; dealStocks=dealBonds=dealFunds=dealIgnore=false; currentIsin=null; continue;
                    }
                    if (v.equals("Иностранная валюта") || v.equals("Драгоценные металлы")) {
                        dealIgnore=true; dealStocks=dealBonds=dealFunds=dealFutures=false; currentIsin=null; continue;
                    }
                }

                if (block11) {
                    parseCashFlowRow(row, history);
                }

                if (block21 && !dealIgnore) {
                    if (dealFutures) {
                        if (v.matches("[A-Z][A-Z0-9]*(-\\d+\\.\\d+)?")) { currentName = v; currentIsin = null; continue; }
                        LocalDate date = parseDate(v);
                        if (date != null && currentName != null) {
                            double bq = parseNum(row, 16), bp = parseNum(row, 21);
                            double sq = parseNum(row, 26), sp = parseNum(row, 31);
                            if (bq != 0 && bp != 0) {
                                FutureDeal deal = new FutureDeal(currentName, Deal.DealType.BUY, bd(bp), (int)bq, bd(bq*bp));
                                deal.setDate(date);
                                history.add(deal);
                            } else if (sq != 0 && sp != 0) {
                                FutureDeal deal = new FutureDeal(currentName, Deal.DealType.SELL, bd(sp), (int)sq, bd(sq*sp));
                                deal.setDate(date);
                                history.add(deal);
                            }
                        }
                        continue;
                    }

                    if (dealBonds) {
                        String ic = cellStr(row.getCell(27)).trim();
                        if (ic.matches("[A-Z]{2}[A-Z0-9]{10}")) { currentIsin = ic; currentName = cellStr(row.getCell(32)).trim(); continue; }
                        LocalDate date = parseDate(v);
                        if (date != null && currentIsin != null) {
                            final String isin = currentIsin, name = currentName;
                            parseSellBuyNkd(row, 12,17,22,27,32,37,42,47).ifPresent(d -> {
                                BondDeal deal = new BondDeal(name, isin, d.type(), d.price(), d.qty(), d.total(), d.nkd());
                                deal.setDate(date);
                                history.add(deal);
                            });
                        }
                        continue;
                    }

                    String ic = cellStr(row.getCell(25)).trim();
                    if (ic.matches("[A-Z]{2}[A-Z0-9]{10}")) { currentIsin = ic; currentName = cellStr(row.getCell(30)).trim(); continue; }

                    LocalDate date = parseDate(v);
                    if (date != null && currentIsin != null) {
                        final String isin = currentIsin, name = currentName;
                        if (dealStocks) {
                            if (cellStr(row.getCell(84)).trim().equals("Внебирж.")) continue;
                            parseSellBuy(row, 10,15,20,25,30,35).ifPresent(d -> {
                                StockDeal deal = new StockDeal(name, isin,
                                        Optional.ofNullable(Ticker.findByIsin(isin)).orElse("—"),
                                        d.type(), d.price(), d.qty(), d.total());
                                deal.setDate(date);
                                history.add(deal);
                            });
                        } else if (dealFunds) {
                            parseSellBuy(row, 10,15,20,25,30,35).ifPresent(d -> {
                                FundDeal deal = new FundDeal(name, isin, d.type(), d.price(), d.qty(), d.total());
                                deal.setDate(date);
                                history.add(deal);
                            });
                        }
                    }
                }
            }
        }
    }

    private static void parseCashFlowRow(Row row, History history) {
        String v = cellStr(row.getCell(COL)).trim();
        LocalDate date = parseDate(v);
        if (date == null) return;

        String op     = cellStr(row.getCell(3)).trim();
        double credit = parseNum(row, 19);
        double debit  = parseNum(row, 24);
        BigDecimal amount = credit != 0 ? bd(credit) : bd(debit).negate();

        String note = cellStr(row.getCell(62)).trim();
        String sec  = note.isEmpty() ? null : note;

        switch (op) {
            case "Погашение купона"                               -> history.add(new CouponPayment(date, amount, sec));
            case "Вознаграждение компании",
                 "Возмещение за перевод ЦБ \"адресные заявки\"",
                 "Фиксированное вознаграждение по тарифу",
                 "Урегулирование сделок"                         -> history.add(new DealCommission(date, amount, sec));
            case "Выплата дивидендов", "Дивиденды"               -> history.add(new DividendPayment(date, amount, sec));
            case "Налог", "НДФЛ"                                  -> history.add(new TaxPayment(date, amount));
            case "Перенос маржинальной позиции",
                 "Комиссия за перенос позиции",
                 "Вознаграждение за поддержание позиции"         -> history.add(new MarginCarryCommission(date, amount, sec));
            case "Приход ДС"                                      -> history.add(new Deposit(date, amount, sec));
            case "Вывод ДС", "Вывод денежных средств"            -> history.add(new Withdrawal(date, amount, sec));
            case "Частичное погашение облигации"                  -> history.add(new BondRedemption(date, amount, sec));
            case "Погашение облигации"                            -> history.add(new BondMaturity(date, amount, sec));
        }
    }

    private record DealData(Deal.DealType type, int qty, BigDecimal price, BigDecimal total) {}
    private record DealDataNkd(Deal.DealType type, int qty, BigDecimal price, BigDecimal total, BigDecimal nkd) {}

    private static Optional<DealData> parseSellBuy(Row row,
                                                   int bqc, int bpc, int btc, int sqc, int spc, int stc) {
        double bq = parseNum(row, bqc), sq = parseNum(row, sqc);
        if (bq != 0) return Optional.of(new DealData(Deal.DealType.BUY,  (int)bq, bd(parseNum(row,bpc)), bd(parseNum(row,btc))));
        if (sq != 0) return Optional.of(new DealData(Deal.DealType.SELL, (int)sq, bd(parseNum(row,spc)), bd(parseNum(row,stc))));
        return Optional.empty();
    }

    private static Optional<DealDataNkd> parseSellBuyNkd(Row row,
                                                         int bqc, int bpc, int btc, int bnc, int sqc, int spc, int stc, int snc) {
        double bq = parseNum(row, bqc), sq = parseNum(row, sqc);
        if (bq != 0) return Optional.of(new DealDataNkd(Deal.DealType.BUY,  (int)bq, bd(parseNum(row,bpc)), bd(parseNum(row,btc)), bd(parseNum(row,bnc))));
        if (sq != 0) return Optional.of(new DealDataNkd(Deal.DealType.SELL, (int)sq, bd(parseNum(row,spc)), bd(parseNum(row,stc)), bd(parseNum(row,snc))));
        return Optional.empty();
    }

    private static String cellStr(Cell cell) {
        if (cell == null) return "";
        return switch (cell.getCellType()) {
            case STRING  -> cell.getStringCellValue();
            case NUMERIC -> DateUtil.isCellDateFormatted(cell)
                    ? cell.getLocalDateTimeCellValue().toLocalDate().format(DATE_FMT)
                    : String.valueOf((long) cell.getNumericCellValue());
            case BOOLEAN -> String.valueOf(cell.getBooleanCellValue());
            default      -> "";
        };
    }

    private static LocalDate parseDate(String s) {
        try { return LocalDate.parse(s, DATE_FMT); } catch (Exception e) { return null; }
    }

    private static double parseNum(Row row, int col) {
        Cell c = row.getCell(col);
        if (c == null) return 0;
        return c.getCellType() == CellType.NUMERIC ? c.getNumericCellValue() : 0;
    }

    private static BigDecimal bd(double v) { return BigDecimal.valueOf(v).stripTrailingZeros(); }
}