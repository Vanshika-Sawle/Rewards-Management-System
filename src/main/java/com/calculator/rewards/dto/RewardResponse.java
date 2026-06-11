package com.calculator.rewards.dto;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO used for returning reward details to API clients.
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class RewardResponse {

    private Long customerId;
    private String customerName;
    private List<MonthlyReward> monthlyRewards;
    private double totalPoints;

}