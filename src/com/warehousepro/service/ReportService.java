package com.warehousepro.service;

import com.warehousepro.enums.Category;
import com.warehousepro.model.Product;
import com.warehousepro.model.StockMovement;
import com.warehousepro.util.ArrayUtil;
import com.warehousepro.util.MoneyUtil;
import com.warehousepro.util.TextUtil;
import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.Collection;
import java.util.IntSummaryStatistics;

import java.util.List;
import java.util.Map;

/**
 * Formats tabular and summary reports for inventory, stock alerts, worth, statistics, and ledger.
 */
public class ReportService {

    private static final DateTimeFormatter LEDGER_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    /**
     * Formats a product table using a local Column class and StringBuilder.
     */
    public String productTable(Collection<? extends Product> products) {
        class Column {
            final String title;
            final int width;
            final boolean rightAlign;

            Column(String title, int width, boolean rightAlign) {
                this.title = title;
                this.width = width;
                this.rightAlign = rightAlign;
            }

            String formatCell(String value) {
                String cut = TextUtil.truncate(value, width);
                return rightAlign ? TextUtil.padLeft(cut, width) : TextUtil.pad(cut, width);
            }
        }

        Column cId = new Column("ID", 10, false);
        Column cName = new Column("NAME", 24, false);
        Column cQty = new Column("QTY", 5, true);
        Column cPrice = new Column("PRICE", 10, true);
        Column cStatus = new Column("STATUS", 14, false);

        StringBuilder sb = new StringBuilder();
        sb.append(cId.formatCell(cId.title)).append(' ')
                .append(cName.formatCell(cName.title)).append(' ')
                .append(cQty.formatCell(cQty.title)).append(' ')
                .append(cPrice.formatCell(cPrice.title)).append(' ')
                .append(cStatus.formatCell(cStatus.title)).append('\n');
        sb.append(TextUtil.repeat('-', 67)).append('\n');

        if (products == null || products.isEmpty()) {
            sb.append("(no products)");
            return sb.toString();
        }

        for (Product p : products) {
            sb.append(cId.formatCell(p.getId())).append(' ')
                    .append(cName.formatCell(p.getName())).append(' ')
                    .append(cQty.formatCell(String.valueOf(p.getQuantity()))).append(' ')
                    .append(cPrice.formatCell(MoneyUtil.format(p.getPrice()))).append(' ')
                    .append(cStatus.formatCell(p.getStatus().getLabel())).append('\n');
        }
        return sb.toString().stripTrailing();
    }

    /**
     * Formats the low stock report for products below threshold.
     */
    public String lowStockReport(List<Product> products, int threshold) {
        StringBuilder sb = new StringBuilder();
        sb.append("LOW STOCK REPORT (threshold: ").append(threshold).append(")\n");
        sb.append(TextUtil.pad("ID", 10)).append(' ')
                .append(TextUtil.pad("NAME", 24)).append(' ')
                .append(TextUtil.padLeft("QTY", 5)).append(' ')
                .append(TextUtil.pad("STATUS", 14)).append('\n');

        int count = (products == null) ? 0 : products.size();
        if (products != null) {
            for (Product p : products) {
                sb.append(TextUtil.pad(p.getId(), 10)).append(' ')
                        .append(TextUtil.pad(TextUtil.truncate(p.getName(), 24), 24)).append(' ')
                        .append(TextUtil.padLeft(String.valueOf(p.getQuantity()), 5)).append(' ')
                        .append(TextUtil.pad(p.getStatus().getLabel(), 14)).append('\n');
            }
        }
        sb.append(TextUtil.plural(count, "product")).append(" need restocking.");
        return sb.toString();
    }

    /**
     * Formats inventory worth broken down by category plus grand total.
     */
    public String worthReport(Map<Category, BigDecimal> byCategory, BigDecimal total) {
        StringBuilder sb = new StringBuilder();
        sb.append("TOTAL INVENTORY WORTH\n");
        for (Category cat : Category.values()) {
            BigDecimal val = (byCategory != null && byCategory.get(cat) != null)
                    ? byCategory.get(cat)
                    : BigDecimal.ZERO;
            sb.append(TextUtil.pad(cat.getDisplayName(), 24))
                    .append(TextUtil.padLeft(MoneyUtil.format(val) + " AZN", 16)).append('\n');
        }
        BigDecimal grand = (total != null) ? total : BigDecimal.ZERO;
        sb.append(TextUtil.pad("TOTAL", 24))
                .append(TextUtil.padLeft(MoneyUtil.format(grand) + " AZN", 16));
        return sb.toString();
    }

    /**
     * Formats quantity statistics, median, and quantity band histogram.
     */
    public String statisticsReport(IntSummaryStatistics stats, int[] quantities) {
        StringBuilder sb = new StringBuilder();
        sb.append("QUANTITY STATISTICS\n");
        sb.append("Count: ").append(stats.getCount())
                .append(", Sum: ").append(stats.getSum())
                .append(", Min: ").append(stats.getMin())
                .append(", Max: ").append(stats.getMax())
                .append(String.format(", Avg: %.2f", stats.getAverage()));

        if (quantities != null && quantities.length > 0) {
            double med = ArrayUtil.median(quantities);
            sb.append(String.format(", Median: %.1f", med));
            BigDecimal[] vals = new BigDecimal[quantities.length];
            for (int i = 0; i < quantities.length; i++) {
                vals[i] = BigDecimal.valueOf(quantities[i]);
            }
            BigDecimal[] bounds = {
                    BigDecimal.ZERO,
                    BigDecimal.valueOf(10),
                    BigDecimal.valueOf(50),
                    BigDecimal.valueOf(1000)
            };
            int[] hist = ArrayUtil.histogram(vals, bounds);
            sb.append("\nHistogram [0, <=10, <=50, >50]: ").append(ArrayUtil.describe(hist));
        }
        return sb.toString();
    }

    /**
     * Formats stock movement ledger entries.
     */
    public String ledgerReport(List<StockMovement> movements) {
        StringBuilder sb = new StringBuilder();
        sb.append("STOCK LEDGER\n");
        if (movements == null || movements.isEmpty()) {
            sb.append("(no movements recorded)");
            return sb.toString();
        }
        for (StockMovement m : movements) {
            sb.append(m.timestamp().format(LEDGER_FMT)).append(" | ")
                    .append(TextUtil.pad(m.type().name(), 10)).append(" | ")
                    .append(TextUtil.pad(m.productId(), 10)).append(" | ")
                    .append("qty=").append(m.quantity());
            if (!TextUtil.isBlank(m.note())) {
                sb.append(" (").append(m.note()).append(")");
            }
            sb.append('\n');
        }
        return sb.toString().stripTrailing();
    }
}