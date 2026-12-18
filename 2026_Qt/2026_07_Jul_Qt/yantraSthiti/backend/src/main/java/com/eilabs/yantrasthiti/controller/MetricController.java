package com.eilabs.yantrasthiti.controller;

import com.eilabs.yantrasthiti.dto.MetricResponse;
import com.eilabs.yantrasthiti.service.SystemMetricService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/metrics")
public class MetricController {

    private final SystemMetricService service;

    public MetricController(SystemMetricService service) {
        this.service = service;
    }

    @GetMapping("/server/{serverId}")
    public List<MetricResponse> getServerMetrics(@PathVariable Long serverId) {
        return service.getMetrics(serverId).stream()
            .map(metric -> new MetricResponse(
                metric.getMetricId(),
                metric.getServer().getServerId(),
                metric.getRecordedAt(),
                metric.getCpuUsage(),
                metric.getRamUsage(),
                metric.getDiskUsage()
            ))
            .toList();
    }
}
