package com.eilabs.yantrasthiti.repository;

import com.eilabs.yantrasthiti.entity.Alert;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface AlertRepository extends JpaRepository<Alert, Long> {
    List<Alert> findByServer_ServerIdOrderByTriggeredAtDesc(Long serverId);
    List<Alert> findByResolvedAtIsNullOrderByTriggeredAtDesc();
}
