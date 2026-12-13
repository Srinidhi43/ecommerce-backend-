
package com.ecommerce.backend.controller;

import com.ecommerce.backend.dto.*;
import com.ecommerce.backend.service.CartService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/cart")
public class CartController {

        private final CartService cartService;

        public CartController(CartService cartService) {
                this.cartService = cartService;
        }

        // VIEW CART
        @GetMapping
        public ResponseEntity<CartResponse> getCart(
                        Authentication authentication) {

                return ResponseEntity.ok(
                                cartService.getCart(authentication.getName()));
        }

        // ADD PRODUCT
        @PostMapping("/items")
        public ResponseEntity<CartResponse> addToCart(
                        Authentication authentication,
                        @Valid @RequestBody CartItemRequest request) {

                CartResponse response = cartService.addToCart(
                                authentication.getName(), request);

                return ResponseEntity
                                .status(HttpStatus.CREATED)
                                .body(response);
        }

        // UPDATE QUANTITY
        @PutMapping("/items/{productId}")
        public ResponseEntity<CartResponse> updateQuantity(
                        Authentication authentication,
                        @PathVariable Long productId,
                        @Valid @RequestBody UpdateCartItemRequest request) {

                return ResponseEntity.ok(
                                cartService.updateQuantity(
                                                authentication.getName(),
                                                productId,
                                                request.getQuantity()));
        }

        // REMOVE PRODUCT
        @DeleteMapping("/items/{productId}")
        public ResponseEntity<CartResponse> removeFromCart(
                        Authentication authentication,
                        @PathVariable Long productId) {

                return ResponseEntity.ok(
                                cartService.removeFromCart(
                                                authentication.getName(), productId));
        }

        // CLEAR CART
        @DeleteMapping
        public ResponseEntity<Void> clearCart(
                        Authentication authentication) {

                cartService.clearCart(authentication.getName());

                return ResponseEntity.noContent().build();
        }
}
