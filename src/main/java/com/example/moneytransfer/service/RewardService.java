package com.example.moneytransfer.service;

import com.example.moneytransfer.dto.reward.RewardResponseDto;
import com.example.moneytransfer.dto.transaction.TransactionResponseDto;
import com.example.moneytransfer.entity.TransactionEntity;
import com.example.moneytransfer.entity.UserEntity;
import com.example.moneytransfer.exception.ResourceNotFoundException;
import com.example.moneytransfer.repository.TransactionRepository;
import com.example.moneytransfer.repository.UserRepository;
import com.example.moneytransfer.util.SecurityUtil;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class RewardService {

    private final UserRepository userRepository;
    private final TransactionRepository transactionRepository;

    public RewardService(UserRepository userRepository, TransactionRepository transactionRepository) {
        this.userRepository = userRepository;
        this.transactionRepository = transactionRepository;
    }

    @Transactional(readOnly = true)
    public RewardResponseDto getRewardSummaryForCurrentUser() {
        Long currentUserId = SecurityUtil.getCurrentUserId();
        if (currentUserId == null) {
            throw new ResourceNotFoundException("User not authenticated");
        }

        UserEntity user = userRepository.findById(currentUserId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        List<TransactionEntity> transactions = transactionRepository.findRewardTransactionsByUserId(currentUserId);

        List<TransactionResponseDto> history = transactions.stream()
                .map(this::mapToTransactionResponseDto)
                .collect(Collectors.toList());

        return new RewardResponseDto(user.getRewardPoints(), history);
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
