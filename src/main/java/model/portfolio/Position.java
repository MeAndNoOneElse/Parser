package model.portfolio;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;

public class Position {
    private final String id; // isin или тикер
    private int quantity;
    private BigDecimal avgPrice;

    public Position(String id) {
        this.id = id;
        this.quantity = 0;
        this.avgPrice = BigDecimal.ZERO;
    }

    /**
     * Применяет сделку к позиции.
     * @param dq   изменение кол-ва: >0 покупка, <0 продажа
     * @param price цена сделки
     */
    public void apply(int dq, BigDecimal price) {
        int newQty = quantity + dq;

        if (quantity == 0) {
            // открытие с нуля
            avgPrice = price;
        } else if (quantity > 0) {
            if (dq > 0) {
                // лонг увеличивается — взвешенная средняя
                BigDecimal totalCost = avgPrice.multiply(BigDecimal.valueOf(quantity))
                        .add(price.multiply(BigDecimal.valueOf(dq)));
                avgPrice = totalCost.divide(BigDecimal.valueOf(newQty), 10, RoundingMode.HALF_UP);
            }
            // dq < 0 (продажа из лонга) — avgPrice не меняется
        } else {
            // quantity < 0 (шорт)
            if (dq < 0) {
                // шорт увеличивается — взвешенная средняя (все отрицательные)
                BigDecimal totalCost = avgPrice.multiply(BigDecimal.valueOf(quantity))
                        .add(price.multiply(BigDecimal.valueOf(dq)));
                avgPrice = totalCost.divide(BigDecimal.valueOf(newQty), 10, RoundingMode.HALF_UP);
            }
            // dq > 0 (закрытие шорта) — avgPrice не меняется
        }

        quantity = newQty;
    }

    // частичное погашение облигации — уменьшаем кол-во без изменения avgPrice
    public void applyRedemption(int dq) {
        quantity += dq; // dq отрицательный
    }

    public String getId()          { return id; }
    public int getQuantity()       { return quantity; }
    public BigDecimal getAvgPrice(){ return avgPrice.stripTrailingZeros(); }
    public boolean isOpen()        { return quantity != 0; }

    @Override
    public String toString() {
        return String.format("Position{id=%s, qty=%d, avg=%s}", id, quantity, getAvgPrice());
    }
}