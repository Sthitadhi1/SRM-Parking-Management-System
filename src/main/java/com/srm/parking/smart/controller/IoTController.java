package com.srm.parking.smart.controller;

import java.time.LocalDateTime;
import java.util.Map;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/iot")
public class IoTController {
    private final SimpMessagingTemplate messagingTemplate;

    public IoTController(SimpMessagingTemplate messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }

    @PostMapping("/sensor-event")
    @PreAuthorize("hasAnyRole('ADMIN','SECURITY')")
    public Map<String, Object> sensorEvent(@RequestBody Map<String, Object> event) {
        Map<String, Object> payload = Map.of(
                "receivedAt", LocalDateTime.now().toString(),
                "event", event,
                "status", "ACCEPTED");
        messagingTemplate.convertAndSend("/topic/iot/sensors", payload);
        return payload;
    }
}
