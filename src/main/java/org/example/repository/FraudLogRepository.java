package org.example.repository;

import org.example.model.FraudLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface FraudLogRepository extends JpaRepository<FraudLog, Long> {
}