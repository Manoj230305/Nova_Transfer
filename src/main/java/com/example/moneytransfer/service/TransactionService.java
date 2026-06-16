package com.example.moneytransfer.service;

import com.example.moneytransfer.dto.transaction.TransactionResponseDto;
import com.example.moneytransfer.entity.TransactionEntity;
import com.example.moneytransfer.exception.ResourceNotFoundException;
import com.example.moneytransfer.exception.UnauthorizedAccessException;
import com.example.moneytransfer.repository.TransactionRepository;
import com.example.moneytransfer.util.SecurityUtil;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.stream.Collectors;

@Service
public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final AccountService accountService;

    public TransactionService(TransactionRepository transactionRepository, AccountService accountService) {
        this.transactionRepository = transactionRepository;
        this.accountService = accountService;
    }

    public Page<TransactionResponseDto> getTransactionHistory(Long accountId, int page, int size) {
        // Verify user owns the account
        accountService.getAccountById(accountId);

        Pageable pageable = PageRequest.of(page, size);
        Page<TransactionEntity> transactions = transactionRepository.findTransactionsByAccountId(accountId, pageable);

        return transactions.map(this::mapToTransactionResponseDto);
    }

    private TransactionResponseDto mapToTransactionResponseDto(TransactionEntity transaction) {
        TransactionResponseDto dto = new TransactionResponseDto();
        dto.setTransactionId(transaction.getId());
        dto.setSourceAccountId(transaction.getSourceAccount().getId());
        dto.setDestinationAccountId(transaction.getDestinationAccount().getId());
        dto.setAmount(transaction.getAmount());
        dto.setCurrency(transaction.getCurrency());
        dto.setType(transaction.getType().name());
        dto.setStatus(transaction.getStatus().name());
        dto.setReference(transaction.getTransactionReference());
        dto.setTimestamp(transaction.getCreatedAt());
        dto.setRewardPoints(transaction.getRewardPoints());
        return dto;
    }
}
