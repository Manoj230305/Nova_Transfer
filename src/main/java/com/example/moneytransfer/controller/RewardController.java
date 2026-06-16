package com.example.moneytransfer.controller;

import com.example.moneytransfer.dto.reward.RewardResponseDto;
import com.example.moneytransfer.service.RewardService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/rewards")
public class RewardController {

    private final RewardService rewardService;

    public RewardController(RewardService rewardService) {
        this.rewardService = rewardService;
    }

    @GetMapping
    public ResponseEntity<RewardResponseDto> getRewardSummary() {
        RewardResponseDto summary = rewardService.getRewardSummaryForCurrentUser();
        return new ResponseEntity<>(summary, HttpStatus.OK);
    }
}
