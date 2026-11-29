package com.skmarkethub.backend.controller;

import com.skmarkethub.backend.entity.Order;
import com.skmarkethub.backend.repository.OrderRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.Map;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private final OrderRepository orderRepository;

    public PaymentController(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    public record SandboxPaymentRequest(
            @NotNull Long orderId,
            @NotBlank String paymentMethod,
            BigDecimal amount
    ) {}

    @PostMapping("/sandbox")
    @Transactional
    public ResponseEntity<Map<String, Object>> processSandboxPayment(@Valid @RequestBody SandboxPaymentRequest request) {
        Order order = orderRepository.findById(request.orderId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found"));

        String reference = "PAY-" + System.currentTimeMillis();
        order.setPaymentStatus("SUCCESS");
        order.setOrderStatus("CONFIRMED");
        orderRepository.save(order);

        return ResponseEntity.ok(Map.of(
                "paymentId", reference,
                "orderId", order.getId(),
                "orderNumber", order.getOrderNumber(),
                "paymentStatus", "SUCCESS",
                "paymentMethod", request.paymentMethod(),
                "amount", order.getTotalAmount(),
                "message", "Payment processed successfully via SK BazaarHub Sandbox Gateway."
        ));
    }
}
