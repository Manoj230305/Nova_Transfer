package com.example.moneytransfer.service;

import com.example.moneytransfer.dto.account.AccountResponseDto;
import com.example.moneytransfer.dto.account.BalanceResponseDto;
import com.example.moneytransfer.entity.AccountEntity;
import com.example.moneytransfer.exception.ResourceNotFoundException;
import com.example.moneytransfer.exception.UnauthorizedAccessException;
import com.example.moneytransfer.repository.AccountRepository;
import com.example.moneytransfer.util.SecurityUtil;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class AccountService {

    private final AccountRepository accountRepository;

    public AccountService(AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }

    public List<AccountResponseDto> getAccountsForCurrentUser() {
        Long currentUserId = SecurityUtil.getCurrentUserId();
        if (currentUserId == null) {
            throw new UnauthorizedAccessException("User not authenticated");
        }

        List<AccountEntity> accounts = accountRepository.findByUserId(currentUserId);
        return accounts.stream()
                .map(this::mapToAccountResponseDto)
                .collect(Collectors.toList());
    }

    public AccountResponseDto getAccountById(Long accountId) {
        AccountEntity account = accountRepository.findById(accountId)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found with id: " + accountId));

        verifyAccountOwnership(account);
        return mapToAccountResponseDto(account);
    }

    public BalanceResponseDto getAccountBalance(Long accountId) {
        AccountEntity account = accountRepository.findById(accountId)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found with id: " + accountId));

        verifyAccountOwnership(account);

        BalanceResponseDto dto = new BalanceResponseDto();
        dto.setAccountId(account.getId());
        dto.setBalance(account.getBalance());
        dto.setCurrency(account.getCurrency());
        return dto;
    }

    public AccountEntity getAccountByIdInternal(Long accountId) {
        return accountRepository.findById(accountId)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found with id: " + accountId));
    }

    private void verifyAccountOwnership(AccountEntity account) {
        Long currentUserId = SecurityUtil.getCurrentUserId();
        if (!account.getUser().getId().equals(currentUserId)) {
            throw new UnauthorizedAccessException("You do not have access to this account");
        }
    }

    private AccountResponseDto mapToAccountResponseDto(AccountEntity account) {
        AccountResponseDto dto = new AccountResponseDto();
        dto.setAccountId(account.getId());
        dto.setAccountNumber(account.getAccountNumber());
        dto.setBalance(account.getBalance());
        dto.setCurrency(account.getCurrency());
        dto.setStatus(account.getStatus().name());
        return dto;
    }
}
