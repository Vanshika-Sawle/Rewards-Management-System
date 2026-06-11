package com.calculator.rewards.service;

import java.util.List;

import com.calculator.rewards.dto.RewardResponse;

/**
 * Service interface for reward calculation operations.
 */
public interface RewardService {

    RewardResponse getRewardsByCustomer(Long customerId);

    List<RewardResponse> getAllRewards();
}