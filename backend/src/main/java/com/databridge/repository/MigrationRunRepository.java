package com.databridge.repository;
import com.databridge.domain.MigrationRun;
import java.util.*;
import org.springframework.data.jpa.repository.JpaRepository;
public interface MigrationRunRepository extends JpaRepository<MigrationRun, UUID> { List<MigrationRun> findTop50ByPlanOwnerIdOrderByStartedAtDesc(UUID ownerId); Optional<MigrationRun> findByIdAndPlanOwnerId(UUID id, UUID ownerId); long countByPlanOwnerIdAndStatus(UUID ownerId, MigrationRun.Status status); }

