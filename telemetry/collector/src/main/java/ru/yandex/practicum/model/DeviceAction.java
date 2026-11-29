package ru.yandex.practicum.model;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

/**
 * Класс описывающий действие, которое должно быть выполнено устройством
 */
@Data
@RequiredArgsConstructor
@NoArgsConstructor
public class DeviceAction {
    /**
     * Идентификатор датчика, связанного с действием
     */
    @NotBlank
    private String sensorId;

    /**
     * Тип действия при срабатывании условия активации сценария
     */
    @NonNull
    private DeviceActionType type;

    /**
     * Необязательное значение, связанное с действием
     */
    private Integer value;
}
