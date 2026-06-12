package model.portfolio;

/**
 * Коэффициент ГО для фьючерсов.
 * go = доля от полной стоимости, которая списывается как гарантийное обеспечение.
 * Например, 0.1 = 10% от price*qty списывается из money.
 */
public enum FutureGo {
    // заполняй сам:
    // MIX  ("MIX",  0.08),
    // YDEX ("YDEX", 0.10),
    DEFAULT("", 1.0);

    private final String ticker;
    private final double ratio;

    FutureGo(String ticker, double ratio) {
        this.ticker = ticker;
        this.ratio  = ratio;
    }

    public static double getRatio(String ticker) {
        for (FutureGo g : values()) {
            if (!g.ticker.isEmpty() && ticker.startsWith(g.ticker)) return g.ratio;
        }
        return DEFAULT.ratio;
    }
}