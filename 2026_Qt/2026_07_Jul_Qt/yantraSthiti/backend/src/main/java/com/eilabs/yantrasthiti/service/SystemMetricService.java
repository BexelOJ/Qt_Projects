package com.eilabs.yantrasthiti.service;

import com.eilabs.yantrasthiti.entity.SystemMetric;
import com.eilabs.yantrasthiti.repository.SystemMetricRepository;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class SystemMetricService {

    private final SystemMetricRepository repository;

    public SystemMetricService(SystemMetricRepository repository) {
        this.repository = repository;
    }

    public List<SystemMetric> getMetrics(Long serverId) {
        return repository.findByServer_ServerIdOrderByRecordedAtDesc(serverId);
    }
}
