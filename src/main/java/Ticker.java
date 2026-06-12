public enum Ticker {

    YNDX("RU000A107T19"),
    ASTR("RU000A106T36"),
    HEAD("RU000A107662"),
    T("RU000A107UL4"),
    PRMD("RU000A108JF7"),
    MDMG("RU000A108KL3"),
    X5("RU000A108X38"),
    DATA("RU000A108ZR8"),
    AFLT("RU0009062285"),
    BANE("RU0007976957"),
    ENPG("RU000A100K72"),
    IVAT("RU000A108GD8"),
    LKOH("RU0009024277"),
    ROSN("RU000A0J2Q06"),
    AQUA("RU000A0JQTS3"),
    POSI("RU000A103X66"),
    VKCO("RU000A106YF0"),
    SMLT("RU000A0ZZG02"),
    SNGSP("RU0009029524"),
    TRNFP("RU0009091573"),
    GAZP("RU0007661625"),
    GCHE("RU000A0JL4R1"),
    GMKN("RU0007288411"),
    KAZT("RU000A0B9BV2"),
    NLMK("RU0009046452"),
    NVTK("RU000A0DKVS5"),
    RTKM("RU0008943394"),
    RUAL("RU000A1025V3"),
    SBER("RU0009029540"),
    BSPB("RU0009100945"),
    VTBR("RU000A0JP5V6"),
    LEAS("RU000A0ZZFS9"),
    SFIN("RU000A0JVW89"),
    CNRU("RU000A10ANA1"),
    LENT("RU000A102S15"),
    OZPH("RU000A109B25"),
    DIOD("RU000A0JQWC1"),
    HIMCP("RU0009099006"),
    ABIO("RU000A0JNAB6"),
    KZOSP("RU0006753456"),
    GEMA("RU000A100GC7"),
    MTSS("RU0007775219"),
    OZON("RU000A10CW95"),
    GECO("RU000A105BN4");
    // добавляй свои...

    private final String isin;

    Ticker(String isin) {
        this.isin = isin;
    }

    public String getIsin() { return isin; }

    /** Возвращает тикер по ISIN или null если не найден */
    public static String findByIsin(String isin) {
        for (Ticker t : values()) {
            if (t.isin.equals(isin)) return t.name();
        }
        return null;
    }
}