package com.example.moneytransfer.dto.reward;

import com.example.moneytransfer.dto.transaction.TransactionResponseDto;
import java.util.List;

public class RewardResponseDto {
    private Integer totalPoints;
    private List<TransactionResponseDto> rewardHistory;

    public RewardResponseDto() {
    }

    public RewardResponseDto(Integer totalPoints, List<TransactionResponseDto> rewardHistory) {
        this.totalPoints = totalPoints;
        this.rewardHistory = rewardHistory;
    }

    public Integer getTotalPoints() {
        return totalPoints;
    }

    public void setTotalPoints(Integer totalPoints) {
        this.totalPoints = totalPoints;
    }

    public List<TransactionResponseDto> getRewardHistory() {
        return rewardHistory;
    }

    public void setRewardHistory(List<TransactionResponseDto> rewardHistory) {
        this.rewardHistory = rewardHistory;
    }
}
