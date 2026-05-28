package com.pharma.fugu.infrastructure.persistence;

import com.pharma.fugu.domain.model.FuguSyncLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface FuguSyncLogRepository extends JpaRepository<FuguSyncLog, Long> {
}
