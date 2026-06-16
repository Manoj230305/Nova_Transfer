package com.example.moneytransfer.repository;

import com.example.moneytransfer.entity.AccountEntity;
import com.example.moneytransfer.entity.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AccountRepository extends JpaRepository<AccountEntity, Long> {
    Optional<AccountEntity> findByAccountNumber(String accountNumber);
    List<AccountEntity> findByUserId(Long userId);
    List<AccountEntity> findByUser(UserEntity user);
    boolean existsByAccountNumber(String accountNumber);
}
