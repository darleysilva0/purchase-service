package com.wex.purchase_service.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record PurchaseConversionResponse(

        UUID id,
        String description,
        LocalDate transactionDate,
        BigDecimal originalAmountUsd,
        BigDecimal exchangeRate,
        BigDecimal convertedAmount
) {}
