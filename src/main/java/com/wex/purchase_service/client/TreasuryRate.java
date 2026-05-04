package com.wex.purchase_service.client;

import java.math.BigDecimal;

public record TreasuryRate(
		
        String country_currency_desc,
        BigDecimal exchange_rate,
        String record_date
) {

}
