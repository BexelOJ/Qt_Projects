package com.eilabs.yantrasthiti.service;

import com.eilabs.yantrasthiti.entity.Alert;
import com.eilabs.yantrasthiti.repository.AlertRepository;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class AlertService {

    private final AlertRepository repository;

    public AlertService(AlertRepository repository) {
        this.repository = repository;
    }

    public List<Alert> getActiveAlerts() {
        return repository.findByResolvedAtIsNullOrderByTriggeredAtDesc();
    }

    public List<Alert> getServerAlerts(Long serverId) {
        return repository.findByServer_ServerIdOrderByTriggeredAtDesc(serverId);
    }
}
