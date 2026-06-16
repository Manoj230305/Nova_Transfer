package com.example.moneytransfer.service;

import com.example.moneytransfer.dto.transfer.TransferRequestDto;
import com.example.moneytransfer.dto.transfer.TransferResponseDto;
import com.example.moneytransfer.entity.AccountEntity;
import com.example.moneytransfer.entity.TransactionEntity;
import com.example.moneytransfer.entity.TransferRequestEntity;
import com.example.moneytransfer.exception.IdempotencyKeyViolationException;
import com.example.moneytransfer.repository.AccountRepository;
import com.example.moneytransfer.repository.TransactionRepository;
import com.example.moneytransfer.repository.TransferRequestRepository;
import com.example.moneytransfer.repository.UserRepository;
import com.example.moneytransfer.util.IdempotencyUtil;
import com.example.moneytransfer.util.SecurityUtil;
import com.example.moneytransfer.validation.TransferValidationService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.UUID;

@Service
public class TransferService {

    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;
    private final TransferRequestRepository transferRequestRepository;
    private final TransferValidationService transferValidationService;
    private final AuditService auditService;
    private final UserRepository userRepository;

    public TransferService(AccountRepository accountRepository,
                           TransactionRepository transactionRepository,
                           TransferRequestRepository transferRequestRepository,
                           TransferValidationService transferValidationService,
                           AuditService auditService,
                           UserRepository userRepository) {
        this.accountRepository = accountRepository;
        this.transactionRepository = transactionRepository;
        this.transferRequestRepository = transferRequestRepository;
        this.transferValidationService = transferValidationService;
        this.auditService = auditService;
        this.userRepository = userRepository;
    }

    @Transactional
    public TransferResponseDto createTransfer(TransferRequestDto request) {
        // Step 1: Check idempotency key
        if (transferRequestRepository.existsByIdempotencyKey(request.getIdempotencyKey())) {
            throw new IdempotencyKeyViolationException("Duplicate transfer request with same idempotency key");
        }

        // Step 2: Get current user
        Long currentUserId = SecurityUtil.getCurrentUserId();

        // Step 3: Fetch accounts
        AccountEntity sourceAccount = accountRepository.findById(request.getSourceAccountId()).orElse(null);
        AccountEntity destinationAccount = accountRepository.findById(request.getDestinationAccountId()).orElse(null);

        // Step 4: Validate transfer request
        transferValidationService.validateTransfer(request, sourceAccount, destinationAccount);

        // Step 5: Create transfer request record for idempotency
        String requestHash = IdempotencyUtil.createRequestHash(
                request.getSourceAccountId().toString(),
                request.getDestinationAccountId().toString(),
                request.getAmount().toPlainString(),
                request.getCurrency()
        );

        TransferRequestEntity transferRequest = new TransferRequestEntity();
        transferRequest.setIdempotencyKey(request.getIdempotencyKey());
        transferRequest.setUser(sourceAccount.getUser());
        transferRequest.setRequestHash(requestHash);
        transferRequest.setSourceAccountId(request.getSourceAccountId());
        transferRequest.setDestinationAccountId(request.getDestinationAccountId());
        transferRequest.setAmount(request.getAmount());
        transferRequest.setCurrency(request.getCurrency());
        transferRequest.setStatus(TransferRequestEntity.Status.RECEIVED);

        // Step 6: Execute transfer (debit first, then credit)
        sourceAccount.setBalance(sourceAccount.getBalance().subtract(request.getAmount()));
        sourceAccount.setUpdatedAt(Instant.now());
        accountRepository.save(sourceAccount);

        destinationAccount.setBalance(destinationAccount.getBalance().add(request.getAmount()));
        destinationAccount.setUpdatedAt(Instant.now());
        accountRepository.save(destinationAccount);

        // Step 7: Create transaction record
        String transactionReference = UUID.randomUUID().toString();
        TransactionEntity transaction = new TransactionEntity();
        transaction.setTransactionReference(transactionReference);
        transaction.setSourceAccount(sourceAccount);
        transaction.setDestinationAccount(destinationAccount);
        transaction.setAmount(request.getAmount());
        transaction.setCurrency(request.getCurrency());
        transaction.setType(TransactionEntity.Type.TRANSFER);
        transaction.setStatus(TransactionEntity.Status.COMPLETED);
        transaction.setCreatedAt(Instant.now());
        transaction.setCompletedAt(Instant.now());

        // Step 7.1: Calculate rewards
        int rewardPoints = 0;
        BigDecimal amount = request.getAmount();
        boolean isDifferentUser = !sourceAccount.getUser().getId().equals(destinationAccount.getUser().getId());
        BigDecimal hundred = new BigDecimal("100");
        if (isDifferentUser && amount.compareTo(hundred) >= 0) {
            rewardPoints = amount.divide(hundred, 0, RoundingMode.DOWN).intValue();
        }

        if (rewardPoints > 0) {
            transaction.setRewardPoints(rewardPoints);
            com.example.moneytransfer.entity.UserEntity sender = sourceAccount.getUser();
            sender.setRewardPoints(sender.getRewardPoints() + rewardPoints);
            userRepository.save(sender);
        }

        transactionRepository.save(transaction);

        // Step 8: Mark transfer request as executed
        transferRequest.setStatus(TransferRequestEntity.Status.EXECUTED);
        transferRequest.setProcessedAt(Instant.now());
        transferRequestRepository.save(transferRequest);

        // Step 9: Audit log
        auditService.logAction(
                "TRANSACTION",
                transaction.getId(),
                "TRANSFER_COMPLETED",
                SecurityUtil.getCurrentUsername(),
                String.format("Transfer of %s %s from account %s to account %s",
                        request.getAmount(), request.getCurrency(),
                        sourceAccount.getId(), destinationAccount.getId())
        );

        if (rewardPoints > 0) {
            auditService.logAction(
                    "USER",
                    sourceAccount.getUser().getId(),
                    "REWARD_EARNED",
                    SecurityUtil.getCurrentUsername(),
                    String.format("User %s earned %d reward points for transfer of %s %s (transaction ref: %s)",
                            sourceAccount.getUser().getUsername(), rewardPoints, request.getAmount(), request.getCurrency(), transactionReference)
            );
        }

        // Step 10: Build response
        return mapToTransferResponseDto(transaction);
    }

    private TransferResponseDto mapToTransferResponseDto(TransactionEntity transaction) {
        TransferResponseDto dto = new TransferResponseDto();
        dto.setTransactionId(transaction.getId());
        dto.setSourceAccountId(transaction.getSourceAccount().getId());
        dto.setDestinationAccountId(transaction.getDestinationAccount().getId());
        dto.setAmount(transaction.getAmount());
        dto.setCurrency(transaction.getCurrency());
        dto.setStatus(transaction.getStatus().name());
        dto.setReference(transaction.getTransactionReference());
        dto.setTimestamp(transaction.getCreatedAt());
        return dto;
    }
}
