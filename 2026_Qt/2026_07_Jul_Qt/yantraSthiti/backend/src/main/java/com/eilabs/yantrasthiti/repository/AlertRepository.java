
package com.eilabs.yantrasthiti.repository;

import com.eilabs.yantrasthiti.entity.Alert;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface AlertRepository extends JpaRepository<Alert, Long> {

    List<Alert> findByServer_ServerIdOrderByTriggeredAtDesc(Long serverId);

    List<Alert> findByResolvedAtIsNullOrderByTriggeredAtDesc();

    @Modifying
    @Query(value = """
            UPDATE alerts
            SET resolved_at = NOW()
            WHERE alert_id = :alertId
              AND resolved_at IS NULL
            """, nativeQuery = true)
    int resolveAlert(@Param("alertId") Long alertId);
}


