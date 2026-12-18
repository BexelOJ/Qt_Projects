package com.eilabs.yantrasthiti.repository;

import com.eilabs.yantrasthiti.entity.ServerStatus;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ServerStatusRepository extends JpaRepository<ServerStatus, Long> {
}
