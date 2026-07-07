package com.banking.models.services;

import com.banking.models.constant.CreditCardTier;
import com.banking.models.constant.SpendingCategory;

import java.math.BigDecimal;
import java.util.EnumMap;
import java.util.Map;

public final class CashbackRule {

    private static final Map<CreditCardTier, Map<SpendingCategory, BigDecimal>> RULES = new EnumMap<>(CreditCardTier.class);

    static {
        Map<SpendingCategory, BigDecimal> standardRules = new EnumMap<>(SpendingCategory.class);
        standardRules.put(SpendingCategory.GROCERY, new BigDecimal("0.01"));
        standardRules.put(SpendingCategory.DINING, new BigDecimal("0.01"));
        standardRules.put(SpendingCategory.FUEL, new BigDecimal("0.01"));
        standardRules.put(SpendingCategory.TRAVEL, new BigDecimal("0.005"));
        standardRules.put(SpendingCategory.ENTERTAINMENT, new BigDecimal("0.005"));
        standardRules.put(SpendingCategory.OTHER, BigDecimal.ZERO);

        Map<SpendingCategory, BigDecimal> platinumRules = new EnumMap<>(SpendingCategory.class);
        platinumRules.put(SpendingCategory.GROCERY, new BigDecimal("0.02"));
        platinumRules.put(SpendingCategory.DINING, new BigDecimal("0.02"));
        platinumRules.put(SpendingCategory.FUEL, new BigDecimal("0.02"));
        platinumRules.put(SpendingCategory.TRAVEL, new BigDecimal("0.01"));
        platinumRules.put(SpendingCategory.ENTERTAINMENT, new BigDecimal("0.01"));
        platinumRules.put(SpendingCategory.OTHER, new BigDecimal("0.002"));

        RULES.put(CreditCardTier.STANDARD, standardRules);
        RULES.put(CreditCardTier.PLATINUM, platinumRules);
    }

    private CashbackRule() {
    }

    public static BigDecimal resolveRate(CreditCardTier tier, SpendingCategory category) {
        Map<SpendingCategory, BigDecimal> tierRules = RULES.get(tier);
        if (tierRules == null || !tierRules.containsKey(category)) {
            return BigDecimal.ZERO;
        }
        return tierRules.get(category);
    }
}
