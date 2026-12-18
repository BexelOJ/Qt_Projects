package com.eilabs.yantrasthiti.controller;

import com.eilabs.yantrasthiti.dto.MetricRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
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

    @PostMapping
    public ResponseEntity<MetricResponse> createMetric(
            @Valid @RequestBody MetricRequest request) {

        var metric = service.createMetric(request);

        MetricResponse response = new MetricResponse(
            metric.getMetricId(),
         metric.getServer().getServerId(),
         metric.getRecordedAt(),
         metric.getCpuUsage(),
         metric.getRamUsage(),
         metric.getDiskUsage()
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }


}
