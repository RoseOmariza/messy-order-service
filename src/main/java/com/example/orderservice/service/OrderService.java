package com.example.orderservice.service;

import com.example.orderservice.dto.OrderItemRequest;
import com.example.orderservice.dto.OrderRequest;
import com.example.orderservice.dto.OrderResponse;
import com.example.orderservice.dto.product.ProductResponse;
import com.example.orderservice.entity.*;
import com.example.orderservice.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final RestTemplate restTemplate;

    public OrderResponse createOrder(OrderRequest request) {

        CustomerType customerType = CustomerType.valueOf(request.getCustomerType().toUpperCase());

        double total = 0.0;
        for (OrderItemRequest itemReq : request.getItems()) {
            Long productId = itemReq.getProductId();
            int quantity = itemReq.getQuantity();

            String url = "http://localhost:8081/api/products/" + productId;
            ProductResponse product = restTemplate.getForObject(url, ProductResponse.class);

            if (product == null) throw new IllegalArgumentException("Product not found: " + productId);
            if (product.getStock() <= 0) throw new IllegalArgumentException("Product out of stock: " + productId);
            if (quantity > product.getStock()) throw new IllegalArgumentException("Not enough stock for product: " + productId);

            total += product.getPrice() * quantity;
        }

        total = total - total * customerType.getDiscountRate();

        if (total > 1000) total -= 50;

        List<OrderItem> items = request.getItems().stream()
                .map(i -> new OrderItem(i.getProductId(), i.getQuantity()))
                .toList();

        Order order = new Order(customerType, total, items);
        orderRepository.save(order);

        return new OrderResponse(order.getId(), order.getStatus().name(), order.getTotalAmount());
    }

    public String getOrderStatusMessage(Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Order not found"));

        return "Order " + orderId + ": " + getStatusMessage(order.getStatus())
                + " | Total: $" + order.getTotalAmount();
    }

    public String updateStatus(Long orderId, String statusStr) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Order not found"));

        try {
            OrderStatus newStatus = OrderStatus.valueOf(statusStr.toUpperCase());
            order.setStatus(newStatus);
            orderRepository.save(order);
        } catch (IllegalArgumentException e) {
            return "Invalid status: " + statusStr;
        }
        return "Status updated to " + statusStr.toUpperCase();
    }

    private String getStatusMessage(OrderStatus status) {
        return switch (status) {
            case PENDING -> "Your order is being processed";
            case CONFIRMED -> "Your order is confirmed";
            case SHIPPED -> "Your order is on the way";
            case DELIVERED -> "Your order has been delivered";
            case CANCELLED -> "Your order was cancelled";
        };
    }
}
