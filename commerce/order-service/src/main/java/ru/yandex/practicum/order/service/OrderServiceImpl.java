package ru.yandex.practicum.order.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.yandex.practicum.order.dto.CreateOrderRequest;
import ru.yandex.practicum.order.dto.OrderDto;
import ru.yandex.practicum.order.entity.Item;
import ru.yandex.practicum.order.entity.Order;
import ru.yandex.practicum.order.entity.OrderStatus;
import ru.yandex.practicum.order.exception.NotFoundException;
import ru.yandex.practicum.order.exception.ValidationException;
import ru.yandex.practicum.order.mapping.OrderMap;
import ru.yandex.practicum.order.repository.OrderRepository;

import java.math.BigDecimal;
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
        if (request == null) {
            throw new ValidationException("Не указаны данные заказа");
        }
        Order newOrder = new Order();
        newOrder.setCustomerName(request.customerName());
        newOrder.setCustomerEmail(request.customerEmail());
        newOrder.setStatus(OrderStatus.CREATED);
        List<Item> items = request.items().stream()
                .map(orderItemRequest -> OrderMap.OrderItemRequestToItem(orderItemRequest,newOrder))
                .toList();
        newOrder.setItems(items);
        BigDecimal totalPrice = items.stream()
                .map(item -> BigDecimal.valueOf(item.getQuantity()).multiply(item.getPrice()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        newOrder.setTotalPrice(totalPrice);
        Order createdOrder = orderRepository.save(newOrder);
        return OrderMap.orderToOrderDto(createdOrder);
    }

    @Override
    public OrderDto getOrderById(Long orderId) {
        if (orderId == null) {
            throw new ValidationException("Не указан идентификатор заказа для поиска");
        }
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ValidationException("Заказ с id " + orderId + " не найден"));
        return OrderMap.orderToOrderDto(order);
    }

    @Override
    public Collection<OrderDto> getOrdersByEmail(String email) {
        if (email == null || email.isBlank()) {
            throw new ValidationException("Не указан email для поиска");
        }
        List<Order> orders = orderRepository.findByCustomerEmail(email);
        if (orders.isEmpty()) {
            throw new NotFoundException("Заказы по указанному email отсутствуют!");
        }
        return orders.stream()
                .map(OrderMap::orderToOrderDto)
                .toList();
    }
}
