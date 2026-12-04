package ru.yandex.practicum.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Data;

/**
 * Класс описывающий условие сценария, которое содержит информацию о датчике, типе условия, операции и значении
 */
@Data
@Builder
public class ScenarioCondition {

    /**
     * Идентификатор датчика, связанного с условием
     */
    @NotBlank
    private String sensorId;

    /**
     * Тип условия, которое может использоваться в сценариях
     */
    @NotNull
    private ScenarioConditionType type;

    /**
     * Операция
     */
    @NotNull
    private ScenarioConditionOperation operation;

    /**
     * Значение, используемое в условии
     */
    private int value;
}
