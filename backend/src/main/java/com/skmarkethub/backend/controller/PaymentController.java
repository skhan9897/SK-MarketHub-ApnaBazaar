package com.skmarkethub.backend.controller;

import com.skmarkethub.backend.entity.Order;
import com.skmarkethub.backend.repository.OrderRepository;
import com.skmarkethub.backend.service.RazorpayService;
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
    private final RazorpayService razorpayService;

    public PaymentController(OrderRepository orderRepository, RazorpayService razorpayService) {
        this.orderRepository = orderRepository;
        this.razorpayService = razorpayService;
    }

    public record SandboxPaymentRequest(
            @NotNull Long orderId,
            @NotBlank String paymentMethod,
            BigDecimal amount
    ) {}

    public record RazorpayCreateOrderRequest(
            @NotNull Long orderId,
            BigDecimal amount
    ) {}

    public record RazorpayVerifyRequest(
            @NotNull Long orderId,
            @NotBlank String razorpayOrderId,
            @NotBlank String razorpayPaymentId,
            @NotBlank String razorpaySignature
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

    @PostMapping("/razorpay/create-order")
    public ResponseEntity<Map<String, Object>> createRazorpayOrder(@Valid @RequestBody RazorpayCreateOrderRequest request) {
        Order order = orderRepository.findById(request.orderId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found"));

        BigDecimal amt = request.amount() != null ? request.amount() : order.getTotalAmount();
        Map<String, Object> razorpayOrder = razorpayService.createRazorpayOrder(order.getId(), amt);
        return ResponseEntity.ok(razorpayOrder);
    }

    @PostMapping("/razorpay/verify-payment")
    @Transactional
    public ResponseEntity<Map<String, Object>> verifyRazorpayPayment(@Valid @RequestBody RazorpayVerifyRequest request) {
        Order order = orderRepository.findById(request.orderId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found"));

        boolean isValid = razorpayService.verifyPaymentSignature(
                request.razorpayOrderId(),
                request.razorpayPaymentId(),
                request.razorpaySignature()
        );

        if (!isValid) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid Razorpay payment signature verification.");
        }

        order.setPaymentStatus("SUCCESS");
        order.setOrderStatus("CONFIRMED");
        orderRepository.save(order);

        return ResponseEntity.ok(Map.of(
                "paymentId", request.razorpayPaymentId(),
                "razorpayOrderId", request.razorpayOrderId(),
                "orderId", order.getId(),
                "orderNumber", order.getOrderNumber(),
                "paymentStatus", "SUCCESS",
                "message", "Razorpay Payment Verified & Order Confirmed!"
        ));
    }
}
