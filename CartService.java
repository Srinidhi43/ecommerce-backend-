
package com.ecommerce.backend.service;

import com.ecommerce.backend.dto.*;
import com.ecommerce.backend.entity.*;
import com.ecommerce.backend.repository.*;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
public class CartService {

        private final CartRepository cartRepository;
        private final CartItemRepository cartItemRepository;
        private final UserRepository userRepository;
        private final ProductRepository productRepository;

        public CartService(
                        CartRepository cartRepository,
                        CartItemRepository cartItemRepository,
                        UserRepository userRepository,
                        ProductRepository productRepository) {

                this.cartRepository = cartRepository;
                this.cartItemRepository = cartItemRepository;
                this.userRepository = userRepository;
                this.productRepository = productRepository;
        }

        // FIND EXISTING CART OR CREATE A NEW ONE
        private Cart getOrCreateCart(String email) {

                return cartRepository.findByUserEmail(email)
                                .orElseGet(() -> {

                                        User user = userRepository.findByEmail(email);

                                        if (user == null) {
                                                throw new ResponseStatusException(
                                                                HttpStatus.NOT_FOUND,
                                                                "User not found");
                                        }

                                        Cart cart = new Cart();
                                        cart.setUser(user);

                                        return cartRepository.save(cart);
                                });
        }

        // VIEW CART
        @Transactional
        public CartResponse getCart(String email) {

                Cart cart = getOrCreateCart(email);

                return convertToResponse(cart);
        }

        // ADD PRODUCT TO CART
        @Transactional
        public CartResponse addToCart(
                        String email, CartItemRequest request) {

                Cart cart = getOrCreateCart(email);

                Product product = productRepository
                                .findById(request.getProductId())
                                .orElseThrow(() -> new ResponseStatusException(
                                                HttpStatus.NOT_FOUND,
                                                "Product not found"));

                CartItem existingItem = cart.getItems()
                                .stream()
                                .filter(item -> item.getProduct().getId()
                                                .equals(product.getId()))
                                .findFirst()
                                .orElse(null);

                int newQuantity = request.getQuantity();

                if (existingItem != null) {
                        newQuantity += existingItem.getQuantity();
                }

                if (newQuantity > product.getStock()) {
                        throw new ResponseStatusException(
                                        HttpStatus.BAD_REQUEST,
                                        "Requested quantity exceeds available stock");
                }

                if (existingItem != null) {

                        existingItem.setQuantity(newQuantity);

                } else {

                        CartItem newItem = new CartItem();
                        newItem.setCart(cart);
                        newItem.setProduct(product);
                        newItem.setQuantity(newQuantity);

                        cart.getItems().add(newItem);
                }

                cartRepository.save(cart);

                return convertToResponse(cart);
        }

        // UPDATE PRODUCT QUANTITY
        @Transactional
        public CartResponse updateQuantity(
                        String email, Long productId, int quantity) {

                Cart cart = cartRepository.findByUserEmail(email)
                                .orElseThrow(() -> new ResponseStatusException(
                                                HttpStatus.NOT_FOUND,
                                                "Cart not found"));

                CartItem item = cart.getItems()
                                .stream()
                                .filter(cartItem -> cartItem.getProduct().getId()
                                                .equals(productId))
                                .findFirst()
                                .orElseThrow(() -> new ResponseStatusException(
                                                HttpStatus.NOT_FOUND,
                                                "Product not found in cart"));

                if (quantity > item.getProduct().getStock()) {
                        throw new ResponseStatusException(
                                        HttpStatus.BAD_REQUEST,
                                        "Requested quantity exceeds available stock");
                }

                item.setQuantity(quantity);

                cartRepository.save(cart);

                return convertToResponse(cart);
        }

        // REMOVE ONE PRODUCT
        @Transactional
        public CartResponse removeFromCart(
                        String email, Long productId) {

                Cart cart = cartRepository.findByUserEmail(email)
                                .orElseThrow(() -> new ResponseStatusException(
                                                HttpStatus.NOT_FOUND,
                                                "Cart not found"));

                CartItem item = cart.getItems()
                                .stream()
                                .filter(cartItem -> cartItem.getProduct().getId()
                                                .equals(productId))
                                .findFirst()
                                .orElseThrow(() -> new ResponseStatusException(
                                                HttpStatus.NOT_FOUND,
                                                "Product not found in cart"));

                cart.getItems().remove(item);

                cartRepository.save(cart);

                return convertToResponse(cart);
        }

        // CLEAR ENTIRE CART
        @Transactional
        public void clearCart(String email) {

                Cart cart = cartRepository.findByUserEmail(email)
                                .orElseThrow(() -> new ResponseStatusException(
                                                HttpStatus.NOT_FOUND,
                                                "Cart not found"));

                cart.getItems().clear();

                cartRepository.save(cart);
        }

        // CONVERT ENTITY INTO RESPONSE DTO

        private CartResponse convertToResponse(Cart cart) {

                List<CartItemResponse> items = new ArrayList<>();

                BigDecimal total = BigDecimal.ZERO;

                for (CartItem item : cart.getItems()) {

                        Product product = item.getProduct();

                        BigDecimal price = product.getPrice();

                        BigDecimal subtotal = price.multiply(
                                        BigDecimal.valueOf(item.getQuantity()));

                        total = total.add(subtotal);

                        items.add(new CartItemResponse(
                                        product.getId(),
                                        product.getName(),
                                        price,
                                        item.getQuantity(),
                                        subtotal));
                }

                return new CartResponse(
                                cart.getId(),
                                items,
                                total);
        }

}
