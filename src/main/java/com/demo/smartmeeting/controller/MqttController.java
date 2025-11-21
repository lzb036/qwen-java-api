package com.demo.smartmeeting.controller;

import com.demo.smartmeeting.service.MqttService;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

@RestController
@RequestMapping("/mqtt")
public class MqttController {

    private final MqttService mqttService;

    public MqttController(MqttService mqttService) {
        this.mqttService = mqttService;
    }

    @GetMapping("/connect")
    public String connectAndPublish() {
        mqttService.connectAndSubscribe();
        return "MQTT connection established and subscribed.";
    }

    @GetMapping(value = "/subscribe", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter subscribe() {
        return mqttService.addSseEmitter();  // 返回新的SSE会话
    }
}
