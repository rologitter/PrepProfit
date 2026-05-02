package org.orojo.prepprofit.exception;

import org.springframework.http.HttpStatus;

import java.math.BigDecimal;

public class InsufficientStockException extends BusinessException {

    public InsufficientStockException(String ingredientName, BigDecimal available, BigDecimal required) {
        super(String.format("Insufficient stock for '%s': available %.3f, required %.3f",
                ingredientName, available, required), HttpStatus.UNPROCESSABLE_ENTITY);
    }
}
