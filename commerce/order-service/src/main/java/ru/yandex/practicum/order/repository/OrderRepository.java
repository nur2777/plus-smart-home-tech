package ru.yandex.practicum.order.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.yandex.practicum.order.entity.Order;

import java.util.List;


public interface OrderRepository extends JpaRepository<Order,Long> {
    /** Поиск всех заказов покупателя по его email
     * @param email электронная почта покупателя
     * @return список заказов
     */
    List<Order> findByCustomerEmail(String email);
}
