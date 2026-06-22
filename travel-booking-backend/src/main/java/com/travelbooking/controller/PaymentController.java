package com.travelbooking.controller;

import com.travelbooking.dto.PaymentFailureRequest;
import com.travelbooking.dto.PaymentStatusResponse;
import com.travelbooking.dto.PaymentVerifyRequest;
import com.travelbooking.service.PaymentService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @GetMapping("/status/{type}/{id}")
    public ResponseEntity<PaymentStatusResponse> getPaymentStatus(
            @PathVariable String type,
            @PathVariable Long id) {
        return ResponseEntity.ok(paymentService.getPaymentStatus(type, id));
    }

    @PostMapping("/verify")
    public ResponseEntity<PaymentStatusResponse> verifyPayment(
            @Valid @RequestBody PaymentVerifyRequest request) {
        return ResponseEntity.ok(paymentService.verifyPayment(request));
    }

    @PostMapping("/failure")
    public ResponseEntity<PaymentStatusResponse> handlePaymentFailure(
            @Valid @RequestBody PaymentFailureRequest request) {
        return ResponseEntity.ok(paymentService.handlePaymentFailure(request));
    }
}
