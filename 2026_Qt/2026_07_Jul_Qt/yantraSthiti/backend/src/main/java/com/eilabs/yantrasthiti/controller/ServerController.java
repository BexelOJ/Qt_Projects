package com.eilabs.yantrasthiti.controller;

import com.eilabs.yantrasthiti.dto.ServerResponse;
import com.eilabs.yantrasthiti.service.ServerService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/servers")
public class ServerController {

    private final ServerService service;

    public ServerController(ServerService service) {
        this.service = service;
    }

    @GetMapping
    public List<ServerResponse> getAllServers() {
        return service.getAllServers().stream()
            .map(server -> new ServerResponse(
                server.getServerId(),
                server.getDeviceName(),
                server.getHostname(),
                server.getIp() == null ? null : server.getIp().getHostAddress(),
                server.getOsName(),
                server.getIsActive(),
                server.getRegisteredAt(),
                server.getLastSeen()
            ))
            .toList();
    }

    @GetMapping("/{id}")
    public ServerResponse getServer(@PathVariable Long id) {
        var server = service.getServer(id);

        return new ServerResponse(
            server.getServerId(),
            server.getDeviceName(),
            server.getHostname(),
            server.getIp() == null ? null : server.getIp().getHostAddress(),
            server.getOsName(),
            server.getIsActive(),
            server.getRegisteredAt(),
            server.getLastSeen()
        );
    }
}
