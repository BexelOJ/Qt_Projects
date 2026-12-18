
package com.eilabs.yantrasthiti.service;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import com.eilabs.yantrasthiti.dto.MetricRequest;
import com.eilabs.yantrasthiti.entity.Server;
import com.eilabs.yantrasthiti.entity.SystemMetric;
import com.eilabs.yantrasthiti.exception.ResourceNotFoundException;
import com.eilabs.yantrasthiti.repository.ServerRepository;
import com.eilabs.yantrasthiti.repository.SystemMetricRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class SystemMetricService {

    private final SystemMetricRepository repository;
    private final ServerRepository serverRepository;

    public SystemMetricService(
            SystemMetricRepository repository,
            ServerRepository serverRepository) {
        this.repository = repository;
        this.serverRepository = serverRepository;
    }

    public List<SystemMetric> getMetrics(Long serverId) {
        return repository.findByServer_ServerIdOrderByRecordedAtDesc(serverId);
    }

    @Transactional
    public SystemMetric createMetric(MetricRequest request) {

        Server server = serverRepository.findById(request.serverId())
            .orElseThrow(() ->
                new ResourceNotFoundException(
                    "Server not found with ID: " + request.serverId()
                )
            );

        SystemMetric metric = new SystemMetric();
        metric.setServer(server);
        metric.setCpuUsage(request.cpuUsage());
        metric.setRamUsage(request.ramUsage());
        metric.setDiskUsage(request.diskUsage());

        repository.saveAndFlush(metric);
        entityManager.refresh(metric);

        return metric;
    }

    @PersistenceContext
    private EntityManager entityManager;

}

