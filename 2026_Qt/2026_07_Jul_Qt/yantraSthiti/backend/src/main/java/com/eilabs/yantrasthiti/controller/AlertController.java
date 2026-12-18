
package com.eilabs.yantrasthiti.controller;

import com.eilabs.yantrasthiti.dto.AlertRequest;
import com.eilabs.yantrasthiti.dto.AlertResponse;
import com.eilabs.yantrasthiti.entity.Alert;
import com.eilabs.yantrasthiti.service.AlertService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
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
                .map(this::toResponse)
                .toList();
    }

    @GetMapping("/server/{serverId}")
    public List<AlertResponse> getServerAlerts(
            @PathVariable Long serverId) {

        return service.getServerAlerts(serverId).stream()
                .map(this::toResponse)
                .toList();
    }

    @PostMapping
    public ResponseEntity<AlertResponse> createAlert(
            @Valid @RequestBody AlertRequest request) {

        Alert alert = service.createAlert(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(toResponse(alert));
    }

    @PatchMapping("/{alertId}/resolve")
    public ResponseEntity<AlertResponse> resolveAlert(
            @PathVariable Long alertId) {

        Alert alert = service.resolveAlert(alertId);

        return ResponseEntity.ok(toResponse(alert));
    }

    private AlertResponse toResponse(Alert alert) {

        return new AlertResponse(
                alert.getAlertId(),
                alert.getServer().getServerId(),
                alert.getAlertType(),
                alert.getSeverity(),
                alert.getMessage(),
                alert.getTriggeredAt(),
                alert.getResolvedAt()
        );
    }
}
