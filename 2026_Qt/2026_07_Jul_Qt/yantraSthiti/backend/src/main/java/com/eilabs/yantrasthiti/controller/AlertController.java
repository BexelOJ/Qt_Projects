package com.eilabs.yantrasthiti.controller;

import com.eilabs.yantrasthiti.dto.AlertResponse;
import com.eilabs.yantrasthiti.service.AlertService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/alerts")
public class AlertController {

    private final AlertService service;

    public AlertController(AlertService service) {
        this.service = service;
    }

    @GetMapping("/active")
    public List<AlertResponse> getActiveAlerts() {
        return service.getActiveAlerts().stream()
            .map(alert -> new AlertResponse(
                alert.getAlertId(),
                alert.getServer().getServerId(),
                alert.getAlertType(),
                alert.getSeverity(),
                alert.getMessage(),
                alert.getTriggeredAt(),
                alert.getResolvedAt()
            ))
            .toList();
    }

    @GetMapping("/server/{serverId}")
    public List<AlertResponse> getServerAlerts(@PathVariable Long serverId) {
        return service.getServerAlerts(serverId).stream()
            .map(alert -> new AlertResponse(
                alert.getAlertId(),
                alert.getServer().getServerId(),
                alert.getAlertType(),
                alert.getSeverity(),
                alert.getMessage(),
                alert.getTriggeredAt(),
                alert.getResolvedAt()
            ))
            .toList();
    }
}
