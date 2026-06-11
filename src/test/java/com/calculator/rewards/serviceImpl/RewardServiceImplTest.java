package com.calculator.rewards.serviceImpl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.calculator.rewards.dto.RewardResponse;
import com.calculator.rewards.entity.Customer;
import com.calculator.rewards.entity.Transaction;
import com.calculator.rewards.exception.CustomerNotFoundException;
import com.calculator.rewards.repository.CustomerRepository;
import com.calculator.rewards.repository.TransactionRepository;
import com.calculator.rewards.service.RewardServiceImpl;

@ExtendWith(MockitoExtension.class)
class RewardServiceImplTest {

    @Mock
    private CustomerRepository customerRepository;

    @Mock
    private TransactionRepository transactionRepository;

    @InjectMocks
    private RewardServiceImpl rewardService;

    private Customer customer;

    @BeforeEach
    void setUp() {

        customer = new Customer();
        customer.setId(1L);
        customer.setName("Ankit");
    }

    @Test
    void getRewardsByCustomerTest() {

        Transaction transaction1 = new Transaction();
        transaction1.setAmount(120.0);
        transaction1.setTransactionDate(LocalDate.now().minusMonths(1));

        Transaction transaction2 = new Transaction();
        transaction2.setAmount(80.0);
        transaction2.setTransactionDate(LocalDate.now().minusMonths(2));

        Transaction transaction3 = new Transaction();
        transaction3.setAmount(200.0);
        transaction3.setTransactionDate(LocalDate.now().minusMonths(3));

        List<Transaction> transactions = List.of(
                transaction1,
                transaction2,
                transaction3
        );

        when(customerRepository.findById(1L))
                .thenReturn(Optional.of(customer));

        when(transactionRepository
                .findByCustomerIdAndTransactionDateBetween(
                        eq(1L),
                        any(),
                        any()))
                .thenReturn(transactions);

        RewardResponse response =
                rewardService.getRewardsByCustomer(1L);

        assertEquals(370, response.getTotalPoints());
        assertEquals("Ankit", response.getCustomerName());
    }

    @Test
    void getAllRewardsTest() {

        Customer customer1 = new Customer();
        customer1.setId(1L);
        customer1.setName("Ankit");

        Customer customer2 = new Customer();
        customer2.setId(2L);
        customer2.setName("Mohit");

        List<Customer> customers =
                List.of(customer1, customer2);

        Transaction customer1Transaction1 = new Transaction();
        customer1Transaction1.setAmount(120.0);
        customer1Transaction1.setTransactionDate(LocalDate.now());

        Transaction customer1Transaction2 = new Transaction();
        customer1Transaction2.setAmount(75.0);
        customer1Transaction2.setTransactionDate(LocalDate.now().minusMonths(1));

        Transaction customer2Transaction1 = new Transaction();
        customer2Transaction1.setAmount(200.0);
        customer2Transaction1.setTransactionDate(LocalDate.now().minusMonths(2));

        when(customerRepository.findAll())
                .thenReturn(customers);

        when(transactionRepository
                .findByCustomerIdAndTransactionDateBetween(
                        eq(1L),
                        any(),
                        any()))
                .thenReturn(List.of(
                        customer1Transaction1,
                        customer1Transaction2
                ));

        when(transactionRepository
                .findByCustomerIdAndTransactionDateBetween(
                        eq(2L),
                        any(),
                        any()))
                .thenReturn(List.of(
                        customer2Transaction1
                ));

        List<RewardResponse> responses =
                rewardService.getAllRewards();

        assertEquals(2, responses.size());

        assertEquals("Ankit",
                responses.get(0).getCustomerName());

        assertEquals("Mohit",
                responses.get(1).getCustomerName());
    }

    @Test
    void customerNotFoundTest() {

        when(customerRepository.findById(100L))
                .thenReturn(Optional.empty());

        assertThrows(
                CustomerNotFoundException.class,
                () -> rewardService.getRewardsByCustomer(100L)
        );
    }

    @Test
    void shouldReturnZeroPointsForTransactionLessThan50() {

        Transaction transaction = new Transaction();
        transaction.setAmount(40.0);
        transaction.setTransactionDate(LocalDate.now());

        when(customerRepository.findById(1L))
                .thenReturn(Optional.of(customer));

        when(transactionRepository
                .findByCustomerIdAndTransactionDateBetween(
                        eq(1L),
                        any(),
                        any()))
                .thenReturn(List.of(transaction));

        RewardResponse response =
                rewardService.getRewardsByCustomer(1L);

        assertEquals(0, response.getTotalPoints());
    }

    @Test
    void shouldHandleCustomerWithNoTransactions() {

        when(customerRepository.findById(1L))
                .thenReturn(Optional.of(customer));

        when(transactionRepository
                .findByCustomerIdAndTransactionDateBetween(
                        eq(1L),
                        any(),
                        any()))
                .thenReturn(List.of());

        RewardResponse response =
                rewardService.getRewardsByCustomer(1L);

        assertEquals(0, response.getTotalPoints());
    }
}