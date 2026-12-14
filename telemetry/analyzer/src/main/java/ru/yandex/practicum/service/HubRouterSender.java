package ru.yandex.practicum.service;

import com.google.protobuf.Empty;
import lombok.extern.slf4j.Slf4j;
import net.devh.boot.grpc.client.inject.GrpcClient;
import org.springframework.stereotype.Service;

import ru.yandex.practicum.grpc.telemetry.event.DeviceActionRequest;
import ru.yandex.practicum.grpc.telemetry.hubrouter.HubRouterControllerGrpc;

@Slf4j
@Service
public class HubRouterSender {
    private final HubRouterControllerGrpc.HubRouterControllerBlockingStub hubRouterClient;

    public HubRouterSender(@GrpcClient("hub-router")
                      HubRouterControllerGrpc.HubRouterControllerBlockingStub hubRouterClient) {
        this.hubRouterClient = hubRouterClient;
    }

    public void send(DeviceActionRequest action) {
        try {
            Empty response = hubRouterClient.handleDeviceAction(action);
            log.info("В hub-router для хаба {} отправлено действие устройству {}",action.getHubId(),action.getAction().getSensorId());
        } catch (Exception e) {
            log.error("Ошибка при отправке действия по сценарию {}", action.getScenarioName(), e);
        }
    }
}
