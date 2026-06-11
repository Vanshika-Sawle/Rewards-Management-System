package com.calculator.rewards.controller;



import com.calculator.rewards.dto.RewardResponse;
import com.calculator.rewards.service.RewardService;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST controller for reward related APIs.
 */
@RestController
@RequestMapping("/rewards")
public class RewardController {

    private final RewardService rewardService;

    public RewardController(RewardService rewardService) {
        this.rewardService = rewardService;
    }

    /**
     * Returns reward details for a specific customer.
     *
     * @param customerId customer id
     * @return reward response
     */
    @GetMapping("/getRewardsByCustomer/{customerId}")
    public RewardResponse getRewardsByCustomer(
            @PathVariable Long customerId) {

        return rewardService.getRewardsByCustomer(customerId);
    }

    /**
     * Returns rewards for all customers.
     *
     * @return list of customer rewards
     */
    @GetMapping("/getAllCustomers")
    public List<RewardResponse> getAllRewards() {
        return rewardService.getAllRewards();
    }
}