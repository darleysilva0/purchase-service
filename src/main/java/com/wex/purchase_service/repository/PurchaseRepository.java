package com.wex.purchase_service.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.wex.purchase_service.domain.Purchase;

public interface PurchaseRepository extends JpaRepository<Purchase, UUID> {

}
