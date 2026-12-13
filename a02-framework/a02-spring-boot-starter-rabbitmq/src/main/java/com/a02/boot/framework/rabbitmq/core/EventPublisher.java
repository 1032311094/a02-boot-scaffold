package com.a02.boot.framework.rabbitmq.core;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;

/**
 * MQ消息发送
 */
@Slf4j
@RequiredArgsConstructor
public class EventPublisher {

    private final RabbitTemplate rabbitTemplate;
    private final ObjectMapper objectMapper;

    public void publish(String topic, BaseEvent.EventMessage<?> eventMessage) {
        try {
            String data = objectMapper.writeValueAsString(eventMessage);
            publish(topic, data);
        } catch (Exception e) {
            log.error("序列化MQ消息失败 topic:{} eventMessage:{}", topic, eventMessage, e);
        }
    }

    public void publish(String topic, String message) {
        try {
            rabbitTemplate.convertAndSend(topic, message);
            log.info("发送MQ消息 topic:{} message:{}", topic, message);
        } catch (Exception e) {
            log.error("发送MQ消息失败 topic:{} message:{}", topic, message, e);
        }
    }

    public void publish(String topic, BaseEvent.EventMessage<?> eventMessage, long delayTimes) {
        try {
            String data = objectMapper.writeValueAsString(eventMessage);
            publish(topic, data, delayTimes);
        } catch (Exception e) {
            log.error("序列化延迟MQ消息失败 topic:{} eventMessage:{} delayTimes:{}",
                    topic, eventMessage, delayTimes, e);
        }
    }

    public void publish(String topic, String eventMessage, long delayTimes) {
        try {
            rabbitTemplate.convertAndSend(topic, eventMessage, message -> {
                message.getMessageProperties().setExpiration(String.valueOf(delayTimes));
                return message;
            });
            log.info("发送MQ消息 topic:{} message:{} delayTimes:{}", topic, eventMessage, delayTimes);
        } catch (Exception e) {
            log.error("发送MQ消息失败 topic:{} message:{}", topic, eventMessage, e);
        }
    }
}
