package com.eilabs.yantrasthiti.controller;

import com.eilabs.yantrasthiti.dto.ServerStatusResponse;
import com.eilabs.yantrasthiti.service.ServerStatusService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/status")
public class ServerStatusController {

    private final ServerStatusService service;

    public ServerStatusController(ServerStatusService service) {
        this.service = service;
    }

    @GetMapping
    public List<ServerStatusResponse> getAllStatuses() {
        return service.getAllStatuses().stream()
            .map(status -> new ServerStatusResponse(
                status.getServerId(),
                status.getStatus(),
                status.getStatusMessage(),
                status.getUpdatedAt()
            ))
            .toList();
    }
}
