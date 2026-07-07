package com.banking.controllers;

import com.banking.advice.ApiResponse;
import com.banking.models.entities.CreditCard;
import com.banking.models.repositories.CreditCardRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/credit-cards")
@RequiredArgsConstructor
public class CreditCardController {

    private final CreditCardRepository creditCardRepository;

    @GetMapping
    public ResponseEntity<ApiResponse<List<CreditCard>>> getAll() {
        return ResponseEntity.ok(ApiResponse.success(creditCardRepository.findAll(), "Fetched all credit cards successfully"));
    }
}
