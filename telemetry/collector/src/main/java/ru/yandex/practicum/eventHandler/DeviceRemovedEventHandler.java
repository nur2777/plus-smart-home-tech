package ru.yandex.practicum.eventHandler;

import org.springframework.stereotype.Component;
import ru.yandex.practicum.grpc.telemetry.event.HubEventProto;
import ru.yandex.practicum.model.DeviceRemovedEvent;
import ru.yandex.practicum.model.HubEvent;

import java.time.Instant;

@Component
public class DeviceRemovedEventHandler implements HubEventHandler{
    @Override
    public HubEventProto.PayloadCase getMessageType() {
        return HubEventProto.PayloadCase.DEVICE_REMOVED;
    }

    @Override
    public HubEvent handle(HubEventProto event) {
        DeviceRemovedEvent deviceRemovedEvent = new DeviceRemovedEvent();
        deviceRemovedEvent.setHubId(event.getHubId());
        deviceRemovedEvent.setTimestamp(Instant.ofEpochSecond(event.getTimestamp().getSeconds(),event.getTimestamp().getNanos()));
        deviceRemovedEvent.setId(event.getDeviceAdded().getId());
        return deviceRemovedEvent;
    }
}
