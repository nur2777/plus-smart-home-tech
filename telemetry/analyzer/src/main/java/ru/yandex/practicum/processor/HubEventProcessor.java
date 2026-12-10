package ru.yandex.practicum.processor;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * Класс отвечает за запуск цикла опроса и обработки событий добавления/удаления устройств и сценариев.
 */
@Slf4j
@Component
public class HubEventProcessor implements Runnable {
    // ...

    @Override
    public void run() {
        // подписка на топики
        // ...
        // цикл опроса
    }

    // ...детали реализации...
}