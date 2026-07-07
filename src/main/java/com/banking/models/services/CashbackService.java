package com.banking.models.services;

import com.banking.exceptions.BusinessException;
import com.banking.models.constant.CardStatus;
import com.banking.models.constant.SpendingCategory;
import com.banking.models.dto.CashbackPaymentRequest;
import com.banking.models.dto.CashbackPaymentResponse;
import com.banking.models.entities.CreditCard;
import com.banking.models.entities.Transaction;
import com.banking.models.repositories.CreditCardRepository;
import com.banking.models.repositories.TransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
@RequiredArgsConstructor
public class CashbackService {

    private final CreditCardRepository creditCardRepository;
    private final TransactionRepository transactionRepository;

    @Transactional
    public CashbackPaymentResponse processPayment(CashbackPaymentRequest request) {
        CreditCard card = creditCardRepository.findById(request.getCardId())
                .orElseThrow(() -> new BusinessException(404, "Credit card not found"));

        if (card.getStatus() != CardStatus.ACTIVE) {
            throw new BusinessException(422, "Credit card is inactive");
        }

        SpendingCategory category;
        try {
            category = SpendingCategory.valueOf(request.getCategory().trim().toUpperCase());
        } catch (Exception ex) {
            throw new BusinessException(422, "Invalid spending category");
        }

        BigDecimal amount = request.getAmount().setScale(4, RoundingMode.HALF_UP);
        BigDecimal cashbackRate = CashbackRule.resolveRate(card.getTier(), category);
        BigDecimal cashbackAmount = amount.multiply(cashbackRate).setScale(4, RoundingMode.HALF_UP);
        BigDecimal netAmount = amount.subtract(cashbackAmount).max(BigDecimal.ZERO).setScale(4, RoundingMode.HALF_UP);

        if (card.getAvailableBalance().compareTo(netAmount) < 0) {
            throw new BusinessException(422, "Insufficient available balance");
        }

        BigDecimal rewardPointsEarned = cashbackAmount.setScale(2, RoundingMode.HALF_UP);

        card.setAvailableBalance(card.getAvailableBalance().subtract(netAmount).setScale(4, RoundingMode.HALF_UP));
        card.setRewardPoints(card.getRewardPoints().add(rewardPointsEarned).setScale(2, RoundingMode.HALF_UP));
        creditCardRepository.save(card);

        Transaction transaction = Transaction.builder()
                .creditCard(card)
                .category(category)
                .grossAmount(amount)
                .cashbackAmount(cashbackAmount)
                .netAmount(netAmount)
                .rewardPointsEarned(rewardPointsEarned)
                .build();
        transaction = transactionRepository.save(transaction);

        return CashbackPaymentResponse.builder()
                .transactionId(transaction.getId())
                .cardId(card.getId())
                .tier(card.getTier())
                .category(category)
                .grossAmount(amount)
                .cashbackAmount(cashbackAmount)
                .netAmountCharged(netAmount)
                .rewardPointsEarned(rewardPointsEarned)
                .remainingBalance(card.getAvailableBalance())
                .totalRewardPoints(card.getRewardPoints())
                .build();
    }

}
