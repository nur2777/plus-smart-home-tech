package ru.yandex.practicum.eventHandler;

import org.springframework.stereotype.Component;
import ru.yandex.practicum.grpc.telemetry.event.HubEventProto;
import ru.yandex.practicum.model.HubEvent;
import ru.yandex.practicum.model.ScenarioRemovedEvent;

import java.time.Instant;

@Component
public class ScenarioRemovedEventHandler implements HubEventHandler{
    @Override
    public HubEventProto.PayloadCase getMessageType() {
        return HubEventProto.PayloadCase.SCENARIO_REMOVED;
    }

    @Override
    public HubEvent handle(HubEventProto event) {
        ScenarioRemovedEvent scenarioRemovedEvent = new ScenarioRemovedEvent();
        scenarioRemovedEvent.setHubId(event.getHubId());
        scenarioRemovedEvent.setTimestamp(Instant.ofEpochSecond(event.getTimestamp().getSeconds(),event.getTimestamp().getNanos()));
        scenarioRemovedEvent.setName(event.getScenarioRemoved().getName());
        return scenarioRemovedEvent;
    }
}
