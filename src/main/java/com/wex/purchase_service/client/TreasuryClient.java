package com.wex.purchase_service.client;

import java.util.List;

import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

@Component
public class TreasuryClient {

    private final RestTemplate restTemplate = new RestTemplate();

    public List<TreasuryRate> findRates(
            String currency,
            String startDate,
            String endDate) {

        try {
			String url =
			        "https://api.fiscaldata.treasury.gov/services/api/fiscal_service" +
			        "/v1/accounting/od/rates_of_exchange" +
			        "?fields=country_currency_desc,exchange_rate,record_date" +
			        "&filter=country_currency_desc:eq:" + currency +
			        ",record_date:gte:" + startDate +
			        ",record_date:lte:" + endDate +
			        "&sort=-record_date";

			TreasuryResponse response =
			        restTemplate.getForObject(url, TreasuryResponse.class);

			return response != null ? response.data() : List.of();
			
		} catch (RestClientException ex) {
			throw new IllegalStateException(
					"Treasury API unavailable in local environment", ex);	
			
		}
    }
}
