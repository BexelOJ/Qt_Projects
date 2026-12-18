package com.eilabs.yantrasthiti.service;

import com.eilabs.yantrasthiti.entity.ServerStatus;
import com.eilabs.yantrasthiti.repository.ServerStatusRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ServerStatusService {

    private final ServerStatusRepository repository;

    public ServerStatusService(ServerStatusRepository repository) {
        this.repository = repository;
    }

    public List<ServerStatus> getAllStatuses() {
        return repository.findAll();
    }
}