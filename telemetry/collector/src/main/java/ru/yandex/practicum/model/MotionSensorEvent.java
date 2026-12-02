package ru.yandex.practicum.model;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * Событие датчика движения
 */
@Getter
@Setter
@ToString(callSuper = true)
public class MotionSensorEvent extends SensorEvent{
    /**
     * Качество связи
     */
    private int linkQuality;
    /**
     * Наличие/отсутствие движения
     */
    private boolean motion;
    /**
     * Напряжение
     */
    private int voltage;

    @Override
    public SensorEventType getType() {
        return SensorEventType.MOTION_SENSOR_EVENT;
    }
}
