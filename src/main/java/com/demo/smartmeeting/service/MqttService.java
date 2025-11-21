package com.demo.smartmeeting.service;

import com.demo.smartmeeting.mapper.TimeMapper;
import com.demo.smartmeeting.utils.MqttSign;
import org.eclipse.paho.client.mqttv3.*;
import org.eclipse.paho.client.mqttv3.persist.MemoryPersistence;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@Service
public class MqttService {

    private final List<SseEmitter> emitters = new ArrayList<>();

    @Autowired
    private TimeMapper timeMapper;

    public void connectAndSubscribe() {
        try {
            // 使用 MqttSign 工具生成 clientId, username, password
            MqttSign mqttSign = new MqttSign();
            String productKey = "k1uvt1hrBJF";  // 替换为你的 ProductKey
            String deviceName = "HostComputer";  // 替换为你的 DeviceName
            String deviceSecret = "cada5385c92fb6e298fa18f0274e915e";  // 替换为你的 DeviceSecret
            mqttSign.calculate(productKey, deviceName, deviceSecret);

            String clientId = mqttSign.getClientid();
            String username = mqttSign.getUsername();
            String password = mqttSign.getPassword();
            String broker = "tcp://iot-06z00chuvzlgowp.mqtt.iothub.aliyuncs.com:1883";
            MemoryPersistence persistence = new MemoryPersistence();

            MqttClient client = new MqttClient(broker, clientId, persistence);

            MqttConnectOptions connOpts = new MqttConnectOptions();
            connOpts.setCleanSession(true);
            connOpts.setKeepAliveInterval(180);
            connOpts.setUserName(username);
            connOpts.setPassword(password.toCharArray());

            // 设置 MQTT 回调，用于监控连接状态和消息到达
            client.setCallback(new MqttCallback() {
                @Override
                public void connectionLost(Throwable cause) {
                    System.out.println("Connection lost: " + cause.getMessage());
                }

                @Override
                public void messageArrived(String topic, MqttMessage message) throws Exception {
                    String payload = new String(message.getPayload());
                    System.out.println("Message arrived. Topic: " + topic + " Message: " + payload);
                    sendMessageToSseClients(payload);
                }

                @Override
                public void deliveryComplete(IMqttDeliveryToken token) {
                    // No action needed for subscription
                }
            });

            // 连接到阿里云物联网平台
            System.out.println("Attempting to connect to MQTT broker...");
            client.connect(connOpts);

            // 判断连接是否成功
            if (client.isConnected()) {
                System.out.println("MQTT Client is successfully connected to the broker.");
            } else {
                System.out.println("Failed to connect to MQTT Broker.");
                return;  // 连接失败，停止后续操作
            }

            // 订阅消息
            String topicReply = "/sys/" + productKey + "/" + deviceName + "/thing/service/property/set";
            System.out.println("Subscribing to topic: " + topicReply);

            client.subscribe(topicReply, 1, (topic, message) -> {
                String payload = new String(message.getPayload());
                System.out.println("Message received from topic: " + topic);
                System.out.println("Message payload: " + payload);
                sendMessageToSseClients(payload);

            });

            System.out.println("Subscribed to topic: " + topicReply);

        } catch (MqttException e) {
            System.out.println("An error occurred: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // 将接收到的消息推送到所有 SSE 客户端
    private void sendMessageToSseClients(String message) {
        List<SseEmitter> deadEmitters = new ArrayList<>();
        for (SseEmitter emitter : emitters) {
            try {
                emitter.send(SseEmitter.event().data(message));  // 发送消息
            } catch (IOException e) {
                deadEmitters.add(emitter);  // 将无法发送的会话标记为死会话
            }
        }
        emitters.removeAll(deadEmitters);  // 移除死会话
    }

    public SseEmitter addSseEmitter() {
        // 设置超时时间为1小时（3600000毫秒）
        SseEmitter emitter = new SseEmitter(3600000L);
        emitters.add(emitter);

        emitter.onTimeout(() -> {
            emitters.remove(emitter);  // 如果超时，移除该emitter
        });

        emitter.onCompletion(() -> {
            emitters.remove(emitter);  // 如果连接完成，移除该emitter
        });

        return emitter;
    }
}
