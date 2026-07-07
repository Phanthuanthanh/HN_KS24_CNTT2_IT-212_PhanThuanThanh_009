package com.banking.controllers;

import com.banking.advice.ApiResponse;
import com.banking.models.dto.CashbackPaymentRequest;
import com.banking.models.dto.CashbackPaymentResponse;
import com.banking.models.services.CashbackService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/payments")
@RequiredArgsConstructor
public class CashbackController {

    private final CashbackService cashbackService;

    @PostMapping("/cashback")
    public ResponseEntity<ApiResponse<CashbackPaymentResponse>> pay(@Valid @RequestBody CashbackPaymentRequest request) {
        CashbackPaymentResponse response = cashbackService.processPayment(request);
        return ResponseEntity.ok(ApiResponse.success(response, "Cashback payment processed successfully"));
    }
}
