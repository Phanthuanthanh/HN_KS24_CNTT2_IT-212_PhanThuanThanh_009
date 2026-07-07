package com.banking.config;

import com.banking.models.constant.CardStatus;
import com.banking.models.constant.CreditCardTier;
import com.banking.models.constant.CustomerStatus;
import com.banking.models.entities.CreditCard;
import com.banking.models.entities.Customer;
import com.banking.models.repositories.CreditCardRepository;
import com.banking.models.repositories.CustomerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final CustomerRepository customerRepository;
    private final CreditCardRepository creditCardRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        if (customerRepository.count() > 0 || creditCardRepository.count() > 0) {
            return;
        }

        Customer customer = Customer.builder()
                .fullName("Test Customer")
                .email("a@example.com")
                .password(passwordEncoder.encode("123456"))
                .phoneNumber("0900000001")
                .identityNumber("012345678901")
                .address("Ho Chi Minh City")
                .status(CustomerStatus.ACTIVE)
                .role("CUSTOMER")
                .build();
        customer = customerRepository.save(customer);

        creditCardRepository.save(CreditCard.builder()
                .cardNumber("4111111111111111")
                .tier(CreditCardTier.STANDARD)
                .status(CardStatus.ACTIVE)
                .availableBalance(new BigDecimal("100000000"))
                .rewardPoints(BigDecimal.ZERO)
                .customer(customer)
                .build());

        creditCardRepository.save(CreditCard.builder()
                .cardNumber("5222222222222222")
                .tier(CreditCardTier.PLATINUM)
                .status(CardStatus.ACTIVE)
                .availableBalance(new BigDecimal("200000000"))
                .rewardPoints(BigDecimal.ZERO)
                .customer(customer)
                .build());
    }
}
