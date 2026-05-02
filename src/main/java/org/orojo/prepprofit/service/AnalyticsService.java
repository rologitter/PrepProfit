package org.orojo.prepprofit.service;

import lombok.RequiredArgsConstructor;
import org.orojo.prepprofit.dto.response.DashboardResponse;
import org.orojo.prepprofit.repository.IngredientRepository;
import org.orojo.prepprofit.repository.ProductionBatchRepository;
import org.orojo.prepprofit.repository.SaleRepository;
import org.orojo.prepprofit.repository.WasteRecordRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AnalyticsService {

    private final SaleRepository saleRepository;
    private final ProductionBatchRepository batchRepository;
    private final WasteRecordRepository wasteRepository;
    private final IngredientRepository ingredientRepository;

    @Transactional(readOnly = true)
    public DashboardResponse getDashboard(LocalDate start, LocalDate end) {
        BigDecimal totalRevenue = orZero(saleRepository.sumRevenueByDateRange(start, end));
        BigDecimal totalFoodCost = orZero(batchRepository.sumTotalCostByDateRange(start, end));
        BigDecimal totalWasteCost = orZero(wasteRepository.sumCostLostByDateRange(start, end));
        BigDecimal grossProfit = totalRevenue.subtract(totalFoodCost).subtract(totalWasteCost);

        BigDecimal foodCostPct = totalRevenue.compareTo(BigDecimal.ZERO) > 0
            ? totalFoodCost.divide(totalRevenue, 4, RoundingMode.HALF_UP).multiply(BigDecimal.valueOf(100))
            : BigDecimal.ZERO;

        int lowStockCount = ingredientRepository.findLowStockIngredients().size();
        int expiringSoon = ingredientRepository.findExpiringBefore(LocalDate.now().plusDays(7)).size();
        long batchesToday = batchRepository.countByBatchDate(LocalDate.now());

        List<DashboardResponse.RecipeSalesSummary> topSelling = saleRepository
            .findTopSellingRecipes(start, end, PageRequest.of(0, 5))
            .stream()
            .map(row -> new DashboardResponse.RecipeSalesSummary(
                ((Number) row[0]).longValue(),
                (String) row[1],
                ((Number) row[2]).longValue(),
                (BigDecimal) row[3]))
            .toList();

        List<DashboardResponse.MonthlyTrend> trends = buildMonthlyTrends(start, end);

        return new DashboardResponse(totalRevenue, totalFoodCost, totalWasteCost,
            grossProfit, foodCostPct, lowStockCount, expiringSoon, batchesToday, topSelling, trends);
    }

    private List<DashboardResponse.MonthlyTrend> buildMonthlyTrends(LocalDate start, LocalDate end) {
        List<DashboardResponse.MonthlyTrend> trends = new ArrayList<>();
        LocalDate cursor = start.withDayOfMonth(1);
        while (!cursor.isAfter(end)) {
            LocalDate monthEnd = cursor.plusMonths(1).minusDays(1);
            if (monthEnd.isAfter(end)) monthEnd = end;

            BigDecimal rev = orZero(saleRepository.sumRevenueByDateRange(cursor, monthEnd));
            BigDecimal cost = orZero(batchRepository.sumTotalCostByDateRange(cursor, monthEnd));
            BigDecimal waste = orZero(wasteRepository.sumCostLostByDateRange(cursor, monthEnd));

            String period = cursor.getYear() + "-" + String.format("%02d", cursor.getMonthValue());
            trends.add(new DashboardResponse.MonthlyTrend(period, rev, cost, waste));
            cursor = cursor.plusMonths(1);
        }
        return trends;
    }

    private BigDecimal orZero(BigDecimal value) {
        return value != null ? value : BigDecimal.ZERO;
    }
}
