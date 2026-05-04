package com.wex.purchase_service.client;

import java.util.List;

public record TreasuryResponse(
        List<TreasuryRate> data
) {
}
