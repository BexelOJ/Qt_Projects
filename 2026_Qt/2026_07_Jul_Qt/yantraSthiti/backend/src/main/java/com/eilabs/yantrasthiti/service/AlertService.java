
package com.eilabs.yantrasthiti.service;

import com.eilabs.yantrasthiti.dto.AlertRequest;
import com.eilabs.yantrasthiti.entity.Alert;
import com.eilabs.yantrasthiti.entity.Server;
import com.eilabs.yantrasthiti.exception.ResourceNotFoundException;
import com.eilabs.yantrasthiti.repository.AlertRepository;
import com.eilabs.yantrasthiti.repository.ServerRepository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AlertService {

    private final AlertRepository repository;
    private final ServerRepository serverRepository;

    @PersistenceContext
    private EntityManager entityManager;

    public AlertService(
            AlertRepository repository,
            ServerRepository serverRepository) {
        this.repository = repository;
        this.serverRepository = serverRepository;
    }

    public List<Alert> getActiveAlerts() {
        return repository.findByResolvedAtIsNullOrderByTriggeredAtDesc();
    }

    public List<Alert> getServerAlerts(Long serverId) {

        if (!serverRepository.existsById(serverId)) {
            throw new ResourceNotFoundException(
                    "Server not found with ID: " + serverId);
        }

        return repository.findByServer_ServerIdOrderByTriggeredAtDesc(
                serverId);
    }

    @Transactional
    public Alert createAlert(AlertRequest request) {

        Server server = serverRepository.findById(request.serverId())
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Server not found with ID: "
                                        + request.serverId()));

        Alert alert = new Alert();
        alert.setServer(server);
        alert.setAlertType(request.alertType());
        alert.setSeverity(request.severity());
        alert.setMessage(request.message());

        repository.saveAndFlush(alert);
        entityManager.refresh(alert);

        return alert;
    }

    @Transactional
    public Alert resolveAlert(Long alertId) {

        Alert alert = repository.findById(alertId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Alert not found with ID: " + alertId));

        if (alert.getResolvedAt() != null) {
            throw new IllegalStateException(
                    "Alert is already resolved: " + alertId);
        }

        repository.resolveAlert(alertId);
        entityManager.refresh(alert);

        return alert;
    }
}
