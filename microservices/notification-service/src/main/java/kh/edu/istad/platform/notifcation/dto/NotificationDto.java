package kh.edu.istad.platform.notifcation.dto;

import java.time.Instant;

public record NotificationDto(
        String key,
        String message,
        Instant occurredAt
) {

}
