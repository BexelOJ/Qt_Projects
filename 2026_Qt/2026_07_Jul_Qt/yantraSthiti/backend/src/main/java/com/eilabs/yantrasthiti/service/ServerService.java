package com.eilabs.yantrasthiti.service;

import com.eilabs.yantrasthiti.entity.Server;
import com.eilabs.yantrasthiti.repository.ServerRepository;
import com.eilabs.yantrasthiti.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class ServerService {

    private final ServerRepository repository;

    public ServerService(ServerRepository repository) {
        this.repository = repository;
    }

    public List<Server> getAllServers() {
        return repository.findAll();
    }

    public Server getServer(Long id) {
        return repository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Server not found: " + id));
    }
}
