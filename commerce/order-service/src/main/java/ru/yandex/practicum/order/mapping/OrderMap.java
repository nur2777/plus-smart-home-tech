package ru.yandex.practicum.order.mapping;

import ru.yandex.practicum.order.dto.OrderDto;
import ru.yandex.practicum.order.dto.OrderItemDto;
import ru.yandex.practicum.order.entity.Item;
import ru.yandex.practicum.order.entity.Order;

import java.util.List;

public class OrderMap {

    public static OrderDto orderToOrderDto(Order order) {
        List<OrderItemDto> items = order.getItems().stream()
                .map(OrderMap::itemToOrderItemDto)
                .toList();

        OrderDto orderDto = new OrderDto(order.getId(),
                order.getCustomerName(),
                order.getCustomer_email(),
                order.getStatus(),
                order.getTotalPrice(),
                order.getStatusDetails(),
                order.getCreatedAt(),
                items);
        return orderDto;
    }

    private static OrderItemDto itemToOrderItemDto(Item item) {
        return new OrderItemDto(item.getId()
                , item.getProductId()
                , item.getProductName()
                , item.getQuantity()
                , item.getPrice());
    }
}
