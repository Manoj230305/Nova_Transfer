package com.example.moneytransfer.controller;

import com.example.moneytransfer.dto.account.AccountResponseDto;
import com.example.moneytransfer.dto.account.BalanceResponseDto;
import com.example.moneytransfer.service.AccountService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/accounts")
public class AccountController {

    private final AccountService accountService;

    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    @GetMapping
    public ResponseEntity<List<AccountResponseDto>> getAccounts() {
        List<AccountResponseDto> accounts = accountService.getAccountsForCurrentUser();
        return new ResponseEntity<>(accounts, HttpStatus.OK);
    }

    @GetMapping("/{accountId}")
    public ResponseEntity<AccountResponseDto> getAccount(@PathVariable Long accountId) {
        AccountResponseDto account = accountService.getAccountById(accountId);
        return new ResponseEntity<>(account, HttpStatus.OK);
    }

    @GetMapping("/{accountId}/balance")
    public ResponseEntity<BalanceResponseDto> getBalance(@PathVariable Long accountId) {
        BalanceResponseDto balance = accountService.getAccountBalance(accountId);
        return new ResponseEntity<>(balance, HttpStatus.OK);
    }
}
