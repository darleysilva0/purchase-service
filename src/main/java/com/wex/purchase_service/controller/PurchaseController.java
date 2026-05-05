package com.wex.purchase_service.controller;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.wex.purchase_service.client.TreasuryClient;
import com.wex.purchase_service.client.TreasuryRate;
import com.wex.purchase_service.domain.Purchase;
import com.wex.purchase_service.dto.PurchaseConversionResponse;
import com.wex.purchase_service.dto.PurchaseRequest;
import com.wex.purchase_service.dto.PurchaseResponse;
import com.wex.purchase_service.repository.PurchaseRepository;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/purchases")
public class PurchaseController {
	
	private final PurchaseRepository purchaseRepository;
	private final TreasuryClient treasuryClient;

	public PurchaseController(PurchaseRepository purchaseRepository, TreasuryClient treasuryClient) {
	    this.purchaseRepository = purchaseRepository;
	    this.treasuryClient = treasuryClient;
	}

	@PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PurchaseResponse create(@Valid @RequestBody PurchaseRequest request) {
        
		Purchase purchase = new Purchase(
				request.description(),
				request.transactionDate(),
				request.purchaseAmountUsd());
		
		Purchase saved = purchaseRepository.save(purchase);
		
		return new PurchaseResponse(
				saved.getId(),
				saved.getDescription(),
				saved.getTransactionDate(),
				saved.getPurchaseAmountUsd()
		);
    }
	
	@GetMapping("/{id}")
	public PurchaseResponse findById(@PathVariable UUID id) {
		
		Purchase purchase = purchaseRepository.findById(id)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Purchase not found"));
		
		return new PurchaseResponse(
				purchase.getId(),
				purchase.getDescription(),
				purchase.getTransactionDate(),
				purchase.getPurchaseAmountUsd()
		);
	}
	
	@GetMapping("/{id}/convert")
	public PurchaseConversionResponse convert(@PathVariable UUID id, @RequestParam String currency) {
		
		Purchase purchase = purchaseRepository.findById(id)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Purchase not found"));
		
		LocalDate endDate = purchase.getTransactionDate();
		LocalDate startDate = endDate.minusMonths(6);
		
		try {
	        TreasuryRate rate = treasuryClient.findRates(currency, startDate.toString(), endDate.toString())
	                .stream().filter(r -> !r.record_date().isAfter(endDate))
	                .max(Comparator.comparing(TreasuryRate::record_date))
	                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY,"No exchange rate found"));

	        BigDecimal converted = purchase.getPurchaseAmountUsd()
	                .multiply(rate.exchange_rate())
	                .setScale(2, RoundingMode.HALF_UP);

	        return new PurchaseConversionResponse(
	                purchase.getId(),
	                purchase.getDescription(),
	                purchase.getTransactionDate(),
	                purchase.getPurchaseAmountUsd(),
	                rate.exchange_rate(),
	                converted
	        );

	    } catch (IllegalStateException ex) {
	        throw new ResponseStatusException(
	                HttpStatus.SERVICE_UNAVAILABLE, ex.getMessage());
	    }
		
	}
	
}
