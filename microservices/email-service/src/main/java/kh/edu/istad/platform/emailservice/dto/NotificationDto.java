package kh.edu.istad.platform.emailservice.dto;


import java.time.Instant;
public record NotificationDto(
        String key,
        String message,
        Instant occurredAt
) {

}
