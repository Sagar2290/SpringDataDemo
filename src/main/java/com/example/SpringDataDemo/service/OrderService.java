package com.example.SpringDataDemo.service;

import com.example.SpringDataDemo.dto.CreateOrderDto;
import com.example.SpringDataDemo.dto.OrderDto;
import com.example.SpringDataDemo.dto.UserDto;
import com.example.SpringDataDemo.entities.Order;
import com.example.SpringDataDemo.entities.Product;
import com.example.SpringDataDemo.entities.User;
import com.example.SpringDataDemo.exception.OrderNotFoundException;
import com.example.SpringDataDemo.exception.ProductNotFoundException;
import com.example.SpringDataDemo.exception.UserNotFoundException;
import com.example.SpringDataDemo.repository.OrderRepository;
import com.example.SpringDataDemo.repository.ProductRepository;
import com.example.SpringDataDemo.repository.UserRepository;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

@Service
@AllArgsConstructor
public class OrderService {
    private final OrderRepository orderRepository;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;

    private User getLoggedInUser() {
        String email = Objects.requireNonNull(SecurityContextHolder.getContext().getAuthentication()).getName();

        return userRepository.findByEmail(email).orElseThrow(() -> new UserNotFoundException("User not found"));
    }

    @Transactional
    public OrderDto createOrder(CreateOrderDto createOrderDto) {

        User user = getLoggedInUser();

        Product product = productRepository.findById(createOrderDto.getProductId())
                .orElseThrow(() -> new ProductNotFoundException("Product not found"));

        Order order = new Order();
        order.setUser(user);
        order.setProduct(product);
        order.setPriceAtPurchase(product.getPrice());

        Order savedOrder = orderRepository.save(order);

        return map(savedOrder);
    }

    public List<OrderDto> getMyOrders() {

        Long userId = getLoggedInUser().getId();

        return orderRepository.findByUserId(userId).stream().map(this::map).toList();
    }

    public OrderDto getMyOrder(Long id) {
        Long userId = getLoggedInUser().getId();
        System.out.println(userId + "in get my order with id" + id);
        Order order = orderRepository.findById(id).orElseThrow(() -> new OrderNotFoundException("Order not found"));

        if (!order.getUser().getId().equals(userId)) {
            throw new RuntimeException("Access Denied");
        }

        return map(order);
    }

    public List<OrderDto> getAllOrders() {
        return orderRepository.findAll().stream().map(this::map).toList();
    }

    public List<OrderDto> getOrdersByUser(Long userId) {
        return orderRepository.findByUserId(userId).stream().map(this::map).toList();
    }

    public void deleteOrder(Long id) {
        orderRepository.deleteById(id);
    }


    private OrderDto map(Order order) {
        User u = order.getUser();
        return new OrderDto(
                order.getId(),
                order.getProduct().getName(),
                order.getPriceAtPurchase(),
                new UserDto(u.getId(), u.getName(), u.getEmail())
        );
    }


}
