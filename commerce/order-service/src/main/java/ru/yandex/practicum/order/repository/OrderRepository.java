package ru.yandex.practicum.order.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.yandex.practicum.order.entity.Order;

public interface OrderRepository extends JpaRepository<Order,Long> {
}
