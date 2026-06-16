package com.example.moneytransfer.repository;

import com.example.moneytransfer.entity.TransferRequestEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface TransferRequestRepository extends JpaRepository<TransferRequestEntity, Long> {
    Optional<TransferRequestEntity> findByIdempotencyKey(String idempotencyKey);
    boolean existsByIdempotencyKey(String idempotencyKey);
}
