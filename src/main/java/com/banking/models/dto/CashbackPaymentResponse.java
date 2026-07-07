package com.banking.models.dto;

import com.banking.models.constant.CreditCardTier;
import com.banking.models.constant.SpendingCategory;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;

@Getter
@Builder
public class CashbackPaymentResponse {
    private Long transactionId;
    private Long cardId;
    private CreditCardTier tier;
    private SpendingCategory category;
    private BigDecimal grossAmount;
    private BigDecimal cashbackAmount;
    private BigDecimal netAmountCharged;
    private BigDecimal rewardPointsEarned;
    private BigDecimal remainingBalance;
    private BigDecimal totalRewardPoints;
}
