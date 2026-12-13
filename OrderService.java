
package com.ecommerce.backend.service;

import com.ecommerce.backend.dto.*;
import com.ecommerce.backend.entity.*;
import com.ecommerce.backend.repository.*;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class OrderService {

        private final OrderRepository orderRepository;
        private final CartRepository cartRepository;
        private final ProductRepository productRepository;

        public OrderService(
                        OrderRepository orderRepository,
                        CartRepository cartRepository,
                        ProductRepository productRepository) {

                this.orderRepository = orderRepository;
                this.cartRepository = cartRepository;
                this.productRepository = productRepository;
        }

        // PLACE ORDER
        @Transactional
        public OrderResponse placeOrder(String email) {

                Cart cart = cartRepository.findByUserEmail(email)
                                .orElseThrow(() -> new ResponseStatusException(
                                                HttpStatus.NOT_FOUND, "Cart not found"));

                if (cart.getItems().isEmpty()) {
                        throw new ResponseStatusException(
                                        HttpStatus.BAD_REQUEST, "Cart is empty");
                }

                Order order = new Order();

                order.setUser(cart.getUser());
                order.setOrderDate(LocalDateTime.now());
                order.setStatus("PLACED");

                BigDecimal totalAmount = BigDecimal.ZERO;

                for (CartItem cartItem : cart.getItems()) {

                        Product product = productRepository.findByIdForUpdate(
                                        cartItem.getProduct().getId())
                                        .orElseThrow(() -> new ResponseStatusException(
                                                        HttpStatus.NOT_FOUND, "Product not found"));

                        int quantity = cartItem.getQuantity();

                        if (product.getStock() < quantity) {
                                throw new ResponseStatusException(
                                                HttpStatus.BAD_REQUEST,
                                                "Insufficient stock for " + product.getName());
                        }

                        BigDecimal price = product.getPrice();

                        BigDecimal subtotal = price.multiply(
                                        BigDecimal.valueOf(quantity));

                        OrderItem orderItem = new OrderItem();

                        orderItem.setOrder(order);
                        orderItem.setProduct(product);
                        orderItem.setQuantity(quantity);
                        orderItem.setPriceAtPurchase(price);

                        order.getItems().add(orderItem);

                        totalAmount = totalAmount.add(subtotal);

                        product.setStock(product.getStock() - quantity);
                }

                order.setTotalAmount(totalAmount);

                Order savedOrder = orderRepository.save(order);

                cart.getItems().clear();
                cartRepository.save(cart);

                return convertToResponse(savedOrder);
        }

        // VIEW MY ORDERS
        @Transactional(readOnly = true)
        public List<OrderResponse> getMyOrders(String email) {

                return orderRepository
                                .findByUserEmailOrderByOrderDateDesc(email)
                                .stream()
                                .map(this::convertToResponse)
                                .toList();
        }

        // VIEW ONE ORDER
        @Transactional(readOnly = true)
        public OrderResponse getOrderById(Long orderId, String email) {

                Order order = orderRepository
                                .findByIdAndUserEmail(orderId, email)
                                .orElseThrow(() -> new ResponseStatusException(
                                                HttpStatus.NOT_FOUND, "Order not found"));

                return convertToResponse(order);
        }

        // CONVERT ENTITY TO DTO
        private OrderResponse convertToResponse(Order order) {

                List<OrderItemResponse> items = order.getItems()
                                .stream()
                                .map(item -> {

                                        BigDecimal price = item.getPriceAtPurchase();

                                        BigDecimal subtotal = price.multiply(
                                                        BigDecimal.valueOf(item.getQuantity()));

                                        return new OrderItemResponse(
                                                        item.getProduct().getId(),
                                                        item.getProduct().getName(),
                                                        item.getQuantity(),
                                                        price,
                                                        subtotal);
                                })
                                .toList();

                return new OrderResponse(
                                order.getId(),
                                order.getOrderDate(),
                                order.getTotalAmount(),
                                order.getStatus(),
                                items);
        }

        // UPDATE ORDER STATUS
        @Transactional
        public OrderResponse updateOrderStatus(Long orderId, String status) {

                Order order = orderRepository.findById(orderId)
                                .orElseThrow(() -> new ResponseStatusException(
                                                HttpStatus.NOT_FOUND, "Order not found"));

                if (status == null || status.isBlank()) {
                        throw new ResponseStatusException(
                                        HttpStatus.BAD_REQUEST, "Order status is required");
                }

                String newStatus = status.trim().toUpperCase();

                String currentStatus = order.getStatus();

                boolean validTransition = switch (currentStatus) {
                        case "PLACED" ->
                                newStatus.equals("CONFIRMED") ||
                                                newStatus.equals("CANCELLED");

                        case "CONFIRMED" ->
                                newStatus.equals("SHIPPED") ||
                                                newStatus.equals("CANCELLED");

                        case "SHIPPED" ->
                                newStatus.equals("DELIVERED");

                        default -> false;
                };

                if (!validTransition) {
                        throw new ResponseStatusException(
                                        HttpStatus.BAD_REQUEST,
                                        "Invalid order status transition: "
                                                        + currentStatus + " to " + newStatus);
                }

                if (newStatus.equals("CANCELLED")) {

                        for (OrderItem item : order.getItems()) {

                                Product product = item.getProduct();

                                product.setStock(
                                                product.getStock() + item.getQuantity());

                                productRepository.save(product);
                        }
                }

                order.setStatus(newStatus);

                Order updatedOrder = orderRepository.save(order);

                return convertToResponse(updatedOrder);
        }

        // ADMIN: VIEW ALL ORDERS
        @Transactional(readOnly = true)
        public List<OrderResponse> getAllOrders() {

                return orderRepository.findAll()
                                .stream()
                                .map(this::convertToResponse)
                                .toList();
        }
}
