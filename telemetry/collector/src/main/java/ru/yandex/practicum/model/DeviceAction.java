package ru.yandex.practicum.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Data;
import lombok.RequiredArgsConstructor;

/**
 * Класс описывающий действие, которое должно быть выполнено устройством
 */
@Data
@Builder
public class DeviceAction {
    /**
     * Идентификатор датчика, связанного с действием
     */
    @NotBlank
    private String sensorId;

    /**
     * Тип действия при срабатывании условия активации сценария
     */
    @NotNull
    private DeviceActionType type;

    /**
     * Необязательное значение, связанное с действием
     */
    private Integer value;
}
