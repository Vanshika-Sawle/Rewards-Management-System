package com.calculator.rewards.util;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

public class RewardUtilTest {

    @Test
    void calculatePointsForAmountLessThan50Test() {

        double rewardPoints = RewardUtil.calculatePoints(40);

        assertEquals(0, rewardPoints);
    }

    @Test
    void calculatePointsForAmountBetween50And100Test() {

        double rewardPoints = RewardUtil.calculatePoints(80);

        assertEquals(30, rewardPoints);
    }

    @Test
    void calculatePointsForAmountGreaterThan100Test() {

        double rewardPoints = RewardUtil.calculatePoints(120);

        assertEquals(90, rewardPoints);
    }

    @Test
    void calculatePointsForHighTransactionAmountTest() {

        double rewardPoints = RewardUtil.calculatePoints(250);

        assertEquals(350, rewardPoints);
    }
}