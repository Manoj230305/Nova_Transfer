package com.example.moneytransfer.controller;

import com.example.moneytransfer.dto.transaction.TransactionResponseDto;
import com.example.moneytransfer.service.TransactionService;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/transactions")
public class TransactionController {

    private final TransactionService transactionService;

    public TransactionController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    @GetMapping
    public ResponseEntity<Page<TransactionResponseDto>> getTransactions(
            @RequestParam Long accountId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Page<TransactionResponseDto> transactions = transactionService.getTransactionHistory(accountId, page, size);
        return new ResponseEntity<>(transactions, HttpStatus.OK);
    }
}
