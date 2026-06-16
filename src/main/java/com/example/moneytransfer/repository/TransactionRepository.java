package com.example.moneytransfer.repository;

import com.example.moneytransfer.entity.TransactionEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface TransactionRepository extends JpaRepository<TransactionEntity, Long> {

    @Query("SELECT t FROM TransactionEntity t WHERE t.sourceAccount.id = :accountId OR t.destinationAccount.id = :accountId ORDER BY t.createdAt DESC")
    Page<TransactionEntity> findTransactionsByAccountId(@Param("accountId") Long accountId, Pageable pageable);

    @Query("SELECT t FROM TransactionEntity t WHERE t.sourceAccount.user.id = :userId AND t.rewardPoints > 0 ORDER BY t.createdAt DESC")
    List<TransactionEntity> findRewardTransactionsByUserId(@Param("userId") Long userId);
}
