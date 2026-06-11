package com.calculator.rewards.integration;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import com.calculator.rewards.entity.Customer;
import com.calculator.rewards.entity.Transaction;
import com.calculator.rewards.repository.CustomerRepository;
import com.calculator.rewards.repository.TransactionRepository;

@SpringBootTest
@AutoConfigureMockMvc
class RewardIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private TransactionRepository transactionRepository;

    @BeforeEach
    void setUp() {

        transactionRepository.deleteAll();
        customerRepository.deleteAll();

        Customer customer = new Customer();
        customer.setName("Ankit");

        customer = customerRepository.save(customer);

        Transaction transaction1 = new Transaction();
        transaction1.setAmount(120.0);
        transaction1.setTransactionDate(LocalDate.now());

        transaction1.setCustomer(customer);

        Transaction transaction2 = new Transaction();
        transaction2.setAmount(80.0);
        transaction2.setTransactionDate(
                LocalDate.now().minusMonths(1));

        transaction2.setCustomer(customer);

        transactionRepository.save(transaction1);
        transactionRepository.save(transaction2);
    }

    @Test
    void getRewardsByCustomerTest() throws Exception {

        mockMvc.perform(get("/rewards/getRewardsByCustomer/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.customerName")
                        .value("Ankit"))
                .andExpect(jsonPath("$.totalPoints")
                        .value(120));
    }

    @Test
    void getAllRewardsTest() throws Exception {

        mockMvc.perform(get("/rewards/getAllCustomers"))
                .andExpect(status().isOk());
    }

    @Test
    void customerNotFoundTest() throws Exception {

        mockMvc.perform(get("/rewards/getRewardsByCustomer/100"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message")
                        .value("Customer not found with id: 100"));
    }
}