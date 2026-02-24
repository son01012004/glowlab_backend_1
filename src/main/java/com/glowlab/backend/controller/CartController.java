package com.glowlab.backend.controller;

import com.glowlab.backend.dto.request.AddToCartRequest;
import com.glowlab.backend.dto.request.CheckoutRequest;
import com.glowlab.backend.dto.request.UpdateCartRequest;
import com.glowlab.backend.service.CartService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/cart")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;

    @GetMapping
    public ResponseEntity<?> getMyCart() {
        return ResponseEntity.ok(cartService.getMyCart());
    }

    @PostMapping("/add")
    public ResponseEntity<?> addToCart(@Valid @RequestBody AddToCartRequest request) {
        return ResponseEntity.ok(cartService.addToCart(request));
    }

    @PostMapping("/checkout")
    public ResponseEntity<?> checkout(@Valid @RequestBody CheckoutRequest request) {
        return ResponseEntity.ok(cartService.checkout(request));
    }

    @DeleteMapping("/remove/{productId}")
    public ResponseEntity<?> removeFromCart(@PathVariable UUID productId) {
        return ResponseEntity.ok(cartService.removeFromCart(productId));
    }

    @PutMapping("/update")
    public ResponseEntity<?> updateCartItemQuantity(@RequestBody UpdateCartRequest request) {
        return ResponseEntity.ok(cartService.updateCartItemQuantity(request));
    }
}