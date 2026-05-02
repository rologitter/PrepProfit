package org.orojo.prepprofit.dto.response;

import java.math.BigDecimal;
import java.util.List;

public record DashboardResponse(
    BigDecimal totalRevenue,
    BigDecimal totalFoodCost,
    BigDecimal totalWasteCost,
    BigDecimal grossProfit,
    BigDecimal foodCostPercentage,
    int lowStockCount,
    int expiringSoonCount,
    long totalBatchesToday,
    List<RecipeSalesSummary> topSellingRecipes,
    List<MonthlyTrend> revenueTrend
) {
    public record RecipeSalesSummary(
        Long recipeId,
        String recipeName,
        long totalSold,
        BigDecimal totalRevenue
    ) {}

    public record MonthlyTrend(
        String period,
        BigDecimal revenue,
        BigDecimal foodCost,
        BigDecimal wasteCost
    ) {}
}
