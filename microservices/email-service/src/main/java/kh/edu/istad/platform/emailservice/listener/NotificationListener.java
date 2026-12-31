package kh.edu.istad.platform.emailservice.listener;

import kh.edu.istad.common.kafka.notification.model.NotificationEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

@Component
@Slf4j
@RequiredArgsConstructor
public class NotificationListener {
//    private final ObjectMapper objectMapper;
    @KafkaListener(
            topics = "notification.events",
            groupId = "${spring.application.name}"
    )
    public void listen(NotificationEvent message) {
//        NotificationEvent notificationDto= objectMapper.readValue(message, NotificationEvent.class);
        log.info("Received Message : {}", message);
        log.info("Received key : {}", message.key());
        log.info("Received msg : {}", message.message());
    }
}
