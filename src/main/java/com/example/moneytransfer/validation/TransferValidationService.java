package com.example.moneytransfer.validation;

import com.example.moneytransfer.dto.transfer.TransferRequestDto;
import com.example.moneytransfer.entity.AccountEntity;
import com.example.moneytransfer.exception.InvalidRequestException;
import com.example.moneytransfer.exception.InsufficientBalanceException;
import com.example.moneytransfer.exception.UnauthorizedAccessException;
import com.example.moneytransfer.repository.AccountRepository;
import com.example.moneytransfer.util.SecurityUtil;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
public class TransferValidationService {

    private final AccountRepository accountRepository;

    public TransferValidationService(AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }

    public void validateTransfer(TransferRequestDto request, AccountEntity sourceAccount, AccountEntity destinationAccount) {
        // Source and destination must differ
        if (request.getSourceAccountId().equals(request.getDestinationAccountId())) {
            throw new InvalidRequestException("Source and destination accounts cannot be the same");
        }

        // Both accounts must exist
        if (sourceAccount == null || destinationAccount == null) {
            throw new InvalidRequestException("Source or destination account does not exist");
        }

        // Both accounts must be ACTIVE
        if (sourceAccount.getStatus() != AccountEntity.Status.ACTIVE) {
            throw new InvalidRequestException("Source account is not active");
        }
        if (destinationAccount.getStatus() != AccountEntity.Status.ACTIVE) {
            throw new InvalidRequestException("Destination account is not active");
        }

        // Amount must be greater than zero
        if (request.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidRequestException("Transfer amount must be greater than zero");
        }

        // User must own source account
        Long currentUserId = SecurityUtil.getCurrentUserId();
        if (!sourceAccount.getUser().getId().equals(currentUserId)) {
            throw new UnauthorizedAccessException("You do not have access to the source account");
        }

        // Sufficient balance
        if (sourceAccount.getBalance().compareTo(request.getAmount()) < 0) {
            throw new InsufficientBalanceException("Insufficient balance in source account");
        }
    }
}
