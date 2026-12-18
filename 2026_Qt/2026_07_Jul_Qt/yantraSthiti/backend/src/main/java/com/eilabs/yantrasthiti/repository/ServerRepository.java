package com.eilabs.yantrasthiti.repository;

import com.eilabs.yantrasthiti.entity.Server;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface ServerRepository extends JpaRepository<Server, Long> {
    Optional<Server> findByDeviceName(String deviceName);
}
