package com.eilabs.yantrasthiti.repository;

import com.eilabs.yantrasthiti.entity.SystemMetric;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface SystemMetricRepository extends JpaRepository<SystemMetric, Long> {
    List<SystemMetric> findByServer_ServerIdOrderByRecordedAtDesc(Long serverId);
}
