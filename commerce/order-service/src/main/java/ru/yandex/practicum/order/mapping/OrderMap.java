package ru.yandex.practicum.order.mapping;

import ru.yandex.practicum.order.dto.CreateOrderRequest;
import ru.yandex.practicum.order.dto.OrderDto;
import ru.yandex.practicum.order.dto.OrderItemDto;
import ru.yandex.practicum.order.dto.OrderItemRequest;
import ru.yandex.practicum.order.entity.Item;
import ru.yandex.practicum.order.entity.Order;

import java.util.ArrayList;
import java.util.List;

public class OrderMap {

    public static OrderDto orderToOrderDto(Order order) {
        List<OrderItemDto> items = order.getItems().stream()
                .map(OrderMap::itemToOrderItemDto)
                .toList();

        OrderDto orderDto = new OrderDto(order.getId(),
                order.getCustomerName(),
                order.getCustomerEmail(),
                order.getStatus().name(),
                order.getTotalPrice(),
                order.getStatusDetails(),
                order.getCreatedAt(),
                items);
        return orderDto;
    }

    public static Item OrderItemRequestToItem(OrderItemRequest orderItemRequest, Order order) {
        Item item = new Item();
        item.setProductId(orderItemRequest.productId());
        item.setProductName(orderItemRequest.productName());
        item.setQuantity(orderItemRequest.quantity());
        item.setPrice(orderItemRequest.price());
        item.setOrder(order);
        return item;
    }

    private static OrderItemDto itemToOrderItemDto(Item item) {
        return new OrderItemDto(item.getId()
                , item.getProductId()
                , item.getProductName()
                , item.getQuantity()
                , item.getPrice());
    }
}
