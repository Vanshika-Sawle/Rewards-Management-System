package com.calculator.rewards.service;

import java.time.LocalDate;
import java.time.Month;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.calculator.rewards.dto.MonthlyReward;
import com.calculator.rewards.dto.RewardResponse;
import com.calculator.rewards.entity.Customer;
import com.calculator.rewards.entity.Transaction;
import com.calculator.rewards.exception.CustomerNotFoundException;
import com.calculator.rewards.repository.CustomerRepository;
import com.calculator.rewards.repository.TransactionRepository;
import com.calculator.rewards.util.RewardUtil;

/**
 * Service implementation for calculating customer reward points.
 */
@Service
public class RewardServiceImpl implements RewardService {

	@Value("${rewards.lookback.months}")
	private int lookbackMonths;
	
    private final TransactionRepository transactionRepository;
    private final CustomerRepository customerRepository;

    public RewardServiceImpl(TransactionRepository transactionRepository,
                             CustomerRepository customerRepository) {
        this.transactionRepository = transactionRepository;
        this.customerRepository = customerRepository;
    }

    /**
     * Calculates reward points for a specific customer.
     *
     * @param customerId customer id
     * @return reward response
     */
    @Override
    public RewardResponse getRewardsByCustomer(Long customerId) {

    	Customer customer = customerRepository.findById(customerId)
    	        .orElseThrow(() ->
    	                new CustomerNotFoundException(customerId));

        LocalDate endDate = LocalDate.now();
        LocalDate startDate = endDate.minusMonths(lookbackMonths);

        List<Transaction> transactions =
                transactionRepository.findByCustomerIdAndTransactionDateBetween(
                        customerId,
                        startDate,
                        endDate
                );

        return buildRewardResponse(customer, transactions);
    }

    /**
     * Calculates reward points for all customers.
     *
     * @return list of reward responses
     */
    @Override
    public List<RewardResponse> getAllRewards() {

        LocalDate endDate = LocalDate.now();
        LocalDate startDate = endDate.minusMonths(lookbackMonths);

        List<Customer> customers = customerRepository.findAll();

        return customers.stream()
                .map(customer -> {
                    List<Transaction> transactions =
                            transactionRepository.findByCustomerIdAndTransactionDateBetween(
                                    customer.getId(),
                                    startDate,
                                    endDate
                            );

                    return buildRewardResponse(customer, transactions);
                })
                .collect(Collectors.toList());
    }

    private RewardResponse buildRewardResponse(Customer customer,
                                               List<Transaction> transactions) {

        Map<Month, Double> monthlyPoints = new LinkedHashMap<>();

        for (Transaction transaction : transactions) {

            double points =
                    RewardUtil.calculatePoints(transaction.getAmount());

            Month month = transaction.getTransactionDate().getMonth();

            monthlyPoints.put(
                    month,
                    monthlyPoints.getOrDefault(month,  0.0D) + points
            );
        }

        List<MonthlyReward> rewards =
                monthlyPoints.entrySet()
                        .stream()
                        .map(entry -> new MonthlyReward(
                                entry.getKey().toString(),
                                entry.getValue()
                        ))
                        .collect(Collectors.toList());

        double total =
                monthlyPoints.values()
                        .stream()
                        .mapToDouble(Double::intValue)
                        .sum();

        return new RewardResponse(
                customer.getId(),
                customer.getName(),
                rewards,
                total
        );
    }
}