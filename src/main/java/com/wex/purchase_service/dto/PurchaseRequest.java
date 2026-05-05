package com.wex.purchase_service.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record PurchaseRequest (

	@NotBlank
    @Size(max = 50)
    String description,

    @NotNull
    LocalDate transactionDate,

    @NotNull
    @DecimalMin(value = "0.01")
	@Digits(integer = 17, fraction = 2)
    BigDecimal purchaseAmountUsd
    
) {}
