package ru.yandex.practicum.order.controller;

import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import ru.yandex.practicum.order.dto.CreateOrderRequest;
import ru.yandex.practicum.order.dto.OrderDto;
import ru.yandex.practicum.order.service.OrderService;

import java.util.Collection;

@RestController
@RequestMapping("/api/orders")
@Slf4j
public class OrderControllerImpl implements OrderController{
    private final OrderService orderService;

    @Autowired
    public OrderControllerImpl(OrderService orderService) {
        this.orderService = orderService;
    }

    @Override
    @GetMapping
    public Collection<OrderDto> getOrders() {
        return orderService.getOrders();
    }

    @Override
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OrderDto createOrder(@Valid @RequestBody CreateOrderRequest request) {
        return orderService.createOrder(request);
    }

    @Override
    @GetMapping("/{id}")
    public OrderDto getOrderById(@Valid @PathVariable Long id) {
        return orderService.getOrderById(id);
    }

    @Override
    @GetMapping("/by-email")
    public Collection<OrderDto> getOrdersByEmail(@Valid @RequestParam String email) {
        return orderService.getOrdersByEmail(email);
    }
}
