package ru.yandex.practicum.order.service;

import ru.yandex.practicum.order.dto.CreateOrderRequest;
import ru.yandex.practicum.order.dto.OrderDto;

import java.util.Collection;

/**
 *  Интерфейс описывает сервис для операций с заказами
 */
public interface OrderService {
    /** Метод позволяет получить все заказы
     * @return список заказов
     */
    Collection<OrderDto> getOrders();

    /** Метод создает заказ от покупателя
     * @param request данные заказа
     * @return объект созданного заказа
     */
    OrderDto createOrder(CreateOrderRequest request);

    /** Метод позволяет получить заказ по Id
     * @return объект заказа
     */
    OrderDto getOrderById(Long orderId);

    /** Метод позволяет получить все заказы покупателя по email
     * @return список заказов
     */
    Collection<OrderDto> getOrdersByEmail(String email);
}
