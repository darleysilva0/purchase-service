package com.wex.purchase_service.client;

import java.math.BigDecimal;
import java.time.LocalDate;

public record TreasuryRate(
		
        String country_currency_desc,
        BigDecimal exchange_rate,
        LocalDate record_date
) {

}
