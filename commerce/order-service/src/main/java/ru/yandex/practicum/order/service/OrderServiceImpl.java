package ru.yandex.practicum.order.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.yandex.practicum.order.dto.CreateOrderRequest;
import ru.yandex.practicum.order.dto.OrderDto;
import ru.yandex.practicum.order.entity.Order;
import ru.yandex.practicum.order.exception.NotFoundException;
import ru.yandex.practicum.order.mapping.OrderMap;
import ru.yandex.practicum.order.repository.OrderRepository;

import java.util.Collection;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = false)
public class OrderServiceImpl implements OrderService{

    private final OrderRepository orderRepository;

    @Override
    public Collection<OrderDto> getOrders() {
        List<Order> orders = orderRepository.findAll();
        if (orders.isEmpty()) {
            throw new NotFoundException("Заказы отсутствуют!");
        }
        return orders.stream()
                .map(OrderMap::orderToOrderDto)
                .toList();
    }

    @Override
    @Transactional
    public OrderDto createOrder(CreateOrderRequest request) {
        return null;
    }

    @Override
    public OrderDto getOrderById(Long orderId) {
        return null;
    }

    @Override
    public Collection<OrderDto> getOrdersByEmail(String email) {
        return List.of();
    }
}
