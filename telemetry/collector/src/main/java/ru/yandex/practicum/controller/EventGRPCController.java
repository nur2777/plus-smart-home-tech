package ru.yandex.practicum.controller;

import com.google.protobuf.Empty;
import io.grpc.Status;
import io.grpc.StatusRuntimeException;
import io.grpc.stub.StreamObserver;
import lombok.extern.slf4j.Slf4j;
import net.devh.boot.grpc.server.service.GrpcService;
import ru.yandex.practicum.eventHandler.HubEventHandler;
import ru.yandex.practicum.eventHandler.SensorEventHandler;
import ru.yandex.practicum.grpc.telemetry.collector.CollectorControllerGrpc;
import ru.yandex.practicum.grpc.telemetry.event.HubEventProto;
import ru.yandex.practicum.grpc.telemetry.event.SensorEventProto;
import ru.yandex.practicum.model.HubEvent;
import ru.yandex.practicum.model.SensorEvent;
import ru.yandex.practicum.service.CollectorServiceImpl;

import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Slf4j
@GrpcService
public class EventGRPCController extends CollectorControllerGrpc.CollectorControllerImplBase {

    private final Map<SensorEventProto.PayloadCase, SensorEventHandler> sensorEventHandlerMap;
    private final Map<HubEventProto.PayloadCase, HubEventHandler> hubEventHandlerMap;
    private final CollectorServiceImpl collectorService;

    public EventGRPCController(Set<SensorEventHandler> sensorEventHandlers, Set<HubEventHandler> hubEventHandlers, CollectorServiceImpl collectorService) {
        this.sensorEventHandlerMap = sensorEventHandlers.stream()
                                .collect(Collectors.toMap(SensorEventHandler::getMessageType,Function.identity()));
        this.hubEventHandlerMap = hubEventHandlers.stream()
                                .collect(Collectors.toMap(HubEventHandler::getMessageType,Function.identity()));
        this.collectorService = collectorService;
    }

    @Override
    public void collectSensorEvent(SensorEventProto request, StreamObserver<Empty> responseObserver) {
        try {
            if (sensorEventHandlerMap.containsKey(request.getPayloadCase())) {
                SensorEvent sensorEvent = sensorEventHandlerMap.get(request.getPayloadCase()).handle(request);
                collectorService.AddSensorEvent(sensorEvent);
            } else {
                throw new IllegalArgumentException("Не могу найти обработчик для события " + request.getPayloadCase());
            }
            responseObserver.onNext(Empty.getDefaultInstance());
            responseObserver.onCompleted();
        } catch (Exception e) {
            responseObserver.onError(new StatusRuntimeException(Status.fromThrowable(e)));
        }
    }

    @Override
    public void collectHubEvent(HubEventProto request, StreamObserver<Empty> responseObserver) {
        try {
            if (hubEventHandlerMap.containsKey(request.getPayloadCase())) {
                HubEvent hubEvent = hubEventHandlerMap.get(request.getPayloadCase()).handle(request);
                collectorService.AddHubEvent(hubEvent);
            } else {
                throw new IllegalArgumentException("Не могу найти обработчик для события " + request.getPayloadCase());
            }
            responseObserver.onNext(Empty.getDefaultInstance());
            responseObserver.onCompleted();
        } catch (Exception e) {
            responseObserver.onError(new StatusRuntimeException(Status.fromThrowable(e)));
        }
    }

}
