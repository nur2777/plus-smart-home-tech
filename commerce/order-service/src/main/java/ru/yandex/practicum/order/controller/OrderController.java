package ru.yandex.practicum.order.controller;

import ru.yandex.practicum.order.dto.CreateOrderRequest;
import ru.yandex.practicum.order.dto.OrderDto;

import java.util.Collection;

/**
 * Интерфейс для контроллера по работе с заказами
 */
public interface OrderController {
    /** Эндпоинт для получения всех заказов
     * @return список заказов
     */
    Collection<OrderDto> getOrders();

    /** Эндпоинт для создания заказов
     * @param request данные заказа
     * @return объект созданного заказа
     */
    OrderDto createOrder(CreateOrderRequest request);

    /** Эндпоинт для получения заказа по Id
     * @return объект заказа
     */
    OrderDto getOrderById(Long orderId);

    /** Эндпоинт для получения всех заказов покупателя по email
     * @return список заказов
     */
    Collection<OrderDto> getOrdersByEmail(String email);
}
