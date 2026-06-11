package com.calculator.rewards.controller;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.calculator.rewards.dto.RewardResponse;
import com.calculator.rewards.exception.CustomerNotFoundException;
import com.calculator.rewards.service.RewardService;

@WebMvcTest(RewardController.class)

class RewardControllerTest {

    @Autowired
    private MockMvc mockMvc;
    
    @MockitoBean
    private RewardService rewardService;

    @Test
    void getAllRewardsTest() throws Exception {

    	mockMvc.perform(get("/rewards/getAllCustomers"))
                .andExpect(status().isOk());
    }

    @Test
    void getRewardsByCustomerIdTest() throws Exception {

    	RewardResponse response = new RewardResponse();
        response.setCustomerId(1L);
        response.setCustomerName("Ankit");
        response.setTotalPoints(120);

        when(rewardService.getRewardsByCustomer(1L))
                .thenReturn(response);
    	
        mockMvc.perform(get("/rewards/getRewardsByCustomer/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.customerId").value(1));
    }

    @Test
    void customerNotFoundTest() throws Exception {

    	 when(rewardService.getRewardsByCustomer(100L))
         .thenThrow(
                 new CustomerNotFoundException(100L)
         );

    	
        mockMvc.perform(get("/rewards/getRewardsByCustomer/100"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message")
                        .value("Customer not found with id: 100"));
    }
    
//    @Test
//    void internalServerErrorTest() throws Exception {
//
//        mockMvc.perform(get("/api/rewards/test"))
//                .andExpect(status().isInternalServerError());
//    }
    
    @Test
    void internalServerErrorTest() throws Exception {

        when(rewardService.getRewardsByCustomer(1L))
                .thenThrow(new RuntimeException("Something went wrong"));

        mockMvc.perform(get("/rewards/getRewardsByCustomer/1"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.message")
                        .value("Something went wrong"));
    }
    
}