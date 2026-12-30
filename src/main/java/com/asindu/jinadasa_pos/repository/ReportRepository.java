package com.asindu.jinadasa_pos.repository;

import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/** Report totals, calculated by the database from the values saved with completed orders. */
@Repository
@RequiredArgsConstructor
public class ReportRepository {
    public record DayTotals(LocalDate day, long orders, BigDecimal grossSales, BigDecimal discounts,
                            BigDecimal netRevenue, BigDecimal cost) {
    }

    public record DishTotals(Long variantId, String itemName, String variantName, boolean fullPortion, long quantity,
                             BigDecimal netRevenue, BigDecimal cost, boolean soldWithoutRecipe) {
    }

    public record ExtraTotals(Long extraId, String name, long quantity, BigDecimal sales) {
    }

    private final JdbcClient jdbc;

    /** Days without orders are left out. The end is not included. */
    public List<DayTotals> days(LocalDateTime from, LocalDateTime to) {
        return jdbc.sql("""
                        select date(completed_at) as day, count(*) as orders, sum(subtotal) as gross_sales,
                               sum(discount_amount) as discounts, sum(total) as net_revenue, sum(cost) as cost
                        from orders
                        where completed_at >= ? and completed_at < ? and status = 'COMPLETED'
                        group by date(completed_at) order by day""")
                .param(from).param(to).query(DayTotals.class).list();
    }

    public List<DishTotals> dishes(LocalDateTime from, LocalDateTime to) {
        return jdbc.sql("""
                        select l.variant_id, i.name as item_name, v.name as variant_name, l.full_portion, sum(l.quantity) as quantity,
                               sum(l.line_net) as net_revenue, sum(l.line_cost) as cost,
                               min(l.had_recipe) = 0 as sold_without_recipe
                        from order_lines l
                        join orders o on o.id = l.order_id
                        join item_variants v on v.id = l.variant_id
                        join items i on i.id = v.item_id
                        where o.completed_at >= ? and o.completed_at < ? and o.status = 'COMPLETED'
                        group by l.variant_id, i.name, v.name, l.full_portion
                        order by net_revenue desc, i.name, v.name, l.full_portion""")
                .param(from).param(to).query(DishTotals.class).list();
    }

    public List<ExtraTotals> extras(LocalDateTime from, LocalDateTime to) {
        return jdbc.sql("""
                        select e.extra_id, x.name, sum(l.quantity * e.quantity_per_portion) as quantity,
                               sum(l.quantity * e.quantity_per_portion * e.unit_price) as sales
                        from order_line_extras e
                        join order_lines l on l.id = e.order_line_id
                        join orders o on o.id = l.order_id
                        join extras x on x.id = e.extra_id
                        where o.completed_at >= ? and o.completed_at < ? and o.status = 'COMPLETED'
                        group by e.extra_id, x.name order by sales desc, x.name""")
                .param(from).param(to).query(ExtraTotals.class).list();
    }

    /** Portions of dishes and extras sold without a recipe, which make profit look too high. */
    public long unitsWithoutRecipe(LocalDateTime from, LocalDateTime to) {
        return jdbc.sql("""
                        select coalesce(sum(units), 0) from (
                            select l.quantity as units from order_lines l join orders o on o.id = l.order_id
                            where o.completed_at >= :from and o.completed_at < :to and o.status = 'COMPLETED'
                              and l.had_recipe = 0
                            union all
                            select l.quantity * e.quantity_per_portion from order_line_extras e
                            join order_lines l on l.id = e.order_line_id join orders o on o.id = l.order_id
                            where o.completed_at >= :from and o.completed_at < :to and o.status = 'COMPLETED'
                              and e.had_recipe = 0) sold""")
                .param("from", from).param("to", to).query(Long.class).single();
    }

    public BigDecimal wasteCost(LocalDateTime from, LocalDateTime to) {
        return jdbc.sql("""
                        select coalesce(sum(-quantity_change * unit_cost), 0) from stock_movements
                        where type = 'WASTE' and created_at >= ? and created_at < ?""")
                .param(from).param(to).query(BigDecimal.class).single();
    }
}
